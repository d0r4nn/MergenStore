package com.mergen.store.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mergen.store.data.DeveloperProfile
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreLogic
import com.mergen.store.ui.components.PillShape

private data class DockItem(
    val tab: MainTab,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val label: String
)

private val DOCK_ITEMS = listOf(
    DockItem(MainTab.STORE, Icons.Outlined.Storefront, Icons.Filled.Storefront, "Mağaza"),
    DockItem(MainTab.SHOWCASE, Icons.Outlined.GridView, Icons.Filled.GridView, "Vitrin"),
    DockItem(MainTab.MY_APPS, Icons.Outlined.Apps, Icons.Filled.Apps, "Uygulamalar"),
    DockItem(MainTab.SETTINGS, Icons.Outlined.Settings, Icons.Filled.Settings, "Ayarlar")
)

@Composable
fun RootScreen(vm: MainViewModel) {
    val activeTab by vm.activeTab.collectAsState()
    val selectedApp by vm.selectedApp.collectAsState()
    val settings by vm.settings.collectAsState()
    val updateCount by vm.updateCount.collectAsState()
    val profile by vm.developerProfile.collectAsState()
    val profileOpen by vm.profileSheetOpen.collectAsState()
    val apps by vm.apps.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var dockVisible by remember { mutableStateOf(true) }
    LaunchedEffect(activeTab) { dockVisible = true }

    val hideOnScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -10f) dockVisible = false
                else if (available.y > 10f) dockVisible = true
                return Offset.Zero
            }
        }
    }

    val cs = MaterialTheme.colorScheme
    val isOled = settings.themeMode == "oled"
    val surfaceBg = if (isOled) Color.Black else cs.surface
    val topInset = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val slideOffsetPx = with(LocalDensity.current) { 18.dp.roundToPx() }
    val tabEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val tabSlideSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = surfaceBg,
        contentColor = cs.onSurface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.nestedScroll(hideOnScroll),
                contentWindowInsets = WindowInsets(0),
                containerColor = Color.Transparent,
                contentColor = cs.onSurface,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (dockVisible) 88.dp else 16.dp)
                    )
                }
            ) { _ ->
                val contentPadding = PaddingValues(top = topInset, bottom = navBottomInset + 92.dp)

                val savedState = rememberSaveableStateHolder()
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        val dir = targetState.ordinal.compareTo(initialState.ordinal)
                        val enter = slideInHorizontally(tabSlideSpec) { if (dir >= 0) slideOffsetPx else -slideOffsetPx } +
                            fadeIn(tabEffects)
                        val exit = slideOutHorizontally(tabSlideSpec) { if (dir >= 0) -slideOffsetPx else slideOffsetPx } +
                            fadeOut(tabEffects)
                        enter togetherWith exit
                    },
                    label = "tabSwitch"
                ) { tab ->
                    savedState.SaveableStateProvider(tab.name) {
                        when (tab) {
                            MainTab.STORE -> StoreScreen(vm, contentPadding, dockVisible)
                            MainTab.SHOWCASE -> VitrinScreen(vm, contentPadding, dockVisible)
                            MainTab.MY_APPS -> MyAppsScreen(vm, contentPadding)
                            MainTab.SETTINGS -> SettingsScreen(vm, contentPadding)
                        }
                    }
                }
            }

            // Status bar top gradient scrim so scrolling chips/cards never clash with clock & icons
            if (selectedApp == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topInset + 18.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(surfaceBg, surfaceBg.copy(alpha = 0.88f), Color.Transparent)
                            )
                        )
                )
            }

            // Subtle bottom edge gradient scrim behind the floating pill dock
            if (dockVisible && selectedApp == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(navBottomInset + 96.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, surfaceBg.copy(alpha = 0.72f), surfaceBg)
                            )
                        )
                )
            }

            // Orion-Store signature Floating Pill Bottom Navigation Dock
            AnimatedVisibility(
                visible = dockVisible && selectedApp == null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                enter = slideInVertically(
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                ) { it } + fadeIn(),
                exit = slideOutVertically(
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                ) { it } + fadeOut()
            ) {
                FloatingPillDock(
                    activeTab = activeTab,
                    updateCount = updateCount,
                    isOled = isOled,
                    onSelect = vm::selectTab
                )
            }

            // Full-screen App Detail overlay with smooth expressive transition
            val slideSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
            AnimatedContent(
                targetState = selectedApp,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally(slideSpec) { it / 3 } + fadeIn()) togetherWith
                            fadeOut()
                    } else {
                        fadeIn() togetherWith
                            (slideOutHorizontally(slideSpec) { it / 3 } + fadeOut())
                    }
                },
                label = "detailOverlay"
            ) { app ->
                if (app != null) {
                    BackHandler(onBack = vm::closeDetail)
                    AppDetailScreen(vm = vm, app = app)
                }
            }
        }
    }

    if (profileOpen) {
        DeveloperProfileSheet(
            profile = profile,
            apps = apps,
            onDismiss = vm::closeProfileSheet,
            onOpenGithub = { vm.tracker.openUrl(profile.htmlUrl) }
        )
    }
}

