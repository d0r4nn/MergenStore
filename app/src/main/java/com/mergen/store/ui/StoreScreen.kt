package com.mergen.store.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.mergen.store.data.AppPlatform
import com.mergen.store.data.DownloadState
import com.mergen.store.data.SortOption
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreFilter
import com.mergen.store.data.StoreLogic
import com.mergen.store.data.StoreRepository
import com.mergen.store.data.StoreSettings
import com.mergen.store.ui.components.AppIcon
import com.mergen.store.ui.components.DeveloperAvatarBadge
import com.mergen.store.ui.components.EmptyStateCard
import com.mergen.store.ui.components.ExpressiveTag
import com.mergen.store.ui.components.IconStatusBadge
import com.mergen.store.ui.components.PillShape
import com.mergen.store.ui.components.ScrollToTopFab
import com.mergen.store.ui.components.SectionTitle
import com.mergen.store.ui.components.ShotCard
import com.mergen.store.ui.components.StoreSkeleton
import com.mergen.store.ui.components.categoryIcon
import com.mergen.store.ui.components.parseHexColor
import com.mergen.store.ui.components.reveal
import com.mergen.store.ui.components.segmentedCardShape
import com.mergen.store.ui.components.springClick
import com.mergen.store.ui.components.tonalPair
import com.mergen.store.ui.theme.CautionAmber
import com.mergen.store.ui.theme.SafeGreen
import com.mergen.store.ui.theme.isLightSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private val BLOB_SHAPES: List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Sunny,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Flower,
    MaterialShapes.Gem
)

@Composable
fun StoreScreen(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    dockVisible: Boolean
) {
    val apps by vm.apps.collectAsState()
    val settings by vm.settings.collectAsState()
    val profile by vm.developerProfile.collectAsState()
    val installed by vm.installedPackages.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val searchExpanded by vm.searchExpanded.collectAsState()
    val activeFilter by vm.activeFilter.collectAsState()
    val activeCategory by vm.activeCategory.collectAsState()
    val sortOption by vm.sortOption.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isRefreshing by vm.isRefreshing.collectAsState()

    val apkApps = remember(apps, settings, installed, searchQuery, activeFilter, activeCategory, sortOption) {
        vm.apkStoreApps(apps, settings, searchQuery, activeFilter, activeCategory, sortOption)
    }
    val hasAnyApkInRepo = remember(apps, settings.includePrereleases) {
        apps.any { it.hasApkRelease(settings.includePrereleases) }
    }

    val isModernHome = settings.storeLayout == "modern" &&
        searchQuery.isBlank() &&
        activeFilter == StoreFilter.ALL &&
        activeCategory == null &&
        sortOption == SortOption.RECENT

    val listState = rememberLazyListState()
    val showScrollTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }
    val scope = rememberCoroutineScope()
    val ptrState = rememberPullToRefreshState()
    val motionEnabled = !settings.reduceMotion

    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { vm.refresh() },
            state = ptrState,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item(key = "header") {
                    StoreHeader(
                        avatarUrl = profile.avatarUrl,
                        searchExpanded = searchExpanded,
                        searchQuery = searchQuery,
                        isModern = settings.storeLayout == "modern",
                        isRefreshing = isRefreshing,
                        onAvatarClick = vm::openProfileSheet,
                        onToggleSearch = { vm.setSearchExpanded(!searchExpanded) },
                        onSearchChange = vm::setSearchQuery,
                        onRefresh = { vm.refresh() },
                        onToggleLayout = {
                            val next = if (settings.storeLayout == "modern") "classic" else "modern"
                            vm.updateSettings { it.copy(storeLayout = next) }
                        }
                    )
                }

                if (hasAnyApkInRepo) {
                    item(key = "filters") {
                        FilterControlsRow(
                            activeFilter = activeFilter,
                            activeCategory = activeCategory,
                            sortOption = sortOption,
                            onFilterClick = vm::setFilter,
                            onClearCategory = { vm.setCategory(null) },
                            onSortSelect = vm::setSortOption
                        )
                    }
                }

                when {
                    isLoading && apps.isEmpty() -> {
                        item(key = "skeleton") {
                            StoreSkeleton()
                        }
                    }
                    !hasAnyApkInRepo -> {
                        item(key = "noApkEmpty") {
                            NoApkShowcasePromptCard(
                                totalRepoCount = apps.size,
                                onExploreShowcase = { vm.selectTab(MainTab.SHOWCASE) }
                            )
                        }
                    }
                    apkApps.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.SearchOff,
                                title = "Uygulama bulunamadı",
                                subtitle = if (searchQuery.isNotBlank()) {
                                    "\"$searchQuery\" için eşleşen APK uygulaması yok."
                                } else {
                                    "Seçili filtreye uygun Android APK uygulaması bulunamadı."
                                }
                            )
                        }
                    }
                    isModernHome -> {
                        modernStorefrontSections(
                            vm = vm,
                            apps = apkApps,
                            settings = settings,
                            downloads = downloads,
                            motionEnabled = motionEnabled
                        )
                    }
                    else -> {
                        classicSegmentedList(
                            vm = vm,
                            apps = apkApps,
                            settings = settings,
                            downloads = downloads,
                            motionEnabled = motionEnabled
                        )
                    }
                }
            }
        }

        ScrollToTopFab(
            visible = showScrollTop,
            dockVisible = dockVisible,
            onClick = { scope.launch { listState.animateScrollToItem(0) } }
        )
    }
}

