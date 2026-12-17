package com.mergen.store.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Tonal palette definition supporting Light, Dark, Dusk, and OLED surface modes
 * modeled after Orion-Store's Material 3 Expressive color system.
 */
data class StorePalette(
    val id: String,
    val label: String,
    val swatch: Color,
    val light: ColorScheme,
    val dark: ColorScheme,
    val dusk: ColorScheme = dark.toDusk(),
    val oled: ColorScheme = dark.toOled()
) {
    fun scheme(mode: String): ColorScheme = when (mode) {
        "light" -> light
        "dusk" -> dusk
        "oled" -> oled
        else -> dark
    }
}

private fun ColorScheme.toOled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0C0C10),
    surfaceContainer = Color(0xFF121218),
    surfaceContainerHigh = Color(0xFF1A1A22),
    surfaceContainerHighest = Color(0xFF22222C),
    surfaceVariant = Color(0xFF22222C),
    surfaceBright = Color(0xFF2C2C38)
)

private fun ColorScheme.toDusk(): ColorScheme {
    fun lift(c: Color, k: Float) = lerp(c, onSurface, k)
    return copy(
        background = lift(surface, 0.08f),
        surface = lift(surface, 0.08f),
        surfaceDim = lift(surface, 0.08f),
        surfaceContainerLowest = lift(surfaceContainerLowest, 0.06f),
        surfaceContainerLow = lift(surfaceContainerLow, 0.09f),
        surfaceContainer = lift(surfaceContainer, 0.10f),
        surfaceContainerHigh = lift(surfaceContainerHigh, 0.12f),
        surfaceContainerHighest = lift(surfaceContainerHighest, 0.14f),
        surfaceVariant = lift(surfaceVariant, 0.14f),
        surfaceBright = lift(surfaceBright, 0.14f)
    )
}

private val MergenLight = lightColorScheme(
    primary = Color(0xFF4C4ECD),
    onPrimary = Color(0xFFFBF7FF),
    primaryContainer = Color(0xFF7478F8),
    onPrimaryContainer = Color(0xFF000000),
    inversePrimary = Color(0xFF8083FF),
    secondary = Color(0xFF5C5D78),
    onSecondary = Color(0xFFFBF7FF),
    secondaryContainer = Color(0xFFE1E0FF),
    onSecondaryContainer = Color(0xFF4F4F6A),
    tertiary = Color(0xFF456900),
    onTertiary = Color(0xFFEFFFD1),
    tertiaryContainer = Color(0xFFCCFE82),
    onTertiaryContainer = Color(0xFF406200),
    background = Color(0xFFFCF8FE),
    onBackground = Color(0xFF32323B),
    surface = Color(0xFFFCF8FE),
    onSurface = Color(0xFF32323B),
    surfaceVariant = Color(0xFFE4E1ED),
    onSurfaceVariant = Color(0xFF5F5E68),
    surfaceTint = Color(0xFF4C4ECD),
    inverseSurface = Color(0xFF0E0E12),
    inverseOnSurface = Color(0xFF9E9CA2),
    error = Color(0xFFA8364B),
    onError = Color(0xFFFFF7F7),
    errorContainer = Color(0xFFF97386),
    onErrorContainer = Color(0xFF6E0523),
    outline = Color(0xFF7B7984),
    outlineVariant = Color(0xFFB3B0BC),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFCF8FE),
    surfaceContainer = Color(0xFFF0ECF6),
    surfaceContainerHigh = Color(0xFFEAE7F1),
    surfaceContainerHighest = Color(0xFFE4E1ED),
    surfaceContainerLow = Color(0xFFF6F2FB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDBD8E4)
)

