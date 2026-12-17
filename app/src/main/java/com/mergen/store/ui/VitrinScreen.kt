package com.mergen.store.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mergen.store.data.ShowcasePlatformFilter
import com.mergen.store.data.SortOption
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreRepository
import com.mergen.store.ui.components.DeveloperAvatarBadge
import com.mergen.store.ui.components.EmptyStateCard
import com.mergen.store.ui.components.ScrollToTopFab
import com.mergen.store.ui.components.SectionTitle
import com.mergen.store.ui.components.StoreSkeleton
import kotlinx.coroutines.launch

@Composable
fun VitrinScreen(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    dockVisible: Boolean
) {
    val apps by vm.apps.collectAsState()
    val settings by vm.settings.collectAsState()
    val profile by vm.developerProfile.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val query by vm.showcaseQuery.collectAsState()
    val searchExpanded by vm.showcaseSearchExpanded.collectAsState()
    val platformFilter by vm.showcasePlatformFilter.collectAsState()
    val sortOption by vm.showcaseSortOption.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isRefreshing by vm.isRefreshing.collectAsState()

    val showcaseList = remember(apps, settings, query, platformFilter, sortOption) {
        vm.showcaseApps(apps, settings, query, platformFilter, sortOption)
    }

    val showHighlights = query.isBlank() &&
        platformFilter == ShowcasePlatformFilter.ALL &&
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
                    VitrinHeader(
                        avatarUrl = profile.avatarUrl,
                        repoCount = apps.size,
                        searchExpanded = searchExpanded,
                        searchQuery = query,
                        isRefreshing = isRefreshing,
                        onAvatarClick = vm::openProfileSheet,
                        onToggleSearch = { vm.setShowcaseSearchExpanded(!searchExpanded) },
                        onSearchChange = vm::setShowcaseQuery,
                        onRefresh = { vm.refresh() }
                    )
                }

                item(key = "platformFilters") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "sort") {
                            SortDropdownButton(
                                sortOption = sortOption,
                                onSortSelect = vm::setShowcaseSortOption
                            )
                        }
                        items(ShowcasePlatformFilter.entries, key = { it.name }) { filter ->
                            ToggleButton(
                                checked = platformFilter == filter,
                                onCheckedChange = { vm.setShowcasePlatformFilter(filter) },
                                shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
                            ) {
                                Text(filter.label, maxLines = 1)
                            }
                        }
                    }
                }

                when {
                    isLoading && apps.isEmpty() -> {
                        item(key = "skeleton") {
                            StoreSkeleton()
                        }
                    }
                    showcaseList.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.SearchOff,
                                title = "Proje bulunamadı",
                                subtitle = if (query.isNotBlank()) {
                                    "\"$query\" için eşleşen GitHub deposu yok."
                                } else {
                                    "Seçili platformda henüz proje bulunmuyor."
                                }
                            )
                        }
                    }
                    else -> {
                        if (showHighlights) {
                            val heroApps = showcaseList.sortedWith(
                                compareByDescending<StoreApp> { it.screenshots.isNotEmpty() || it.releases.isNotEmpty() }
                                    .thenByDescending { it.featured }
                            ).take(5)
                            if (heroApps.isNotEmpty()) {
                                item(key = "vitrinHero") {
                                    HeroPagerSection(vm = vm, apps = heroApps, settings = settings)
                                }
                            }

                            val shotApps = showcaseList.filter { it.screenshots.isNotEmpty() }
                            if (shotApps.isNotEmpty()) {
                                item(key = "vitrinShots") {
                                    ShotShowcaseLane(
                                        vm = vm,
                                        apps = shotApps,
                                        downloads = downloads,
                                        settings = settings
                                    )
                                }
                            }

                            item(key = "vitrinAllTitle") {
                                SectionTitle(
                                    title = "Tüm Projeler",
                                    subtitle = "@${StoreRepository.OFFICIAL_OWNER} · ${showcaseList.size} GitHub deposu",
                                    modifier = Modifier.padding(top = 18.dp)
                                )
                            }
                        }

                        classicSegmentedList(
                            vm = vm,
                            apps = showcaseList,
                            settings = settings,
                            downloads = downloads,
                            motionEnabled = motionEnabled,
                            includeHeader = !showHighlights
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
private fun VitrinHeader(
    avatarUrl: String,
    repoCount: Int,
    searchExpanded: Boolean,
    searchQuery: String,
    isRefreshing: Boolean,
    onAvatarClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit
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
                    text = "Vitrin",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "@${StoreRepository.OFFICIAL_OWNER} · Tüm GitHub Projeleri ($repoCount)",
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
                placeholder = "GitHub deposu, açıklama veya platform ara...",
                onQueryChange = onSearchChange
            )
        }
    }
}
