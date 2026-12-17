package com.mergen.store.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.Locale

data class SyncResult(
    val apps: List<StoreApp>,
    val profile: DeveloperProfile?
)

/**
 * Aggregates exclusively `d0r4nn` GitHub repositories, releases, README screenshots,
 * app icons, and optional `d0r4nn/MergenStore/main/catalog.json` metadata overrides.
 */
class StoreRepository(
    val client: GitHubClient = GitHubClient()
) {
    companion object {
        const val OFFICIAL_OWNER = "d0r4nn"
        private const val CATALOG_URL =
            "https://raw.githubusercontent.com/d0r4nn/MergenStore/main/catalog.json"
    }

    private val iconCandidates = listOf(
        "fastlane/metadata/android/en-US/images/icon.png",
        "app/src/main/ic_launcher-playstore.png",
        "app/src/main/res/mipmap-xxxhdpi/ic_launcher.png",
        "src-tauri/icons/128x128@2x.png",
        "src-tauri/icons/icon.png",
        "public/logo.png",
        "assets/icon.png",
        "assets/logo.png",
        "icon.png",
        "logo.png"
    )

    private val screenshotDirs = listOf(
        "screenshots",
        "docs/screenshots",
        "assets/screenshots",
        ".github/assets/screenshots",
        ".github/screenshots",
        "src/assets",
        "fastlane/metadata/android/en-US/images/phoneScreenshots"
    )

    private val repoAccentPalette = listOf(
        "#4C4ECD", "#006684", "#2E6C36", "#AC2B59", "#6F43C0", "#0284C7", "#D97706"
    )

    suspend fun syncCatalog(settings: StoreSettings): Result<SyncResult> = coroutineScope {
        val profileDeferred = async { client.getUserProfile(OFFICIAL_OWNER).getOrNull() }
        val catalogDeferred = async { fetchOptionalCatalog() }
        val ownerReposResult = client.getReposForOwner(OFFICIAL_OWNER)
        val ownerRepos = ownerReposResult.getOrElse { err ->
            return@coroutineScope Result.failure(err)
        }

        val remoteCatalog = catalogDeferred.await()
        val overrides = remoteCatalog?.apps?.associateBy { it.id.lowercase(Locale.US) }.orEmpty()

        val semaphore = Semaphore(4)
        val builtApps = ownerRepos
            .filterNot { it.archived }
            .map { repoDto ->
                async {
                    semaphore.withPermit {
                        buildStoreApp(
                            dto = repoDto,
                            override = overrides[repoDto.fullName.lowercase(Locale.US)]
                        )
                    }
                }
            }.awaitAll()

        val sorted = builtApps.sortedWith(
            compareByDescending<StoreApp> { it.featured }
                .thenByDescending { it.hasApkRelease(settings.includePrereleases) }
                .thenByDescending {
                    it.latestRelease(settings.includePrereleases)?.publishedAt ?: it.updatedAt
                }
                .thenByDescending { it.stars }
        )

        val ghProfile = profileDeferred.await()?.let { dto ->
            DeveloperProfile(
                login = dto.login.ifBlank { OFFICIAL_OWNER },
                name = dto.name,
                bio = dto.bio,
                avatarUrl = dto.avatarUrl.ifBlank { settings.developerAvatarUrl },
                publicRepos = dto.publicRepos,
                followers = dto.followers,
                htmlUrl = dto.htmlUrl.ifBlank { "https://github.com/$OFFICIAL_OWNER" }
            )
        }

        Result.success(SyncResult(apps = sorted, profile = ghProfile))
    }

    /**
     * Fetches screenshots from GitHub `contents/` directories when opening app details
     * if README parsing did not yield enough screenshots.
     */
    suspend fun enrichAppDetails(app: StoreApp): StoreApp {
        if (app.screenshots.size > 1) return app
        if (app.repoOwner.isBlank() || app.repoName.isBlank()) return app
        val found = LinkedHashSet<String>(app.screenshots)
        for (dir in screenshotDirs) {
            val items = client.getDirectoryContents(app.repoOwner, app.repoName, dir)
                .getOrNull() ?: continue
            items.filter { it.type == "file" }
                .filter { item ->
                    val lower = item.name.lowercase(Locale.US)
                    lower.endsWith(".png") || lower.endsWith(".jpg") ||
                        lower.endsWith(".jpeg") || lower.endsWith(".webp")
                }
                .sortedBy { it.name }
                .forEach { item ->
                    item.downloadUrl?.let { found.add(it) }
                }
            if (found.size > app.screenshots.size) break
        }
        return if (found.size <= app.screenshots.size) app else app.copy(screenshots = found.toList())
    }

    private suspend fun buildStoreApp(
        dto: GhRepoDto,
        override: CatalogOverride?
    ): StoreApp = coroutineScope {
        val owner = dto.owner.login.ifBlank { OFFICIAL_OWNER }
        val repo = dto.name
        val branch = dto.defaultBranch.ifBlank { "main" }

        val releasesDeferred = async {
            client.getReleases(owner, repo).getOrDefault(emptyList())
                .filterNot { it.draft }
                .map { rel ->
                    AppRelease(
                        tagName = rel.tagName,
                        name = rel.name.orEmpty().ifBlank { rel.tagName },
                        body = rel.body.orEmpty(),
                        publishedAt = rel.publishedAt.orEmpty(),
                        isPrerelease = rel.prerelease,
                        htmlUrl = rel.htmlUrl,
                        assets = rel.assets.map { asset ->
                            val isApk = asset.name.lowercase(Locale.US).endsWith(".apk")
                            ReleaseAsset(
                                name = asset.name,
                                downloadUrl = asset.browserDownloadUrl,
                                sizeBytes = asset.size,
                                downloadCount = asset.downloadCount,
                                isApk = isApk,
                                abiHint = if (isApk) StoreLogic.detectAbiHint(asset.name) else null
                            )
                        }
                    )
                }
        }

        val readmeDeferred = async {
            val upper = client.fetchRawText(
                "https://raw.githubusercontent.com/$owner/$repo/$branch/README.md"
            )
            upper ?: client.fetchRawText(
                "https://raw.githubusercontent.com/$owner/$repo/$branch/readme.md"
            )
        }

        val iconDeferred = async {
            if (!override?.iconUrl.isNullOrBlank()) {
                override.iconUrl
            } else {
                probeIconUrl(owner, repo, branch)
            }
        }

        val releases = releasesDeferred.await()
        val readme = readmeDeferred.await().orEmpty()
        val readmeShots = StoreLogic.extractScreenshotsFromMarkdown(readme, owner, repo, branch)
        val mergedShots = (override?.screenshots.orEmpty() + readmeShots).distinct()

        val hasApk = releases.any { r -> r.assets.any { it.isApk } }
        val hasDesktop = releases.any { r ->
            r.assets.any { it.name.endsWith(".exe", true) || it.name.endsWith(".dmg", true) }
        }
        val hasModule = releases.any { r ->
            r.assets.any {
                val n = it.name.lowercase(Locale.US)
                n.endsWith(".mpp") || n.endsWith(".zip")
            }
        }
        val platform = when (override?.platform?.uppercase(Locale.US)) {
            "ANDROID" -> AppPlatform.ANDROID
            "MODULE" -> AppPlatform.MODULE
            "DESKTOP" -> AppPlatform.DESKTOP
            else -> when {
                hasApk -> AppPlatform.ANDROID
                hasDesktop -> AppPlatform.DESKTOP
                hasModule || "patch" in repo.lowercase(Locale.US) -> AppPlatform.MODULE
                else -> AppPlatform.ANDROID
            }
        }

        val description = override?.description?.takeIf { it.isNotBlank() }
            ?: dto.description?.takeIf { it.isNotBlank() }
            ?: "GitHub deposundan doğrudan yayınlanan ${dto.name} projesi."

        val category = override?.category?.takeIf { it.isNotBlank() }
            ?: StoreLogic.inferCategory(repo, description, dto.topics, hasApk)

        val accent = override?.accentColor?.takeIf { it.isNotBlank() }
            ?: repoAccentPalette[kotlin.math.abs(dto.fullName.hashCode()) % repoAccentPalette.size]

        StoreApp(
            id = dto.fullName,
            repoOwner = owner,
            repoName = repo,
            name = override?.name?.takeIf { it.isNotBlank() } ?: beautifyRepoName(repo),
            description = description,
            category = category,
            platform = platform,
            packageName = override?.packageName?.takeIf { it.isNotBlank() },
            iconUrl = iconDeferred.await(),
            accentColor = accent,
            screenshots = mergedShots,
            stars = dto.stargazersCount,
            forks = dto.forksCount,
            license = dto.license?.spdxId?.takeIf { it != "NOASSERTION" } ?: dto.license?.name,
            homepage = dto.homepage?.takeIf { it.isNotBlank() },
            repoUrl = dto.htmlUrl.ifBlank { "https://github.com/$owner/$repo" },
            defaultBranch = branch,
            updatedAt = dto.pushedAt.ifBlank { dto.updatedAt },
            topics = dto.topics,
            releases = releases,
            featured = override?.featured ?: false
        )
    }

    private suspend fun probeIconUrl(owner: String, repo: String, branch: String): String? {
        for (path in iconCandidates) {
            val url = "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
            if (client.headOk(url)) return url
        }
        return null
    }

    private suspend fun fetchOptionalCatalog(): RemoteCatalog? {
        val text = client.fetchRawText(CATALOG_URL) ?: return null
        return runCatching {
            client.json.decodeFromString<RemoteCatalog>(text)
        }.getOrNull()
    }

    private fun beautifyRepoName(repo: String): String =
        repo.split('-', '_')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                if (part.any { it.isUpperCase() }) part
                else part.replaceFirstChar { it.titlecase(Locale.getDefault()) }
            }
}
