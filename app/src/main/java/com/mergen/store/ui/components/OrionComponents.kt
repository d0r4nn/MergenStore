package com.mergen.store.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.decode.DataSource
import com.mergen.store.data.DownloadState
import com.mergen.store.data.StoreApp
import com.mergen.store.ui.theme.CautionAmber
import com.mergen.store.ui.theme.SafeGreen
import com.mergen.store.ui.theme.isLightSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

val PillShape = CircleShape

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching { Color(android.graphics.Color.parseColor(hex.trim())) }.getOrDefault(fallback)
}

/**
 * Generates an Orion-style tonal container/onContainer pair from a seed color.
 */
fun tonalPair(seed: Color, isLight: Boolean): Pair<Color, Color> {
    return if (isLight) {
        val bg = seed.copy(alpha = 0.16f)
        val fg = Color(
            red = (seed.red * 0.45f).coerceIn(0f, 1f),
            green = (seed.green * 0.45f).coerceIn(0f, 1f),
            blue = (seed.blue * 0.45f).coerceIn(0f, 1f)
        )
        bg to fg
    } else {
        val bg = Color(
            red = (seed.red * 0.30f + 0.08f).coerceIn(0f, 1f),
            green = (seed.green * 0.30f + 0.08f).coerceIn(0f, 1f),
            blue = (seed.blue * 0.30f + 0.08f).coerceIn(0f, 1f)
        )
        val fg = Color(
            red = (seed.red * 0.45f + 0.55f).coerceIn(0f, 1f),
            green = (seed.green * 0.45f + 0.55f).coerceIn(0f, 1f),
            blue = (seed.blue * 0.45f + 0.55f).coerceIn(0f, 1f)
        )
        bg to fg
    }
}

/**
 * Orion-Store press-squash spring click modifier.
 */
