package com.mergen.store.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mergen.store.BuildConfig
import com.mergen.store.data.StoreLogic
import com.mergen.store.data.StoreRepository
import com.mergen.store.ui.components.DeveloperAvatarBadge
import com.mergen.store.ui.components.segmentedCardShape
import com.mergen.store.ui.components.springClick
import com.mergen.store.ui.theme.STORE_PALETTES
import com.mergen.store.ui.theme.SafeGreen

@Composable
fun SettingsScreen(vm: MainViewModel, contentPadding: PaddingValues) {
    val cs = MaterialTheme.colorScheme
    val settings by vm.settings.collectAsState()
    val profile by vm.developerProfile.collectAsState()
    val cacheBytes by vm.cacheSizeBytes.collectAsState()
    val canInstall = vm.tracker.canRequestPackageInstalls()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(
                    text = "Ayarlar",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Orion teması, akıcılık ve kurulum tercihleri",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Section: Görünüm & Tema
        item(key = "secAppearance") {
            SettingsSectionLabel("Görünüm & Tema")
        }
        item(key = "groupAppearance") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = segmentedCardShape(0, 6),
                    color = cs.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TonalCircleIcon(Icons.Rounded.DarkMode)
                            Column {
                                Text("Tema Modu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Sistem, Açık, Koyu, Dusk veya saf OLED siyahı", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                        val modes = listOf(
                            "system" to "Sistem",
                            "light" to "Açık",
                            "dark" to "Koyu",
                            "dusk" to "Dusk",
                            "oled" to "OLED"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(modes, key = { it.first }) { (id, label) ->
                                ToggleButton(
                                    checked = settings.themeMode == id,
                                    onCheckedChange = { vm.updateSettings { it.copy(themeMode = id) } },
                                    shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = segmentedCardShape(1, 6),
                    color = cs.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TonalCircleIcon(Icons.Rounded.ColorLens)
                            Column {
                                Text("Renk Paleti", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Orion Material 3 Expressive tonları", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(STORE_PALETTES, key = { it.id }) { palette ->
                                val selected = settings.paletteId == palette.id && !settings.materialYou
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .springClick(RoundedCornerShape(14.dp)) {
                                            vm.updateSettings { it.copy(paletteId = palette.id, materialYou = false) }
                                        }
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(palette.swatch)
                                            .then(
                                                if (selected) Modifier.border(3.dp, cs.onSurface, CircleShape)
                                                else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(palette.label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                SettingsToggleRow(
                    index = 2,
                    count = 6,
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Material You (Dinamik Renk)",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        "Duvar kağıdından renkleri otomatik al"
                    } else {
                        "Android 12 ve üzeri gerekir"
                    },
                    checked = settings.materialYou,
                    enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                    onCheckedChange = { checked ->
                        vm.updateSettings { it.copy(materialYou = checked) }
                    }
                )

                SettingsToggleRow(
                    index = 3,
                    count = 6,
                    icon = Icons.AutoMirrored.Rounded.ViewQuilt,
                    title = "Modern Orion Mağaza Düzeni",
                    subtitle = "Hero kartlar, ekran görüntüsü şeritleri ve kategori şekilleri",
                    checked = settings.storeLayout == "modern",
                    onCheckedChange = { modern ->
                        vm.updateSettings { it.copy(storeLayout = if (modern) "modern" else "classic") }
                    }
                )

                SettingsToggleRow(
                    index = 4,
                    count = 6,
                    icon = Icons.Rounded.Science,
                    title = "Ön Sürümleri (Pre-release) Göster",
                    subtitle = "Alpha, beta ve nightly GitHub yayınlarını dahil et",
                    checked = settings.includePrereleases,
                    onCheckedChange = { checked ->
                        vm.updateSettings { it.copy(includePrereleases = checked) }
                    }
                )

                SettingsToggleRow(
                    index = 5,
                    count = 6,
                    icon = Icons.Rounded.Animation,
                    title = "Akıcı Animasyonlar",
                    subtitle = "Material 3 Expressive yay fiziği ve kademeli geçişler",
                    checked = !settings.reduceMotion,
                    onCheckedChange = { smooth ->
                        vm.updateSettings { it.copy(reduceMotion = !smooth) }
                    }
                )
            }
        }

        // Section: Depolama & Kurulum
        item(key = "secStorage") {
            SettingsSectionLabel("Depolama & Kurulum")
        }
        item(key = "groupStorage") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SettingsRow(
                    index = 0,
                    count = 2,
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Bilinmeyen Uygulamaları Yükle İzni",
                    subtitle = if (canInstall) "İzin verildi · APK kurulumu hazır" else "İzin verilmedi · Ayarları açmak için dokun",
                    subtitleColor = if (canInstall) SafeGreen else cs.error,
                    onClick = { vm.tracker.openUnknownSourcesSettings() }
                )
                SettingsRow(
                    index = 1,
                    count = 2,
                    icon = Icons.Rounded.CleaningServices,
                    title = "İndirilen APK Önbelleğini Temizle",
                    subtitle = "Kullanılan alan: ${StoreLogic.formatBytes(cacheBytes)}",
                    onClick = { vm.clearApkCache() }
                )
            }
        }

        // Section: Hakkında
        item(key = "secAbout") {
            SettingsSectionLabel("Hakkında")
        }
        item(key = "groupAbout") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val devShape = segmentedCardShape(0, 2)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .springClick(devShape) { vm.openProfileSheet() },
                    shape = devShape,
                    color = cs.surfaceContainer
                ) {
                    ListItem(
                        leadingContent = {
                            DeveloperAvatarBadge(avatarUrl = profile.avatarUrl, size = 40.dp)
                        },
                        headlineContent = {
                            Text(
                                text = "Geliştirici @${StoreRepository.OFFICIAL_OWNER}",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "Tüm uygulamalar yalnızca resmi GitHub hesabından çekilir",
                                color = cs.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }

                SettingsRow(
                    index = 1,
                    count = 2,
                    icon = Icons.Rounded.Code,
                    title = "MergenStore v${BuildConfig.VERSION_NAME}",
                    subtitle = "Orion-Store Material 3 Expressive · github.com/d0r4nn/MergenStore",
                    onClick = { vm.tracker.openUrl("https://github.com/d0r4nn/MergenStore") }
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 2.dp)
    )
}

@Composable
private fun TonalCircleIcon(icon: ImageVector) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(cs.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = cs.onSecondaryContainer,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    val shape = segmentedCardShape(index, count)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .springClick(shape, onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        ListItem(
            leadingContent = { TonalCircleIcon(icon) },
            headlineContent = { Text(title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text(subtitle, color = subtitleColor, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val shape = segmentedCardShape(index, count)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .springClick(shape, enabled = enabled) { onCheckedChange(!checked) },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        ListItem(
            leadingContent = { TonalCircleIcon(icon) },
            headlineContent = { Text(title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text(subtitle, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}