@Composable
private fun StoreHeader(
    avatarUrl: String,
    searchExpanded: Boolean,
    searchQuery: String,
    isModern: Boolean,
    isRefreshing: Boolean,
    onAvatarClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleLayout: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeveloperAvatarBadge(
                avatarUrl = avatarUrl,
                size = 46.dp,
                onClick = onAvatarClick
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MergenStore",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "@${StoreRepository.OFFICIAL_OWNER} · Android Mağazası",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleSearch) {
                Icon(
                    imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "Ara"
                )
            }
            IconButton(onClick = onToggleLayout) {
                Icon(
                    imageVector = if (isModern) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    contentDescription = "Düzeni Değiştir"
                )
            }
            IconButton(onClick = onRefresh, enabled = !isRefreshing) {
                if (isRefreshing) {
                    LoadingIndicator(modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Yenile")
                }
            }
        }

        AnimatedVisibility(visible = searchExpanded) {
            StoreSearchBar(
                query = searchQuery,
                placeholder = "APK uygulaması veya kategori ara...",
                onQueryChange = onSearchChange
            )
        }
    }
}

@Composable
internal fun StoreSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        shape = PillShape,
        color = cs.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Temizle", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
internal fun SortDropdownButton(
    sortOption: SortOption,
    onSortSelect: (SortOption) -> Unit
) {
    var sortMenuOpen by remember { mutableStateOf(false) }
    Box {
        FilledTonalIconButton(
            onClick = { sortMenuOpen = true },
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(Icons.Rounded.SwapVert, contentDescription = "Sırala")
        }
        DropdownMenu(
            expanded = sortMenuOpen,
            onDismissRequest = { sortMenuOpen = false },
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "Sıralama",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SortOption.entries.forEach { option ->
                val selected = sortOption == option
                DropdownMenuItem(
                    text = {
                        Text(
                            option.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSortSelect(option)
                        sortMenuOpen = false
                    },
                    leadingIcon = { RadioButton(selected = selected, onClick = null) }
                )
            }
        }
    }
}

@Composable
private fun FilterControlsRow(
    activeFilter: StoreFilter,
    activeCategory: String?,
    sortOption: SortOption,
    onFilterClick: (StoreFilter) -> Unit,
    onClearCategory: () -> Unit,
    onSortSelect: (SortOption) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "sort") {
            SortDropdownButton(sortOption = sortOption, onSortSelect = onSortSelect)
        }

        if (activeCategory != null) {
            item(key = "activeCat") {
                ToggleButton(
                    checked = true,
                    onCheckedChange = { onClearCategory() },
                    shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
                ) {
                    Text("$activeCategory ×")
                }
            }
        }

        items(StoreFilter.entries, key = { it.name }) { filter ->
            ToggleButton(
                checked = activeFilter == filter,
                onCheckedChange = { onFilterClick(filter) },
                shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
            ) {
                Text(filter.label, maxLines = 1)
            }
        }
    }
}