private val MergenDark = darkColorScheme(
    primary = Color(0xFFC0C1FF),
    onPrimary = Color(0xFF2A29AD),
    primaryContainer = Color(0xFF3F40C0),
    onPrimaryContainer = Color(0xFFE2E0FF),
    inversePrimary = Color(0xFF4C4ECD),
    secondary = Color(0xFFC5C4E3),
    onSecondary = Color(0xFF3D3E58),
    secondaryContainer = Color(0xFF393953),
    onSecondaryContainer = Color(0xFFBDBCDC),
    tertiary = Color(0xFFF1FFD4),
    onTertiary = Color(0xFF456900),
    tertiaryContainer = Color(0xFFCAFB80),
    onTertiaryContainer = Color(0xFF3F6000),
    background = Color(0xFF0E0E12),
    onBackground = Color(0xFFE7E4F0),
    surface = Color(0xFF0E0E12),
    onSurface = Color(0xFFE7E4F0),
    surfaceVariant = Color(0xFF25252E),
    onSurfaceVariant = Color(0xFFACAAB5),
    surfaceTint = Color(0xFFC0C1FF),
    inverseSurface = Color(0xFFFCF8FE),
    inverseOnSurface = Color(0xFF55545A),
    error = Color(0xFFF97386),
    onError = Color(0xFF490013),
    errorContainer = Color(0xFF871C34),
    onErrorContainer = Color(0xFFFF97A3),
    outline = Color(0xFF76747F),
    outlineVariant = Color(0xFF484750),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2C2B34),
    surfaceContainer = Color(0xFF191920),
    surfaceContainerHigh = Color(0xFF1F1F26),
    surfaceContainerHighest = Color(0xFF25252E),
    surfaceContainerLow = Color(0xFF131318),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceDim = Color(0xFF0E0E12)
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF006684),
    onPrimary = Color(0xFFF3FBFF),
    primaryContainer = Color(0xFF5DCFFF),
    onPrimaryContainer = Color(0xFF002D3C),
    secondary = Color(0xFF4D616A),
    onSecondary = Color(0xFFF3FBFF),
    secondaryContainer = Color(0xFFD0E6F0),
    onSecondaryContainer = Color(0xFF3D5059),
    tertiary = Color(0xFF635886),
    onTertiary = Color(0xFFFDF8FF),
    tertiaryContainer = Color(0xFFE7DEFF),
    onTertiaryContainer = Color(0xFF4A406C),
    background = Color(0xFFF7FAFC),
    onBackground = Color(0xFF1A2226),
    surface = Color(0xFFF7FAFC),
    onSurface = Color(0xFF1A2226),
    surfaceContainer = Color(0xFFE9F0F4),
    surfaceContainerHigh = Color(0xFFE2EAEE),
    surfaceContainerHighest = Color(0xFFDCE4E9)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF7AD8FF),
    onPrimary = Color(0xFF003547),
    primaryContainer = Color(0xFF004E66),
    onPrimaryContainer = Color(0xFFC3EEFF),
    secondary = Color(0xFFB5CAD4),
    onSecondary = Color(0xFF20333B),
    secondaryContainer = Color(0xFF364952),
    onSecondaryContainer = Color(0xFFD0E6F0),
    tertiary = Color(0xFFCDC0F4),
    onTertiary = Color(0xFF352A54),
    tertiaryContainer = Color(0xFF4C416D),
    onTertiaryContainer = Color(0xFFE7DEFF),
    background = Color(0xFF0A1014),
    onBackground = Color(0xFFE1EAEF),
    surface = Color(0xFF0A1014),
    onSurface = Color(0xFFE1EAEF),
    surfaceContainer = Color(0xFF141C21),
    surfaceContainerHigh = Color(0xFF1B242A),
    surfaceContainerHighest = Color(0xFF242E35)
)

