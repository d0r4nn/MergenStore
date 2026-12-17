package com.mergen.store.data

import java.util.Locale
import kotlin.math.max

/**
 * Pure domain logic for version comparisons, ABI APK selection, README screenshot scraping,
 * category inference, and formatting.
 */
object StoreLogic {

    private val BADGE_HOSTS = listOf(
        "shields.io",
        "img.shields.io",
        "badgen.net",
        "trendshift.io",
        "invidget.switchblade.xyz",
        "ko-fi.com",
        "paypal",
        "buymeachai",
        "donate-with-upi",
        "codecov.io",
        "travis-ci",
        "github.com/workflows",
        "actions/workflows",
        "sonarcloud.io",
        "visitorbadge.io",
        "komarev.com",
        "github-readme-stats"
    )

    private val MD_IMAGE_REGEX = Regex("""!\[[^\]]*]\(([^)\s]+)(?:\s+"[^"]*")?\)""")
    private val HTML_IMG_REGEX = Regex("""<img\b[^>]*?\bsrc\s*=\s*["']([^"']+)["'][^>]*>""", RegexOption.IGNORE_CASE)
    private val ABI_PATTERNS = listOf(
        "arm64-v8a" to listOf("arm64-v8a", "arm64", "aarch64"),
        "armeabi-v7a" to listOf("armeabi-v7a", "armeabi", "armv7", "arm32"),
        "x86_64" to listOf("x86_64", "amd64"),
        "x86" to listOf("x86"),
        "universal" to listOf("universal", "all", "fat")
    )