@Composable
private fun FloatingPillDock(
    activeTab: MainTab,
    updateCount: Int,
    isOled: Boolean,
    onSelect: (MainTab) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = Modifier
            .shadow(elevation = 10.dp, shape = PillShape)
            .clip(PillShape),
        shape = PillShape,
        color = if (isOled) Color(0xFF101014) else cs.surfaceContainerHigh.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.35f)),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DOCK_ITEMS.forEach { item ->
                val selected = activeTab == item.tab
                val bgColor by animateColorAsState(
                    targetValue = if (selected) cs.secondaryContainer else Color.Transparent,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "dockBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "dockFg"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "dockIconScale"
                )
                val horizPad by animateDpAsState(
                    targetValue = if (selected) 14.dp else 11.dp,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "dockPad"
                )

                Row(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(bgColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(item.tab)
                        }
                        .padding(horizontal = horizPad, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (item.tab == MainTab.MY_APPS && updateCount > 0) {
                                Badge(
                                    containerColor = cs.primary,
                                    contentColor = cs.onPrimary,
                                    modifier = Modifier.offset(x = 2.dp, y = (-2).dp)
                                ) {
                                    Text(updateCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.icon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                    }
                    AnimatedVisibility(visible = selected) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperProfileSheet(
    profile: DeveloperProfile,
    apps: List<StoreApp>,
    onDismiss: () -> Unit,
    onOpenGithub: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val frameShape = MaterialShapes.Cookie12Sided.toShape()
    val totalStars = remember(apps) { apps.sumOf { it.stars } }
    val totalDownloads = remember(apps) { apps.sumOf { it.totalDownloads } }
    val repoCount = remember(apps, profile.publicRepos) {
        maxOf(apps.size, profile.publicRepos)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(
                        Brush.linearGradient(colors = listOf(cs.primary, cs.tertiary)),
                        frameShape
                    )
                    .padding(3.dp)
                    .background(cs.surface, frameShape)
                    .padding(2.dp)
                    .clip(frameShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = profile.avatarUrl,
                    contentDescription = profile.login,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = profile.name?.takeIf { it.isNotBlank() } ?: "@${profile.login}",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "github.com/${profile.login}",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary
                )
            }

            Text(
                text = profile.bio?.takeIf { it.isNotBlank() }
                    ?: "MergenStore resmi geliştirici hesabı. Tüm uygulamalar ve projeler doğrudan GitHub üzerinden sunulur.",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileStat(Modifier.weight(1f), repoCount.toString(), "Depo")
                    VerticalDivider(Modifier.height(28.dp), color = cs.outlineVariant)
                    ProfileStat(Modifier.weight(1f), StoreLogic.formatCompactCount(totalStars), "Yıldız")
                    VerticalDivider(Modifier.height(28.dp), color = cs.outlineVariant)
                    ProfileStat(Modifier.weight(1f), StoreLogic.formatCompactCount(totalDownloads), "İndirme")
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onOpenGithub()
                },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("GitHub Profilini Aç")
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ProfileStat(modifier: Modifier, value: String, label: String) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMediumEmphasized,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