private val ForestLight = lightColorScheme(
    primary = Color(0xFF2B6A37),
    onPrimary = Color(0xFFF4FFF5),
    primaryContainer = Color(0xFFADF2B0),
    onPrimaryContainer = Color(0xFF053810),
    secondary = Color(0xFF516351),
    onSecondary = Color(0xFFF4FFF5),
    secondaryContainer = Color(0xFFD4E8D2),
    onSecondaryContainer = Color(0xFF3A4B3A),
    tertiary = Color(0xFF39656E),
    onTertiary = Color(0xFFF3FCFF),
    tertiaryContainer = Color(0xFFBCEBF5),
    onTertiaryContainer = Color(0xFF1E4B54),
    background = Color(0xFFF6FBF5),
    onBackground = Color(0xFF19211A),
    surface = Color(0xFFF6FBF5),
    onSurface = Color(0xFF19211A),
    surfaceContainer = Color(0xFFEAF1E9),
    surfaceContainerHigh = Color(0xFFE3EBE2),
    surfaceContainerHighest = Color(0xFFDCE5DB)
)

private val ForestDark = darkColorScheme(
    primary = Color(0xFF91D596),
    onPrimary = Color(0xFF0A3914),
    primaryContainer = Color(0xFF1A5224),
    onPrimaryContainer = Color(0xFFADF2B0),
    secondary = Color(0xFFB8CCB7),
    onSecondary = Color(0xFF243424),
    secondaryContainer = Color(0xFF3A4B3A),
    onSecondaryContainer = Color(0xFFD4E8D2),
    tertiary = Color(0xFFA0CFD8),
    onTertiary = Color(0xFF08363E),
    tertiaryContainer = Color(0xFF204D55),
    onTertiaryContainer = Color(0xFFBCEBF5),
    background = Color(0xFF0B110C),
    onBackground = Color(0xFFE1ECE1),
    surface = Color(0xFF0B110C),
    onSurface = Color(0xFFE1ECE1),
    surfaceContainer = Color(0xFF151E16),
    surfaceContainerHigh = Color(0xFF1C261D),
    surfaceContainerHighest = Color(0xFF243025)
)

private val RoseLight = lightColorScheme(
    primary = Color(0xFFAC2B59),
    onPrimary = Color(0xFFFFF7F8),
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF400018),
    secondary = Color(0xFF74565E),
    onSecondary = Color(0xFFFFF7F8),
    secondaryContainer = Color(0xFFFFD9E2),
    onSecondaryContainer = Color(0xFF5A3F47),
    tertiary = Color(0xFF7B5733),
    onTertiary = Color(0xFFFFF8F4),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF4A2E11),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF261A1E),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF261A1E),
    surfaceContainer = Color(0xFFF9ECEF),
    surfaceContainerHigh = Color(0xFFF3E4E8),
    surfaceContainerHighest = Color(0xFFEDDDE1)
)

private val RoseDark = darkColorScheme(
    primary = Color(0xFFFFB1C4),
    onPrimary = Color(0xFF66002A),
    primaryContainer = Color(0xFF8B1442),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = Color(0xFFE3BDC6),
    onSecondary = Color(0xFF422931),
    secondaryContainer = Color(0xFF5A3F47),
    onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = Color(0xFFEFBD92),
    onTertiary = Color(0xFF472909),
    tertiaryContainer = Color(0xFF613F1E),
    onTertiaryContainer = Color(0xFFFFDCBE),
    background = Color(0xFF130B0E),
    onBackground = Color(0xFFF4E0E5),
    surface = Color(0xFF130B0E),
    onSurface = Color(0xFFF4E0E5),
    surfaceContainer = Color(0xFF1F1418),
    surfaceContainerHigh = Color(0xFF281A1F),
    surfaceContainerHighest = Color(0xFF322227)
)

private val CyberLight = lightColorScheme(
    primary = Color(0xFF6F43C0),
    onPrimary = Color(0xFFFCF8FF),
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF25005A),
    secondary = Color(0xFF00696E),
    onSecondary = Color(0xFFF2FEFF),
    secondaryContainer = Color(0xFF9DF0F6),
    onSecondaryContainer = Color(0xFF00373A),
    tertiary = Color(0xFF8C4A00),
    onTertiary = Color(0xFFFFF8F4),
    tertiaryContainer = Color(0xFFFFDCC2),
    onTertiaryContainer = Color(0xFF492200),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1D1A24),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1D1A24),
    surfaceContainer = Color(0xFFF0EBF8),
    surfaceContainerHigh = Color(0xFFE9E3F2),
    surfaceContainerHighest = Color(0xFFE2DBEC)
)

