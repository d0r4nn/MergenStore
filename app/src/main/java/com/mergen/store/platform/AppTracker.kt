package com.mergen.store.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import com.mergen.store.data.InstalledAppInfo
import com.mergen.store.data.StoreApp
import java.io.File
import java.util.Locale

/**
 * Interfaces with Android PackageManager, FileProvider, and system intents for
 * package tracking, APK inspection, installation, launch, and uninstall.
 */
class AppTracker(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    fun deviceAbis(): List<String> = Build.SUPPORTED_ABIS?.toList().orEmpty()

    fun getInstalledPackages(): Map<String, InstalledAppInfo> {
        val packages: List<PackageInfo> = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }
        }.getOrDefault(emptyList())

        val map = LinkedHashMap<String, InstalledAppInfo>(packages.size)
        for (pkg in packages) {
            val name = pkg.packageName
            if (name.isBlank()) continue
            map[name] = InstalledAppInfo(
                packageName = name,
                versionName = pkg.versionName.orEmpty(),
                versionCode = PackageInfoCompat.getLongVersionCode(pkg),
                lastUpdateTime = pkg.lastUpdateTime
            )
        }
        return map
    }

    fun resolveInstalled(
        app: StoreApp,
        installedMap: Map<String, InstalledAppInfo>,
        resolvedPackages: Map<String, String>
    ): InstalledAppInfo? {
        val explicit = resolvedPackages[app.id] ?: app.packageName
        if (!explicit.isNullOrBlank()) {
            installedMap[explicit]?.let { return it }
        }
        val normalized = app.repoName.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
        if (normalized.isNotEmpty()) {
            installedMap["com.mergen.$normalized"]?.let { return it }
            val prefixMatch = installedMap.entries.firstOrNull { (pkg, _) ->
                pkg.startsWith("com.mergen.") && pkg.removePrefix("com.mergen.").replace(".", "") == normalized
            }?.value
            if (prefixMatch != null) return prefixMatch
        }
        return null
    }

    fun parseApkArchive(file: File): InstalledAppInfo? {
        if (!file.exists()) return null
        val info: PackageInfo? = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, 0)
            }
        }.getOrNull()
        val pkgName = info?.packageName ?: return null
        return InstalledAppInfo(
            packageName = pkgName,
            versionName = info.versionName.orEmpty(),
            versionCode = PackageInfoCompat.getLongVersionCode(info),
            lastUpdateTime = file.lastModified()
        )
    }

    fun canRequestPackageInstalls(): Boolean = pm.canRequestPackageInstalls()

    fun openUnknownSourcesSettings() {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun installApk(file: File): Result<Unit> = runCatching {
        require(file.exists()) { "APK dosyası bulunamadı" }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun launchApp(packageName: String): Boolean {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = "package:$packageName".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openUrl(url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun shareText(title: String, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
