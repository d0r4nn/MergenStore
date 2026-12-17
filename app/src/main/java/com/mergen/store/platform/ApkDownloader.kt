package com.mergen.store.platform

import android.content.Context
import com.mergen.store.data.DownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Streams GitHub release APK downloads to `cacheDir/apks/` with throttled progress updates,
 * HTML guard, cancellation cleanup, and cache management.
 */
class ApkDownloader(context: Context) {

    private val apkDir = File(context.cacheDir, "apks").apply { mkdirs() }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _states = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    val states: StateFlow<Map<String, DownloadState>> = _states.asStateFlow()

    private val activeCalls = ConcurrentHashMap<String, okhttp3.Call>()

    fun targetFile(appId: String, versionTag: String, assetName: String): File {
        val safeId = appId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val safeTag = versionTag.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val ext = if (assetName.endsWith(".apk", true)) ".apk" else ""
        return File(apkDir, "${safeId}_${safeTag}$ext")
    }

    fun findReadyFile(appId: String, versionTag: String, assetName: String): File? {
        val f = targetFile(appId, versionTag, assetName)
        return f.takeIf { it.exists() && it.length() > 0L }
    }

    suspend fun download(
        appId: String,
        url: String,
        versionTag: String,
        assetName: String,
        expectedBytes: Long = 0L
    ): Result<File> = withContext(Dispatchers.IO) {
        val dest = targetFile(appId, versionTag, assetName)
        val temp = File(apkDir, "${dest.name}.part")
        apkDir.mkdirs()

        updateState(appId, DownloadState.Downloading(0L, expectedBytes, 0f))

        try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MergenStore/1.0")
                .build()
            val call = httpClient.newCall(req)
            activeCalls[appId] = call

            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("İndirme başarısız (HTTP ${resp.code})")
                }
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.startsWith("text/html")) {
                    throw IllegalStateException("Geçerli bir APK dosyası döndürülmedi")
                }
                val body = resp.body
                val total = body.contentLength().takeIf { it > 0L } ?: expectedBytes
                var readTotal = 0L
                var lastEmit = 0L
                val buffer = ByteArray(16 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(temp).use { output ->
                        while (true) {
                            if (!isActive) {
                                throw CancellationException("İndirme iptal edildi")
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            readTotal += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 100L) {
                                lastEmit = now
                                val prog = if (total > 0L) (readTotal.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                                updateState(appId, DownloadState.Downloading(readTotal, total, prog))
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (dest.exists()) dest.delete()
            if (!temp.renameTo(dest)) {
                temp.copyTo(dest, overwrite = true)
                temp.delete()
            }

            updateState(appId, DownloadState.Ready(dest.absolutePath, dest.name, versionTag))
            Result.success(dest)
        } catch (ce: CancellationException) {
            temp.delete()
            updateState(appId, DownloadState.Idle)
            throw ce
        } catch (t: Throwable) {
            temp.delete()
            val msg = t.message ?: "İndirme sırasında hata oluştu"
            updateState(appId, DownloadState.Error(msg))
            Result.failure(t)
        } finally {
            activeCalls.remove(appId)
        }
    }

    fun cancel(appId: String) {
        activeCalls.remove(appId)?.cancel()
        updateState(appId, DownloadState.Idle)
    }

    fun clearError(appId: String) {
        if (_states.value[appId] is DownloadState.Error) {
            updateState(appId, DownloadState.Idle)
        }
    }

    fun cachedApkCount(): Int =
        apkDir.listFiles()?.count { it.isFile && it.name.endsWith(".apk", ignoreCase = true) } ?: 0

    fun cachedSizeBytes(): Long =
        apkDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L

    fun clearCache() {
        apkDir.listFiles()?.forEach { file ->
            if (file.isFile && !file.name.endsWith(".part")) {
                file.delete()
            }
        }
        _states.update { current ->
            current.mapValues { (_, st) ->
                if (st is DownloadState.Ready) DownloadState.Idle else st
            }
        }
    }

    private fun updateState(appId: String, state: DownloadState) {
        _states.update { current -> current + (appId to state) }
    }
}