fun Modifier.springClick(
    shape: Shape = RoundedCornerShape(20.dp),
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "springScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .clickable(
            interactionSource = src,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Icon mapped to each Turkish store category.
 */
fun categoryIcon(category: String): ImageVector = when (category) {
    "Medya" -> Icons.Rounded.PlayCircle
    "Güvenlik" -> Icons.Rounded.Security
    "Eğitim" -> Icons.Rounded.School
    "Yama & Modül" -> Icons.Rounded.Extension
    "Araçlar" -> Icons.Rounded.Terminal
    else -> Icons.Rounded.Apps
}

enum class IconStatusBadge {
    NONE,
    INSTALLED,
    UPDATE,
    READY_APK
}

/**
 * Icon-first artwork with Cookie9Sided monogram fallback, optional wavy download ring,
 * and corner status badge.
 */
@Composable
fun AppIcon(
    app: StoreApp,
    size: Dp,
    modifier: Modifier = Modifier,
    downloadState: DownloadState = DownloadState.Idle,
    badge: IconStatusBadge = IconStatusBadge.NONE
) {
    val cs = MaterialTheme.colorScheme
    val corner = (size * 0.26f).coerceIn(10.dp, 26.dp)
    val iconShape = RoundedCornerShape(corner)
    val accent = parseHexColor(app.accentColor, cs.primary)
    val isDownloading = downloadState is DownloadState.Downloading
    val progress = (downloadState as? DownloadState.Downloading)?.progress ?: 0f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        var failed by remember(app.iconUrl) { mutableStateOf(false) }
        val showUrl = !app.iconUrl.isNullOrBlank() && !failed

        if (showUrl) {
            AsyncImage(
                model = app.iconUrl,
                contentDescription = app.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(iconShape)
                    .background(cs.surfaceContainerHigh),
                contentScale = ContentScale.Crop,
                onError = { failed = true }
            )
        } else {
            val words = app.name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            val monogram = when {
                words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
                words.size == 1 -> words[0].take(1).uppercase()
                else -> "M"
            }
            val fallbackShapes = listOf(
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Sunny,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Flower,
                MaterialShapes.Gem
            )
            val poly = fallbackShapes[abs(app.id.hashCode()) % fallbackShapes.size].toShape()
            val (bgTone, fgTone) = tonalPair(accent, cs.isLightSurface)
            val brush = Brush.linearGradient(
                colors = listOf(
                    bgTone.copy(alpha = 0.95f),
                    accent.copy(alpha = if (cs.isLightSurface) 0.28f else 0.42f)
                )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush, poly),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = monogram,
                    style = when {
                        size >= 64.dp -> MaterialTheme.typography.headlineSmallEmphasized
                        size >= 44.dp -> MaterialTheme.typography.titleMediumEmphasized
                        else -> MaterialTheme.typography.labelLarge
                    },
                    color = fgTone,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (isDownloading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(iconShape)
                    .background(cs.surface.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                CircularWavyProgressIndicator(
                    progress = { progress.coerceIn(0.05f, 1f) },
                    modifier = Modifier.size(size * 0.68f)
                )
            }
        } else if (badge != IconStatusBadge.NONE) {
            val (bg, icon) = when (badge) {
                IconStatusBadge.INSTALLED -> SafeGreen to Icons.Rounded.Check
                IconStatusBadge.UPDATE -> CautionAmber to Icons.Rounded.ArrowUpward
                IconStatusBadge.READY_APK -> cs.primary to Icons.Rounded.Inventory2
                IconStatusBadge.NONE -> cs.primary to Icons.Rounded.Check
            }
            val badgeSize = (size * 0.34f).coerceIn(16.dp, 24.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(cs.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(badgeSize * 0.65f),
                    tint = Color.White
                )
            }
        }
    }
}

private val shotAspectCache = mutableStateMapOf<String, Float>()

/**
 * Screenshot card preserving the image's natural aspect ratio with rounded corners
 * and smooth spring settle once loaded.
 */
@Composable
fun ShotCard(
    url: String,
    maxW: Dp,
    maxH: Dp,
    modifier: Modifier = Modifier,
    portraitHint: Boolean = true,
    corner: Dp = 20.dp,
    onClick: (() -> Unit)? = null
) {
    var failed by remember(url) { mutableStateOf(false) }
    if (failed) return

    val cached = shotAspectCache[url]
    val ratioAnim = remember(url) { Animatable(cached ?: if (portraitHint) 9f / 19.5f else 16f / 9f) }
    var loaded by remember(url) { mutableStateOf(cached != null) }
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val scope = rememberCoroutineScope()

    val r = ratioAnim.value.coerceIn(0.38f, 2.2f)
    val w = if (r < maxW / maxH) maxH * r else maxW
    val h = (w / r).coerceAtMost(maxH)
    val shape = RoundedCornerShape(corner)
    val skeletonAlpha by animateFloatAsState(
        targetValue = if (loaded) 0f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "shotSkeleton"
    )
    val bg = MaterialTheme.colorScheme.surfaceContainerHigh

    val clickMod = if (onClick != null) Modifier.springClick(shape, onClick = onClick) else Modifier.clip(shape)

    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier
            .size(w, h)
            .then(clickMod)
            .drawBehind {
                if (skeletonAlpha > 0f) drawRect(bg.copy(alpha = skeletonAlpha))
            },
        contentScale = ContentScale.Crop,
        onError = { failed = true },
        onSuccess = { result ->
            val img = result.result.image
            val actual = (img.width.toFloat() / img.height.coerceAtLeast(1)).coerceIn(0.38f, 2.2f)
            shotAspectCache[url] = actual
            loaded = true
            if (abs(ratioAnim.targetValue - actual) > 0.02f) {
                scope.launch {
                    if (result.result.dataSource == DataSource.MEMORY_CACHE) {
                        ratioAnim.snapTo(actual)
                    } else {
                        ratioAnim.animateTo(actual, spec)
                    }
                }
            }
        }
    )
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onMore: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onMore != null) {
            IconButton(onClick = onMore) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Tümünü Gör",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun ExpressiveTag(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(cs.secondaryContainer, MaterialShapes.Cookie9Sided.toShape()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = cs.onSecondaryContainer
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = cs.onSurface
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }
    }
}

