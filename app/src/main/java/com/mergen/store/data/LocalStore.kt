package com.mergen.store.data

import android.content.Context
import android.util.AtomicFile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Atomic JSON file persistence for user settings and cached GitHub app catalog.
 */
class LocalStore(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
        coerceInputValues = true
    }

    private val settingsFile = File(context.filesDir, "mergen_settings.json")
    private val catalogFile = File(context.filesDir, "mergen_catalog_cache.json")

    fun loadSettings(): StoreSettings {
        if (!settingsFile.exists()) return StoreSettings()
        return runCatching {
            val raw = AtomicFile(settingsFile).readFully().decodeToString()
            json.decodeFromString<StoreSettings>(raw)
        }.getOrElse { StoreSettings() }
    }

    fun saveSettings(settings: StoreSettings) {
        writeAtomic(settingsFile, json.encodeToString(settings))
    }

    fun loadCachedApps(): List<StoreApp> {
        if (!catalogFile.exists()) return emptyList()
        return runCatching {
            val raw = AtomicFile(catalogFile).readFully().decodeToString()
            json.decodeFromString<List<StoreApp>>(raw)
        }.getOrElse { emptyList() }
    }

    fun saveCachedApps(apps: List<StoreApp>) {
        writeAtomic(catalogFile, json.encodeToString(apps))
    }

    private fun writeAtomic(file: File, content: String) {
        runCatching {
            file.parentFile?.mkdirs()
            val atomic = AtomicFile(file)
            val stream = atomic.startWrite()
            try {
                stream.write(content.toByteArray(Charsets.UTF_8))
                atomic.finishWrite(stream)
            } catch (t: Throwable) {
                atomic.failWrite(stream)
                throw t
            }
        }
    }
}
