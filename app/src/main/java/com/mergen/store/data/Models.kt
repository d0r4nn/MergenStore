package com.mergen.store.data

import kotlinx.serialization.Serializable

/**
 * Platform classification for a GitHub repository in MergenStore.
 */
@Serializable
enum class AppPlatform(val label: String) {
    ANDROID("Android"),
    MODULE("Modül / Yama"),
    DESKTOP("Masaüstü")
}

/**
 * GitHub developer profile displayed in the top-left Material 3 frame and profile sheet.
 */
@Serializable
data class DeveloperProfile(
    val login: String = "d0r4nn",
    val name: String? = null,
    val bio: String? = null,
    val avatarUrl: String = "https://avatars.githubusercontent.com/u/313624697?v=4",
    val publicRepos: Int = 0,
    val followers: Int = 0,
    val htmlUrl: String = "https://github.com/d0r4nn"
)

/**
 * A downloadable release asset attached to a GitHub release.
 */
@Serializable
data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long = 0L,
    val downloadCount: Int = 0,
    val isApk: Boolean = false,
    val abiHint: String? = null
)

/**
 * A GitHub release entry with changelog notes and assets.
 */
@Serializable
data class AppRelease(
    val tagName: String,
    val name: String = "",
    val body: String = "",
    val publishedAt: String = "",
    val isPrerelease: Boolean = false,
    val htmlUrl: String = "",
    val assets: List<ReleaseAsset> = emptyList()
)

/**
 * Unified representation of a d0r4nn GitHub app or repository displayed in MergenStore.
 */
@Serializable
data class StoreApp(
    val id: String,
    val repoOwner: String,
    val repoName: String,
    val name: String,
    val description: String = "",
    val category: String = "Uygulamalar",
    val platform: AppPlatform = AppPlatform.ANDROID,
    val packageName: String? = null,
    val iconUrl: String? = null,
    val accentColor: String? = null,
    val screenshots: List<String> = emptyList(),
    val stars: Int = 0,
    val forks: Int = 0,
    val license: String? = null,
    val homepage: String? = null,
    val repoUrl: String = "",
    val defaultBranch: String = "main",
    val updatedAt: String = "",
    val topics: List<String> = emptyList(),
    val releases: List<AppRelease> = emptyList(),
    val featured: Boolean = false
) {
    fun latestRelease(includePrereleases: Boolean): AppRelease? {
        if (releases.isEmpty()) return null
        return if (includePrereleases) {
            releases.firstOrNull()
        } else {
            releases.firstOrNull { !it.isPrerelease } ?: releases.firstOrNull()
        }
    }

    fun hasApkRelease(includePrereleases: Boolean): Boolean =
        releases.any { rel -> (includePrereleases || !rel.isPrerelease) && rel.assets.any { it.isApk } }

    val totalDownloads: Int
        get() = releases.sumOf { rel -> rel.assets.sumOf { it.downloadCount } }
}

/**
 * Optional metadata override from official `d0r4nn/MergenStore/main/catalog.json`.
 */
@Serializable
data class CatalogOverride(
    val id: String,
    val name: String? = null,
    val description: String? = null,
    val category: String? = null,
    val packageName: String? = null,
    val iconUrl: String? = null,
    val accentColor: String? = null,
    val screenshots: List<String> = emptyList(),
    val featured: Boolean = false,
    val platform: String? = null
)

/**
 * Optional remote catalog payload (`catalog.json`).
 */
@Serializable
data class RemoteCatalog(
    val apps: List<CatalogOverride> = emptyList()
)

/**
 * Consumer preferences persisted locally.
 */
@Serializable
data class StoreSettings(
    val themeMode: String = "system",
    val paletteId: String = "mergen",
    val materialYou: Boolean = false,
    val storeLayout: String = "modern",
    val includePrereleases: Boolean = false,
    val reduceMotion: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val resolvedPackages: Map<String, String> = emptyMap(),
    val lastSyncEpochMs: Long = 0L,
    val developerAvatarUrl: String = "https://avatars.githubusercontent.com/u/313624697?v=4"
)

/**
 * Live state for an APK download.
 */
sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(
        val bytesRead: Long,
        val totalBytes: Long,
        val progress: Float
    ) : DownloadState
    data class Ready(
        val filePath: String,
        val fileName: String,
        val versionTag: String
    ) : DownloadState
    data class Error(val message: String) : DownloadState
}

/**
 * Snapshot of an installed Android package from PackageManager.
 */
data class InstalledAppInfo(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val lastUpdateTime: Long
)

/**
 * Sort options for Store and Vitrin.
 */
enum class SortOption(val label: String) {
    RECENT("En Yeni"),
    STARS("En Çok Yıldız"),
    NAME("Ada Göre")
}

/**
 * Filter chips on the APK-only Home Storefront (`Mağaza`).
 */
enum class StoreFilter(val label: String) {
    ALL("Tümü"),
    UPDATES("Güncellemeler"),
    FAVORITES("Favoriler")
}

/**
 * Platform filter chips on the full Showcase (`Vitrin`).
 */
enum class ShowcasePlatformFilter(val label: String) {
    ALL("Tümü"),
    ANDROID("Android"),
    DESKTOP("Masaüstü"),
    MODULE("Modül / Yama")
}

/**
 * Filter tabs on `MyAppsScreen` (`Uygulamalar`).
 */
enum class MyAppsFilter(val label: String) {
    ALL("Tümü"),
    INSTALLED("Kurulu"),
    UPDATES("Güncellemeler"),
    DOWNLOADED("İndirilenler"),
    FAVORITES("Favoriler")
}