private val CyberDark = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF3E0F8D),
    primaryContainer = Color(0xFF5629A6),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFF6EEBF2),
    onSecondary = Color(0xFF00373A),
    secondaryContainer = Color(0xFF004F53),
    onSecondaryContainer = Color(0xFF9DF0F6),
    tertiary = Color(0xFFFFB77C),
    onTertiary = Color(0xFF4B2500),
    tertiaryContainer = Color(0xFF6A3700),
    onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF0D0A14),
    onBackground = Color(0xFFEAE3F5),
    surface = Color(0xFF0D0A14),
    onSurface = Color(0xFFEAE3F5),
    surfaceContainer = Color(0xFF171322),
    surfaceContainerHigh = Color(0xFF1E192D),
    surfaceContainerHighest = Color(0xFF262038)
)

private val MonoLight = lightColorScheme(
    primary = Color(0xFF1C1C22),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E2EA),
    onPrimaryContainer = Color(0xFF141418),
    secondary = Color(0xFF52525C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAEAF0),
    onSecondaryContainer = Color(0xFF2B2B33),
    tertiary = Color(0xFF3F3F48),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDADAE4),
    onTertiaryContainer = Color(0xFF1F1F26),
    background = Color(0xFFFAFAFC),
    onBackground = Color(0xFF16161B),
    surface = Color(0xFFFAFAFC),
    onSurface = Color(0xFF16161B),
    surfaceContainer = Color(0xFFEEEEF3),
    surfaceContainerHigh = Color(0xFFE6E6EC),
    surfaceContainerHighest = Color(0xFFDEDEE6)
)

private val MonoDark = darkColorScheme(
    primary = Color(0xFFF0F0F5),
    onPrimary = Color(0xFF16161B),
    primaryContainer = Color(0xFF34343E),
    onPrimaryContainer = Color(0xFFF4F4F9),
    secondary = Color(0xFFC2C2CE),
    onSecondary = Color(0xFF26262E),
    secondaryContainer = Color(0xFF2C2C36),
    onSecondaryContainer = Color(0xFFE2E2EC),
    tertiary = Color(0xFFD6D6E2),
    onTertiary = Color(0xFF22222A),
    tertiaryContainer = Color(0xFF383844),
    onTertiaryContainer = Color(0xFFEEEEF6),
    background = Color(0xFF0B0B0E),
    onBackground = Color(0xFFECECF2),
    surface = Color(0xFF0B0B0E),
    onSurface = Color(0xFFECECF2),
    surfaceContainer = Color(0xFF15151A),
    surfaceContainerHigh = Color(0xFF1D1D24),
    surfaceContainerHighest = Color(0xFF26262F)
)

val STORE_PALETTES = listOf(
    StorePalette("mergen", "Mergen", Color(0xFF7478F8), MergenLight, MergenDark),
    StorePalette("ocean", "Okyanus", Color(0xFF0284C7), OceanLight, OceanDark),
    StorePalette("forest", "Orman", Color(0xFF2B6A37), ForestLight, ForestDark),
    StorePalette("rose", "Gül", Color(0xFFAC2B59), RoseLight, RoseDark),
    StorePalette("cyber", "Siber", Color(0xFF6F43C0), CyberLight, CyberDark),
    StorePalette("mono", "Mono", Color(0xFF52525C), MonoLight, MonoDark)
)

fun paletteById(id: String): StorePalette =
    STORE_PALETTES.firstOrNull { it.id == id } ?: STORE_PALETTES.first()
