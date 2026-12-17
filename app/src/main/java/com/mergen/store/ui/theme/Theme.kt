package com.mergen.store.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.mergen.store.data.StoreSettings

val SafeGreen = Color(0xFF10B981)
val CautionAmber = Color(0xFFF59E0B)

private object InstantMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

@Composable
fun MergenStoreTheme(
    settings: StoreSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val resolvedMode = when (settings.themeMode) {
        "system" -> if (systemDark) "dark" else "light"
        else -> settings.themeMode
    }

    val useDynamic = settings.materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = remember(resolvedMode, useDynamic, settings.paletteId) {
        if (!useDynamic) {
            paletteById(settings.paletteId).scheme(resolvedMode)
        } else {
            val base = if (resolvedMode == "light") {
                dynamicLightColorScheme(context)
            } else {
                dynamicDarkColorScheme(context)
            }
            when (resolvedMode) {
                "oled" -> base.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = lerp(Color.Black, base.surfaceContainerLow, 0.5f)
                )
                "dusk" -> base.copy(
                    background = lerp(base.surface, base.onSurface, 0.07f),
                    surface = lerp(base.surface, base.onSurface, 0.07f),
                    surfaceContainer = lerp(base.surfaceContainer, base.onSurface, 0.08f),
                    surfaceContainerHigh = lerp(base.surfaceContainerHigh, base.onSurface, 0.09f)
                )
                else -> base
            }
        }
    }

    val view = LocalView.current
    val isLight = colorScheme.isLightSurface
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = isLight
                    isAppearanceLightNavigationBars = isLight
                }
            }
        }
    }

    val motionScheme = remember(settings.reduceMotion) {
        if (settings.reduceMotion) InstantMotionScheme else MotionScheme.expressive()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = motionScheme,
        typography = Typography(),
        content = content
    )
}

val ColorScheme.isLightSurface: Boolean
    get() = (0.299f * background.red + 0.587f * background.green + 0.114f * background.blue) > 0.5f
