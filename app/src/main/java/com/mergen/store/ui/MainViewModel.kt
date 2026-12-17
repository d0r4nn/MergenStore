package com.mergen.store.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mergen.store.data.AppPlatform
import com.mergen.store.data.AppRelease
import com.mergen.store.data.DeveloperProfile
import com.mergen.store.data.DownloadState
import com.mergen.store.data.InstalledAppInfo
import com.mergen.store.data.LocalStore
import com.mergen.store.data.RateLimitInfo
import com.mergen.store.data.ReleaseAsset
import com.mergen.store.data.ShowcasePlatformFilter
import com.mergen.store.data.SortOption
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreFilter
import com.mergen.store.data.StoreLogic
import com.mergen.store.data.StoreRepository
import com.mergen.store.data.StoreSettings
import com.mergen.store.platform.ApkDownloader
import com.mergen.store.platform.AppTracker
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

enum class MainTab(val label: String) {
    STORE("Mağaza"),
    SHOWCASE("Vitrin"),
    MY_APPS("Uygulamalar"),
    SETTINGS("Ayarlar")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val localStore = LocalStore(application)
    val repository = StoreRepository()
    val tracker = AppTracker(application)
    val downloader = ApkDownloader(application)

    private val _settings = MutableStateFlow(localStore.loadSettings())
    val settings: StateFlow<StoreSettings> = _settings.asStateFlow()

    private val _apps = MutableStateFlow(localStore.loadCachedApps())
    val apps: StateFlow<List<StoreApp>> = _apps.asStateFlow()

    private val _developerProfile = MutableStateFlow(
        DeveloperProfile(
            login = StoreRepository.OFFICIAL_OWNER,
            avatarUrl = _settings.value.developerAvatarUrl
        )
    )
    val developerProfile: StateFlow<DeveloperProfile> = _developerProfile.asStateFlow()

    private val _profileSheetOpen = MutableStateFlow(false)
    val profileSheetOpen: StateFlow<Boolean> = _profileSheetOpen.asStateFlow()

    private val _installedPackages = MutableStateFlow(tracker.getInstalledPackages())
    val installedPackages: StateFlow<Map<String, InstalledAppInfo>> = _installedPackages.asStateFlow()

    val downloads: StateFlow<Map<String, DownloadState>> = downloader.states

    private val _activeTab = MutableStateFlow(MainTab.STORE)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _selectedAppId = MutableStateFlow<String?>(null)
    val selectedApp: StateFlow<StoreApp?> = combine(_selectedAppId, _apps) { id, list ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Storefront (APK-only Home) state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchExpanded = MutableStateFlow(false)
    val searchExpanded: StateFlow<Boolean> = _searchExpanded.asStateFlow()

    private val _activeFilter = MutableStateFlow(StoreFilter.ALL)
    val activeFilter: StateFlow<StoreFilter> = _activeFilter.asStateFlow()

    private val _activeCategory = MutableStateFlow<String?>(null)
    val activeCategory: StateFlow<String?> = _activeCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RECENT)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    // Showcase (Vitrin) state
    private val _showcaseQuery = MutableStateFlow("")
    val showcaseQuery: StateFlow<String> = _showcaseQuery.asStateFlow()

    private val _showcaseSearchExpanded = MutableStateFlow(false)
    val showcaseSearchExpanded: StateFlow<Boolean> = _showcaseSearchExpanded.asStateFlow()

    private val _showcasePlatformFilter = MutableStateFlow(ShowcasePlatformFilter.ALL)
    val showcasePlatformFilter: StateFlow<ShowcasePlatformFilter> = _showcasePlatformFilter.asStateFlow()

    private val _showcaseSortOption = MutableStateFlow(SortOption.RECENT)
    val showcaseSortOption: StateFlow<SortOption> = _showcaseSortOption.asStateFlow()

