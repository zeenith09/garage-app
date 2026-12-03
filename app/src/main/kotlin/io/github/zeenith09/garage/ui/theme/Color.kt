package io.github.zeenith09.garage.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class GaragePalette { CERULEAN, NAVY, MONO }

@Immutable
data class GarageColors(
    val ink: Color,
    val muted: Color,
    val surface: Color,
    val surface2: Color,
    val card: Color,
    val line: Color,
    val header: Color,
    val headerInk: Color,
    val accent: Color,
    val accentInk: Color,
    val isDark: Boolean,
)

// Values mirror the design tokens in Redesign Garage App/src/index.css.
private val cerulean = GarageColors(
    ink = Color(0xFF0B2234), muted = Color(0xFF637784), surface = Color(0xFFF3F9FC),
    surface2 = Color(0xFFE4F1F7), card = Color(0xFFFFFFFF), line = Color(0xFFCDDFE8),
    header = Color(0xFF071A2C), headerInk = Color(0xFFF7FCFF), accent = Color(0xFF199FD5),
    accentInk = Color(0xFF061A27), isDark = false,
)

private val navy = GarageColors(
    ink = Color(0xFF112238), muted = Color(0xFF687383), surface = Color(0xFFF8F4E9),
    surface2 = Color(0xFFEEE7D8), card = Color(0xFFFFFDF7), line = Color(0xFFDED5C4),
    header = Color(0xFF112238), headerInk = Color(0xFFFBF5E8), accent = Color(0xFFA8792D),
    accentInk = Color(0xFF112238), isDark = false,
)

private val mono = GarageColors(
    ink = Color(0xFF111111), muted = Color(0xFF676767), surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF1F1EF), card = Color(0xFFE6E6E3), line = Color(0xFFD6D6D2),
    header = Color(0xFF111111), headerInk = Color(0xFFFFFFFF), accent = Color(0xFF111111),
    accentInk = Color(0xFFFFFFFF), isDark = false,
)

private val ceruleanDark = GarageColors(
    ink = Color(0xFFE8F6FC), muted = Color(0xFF91AAB7), surface = Color(0xFF081721),
    surface2 = Color(0xFF102837), card = Color(0xFF0C202D), line = Color(0xFF24404F),
    header = Color(0xFF030E16), headerInk = Color(0xFFF4FBFF), accent = Color(0xFF35B4E8),
    accentInk = Color(0xFF03151F), isDark = true,
)

private val navyDark = GarageColors(
    ink = Color(0xFFF4EAD6), muted = Color(0xFFA7ADBA), surface = Color(0xFF0E1928),
    surface2 = Color(0xFF17263A), card = Color(0xFF132033), line = Color(0xFF2D3C50),
    header = Color(0xFF091321), headerInk = Color(0xFFFBF5E8), accent = Color(0xFFD9C49A),
    accentInk = Color(0xFF112238), isDark = true,
)

private val monoDark = GarageColors(
    ink = Color(0xFFF7F7F5), muted = Color(0xFFA1A19D), surface = Color(0xFF101010),
    surface2 = Color(0xFF1C1C1B), card = Color(0xFF242423), line = Color(0xFF333331),
    header = Color(0xFF050505), headerInk = Color(0xFFFFFFFF), accent = Color(0xFFFFFFFF),
    accentInk = Color(0xFF111111), isDark = true,
)

fun garageColors(palette: GaragePalette, darkTheme: Boolean): GarageColors = when (palette) {
    GaragePalette.CERULEAN -> if (darkTheme) ceruleanDark else cerulean
    GaragePalette.NAVY -> if (darkTheme) navyDark else navy
    GaragePalette.MONO -> if (darkTheme) monoDark else mono
}

// Swatches shown in the palette picker, matching the design's paletteOptions.
val GaragePalette.swatches: List<Color>
    get() = when (this) {
        GaragePalette.CERULEAN -> listOf(Color(0xFF071A2C), Color(0xFF199FD5), Color(0xFFF3F9FC))
        GaragePalette.NAVY -> listOf(Color(0xFF112238), Color(0xFFA8792D), Color(0xFFF8F4E9))
        GaragePalette.MONO -> listOf(Color(0xFF111111), Color(0xFFFFFFFF), Color(0xFFE8E8E8))
    }

val LocalGarageColors = staticCompositionLocalOf { garageColors(GaragePalette.MONO, darkTheme = false) }