@Composable
private fun NoApkShowcasePromptCard(
    totalRepoCount: Int,
    onExploreShowcase: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        shape = RoundedCornerShape(30.dp),
        color = cs.surfaceContainer,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(cs.primaryContainer, MaterialShapes.Cookie12Sided.toShape()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Android,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = "Henüz APK sürümü yayınlanmadı",
                style = MaterialTheme.typography.titleLargeEmphasized,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Ana sayfada yalnızca .apk kurulum dosyası içeren @${StoreRepository.OFFICIAL_OWNER} projeleri listelenir. Şu anda Vitrin'de inceleyebileceğin $totalRepoCount proje bulunuyor.",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onExploreShowcase,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Vitrini Keşfet")
            }
        }
    }
}

private fun LazyListScope.modernStorefrontSections(
    vm: MainViewModel,
    apps: List<StoreApp>,
    settings: StoreSettings,
    downloads: Map<String, DownloadState>,
    motionEnabled: Boolean
) {
    val heroApps = apps.sortedWith(
        compareByDescending<StoreApp> { it.screenshots.isNotEmpty() }
            .thenByDescending { it.featured }
    ).take(5)
    if (heroApps.isNotEmpty()) {
        item(key = "hero") {
            HeroPagerSection(vm = vm, apps = heroApps, settings = settings)
        }
    }

    val shotApps = apps.filter { it.screenshots.isNotEmpty() }
    if (shotApps.isNotEmpty()) {
        item(key = "shotsShowcase") {
            ShotShowcaseLane(vm = vm, apps = shotApps, downloads = downloads, settings = settings)
        }
    }

    val releaseApps = apps.filter { it.releases.isNotEmpty() }
    if (releaseApps.isNotEmpty()) {
        item(key = "latestReleases") {
            LatestReleasesSwimlane(vm = vm, apps = releaseApps, downloads = downloads, settings = settings)
        }
    }

    val categoryCounts = apps.groupingBy { it.category }.eachCount()
        .entries.sortedByDescending { it.value }
    if (categoryCounts.size > 1) {
        item(key = "categories") {
            CategoryBlobSection(
                categories = categoryCounts.map { it.key to it.value },
                onSelect = vm::setCategory
            )
        }
    }

    item(key = "allTitle") {
        SectionTitle(
            title = "Android Uygulamaları",
            subtitle = "${apps.size} indirilebilir APK",
            modifier = Modifier.padding(top = 18.dp)
        )
    }

    classicSegmentedList(
        vm = vm,
        apps = apps,
        settings = settings,
        downloads = downloads,
        motionEnabled = motionEnabled,
        includeHeader = false
    )
}

