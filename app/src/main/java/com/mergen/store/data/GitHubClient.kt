package com.mergen.store.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@Serializable
data class GhUserDto(
    val login: String = "",
    @SerialName("avatar_url") val avatarUrl: String = ""
)

@Serializable
data class GhUserProfileDto(
    val login: String = "d0r4nn",
    val name: String? = null,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("public_repos") val publicRepos: Int = 0,
    val followers: Int = 0,
    @SerialName("html_url") val htmlUrl: String = "https://github.com/d0r4nn"
)

@Serializable
data class GhLicenseDto(
    @SerialName("spdx_id") val spdxId: String? = null,
    val name: String? = null
)

@Serializable
data class GhRepoDto(
    val name: String,
    @SerialName("full_name") val fullName: String,
    val owner: GhUserDto = GhUserDto(),
    val description: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    val homepage: String? = null,
    val language: String? = null,
    @SerialName("stargazers_count") val stargazersCount: Int = 0,
    @SerialName("forks_count") val forksCount: Int = 0,
    @SerialName("default_branch") val defaultBranch: String = "main",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("pushed_at") val pushedAt: String = "",
    val topics: List<String> = emptyList(),
    val license: GhLicenseDto? = null,
    val fork: Boolean = false,
    val archived: Boolean = false
)

@Serializable
data class GhAssetDto(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    val size: Long = 0L,
    @SerialName("download_count") val downloadCount: Int = 0
)

@Serializable
data class GhReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    val name: String? = null,
    val body: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val prerelease: Boolean = false,
    val draft: Boolean = false,
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GhAssetDto> = emptyList()
)

@Serializable
data class GhContentItemDto(
    val name: String = "",
    val type: String = "",
    @SerialName("download_url") val downloadUrl: String? = null
)

data class RateLimitInfo(
    val remaining: Int? = null,
    val limit: Int? = null,
    val resetEpochSec: Long? = null
)

/**
 * Lightweight OkHttp + Kotlinx Serialization client for official d0r4nn GitHub REST & raw endpoints.
 */
class GitHubClient {

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Volatile
    var rateLimit: RateLimitInfo = RateLimitInfo()
        private set

    suspend fun getUserProfile(owner: String): Result<GhUserProfileDto> =
        getJson("https://api.github.com/users/${owner.trim()}")

    suspend fun getReposForOwner(owner: String): Result<List<GhRepoDto>> =
        getJson("https://api.github.com/users/${owner.trim()}/repos?per_page=100&sort=updated")

    suspend fun getReleases(owner: String, repo: String): Result<List<GhReleaseDto>> =
        getJson("https://api.github.com/repos/$owner/$repo/releases?per_page=10")

    suspend fun getDirectoryContents(
        owner: String,
        repo: String,
        path: String
    ): Result<List<GhContentItemDto>> =
        getJson("https://api.github.com/repos/$owner/$repo/contents/$path")

    suspend fun fetchRawText(url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MergenStore/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body.string()
            }
        }.getOrNull()
    }

    suspend fun headOk(url: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "MergenStore/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                resp.isSuccessful
            }
        }.getOrDefault(false)
    }

    private suspend inline fun <reified T> getJson(url: String): Result<T> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "MergenStore/1.0")
                    .header("Accept", "application/vnd.github+json")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val rem = resp.header("X-RateLimit-Remaining")?.toIntOrNull()
                    val lim = resp.header("X-RateLimit-Limit")?.toIntOrNull()
                    val rst = resp.header("X-RateLimit-Reset")?.toLongOrNull()
                    if (rem != null || lim != null) {
                        rateLimit = RateLimitInfo(rem, lim, rst)
                    }
                    val bodyStr = resp.body.string()
                    if (!resp.isSuccessful) {
                        val msg = when (resp.code) {
                            403, 429 -> "GitHub API istek limiti doldu, birazdan tekrar deneyin"
                            404 -> "GitHub deposu bulunamadı"
                            else -> "GitHub API hatası (${resp.code})"
                        }
                        throw IllegalStateException(msg)
                    }
                    json.decodeFromString<T>(bodyStr)
                }
            }
        }
}
