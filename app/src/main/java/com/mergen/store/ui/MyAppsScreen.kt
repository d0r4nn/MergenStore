package com.mergen.store.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mergen.store.data.DownloadState
import com.mergen.store.data.MyAppsFilter
import com.mergen.store.data.StoreApp
import com.mergen.store.ui.components.AppIcon
import com.mergen.store.ui.components.EmptyStateCard
import com.mergen.store.ui.components.IconStatusBadge
import com.mergen.store.ui.components.reveal
import com.mergen.store.ui.components.segmentedCardShape
import com.mergen.store.ui.components.springClick
import com.mergen.store.ui.theme.CautionAmber
import com.mergen.store.ui.theme.SafeGreen

@Composable
fun MyAppsScreen(vm: MainViewModel, contentPadding: PaddingValues) {
    val apps by vm.apps.collectAsState()
    val settings by vm.settings.collectAsState()
    val installedMap by vm.installedPackages.collectAsState()
    val downloads by vm.downloads.collectAsState()

    var filter by rememberSaveable { mutableStateOf(MyAppsFilter.ALL) }

    val updateApps = remember(apps, installedMap, settings) {
        apps.filter { vm.hasUpdateFor(it) }
    }

    val filtered = remember(apps, installedMap, downloads, settings, filter) {
        apps.filter { app ->
            val inst = vm.resolvedInstalledFor(app)
            val ready = vm.readyApkFileFor(app) != null || downloads[app.id] is DownloadState.Downloading
            val upd = vm.hasUpdateFor(app)
            when (filter) {
                MyAppsFilter.ALL -> inst != null || ready || app.id in settings.favorites || app.hasApkRelease(settings.includePrereleases)
                MyAppsFilter.INSTALLED -> inst != null
                MyAppsFilter.UPDATES -> upd
                MyAppsFilter.DOWNLOADED -> ready
                MyAppsFilter.FAVORITES -> app.id in settings.favorites
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(
                    text = "Uygulamalarım",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Kurulu uygulamalar, güncellemeler ve indirilen APK'lar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MyAppsFilter.entries, key = { it.name }) { item ->
                    val countSuffix = if (item == MyAppsFilter.UPDATES && updateApps.isNotEmpty()) {
                        " (${updateApps.size})"
                    } else ""
                    ToggleButton(
                        checked = filter == item,
                        onCheckedChange = { filter = item },
                        shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
                    ) {
                        Text("${item.label}$countSuffix", maxLines = 1)
                    }
                }
            }
        }

        if (updateApps.isNotEmpty()) {
            item(key = "updateBanner") {
                val cs = MaterialTheme.colorScheme
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = cs.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${updateApps.size} Güncelleme Hazır",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimaryContainer
                            )
                            Text(
                                text = updateApps.joinToString { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = vm::updateAllApps,
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text("Tümünü Güncelle", maxLines = 1)
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.Apps,
                    title = "Liste boş",
                    subtitle = "Mağaza'dan bir Android APK indirip kurduğunda burada görünecek."
                )
            }
        } else {
            itemsIndexed(filtered, key = { _, app -> "my-${app.id}" }) { index, app ->
                MyAppRow(
                    vm = vm,
                    app = app,
                    index = index,
                    count = filtered.size,
                    dlState = downloads[app.id] ?: DownloadState.Idle,
                    includePrereleases = settings.includePrereleases,
                    modifier = Modifier.reveal(index, enabled = !settings.reduceMotion)
                )
            }
        }
    }
}

@Composable
private fun MyAppRow(
    vm: MainViewModel,
    app: StoreApp,
    index: Int,
    count: Int,
    dlState: DownloadState,
    includePrereleases: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val installed = vm.resolvedInstalledFor(app)
    val hasUpdate = vm.hasUpdateFor(app)
    val latest = app.latestRelease(includePrereleases)
    val readyFile = vm.readyApkFileFor(app, latest)
    val bestApk = vm.bestApkFor(app, latest)

    val badge = when {
        readyFile != null -> IconStatusBadge.READY_APK
        hasUpdate -> IconStatusBadge.UPDATE
        installed != null -> IconStatusBadge.INSTALLED
        else -> IconStatusBadge.NONE
    }

    val shape = segmentedCardShape(index, count)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 1.dp)
            .springClick(shape) { vm.openApp(app) },
        shape = shape,
        color = cs.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIcon(
                    app = app,
                    size = 50.dp,
                    downloadState = dlState,
                    badge = badge
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when {
                        dlState is DownloadState.Downloading -> "İndiriliyor %${(dlState.progress * 100).toInt()}"
                        hasUpdate -> "${installed?.versionName} → ${latest?.tagName}"
                        readyFile != null -> "APK İndirildi · Kuruluma hazır"
                        installed != null -> "Kurulu · ${installed.versionName}"
                        else -> latest?.tagName ?: "Release yok"
                    }
                    val subColor = when {
                        dlState is DownloadState.Downloading -> cs.primary
                        hasUpdate -> CautionAmber
                        installed != null -> SafeGreen
                        else -> cs.onSurfaceVariant
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when {
                    dlState is DownloadState.Downloading -> {
                        FilledTonalIconButton(
                            onClick = { vm.cancelDownload(app.id) },
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "İptal")
                        }
                    }
                    readyFile != null -> {
                        FilledTonalButton(
                            onClick = { vm.installApkFile(readyFile) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.InstallMobile, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Yükle")
                        }
                    }
                    hasUpdate && bestApk != null -> {
                        FilledTonalButton(
                            onClick = { vm.downloadApk(app, latest, bestApk, installAfter = true) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text("Güncelle")
                        }
                    }
                    installed != null -> {
                        FilledTonalButton(
                            onClick = { vm.launchApp(app) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Launch, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Aç")
                        }
                    }
                    bestApk != null -> {
                        FilledTonalButton(
                            onClick = { vm.downloadApk(app, latest, bestApk, installAfter = true) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Icon(Icons.Rounded.Download, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("İndir")
                        }
                    }
                }
            }

            if (dlState is DownloadState.Downloading) {
                val p by animateFloatAsState(
                    targetValue = dlState.progress,
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    label = "myAppDl"
                )
                Spacer(Modifier.height(10.dp))
                LinearWavyProgressIndicator(
                    progress = { p },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