@Composable
internal fun HeroPagerSection(
    vm: MainViewModel,
    apps: List<StoreApp>,
    settings: StoreSettings
) {
    val pagerState = rememberPagerState(pageCount = { apps.size })
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(apps.size) {
        if (apps.size <= 1) return@LaunchedEffect
        while (true) {
            delay(5000L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % apps.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(modifier = Modifier.padding(top = 8.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) { page ->
            val app = apps[page]
            val offset = pagerState.getOffsetDistanceInPages(page).coerceIn(-1f, 1f)
            HeroCard(vm = vm, app = app, settings = settings, offset = offset)
        }

        if (apps.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(apps.size) { idx ->
                        val active = pagerState.currentPage == idx
                        val w by animateDpAsState(
                            targetValue = if (active) 22.dp else 6.dp,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "heroDot"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(w)
                                .clip(PillShape)
                                .background(if (active) cs.primary else cs.outlineVariant)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HeroCard(
    vm: MainViewModel,
    app: StoreApp,
    settings: StoreSettings,
    offset: Float
) {
    val cs = MaterialTheme.colorScheme
    val seed = parseHexColor(app.accentColor, cs.primary)
    val (bgTarget, fgTarget) = tonalPair(seed, cs.isLightSurface)
    val bg by animateColorAsState(bgTarget, MaterialTheme.motionScheme.slowEffectsSpec(), label = "heroBg")
    val fg by animateColorAsState(fgTarget, MaterialTheme.motionScheme.slowEffectsSpec(), label = "heroFg")
    val shape = RoundedCornerShape(28.dp)
    val latest = app.latestRelease(settings.includePrereleases)
    val gradientBg = Brush.linearGradient(
        colors = listOf(
            bg,
            seed.copy(alpha = if (cs.isLightSurface) 0.22f else 0.34f)
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val scale = 1f - abs(offset) * 0.06f
                scaleX = scale
                scaleY = scale
            }
            .springClick(shape) { vm.openApp(app) },
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.14f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBg)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 42.dp, y = 56.dp)
                    .size(185.dp)
                    .graphicsLayer {
                        translationX = offset * 80.dp.toPx()
                        rotationZ = offset * 38f
                    }
                    .background(fg.copy(alpha = 0.08f), MaterialShapes.Cookie12Sided.toShape())
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp)
                    .offset(y = if (app.screenshots.isEmpty()) 0.dp else 24.dp)
                    .graphicsLayer { translationX = offset * 52.dp.toPx() }
            ) {
                val shots = app.screenshots.take(2)
                if (shots.isEmpty()) {
                    AppIcon(
                        app = app,
                        size = 96.dp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(bottom = 26.dp, end = 4.dp)
                            .graphicsLayer { rotationZ = -10f }
                    )
                } else {
                    shots.forEachIndexed { idx, shotUrl ->
                        val isBack = idx == 0 && shots.size > 1
                        ShotCard(
                            url = shotUrl,
                            maxW = 104.dp,
                            maxH = 162.dp,
                            modifier = Modifier
                                .offset(x = if (isBack) (-44).dp else 0.dp, y = if (isBack) 10.dp else 0.dp)
                                .graphicsLayer {
                                    rotationZ = if (isBack) -7f else 4f
                                    shadowElevation = 10.dp.toPx()
                                    this.shape = RoundedCornerShape(14.dp)
                                },
                            corner = 14.dp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.60f)
                    .padding(18.dp)
                    .graphicsLayer { translationX = -offset * 24.dp.toPx() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (app.screenshots.isNotEmpty()) {
                        AppIcon(app = app, size = 46.dp)
                    } else {
                        ExpressiveTag(label = app.platform.label, color = fg)
                    }
                    if (latest != null) {
                        ExpressiveTag(label = latest.tagName, color = fg)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        app.category,
                        app.platform.label.takeIf { app.platform != AppPlatform.ANDROID && app.screenshots.isNotEmpty() }
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun ShotShowcaseLane(
    vm: MainViewModel,
    apps: List<StoreApp>,
    downloads: Map<String, DownloadState>,
    settings: StoreSettings
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.padding(top = 20.dp)) {
        SectionTitle(title = "Ekran Görüntüleri", subtitle = "Önizlemeli projeler")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(apps, key = { "shot-${it.id}" }) { app ->
                val badge = statusBadgeFor(vm, app, downloads[app.id])
                val shape = RoundedCornerShape(24.dp)
                Surface(
                    modifier = Modifier
                        .width(256.dp)
                        .springClick(shape) { vm.openApp(app) },
                    shape = shape,
                    color = cs.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ShotCard(
                                url = app.screenshots.first(),
                                maxW = 236.dp,
                                maxH = 152.dp,
                                portraitHint = false,
                                corner = 16.dp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        ) {
                            AppIcon(
                                app = app,
                                size = 36.dp,
                                downloadState = downloads[app.id] ?: DownloadState.Idle,
                                badge = badge
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.latestRelease(settings.includePrereleases)?.tagName ?: app.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LatestReleasesSwimlane(
    vm: MainViewModel,
    apps: List<StoreApp>,
    downloads: Map<String, DownloadState>,
    settings: StoreSettings
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.padding(top = 20.dp)) {
        SectionTitle(
            title = "Son Sürümler",
            subtitle = "En güncel Android yayınları"
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(apps.take(10), key = { "rel-${it.id}" }) { app ->
                val dlState = downloads[app.id] ?: DownloadState.Idle
                val badge = statusBadgeFor(vm, app, dlState)
                val latest = app.latestRelease(settings.includePrereleases)
                Column(
                    modifier = Modifier
                        .width(108.dp)
                        .springClick(RoundedCornerShape(22.dp)) { vm.openApp(app) }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppIcon(
                        app = app,
                        size = 64.dp,
                        downloadState = dlState,
                        badge = badge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (latest != null && latest.tagName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = PillShape,
                            color = cs.surfaceContainerHigh
                        ) {
                            Text(
                                text = latest.tagName,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBlobSection(
    categories: List<Pair<String, Int>>,
    onSelect: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.padding(top = 20.dp)) {
        SectionTitle(title = "Kategoriler")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(categories, key = { _, item -> item.first }) { idx, (cat, count) ->
                val shape = BLOB_SHAPES[idx % BLOB_SHAPES.size].toShape()
                val container = when (idx % 3) {
                    0 -> cs.primaryContainer to cs.onPrimaryContainer
                    1 -> cs.secondaryContainer to cs.onSecondaryContainer
                    else -> cs.tertiaryContainer to cs.onTertiaryContainer
                }
                Surface(
                    modifier = Modifier
                        .width(118.dp)
                        .springClick(RoundedCornerShape(24.dp)) { onSelect(cat) },
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(container.first, shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                tint = container.second,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "$count uygulama",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

internal fun LazyListScope.classicSegmentedList(
    vm: MainViewModel,
    apps: List<StoreApp>,
    settings: StoreSettings,
    downloads: Map<String, DownloadState>,
    motionEnabled: Boolean = true,
    includeHeader: Boolean = true
) {
    if (includeHeader) {
        item(key = "listCount") {
            Text(
                text = "${apps.size} proje listeleniyor",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }
    }
    itemsIndexed(apps, key = { _, app -> "row-${app.id}" }) { index, app ->
        AppRow(
            vm = vm,
            app = app,
            index = index,
            count = apps.size,
            settings = settings,
            downloadState = downloads[app.id] ?: DownloadState.Idle,
            modifier = Modifier.reveal(index, enabled = motionEnabled)
        )
    }
}

@Composable
fun AppRow(
    vm: MainViewModel,
    app: StoreApp,
    index: Int,
    count: Int,
    settings: StoreSettings,
    downloadState: DownloadState,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val installed = vm.resolvedInstalledFor(app)
    val hasUpdate = vm.hasUpdateFor(app)
    val badge = statusBadgeFor(vm, app, downloadState)
    val latest = app.latestRelease(settings.includePrereleases)
    val bestApk = vm.bestApkFor(app, latest)
    val shape = segmentedCardShape(index, count)
    val isFav = app.id in settings.favorites

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 1.dp)
            .springClick(shape) { vm.openApp(app) },
        shape = shape,
        color = cs.surfaceContainer
    ) {
        ListItem(
            headlineContent = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isFav) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Favori",
                            tint = cs.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            },
            overlineContent = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = categoryIcon(app.category),
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${app.category} · ${app.platform.label}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            supportingContent = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val statusLine = when {
                        downloadState is DownloadState.Downloading ->
                            "İndiriliyor %${(downloadState.progress * 100).toInt()}"
                        hasUpdate ->
                            "Güncelleme var: ${installed?.versionName} → ${latest?.tagName}"
                        installed != null ->
                            "Kurulu · ${installed.versionName.ifBlank { latest?.tagName ?: "" }}"
                        latest != null ->
                            listOfNotNull(
                                latest.tagName,
                                bestApk?.let { StoreLogic.formatBytes(it.sizeBytes) }
                            ).joinToString(" · ")
                        else -> "Vitrin projesi"
                    }
                    val statusColor = when {
                        downloadState is DownloadState.Downloading -> cs.primary
                        hasUpdate -> CautionAmber
                        installed != null -> SafeGreen
                        else -> cs.onSurfaceVariant
                    }
                    Text(
                        text = statusLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = if (hasUpdate || installed != null) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (app.description.isNotBlank()) {
                        Text(
                            text = app.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            leadingContent = {
                AppIcon(
                    app = app,
                    size = 54.dp,
                    downloadState = downloadState,
                    badge = badge
                )
            },
            trailingContent = {
                val (blobBg, blobFg, blobIcon) = when {
                    hasUpdate -> Triple(CautionAmber.copy(alpha = 0.16f), CautionAmber, Icons.Rounded.ArrowUpward)
                    installed != null -> Triple(SafeGreen.copy(alpha = 0.16f), SafeGreen, Icons.Rounded.Check)
                    bestApk != null -> Triple(cs.primaryContainer, cs.onPrimaryContainer, Icons.Rounded.Download)
                    else -> Triple(cs.surfaceContainerHighest, cs.onSurfaceVariant, Icons.Rounded.Star)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(blobBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = blobIcon,
                        contentDescription = null,
                        tint = blobFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

private fun statusBadgeFor(
    vm: MainViewModel,
    app: StoreApp,
    dlState: DownloadState?
): IconStatusBadge {
    if (dlState is DownloadState.Ready) return IconStatusBadge.READY_APK
    val installed = vm.resolvedInstalledFor(app)
    if (installed != null) {
        return if (vm.hasUpdateFor(app)) IconStatusBadge.UPDATE else IconStatusBadge.INSTALLED
    }
    return IconStatusBadge.NONE
}
