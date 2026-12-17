package com.mergen.store.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.mergen.store.data.AppPlatform
import com.mergen.store.data.AppRelease
import com.mergen.store.data.DownloadState
import com.mergen.store.data.ReleaseAsset
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreLogic
import com.mergen.store.ui.components.AppIcon
import com.mergen.store.ui.components.ExpressiveTag
import com.mergen.store.ui.components.IconStatusBadge
import com.mergen.store.ui.components.PillShape
import com.mergen.store.ui.components.ShotCard
import com.mergen.store.ui.components.SimpleMarkdownText
import com.mergen.store.ui.components.segmentedCardShape
import com.mergen.store.ui.components.springClick
import com.mergen.store.ui.theme.CautionAmber
import com.mergen.store.ui.theme.SafeGreen
import kotlinx.coroutines.launch

@Composable
fun AppDetailScreen(vm: MainViewModel, app: StoreApp) {
    val cs = MaterialTheme.colorScheme
    val settings by vm.settings.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val installedMap by vm.installedPackages.collectAsState()

    val availableReleases = remember(app.releases, settings.includePrereleases) {
        if (settings.includePrereleases) app.releases
        else app.releases.filter { !it.isPrerelease }.ifEmpty { app.releases }
    }
    var selectedTag by remember(app.id) {
        mutableStateOf(app.latestRelease(settings.includePrereleases)?.tagName)
    }
    val shownRelease: AppRelease? = remember(availableReleases, selectedTag) {
        availableReleases.firstOrNull { it.tagName == selectedTag } ?: availableReleases.firstOrNull()
    }

    val apkAssets = remember(shownRelease) {
        shownRelease?.assets?.filter { it.isApk }.orEmpty()
    }
    var selectedAssetUrl by remember(shownRelease?.tagName) {
        mutableStateOf(vm.bestApkFor(app, shownRelease)?.downloadUrl)
    }
    val chosenApk: ReleaseAsset? = remember(apkAssets, selectedAssetUrl) {
        apkAssets.firstOrNull { it.downloadUrl == selectedAssetUrl } ?: vm.bestApkFor(app, shownRelease)
    }

    val installedInfo = remember(app, installedMap, settings.resolvedPackages) {
        vm.resolvedInstalledFor(app)
    }
    val hasUpdate = remember(app, installedInfo, shownRelease, settings.includePrereleases) {
        vm.hasUpdateFor(app)
    }
    val dlState = downloads[app.id] ?: DownloadState.Idle
    val readyFile = remember(app.id, shownRelease?.tagName, chosenApk?.name, dlState) {
        if (chosenApk != null && shownRelease != null) {
            vm.readyApkFileFor(app, shownRelease)
        } else null
    }

    val isFav = app.id in settings.favorites
    val listState = rememberLazyListState()
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 20 } }

    var showVersionPicker by remember { mutableStateOf(false) }
    var lightboxIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        containerColor = cs.surface,
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(visible = scrolled) {
                        Text(app.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = vm::closeDetail) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    val haptic = LocalHapticFeedback.current
                    val favScale by animateFloatAsState(
                        targetValue = if (isFav) 1.18f else 1f,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "favScale"
                    )
                    IconToggleButton(
                        checked = isFav,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            vm.toggleFavorite(app.id)
                        }
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (isFav) cs.primary else cs.onSurface,
                            modifier = Modifier.graphicsLayer {
                                scaleX = favScale
                                scaleY = favScale
                            }
                        )
                    }
                    IconButton(onClick = {
                        vm.tracker.shareText(app.name, "${app.name} - ${app.repoUrl}")
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                    }
                    if (app.repoUrl.isNotBlank()) {
                        IconButton(onClick = { vm.tracker.openUrl(app.repoUrl) }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "GitHub'da Aç")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (scrolled) cs.surfaceContainer else Color.Transparent
                ),
                windowInsets = WindowInsets.statusBarsIgnoringVisibility
            )
        },
        bottomBar = {
            DetailBottomActionBar(
                app = app,
                shownRelease = shownRelease,
                chosenApk = chosenApk,
                dlState = dlState,
                readyFile = readyFile,
                installed = installedInfo != null,
                hasUpdate = hasUpdate,
                onDownload = {
                    vm.downloadApk(app = app, release = shownRelease, asset = chosenApk, installAfter = true)
                },
                onCancel = { vm.cancelDownload(app.id) },
                onInstallReady = { file -> vm.installApkFile(file) },
                onLaunch = { vm.launchApp(app) },
                onUninstall = { vm.uninstallApp(app) },
                onOpenGithubRelease = {
                    vm.tracker.openUrl(shownRelease?.htmlUrl?.ifBlank { app.repoUrl } ?: app.repoUrl)
                }
            )
        }
    ) { pad ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header
            item(key = "heroHeader") {
                val badge = when {
                    readyFile != null -> IconStatusBadge.READY_APK
                    hasUpdate -> IconStatusBadge.UPDATE
                    installedInfo != null -> IconStatusBadge.INSTALLED
                    else -> IconStatusBadge.NONE
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppIcon(
                        app = app,
                        size = 78.dp,
                        downloadState = dlState,
                        badge = badge
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${app.repoOwner} / ${app.repoName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExpressiveTag(label = app.category, color = cs.primary)
                            if (installedInfo != null) {
                                ExpressiveTag(
                                    label = if (hasUpdate) "Güncelleme Var" else "Kurulu",
                                    color = if (hasUpdate) CautionAmber else SafeGreen
                                )
                            } else if (shownRelease?.isPrerelease == true) {
                                ExpressiveTag(label = "Ön Sürüm", color = CautionAmber)
                            }
                        }
                    }
                }
            }

            // Orion Stats Strip
            item(key = "statsStrip") {
                val canPickVersion = availableReleases.size > 1
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatCell(
                            modifier = Modifier
                                .weight(1f)
                                .let { m ->
                                    if (canPickVersion) m.springClick(RoundedCornerShape(14.dp)) { showVersionPicker = true }
                                    else m
                                },
                            label = if (canPickVersion) "Sürüm ▾" else "Sürüm",
                            value = shownRelease?.tagName ?: "Yok",
                            accent = canPickVersion
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = cs.outlineVariant)
                        StatCell(
                            modifier = Modifier.weight(1f),
                            label = "Boyut",
                            value = chosenApk?.let { StoreLogic.formatBytes(it.sizeBytes) }
                                ?: shownRelease?.assets?.firstOrNull()?.let { StoreLogic.formatBytes(it.sizeBytes) }
                                ?: "—"
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = cs.outlineVariant)
                        StatCell(
                            modifier = Modifier.weight(1f),
                            label = "Yıldız",
                            value = StoreLogic.formatCompactCount(app.stars)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = cs.outlineVariant)
                        StatCell(
                            modifier = Modifier.weight(1f),
                            label = "Platform",
                            value = app.platform.label
                        )
                    }
                }
            }

            // Screenshots Carousel
            if (app.screenshots.isNotEmpty()) {
                item(key = "screenshots") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ekran Görüntüleri",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            modifier = Modifier.height(300.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(app.screenshots) { idx, shotUrl ->
                                ShotCard(
                                    url = shotUrl,
                                    maxW = 300.dp,
                                    maxH = 296.dp,
                                    corner = 20.dp,
                                    onClick = { lightboxIndex = idx }
                                )
                            }
                        }
                    }
                }
            }

            // Multiple APK variants picker
            if (apkAssets.size > 1) {
                item(key = "apkVariants") {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "APK Dosyası Seçimi",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        apkAssets.forEachIndexed { idx, asset ->
                            val selected = chosenApk?.downloadUrl == asset.downloadUrl
                            val shape = segmentedCardShape(idx, apkAssets.size)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .springClick(shape) { selectedAssetUrl = asset.downloadUrl },
                                shape = shape,
                                color = if (selected) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RadioButton(selected = selected, onClick = { selectedAssetUrl = asset.downloadUrl })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = asset.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                asset.abiHint,
                                                StoreLogic.formatBytes(asset.sizeBytes),
                                                "${asset.downloadCount} indirme"
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Release Notes
            if (shownRelease != null && shownRelease.body.isNotBlank()) {
                item(key = "releaseNotes") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        shape = RoundedCornerShape(24.dp),
                        color = cs.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Yenilikler (${shownRelease.tagName})",
                                    style = MaterialTheme.typography.titleMediumEmphasized
                                )
                                Text(
                                    text = StoreLogic.formatDate(shownRelease.publishedAt),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))
                            SimpleMarkdownText(markdown = shownRelease.body)
                        }
                    }
                }
            }

            // About & Metadata
            item(key = "about") {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Uygulama Hakkında",
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = cs.surfaceContainer
                    ) {
                        Text(
                            text = app.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    val metaRows = buildList {
                        add("GitHub Deposu" to app.id)
                        add("Platform" to app.platform.label)
                        val pkg = settings.resolvedPackages[app.id] ?: app.packageName
                        if (!pkg.isNullOrBlank()) add("Paket Adı" to pkg)
                        if (installedInfo != null) add("Kurulu Sürüm" to installedInfo.versionName.ifBlank { "Kurulu" })
                        if (!app.license.isNullOrBlank()) add("Lisans" to app.license)
                        add("Son Güncelleme" to StoreLogic.formatDate(shownRelease?.publishedAt ?: app.updatedAt))
                        if (app.totalDownloads > 0) add("Toplam İndirme" to StoreLogic.formatCompactCount(app.totalDownloads))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        metaRows.forEachIndexed { idx, (label, value) ->
                            Surface(
                                shape = segmentedCardShape(idx, metaRows.size),
                                color = cs.surfaceContainer
                            ) {
                                ListItem(
                                    headlineContent = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                                    trailingContent = {
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Version Picker ModalBottomSheet
    if (showVersionPicker) {
        ModalBottomSheet(
            onDismissRequest = { showVersionPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Sürüm Seç (${availableReleases.size})",
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    availableReleases.forEachIndexed { idx, rel ->
                        val selected = rel.tagName == shownRelease?.tagName
                        val shape = segmentedCardShape(idx, availableReleases.size)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .springClick(shape) {
                                    selectedTag = rel.tagName
                                    showVersionPicker = false
                                },
                            shape = shape,
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.4f) else cs.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = rel.tagName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (rel.isPrerelease) {
                                            ExpressiveTag(label = "Ön Sürüm", color = CautionAmber)
                                        }
                                    }
                                    val apks = rel.assets.count { it.isApk }
                                    Text(
                                        text = "${StoreLogic.formatDate(rel.publishedAt)} · $apks APK",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                RadioButton(selected = selected, onClick = null)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Fullscreen Screenshot Pinch-to-Zoom Lightbox
    lightboxIndex?.let { startPage ->
        ScreenshotLightboxDialog(
            screenshots = app.screenshots,
            initialIndex = startPage,
            onDismiss = { lightboxIndex = null }
        )
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmallEmphasized,
            fontWeight = FontWeight.Bold,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun DetailBottomActionBar(
    app: StoreApp,
    shownRelease: AppRelease?,
    chosenApk: ReleaseAsset?,
    dlState: DownloadState,
    readyFile: java.io.File?,
    installed: Boolean,
    hasUpdate: Boolean,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onInstallReady: (java.io.File) -> Unit,
    onLaunch: () -> Unit,
    onUninstall: () -> Unit,
    onOpenGithubRelease: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val barMode = when {
        dlState is DownloadState.Downloading -> 0
        readyFile != null -> 1
        installed && hasUpdate && chosenApk != null -> 2
        installed -> 3
        chosenApk != null -> 4
        else -> 5
    }
    val fxSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cs.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 4.dp
    ) {
        AnimatedContent(
            targetState = barMode,
            transitionSpec = { fadeIn(fxSpec) togetherWith fadeOut(fxSpec) },
            label = "bottomBarAction"
        ) { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val btnHeight = Modifier.height(52.dp)
                when (mode) {
                    0 -> {
                        val dl = dlState as? DownloadState.Downloading
                        val prog = dl?.progress ?: 0f
                        val animProg by animateFloatAsState(
                            targetValue = prog,
                            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            label = "dlBar"
                        )
                        Surface(
                            modifier = btnHeight.weight(1f),
                            shape = PillShape,
                            color = cs.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LinearWavyProgressIndicator(
                                    progress = { animProg },
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "%${(prog * 100).toInt()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onPrimaryContainer
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = onCancel,
                            modifier = Modifier.size(52.dp),
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "İptal")
                        }
                    }
                    1 -> {
                        Button(
                            onClick = { readyFile?.let(onInstallReady) },
                            modifier = btnHeight.weight(1f),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.InstallMobile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Yükle (${shownRelease?.tagName ?: "APK"})", maxLines = 1)
                        }
                    }
                    2 -> {
                        Button(
                            onClick = onDownload,
                            modifier = btnHeight.weight(1f),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Güncelle (${shownRelease?.tagName.orEmpty()})", maxLines = 1)
                        }
                        FilledTonalIconButton(
                            onClick = onUninstall,
                            modifier = Modifier.size(52.dp),
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Kaldır")
                        }
                    }
                    3 -> {
                        Button(
                            onClick = onLaunch,
                            modifier = btnHeight.weight(1f),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Launch, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Uygulamayı Aç", maxLines = 1)
                        }
                        FilledTonalIconButton(
                            onClick = onUninstall,
                            modifier = Modifier.size(52.dp),
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Kaldır")
                        }
                    }
                    4 -> {
                        val size = chosenApk?.sizeBytes ?: 0L
                        Button(
                            onClick = onDownload,
                            modifier = btnHeight.weight(1f),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (size > 0L) {
                                    "İndir (${StoreLogic.formatBytes(size)})"
                                } else {
                                    "İndir (${shownRelease?.tagName ?: "APK"})"
                                },
                                maxLines = 1
                            )
                        }
                    }
                    else -> {
                        FilledTonalButton(
                            onClick = onOpenGithubRelease,
                            enabled = app.repoUrl.isNotBlank(),
                            modifier = btnHeight.weight(1f),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    app.platform == AppPlatform.DESKTOP -> "Masaüstü Release'i Aç"
                                    app.repoUrl.isNotBlank() -> "GitHub Vitrini Aç"
                                    else -> "APK Mevcut Değil"
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenshotLightboxDialog(
    screenshots: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val pager = rememberPagerState(initialPage = initialIndex.coerceIn(0, (screenshots.size - 1).coerceAtLeast(0))) {
        screenshots.size
    }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
        ) {
            var currentZoom by remember { mutableFloatStateOf(1f) }

            HorizontalPager(
                state = pager,
                userScrollEnabled = currentZoom == 1f,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var zoom by remember(page) { mutableFloatStateOf(1f) }
                var pan by remember(page) { mutableStateOf(Offset.Zero) }
                val isCurrent = pager.currentPage == page
                LaunchedEffect(zoom, isCurrent) {
                    if (isCurrent) currentZoom = zoom
                }

                val tfState = rememberTransformableState { zoomChange, panChange, _ ->
                    val newZoom = (zoom * zoomChange).coerceIn(1f, 3.5f)
                    zoom = newZoom
                    pan = if (newZoom > 1f) pan + panChange else Offset.Zero
                }

                AsyncImage(
                    model = screenshots[page],
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (zoom > 1f) {
                                        zoom = 1f
                                        pan = Offset.Zero
                                    } else {
                                        zoom = 2.4f
                                    }
                                }
                            )
                        }
                        .transformable(state = tfState, canPan = { zoom > 1f })
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = pan.x
                            translationY = pan.y
                        }
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp)
                    .clip(PillShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
            }

            if (screenshots.size > 1 && currentZoom == 1f) {
                FilledTonalIconButton(
                    onClick = {
                        scope.launch {
                            val prev = (pager.currentPage - 1 + screenshots.size) % screenshots.size
                            pager.animateScrollToPage(prev)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(12.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Önceki")
                }

                FilledTonalIconButton(
                    onClick = {
                        scope.launch {
                            val next = (pager.currentPage + 1) % screenshots.size
                            pager.animateScrollToPage(next)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(12.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Sonraki")
                }

                Text(
                    text = "${pager.currentPage + 1} / ${screenshots.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp)
                        .clip(PillShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}