    /**
     * Compares two version strings (e.g., "v1.2.0" vs "1.1.9" or "1.0.0" vs "1.0.0-alpha01").
     * Returns > 0 if v1 > v2, < 0 if v1 < v2, 0 if equal.
     */
    fun compareVersions(v1: String, v2: String): Int {
        val p1 = parseVersion(v1)
        val p2 = parseVersion(v2)
        val len = max(p1.nums.size, p2.nums.size)
        for (i in 0 until len) {
            val a = p1.nums.getOrElse(i) { 0L }
            val b = p2.nums.getOrElse(i) { 0L }
            if (a != b) return a.compareTo(b)
        }
        if (p1.pre.isEmpty() && p2.pre.isNotEmpty()) return 1
        if (p1.pre.isNotEmpty() && p2.pre.isEmpty()) return -1
        if (p1.pre == p2.pre) return 0

        val preLen = max(p1.preTokens.size, p2.preTokens.size)
        for (i in 0 until preLen) {
            val t1 = p1.preTokens.getOrNull(i) ?: return -1
            val t2 = p2.preTokens.getOrNull(i) ?: return 1
            val n1 = t1.toLongOrNull()
            val n2 = t2.toLongOrNull()
            val cmp = when {
                n1 != null && n2 != null -> n1.compareTo(n2)
                n1 != null -> -1
                n2 != null -> 1
                else -> t1.compareTo(t2, ignoreCase = true)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    private data class ParsedVersion(
        val nums: List<Long>,
        val pre: String,
        val preTokens: List<String>
    )

    private fun parseVersion(raw: String): ParsedVersion {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('+')
            .trim()
        val dashIdx = cleaned.indexOf('-')
        val coreStr = if (dashIdx >= 0) cleaned.substring(0, dashIdx) else cleaned
        val preStr = if (dashIdx >= 0) cleaned.substring(dashIdx + 1) else ""
        val nums = coreStr.split('.')
            .mapNotNull { seg -> Regex("""\d+""").find(seg)?.value?.toLongOrNull() }
            .ifEmpty { listOf(0L) }
        val preTokens = if (preStr.isBlank()) {
            emptyList()
        } else {
            Regex("""[A-Za-z]+|\d+""").findAll(preStr).map { it.value }.toList()
        }
        return ParsedVersion(nums, preStr, preTokens)
    }

    fun hasUpdate(installedVersion: String?, latestTag: String?): Boolean {
        if (installedVersion.isNullOrBlank() || latestTag.isNullOrBlank()) return false
        return compareVersions(latestTag, installedVersion) > 0
    }

    fun detectAbiHint(fileName: String): String? {
        val lower = fileName.lowercase(Locale.US)
        for ((canonical, keys) in ABI_PATTERNS) {
            if (keys.any { key ->
                    Regex("""(^|[._\-/])${Regex.escape(key)}([._\-/]|$)""").containsMatchIn(lower)
                }
            ) {
                return canonical
            }
        }
        return null
    }

    fun selectBestApkAsset(assets: List<ReleaseAsset>, deviceAbis: List<String>): ReleaseAsset? {
        val apks = assets.filter {
            it.isApk || it.name.lowercase(Locale.US).endsWith(".apk")
        }
        if (apks.isEmpty()) return null
        if (apks.size == 1) return apks.first()

        val normalizedDeviceAbis = deviceAbis.map { it.lowercase(Locale.US) }
        for (abi in normalizedDeviceAbis) {
            val exact = apks.firstOrNull { asset ->
                val hint = (asset.abiHint ?: detectAbiHint(asset.name))?.lowercase(Locale.US)
                hint == abi
            }
            if (exact != null) return exact
        }

        val universal = apks.firstOrNull { asset ->
            val hint = (asset.abiHint ?: detectAbiHint(asset.name))?.lowercase(Locale.US)
            hint == null || hint == "universal"
        }
        return universal ?: apks.first()
    }

    fun extractScreenshotsFromMarkdown(
        markdown: String,
        owner: String,
        repo: String,
        branch: String
    ): List<String> {
        if (markdown.isBlank()) return emptyList()
        val rawUrls = buildList {
            MD_IMAGE_REGEX.findAll(markdown).forEach { match ->
                add(match.groupValues[1])
            }
            HTML_IMG_REGEX.findAll(markdown).forEach { match ->
                add(match.groupValues[1])
            }
        }
        val resolved = LinkedHashSet<String>()
        for (raw in rawUrls) {
            val normalized = resolveRawUrl(raw.trim(), owner, repo, branch) ?: continue
            if (isLikelyScreenshot(normalized)) {
                resolved.add(normalized)
            }
        }
        return resolved.toList()
    }

    private fun resolveRawUrl(raw: String, owner: String, repo: String, branch: String): String? {
        if (raw.isBlank() || raw.startsWith("data:", ignoreCase = true) || raw.startsWith("#")) {
            return null
        }
        val clean = raw.removeSurrounding("<", ">").trim()
        return when {
            clean.startsWith("https://github.com/$owner/$repo/blob/", ignoreCase = true) -> {
                val tail = clean.substringAfter("/blob/")
                "https://raw.githubusercontent.com/$owner/$repo/$tail"
            }
            clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true) -> {
                clean
            }
            else -> {
                val rel = clean.removePrefix("./").removePrefix("/")
                "https://raw.githubusercontent.com/$owner/$repo/$branch/$rel"
            }
        }
    }

    private fun isLikelyScreenshot(url: String): Boolean {
        val lower = url.lowercase(Locale.US)
        val pathOnly = lower.substringBefore('?').substringBefore('#')
        if (BADGE_HOSTS.any { it in lower }) return false
        if (pathOnly.endsWith(".svg") || pathOnly.endsWith(".ico")) return false
        if ("badge" in pathOnly || "logo" in pathOnly || "favicon" in pathOnly) return false
        val imageExts = listOf(".png", ".jpg", ".jpeg", ".webp", ".gif")
        val hasImageExt = imageExts.any { pathOnly.endsWith(it) }
        val isGithubAsset = "github.com/user-attachments/assets/" in lower ||
            "githubusercontent.com/" in lower
        return hasImageExt || isGithubAsset
    }

    fun inferCategory(
        repoName: String,
        description: String,
        topics: List<String>,
        hasApk: Boolean
    ): String {
        val text = buildString {
            append(repoName).append(' ')
            append(description).append(' ')
            append(topics.joinToString(" "))
        }.lowercase(Locale.US)

        return when {
            listOf("player", "music", "spotify", "video", "watch", "stream", "media", "tv", "audio")
                .any { it in text } -> "Medya"
            listOf("vault", "auth", "security", "password", "lock", "crypt", "core")
                .any { it in text } -> "Güvenlik"
            listOf("ders", "school", "study", "edu", "notes", "program")
                .any { it in text } -> "Eğitim"
            listOf("patch", "morphe", "revanced", "magisk", "module", "lspatch", "tiktok")
                .any { it in text } -> "Yama & Modül"
            listOf("store", "launcher", "patcher", "tool", "utility", "torrent")
                .any { it in text } -> "Araçlar"
            hasApk -> "Uygulamalar"
            else -> "Araçlar"
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatCompactCount(n: Int): String = when {
        n < 1000 -> n.toString()
        n < 1_000_000 -> String.format(Locale.US, "%.1fk", n / 1000.0).replace(".0k", "k")
        else -> String.format(Locale.US, "%.1fM", n / 1_000_000.0).replace(".0M", "M")
    }

    fun formatDate(iso: String): String {
        val dayPart = iso.substringBefore('T')
        val segs = dayPart.split('-')
        return if (segs.size == 3) "${segs[2]}.${segs[1]}.${segs[0]}" else dayPart.ifBlank { "—" }
    }
}