/**
 * Clean Compose Markdown renderer for GitHub release notes (headings, bullets, bold, inline code).
 */
@Composable
fun SimpleMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val lines = remember(markdown) { markdown.replace("\r\n", "\n").lines() }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.isEmpty() -> Spacer(Modifier.height(2.dp))
                trimmed.startsWith("### ") -> {
                    Text(
                        text = trimmed.removePrefix("### ").trim(),
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = cs.primary
                    )
                }
                trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val text = trimmed.trimStart('#').trim()
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = cs.onSurface
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("•", color = cs.primary, fontWeight = FontWeight.Bold)
                        Text(
                            text = formatInlineMarkdown(trimmed.drop(2).trim(), cs.surfaceContainerHighest),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    Text(
                        text = formatInlineMarkdown(trimmed, cs.surfaceContainerHighest),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatInlineMarkdown(input: String, codeBg: Color) = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(input[i]); i++
                }
            }
            input[i] == '`' -> {
                val end = input.indexOf('`', i + 1)
                if (end > i + 1) {
                    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg)) {
                        append(" ${input.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append(input[i]); i++
                }
            }
            else -> {
                append(input[i]); i++
            }
        }
    }
}

/**
 * Helper for segmented card shape matching Orion-Store's 24dp outer / 6dp inner corner rhythm.
 */
fun segmentedCardShape(index: Int, count: Int): RoundedCornerShape {
    val outer = 22.dp
    val inner = 6.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
        index == count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
        else -> RoundedCornerShape(inner)
    }
}

/**
 * GitHub developer profile avatar inside an expressive Material 3 Cookie9Sided frame.
 */
@Composable
fun DeveloperAvatarBadge(
    avatarUrl: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val frameShape = MaterialShapes.Cookie9Sided.toShape()
    var failed by remember(avatarUrl) { mutableStateOf(false) }

    val baseMod = modifier.size(size)
    val interactiveMod = if (onClick != null) baseMod.springClick(frameShape, onClick = onClick) else baseMod

    Box(
        modifier = interactiveMod
            .background(
                Brush.linearGradient(
                    colors = listOf(cs.primary, cs.tertiary)
                ),
                frameShape
            )
            .padding(2.5.dp)
            .background(cs.surface, frameShape)
            .padding(1.5.dp)
            .clip(frameShape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl.isNotBlank() && !failed) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = "d0r4nn GitHub Profili",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { failed = true }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "D",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    fontWeight = FontWeight.ExtraBold,
                    color = cs.onPrimaryContainer
                )
            }
        }
    }
}

/**
 * Staggered spring entrance reveal for cards and rows.
 */
fun Modifier.reveal(index: Int, enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val progress = remember { Animatable(0f) }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 8) * 35L)
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(1f, spatialSpec)
    }
    val v = progress.value
    graphicsLayer {
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * 18.dp.toPx()
        val s = 0.97f + 0.03f * v
        scaleX = s
        scaleY = s
    }
}

/**
 * Pulsing Material 3 Expressive loading skeleton matching Hero + Swimlane + Segmented list.
 */
@Composable
fun StoreSkeleton(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val tone = cs.surfaceContainerHigh.copy(alpha = pulse)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(tone)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(4) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(tone)
                    )
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(10.dp)
                            .clip(PillShape)
                            .background(tone)
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(segmentedCardShape(idx, 3))
                        .background(tone)
                )
            }
        }
    }
}

/**
 * Floating scroll-to-top button that lifts above the floating pill dock.
 */
@Composable
fun BoxScope.ScrollToTopFab(
    visible: Boolean,
    dockVisible: Boolean,
    onClick: () -> Unit
) {
    val bottomLift by animateDpAsState(
        targetValue = if (dockVisible) 92.dp else 18.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "fabLift"
    )
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 18.dp, bottom = bottomLift),
        enter = scaleIn(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeIn(),
        exit = scaleOut(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut()
    ) {
        SmallFloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Yukarı Çık"
            )
        }
    }
}