    private val _isLoading = MutableStateFlow(_apps.value.isEmpty())
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _rateLimit = MutableStateFlow(RateLimitInfo())
    val rateLimit: StateFlow<RateLimitInfo> = _rateLimit.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(downloader.cachedSizeBytes())
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val updateCount: StateFlow<Int> = combine(_apps, _installedPackages, _settings) { list, inst, st ->
        list.count { app ->
            val info = tracker.resolveInstalled(app, inst, st.resolvedPackages)
            val latest = app.latestRelease(st.includePrereleases)
            info != null && latest != null && app.hasApkRelease(st.includePrereleases) &&
                StoreLogic.hasUpdate(info.versionName, latest.tagName)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        refresh(silent = _apps.value.isNotEmpty())
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun openProfileSheet() {
        _profileSheetOpen.value = true
    }

    fun closeProfileSheet() {
        _profileSheetOpen.value = false
    }

    fun openApp(app: StoreApp) {
        _selectedAppId.value = app.id
        enrichDetail(app)
    }

    fun closeDetail() {
        _selectedAppId.value = null
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSearchExpanded(expanded: Boolean) {
        _searchExpanded.value = expanded
        if (!expanded) _searchQuery.value = ""
    }

    fun setFilter(filter: StoreFilter) {
        _activeFilter.value = filter
    }

    fun setCategory(category: String?) {
        _activeCategory.value = if (_activeCategory.value == category) null else category
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun setShowcaseQuery(q: String) {
        _showcaseQuery.value = q
    }

    fun setShowcaseSearchExpanded(expanded: Boolean) {
        _showcaseSearchExpanded.value = expanded
        if (!expanded) _showcaseQuery.value = ""
    }

    fun setShowcasePlatformFilter(filter: ShowcasePlatformFilter) {
        _showcasePlatformFilter.value = filter
    }

    fun setShowcaseSortOption(option: SortOption) {
        _showcaseSortOption.value = option
    }

    fun refresh(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                if (_apps.value.isEmpty()) _isLoading.value = true else _isRefreshing.value = true
            }
            val result = repository.syncCatalog(_settings.value)
            _rateLimit.value = repository.client.rateLimit
            result.onSuccess { sync ->
                _apps.value = sync.apps
                localStore.saveCachedApps(sync.apps)
                sync.profile?.let { prof ->
                    _developerProfile.value = prof
                    updateSettings {
                        it.copy(
                            lastSyncEpochMs = System.currentTimeMillis(),
                            developerAvatarUrl = prof.avatarUrl
                        )
                    }
                } ?: updateSettings { it.copy(lastSyncEpochMs = System.currentTimeMillis()) }
            }.onFailure { err ->
                emitMessage(err.message ?: "GitHub ile senkronizasyon başarısız oldu")
            }
            _isLoading.value = false
            _isRefreshing.value = false
        }
    }

    fun enrichDetail(app: StoreApp) {
        if (app.screenshots.size > 1) return
        viewModelScope.launch {
            val enriched = repository.enrichAppDetails(app)
            if (enriched.screenshots != app.screenshots) {
                _apps.update { current ->
                    val updated = current.map { if (it.id == enriched.id) enriched else it }
                    localStore.saveCachedApps(updated)
                    updated
                }
            }
        }
    }

    fun refreshInstalledPackages() {
        _installedPackages.value = tracker.getInstalledPackages()
        _cacheSizeBytes.value = downloader.cachedSizeBytes()
    }

    fun resolvedInstalledFor(app: StoreApp): InstalledAppInfo? =
        tracker.resolveInstalled(app, _installedPackages.value, _settings.value.resolvedPackages)

    fun hasUpdateFor(app: StoreApp): Boolean {
        val st = _settings.value
        val installed = resolvedInstalledFor(app) ?: return false
        val latest = app.latestRelease(st.includePrereleases) ?: return false
        if (!app.hasApkRelease(st.includePrereleases)) return false
        return StoreLogic.hasUpdate(installed.versionName, latest.tagName)
    }

    fun bestApkFor(app: StoreApp, release: AppRelease? = app.latestRelease(_settings.value.includePrereleases)): ReleaseAsset? {
        if (release == null) return null
        return StoreLogic.selectBestApkAsset(release.assets, tracker.deviceAbis())
    }

    fun readyApkFileFor(app: StoreApp, release: AppRelease? = app.latestRelease(_settings.value.includePrereleases)): File? {
        val dlState = downloads.value[app.id]
        if (dlState is DownloadState.Ready) {
            val f = File(dlState.filePath)
            if (f.exists() && f.length() > 0L) return f
        }
        val rel = release ?: return null
        val asset = bestApkFor(app, rel) ?: return null
        return downloader.findReadyFile(app.id, rel.tagName, asset.name)
    }

    fun downloadApk(
        app: StoreApp,
        release: AppRelease? = app.latestRelease(_settings.value.includePrereleases),
        asset: ReleaseAsset? = bestApkFor(app, release),
        installAfter: Boolean = true
    ) {
        if (release == null || asset == null) {
            emitMessage("Bu sürümde indirilebilir Android APK bulunamadı")
            return
        }
        if (!asset.isApk) {
            tracker.openUrl(asset.downloadUrl)
            return
        }
        val existing = downloader.findReadyFile(app.id, release.tagName, asset.name)
        if (existing != null) {
            inspectAndSavePackage(app.id, existing)
            if (installAfter) installApkFile(existing)
            return
        }
        viewModelScope.launch {
            val res = downloader.download(
                appId = app.id,
                url = asset.downloadUrl,
                versionTag = release.tagName,
                assetName = asset.name,
                expectedBytes = asset.sizeBytes
            )
            _cacheSizeBytes.value = downloader.cachedSizeBytes()
            res.onSuccess { file ->
                inspectAndSavePackage(app.id, file)
                if (installAfter) {
                    installApkFile(file)
                } else {
                    emitMessage("${app.name} indirildi")
                }
            }.onFailure { err ->
                emitMessage(err.message ?: "İndirme hatası")
            }
        }
    }

    fun cancelDownload(appId: String) {
        downloader.cancel(appId)
    }

    fun installApkFile(file: File) {
        if (!tracker.canRequestPackageInstalls()) {
            emitMessage("Kurulum için 'Bilinmeyen uygulamaları yükle' izni gerekli")
            tracker.openUnknownSourcesSettings()
            return
        }
        tracker.installApk(file).onFailure { err ->
            emitMessage(err.message ?: "Kurulum başlatılamadı")
        }
    }

    fun launchApp(app: StoreApp) {
        val pkg = resolvedInstalledFor(app)?.packageName
        if (pkg == null || !tracker.launchApp(pkg)) {
            emitMessage("${app.name} açılamadı")
        }
    }

    fun uninstallApp(app: StoreApp) {
        val pkg = resolvedInstalledFor(app)?.packageName ?: return
        tracker.uninstallApp(pkg)
    }

    fun updateAllApps() {
        val pending = _apps.value.filter { hasUpdateFor(it) }
        if (pending.isEmpty()) {
            emitMessage("Güncellenecek uygulama yok")
            return
        }
        pending.forEachIndexed { idx, app ->
            downloadApk(app, installAfter = idx == 0)
        }
        emitMessage("${pending.size} uygulama güncellemesi indiriliyor")
    }

    fun toggleFavorite(appId: String) {
        updateSettings { cur ->
            val next = if (appId in cur.favorites) cur.favorites - appId else cur.favorites + appId
            cur.copy(favorites = next)
        }
    }

    fun updateSettings(transform: (StoreSettings) -> StoreSettings) {
        _settings.update { cur ->
            val updated = transform(cur)
            localStore.saveSettings(updated)
            updated
        }
    }

    fun clearApkCache() {
        downloader.clearCache()
        _cacheSizeBytes.value = downloader.cachedSizeBytes()
        emitMessage("İndirilen APK önbelleği temizlendi")
    }

    /**
     * Strictly APK-only apps for the Home Storefront (`Mağaza`).
     */
    fun apkStoreApps(
        list: List<StoreApp>,
        st: StoreSettings,
        query: String,
        filter: StoreFilter,
        category: String?,
        sort: SortOption
    ): List<StoreApp> {
        val q = query.trim().lowercase(Locale.US)
        val filtered = list.filter { app ->
            if (!app.hasApkRelease(st.includePrereleases)) return@filter false
            val matchesQuery = q.isEmpty() ||
                app.name.lowercase(Locale.US).contains(q) ||
                app.repoName.lowercase(Locale.US).contains(q) ||
                app.description.lowercase(Locale.US).contains(q) ||
                app.category.lowercase(Locale.US).contains(q)
            val matchesFilter = when (filter) {
                StoreFilter.ALL -> true
                StoreFilter.UPDATES -> hasUpdateFor(app)
                StoreFilter.FAVORITES -> app.id in st.favorites
            }
            val matchesCat = category == null || app.category == category
            matchesQuery && matchesFilter && matchesCat
        }

        return sortList(filtered, st, sort)
    }

    /**
     * Full showcase list (`Vitrin`) across ALL d0r4nn repositories.
     */
    fun showcaseApps(
        list: List<StoreApp>,
        st: StoreSettings,
        query: String,
        platformFilter: ShowcasePlatformFilter,
        sort: SortOption
    ): List<StoreApp> {
        val q = query.trim().lowercase(Locale.US)
        val filtered = list.filter { app ->
            val matchesQuery = q.isEmpty() ||
                app.name.lowercase(Locale.US).contains(q) ||
                app.repoName.lowercase(Locale.US).contains(q) ||
                app.description.lowercase(Locale.US).contains(q) ||
                app.category.lowercase(Locale.US).contains(q)
            val matchesPlatform = when (platformFilter) {
                ShowcasePlatformFilter.ALL -> true
                ShowcasePlatformFilter.ANDROID -> app.platform == AppPlatform.ANDROID
                ShowcasePlatformFilter.DESKTOP -> app.platform == AppPlatform.DESKTOP
                ShowcasePlatformFilter.MODULE -> app.platform == AppPlatform.MODULE
            }
            matchesQuery && matchesPlatform
        }

        return sortList(filtered, st, sort)
    }

    private fun sortList(
        list: List<StoreApp>,
        st: StoreSettings,
        sort: SortOption
    ): List<StoreApp> = when (sort) {
        SortOption.RECENT -> list.sortedWith(
            compareByDescending<StoreApp> { it.hasApkRelease(st.includePrereleases) }
                .thenByDescending { it.latestRelease(st.includePrereleases)?.publishedAt ?: it.updatedAt }
        )
        SortOption.STARS -> list.sortedByDescending { it.stars }
        SortOption.NAME -> list.sortedBy { it.name.lowercase(Locale.US) }
    }

    private fun inspectAndSavePackage(appId: String, file: File) {
        val parsed = tracker.parseApkArchive(file) ?: return
        updateSettings { cur ->
            cur.copy(resolvedPackages = cur.resolvedPackages + (appId to parsed.packageName))
        }
    }

    private fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}
