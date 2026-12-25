@file:OptIn(ExperimentalTextApi::class)

package app.khafi.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import app.khafi.R
import app.khafi.data.Material
import app.khafi.data.ThemeMode

private fun instrument(weight: Int, width: Float) = Font(
    R.font.instrument_sans,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.width(width)),
)

private fun kufi(weight: Int) = Font(
    R.font.reem_kufi,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

private val Instrument = FontFamily(instrument(400, 100f), instrument(600, 100f))
private val InstrumentNarrow = FontFamily(instrument(600, 75f), instrument(700, 75f))
private val Kufi = FontFamily(kufi(400), kufi(600))

@Immutable
data class Type(
    val number: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val arabic: TextStyle,
)

private val words = Type(
    number = TextStyle(fontFamily = InstrumentNarrow, fontWeight = FontWeight(700), fontSize = 188.sp, lineHeight = 0.96.em, letterSpacing = (-0.04).em),
    title = TextStyle(fontFamily = InstrumentNarrow, fontWeight = FontWeight(700), fontSize = 44.sp, lineHeight = 44.sp, letterSpacing = (-0.02).em),
    heading = TextStyle(fontFamily = Instrument, fontWeight = FontWeight(600), fontSize = 18.sp, lineHeight = 24.sp),
    body = TextStyle(fontFamily = Instrument, fontWeight = FontWeight(400), fontSize = 16.sp, lineHeight = 23.sp),
    label = TextStyle(fontFamily = Instrument, fontWeight = FontWeight(400), fontSize = 14.sp, lineHeight = 19.sp),
    arabic = TextStyle(fontFamily = Kufi, fontSize = 34.sp, lineHeight = 60.sp, textDirection = TextDirection.Rtl),
)

private val LocalPalette = compositionLocalOf<Palette> { error("No palette") }

object Khafi {
    val colors: Palette @Composable @ReadOnlyComposable get() = LocalPalette.current
    val type: Type get() = words
    val card = RoundedCornerShape(20.dp)
    val control = RoundedCornerShape(percent = 50)
}

@Composable
fun ThemeMode.isDark() = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
fun KhafiTheme(material: Material, dark: Boolean, content: @Composable () -> Unit) {
    val target = remember(material, dark) { beadPalette(material, dark) }
    ProvidePalette(target.animated(), content)
}

@Composable
fun ProvidePalette(palette: Palette, content: @Composable () -> Unit) {
    val scheme = (if (palette.dark) darkColorScheme() else lightColorScheme()).copy(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        background = palette.ground,
        onBackground = palette.ink,
        surface = palette.ground,
        onSurface = palette.ink,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.mute,
        surfaceContainerLow = palette.surface,
        outline = palette.line,
    )
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalPalette provides palette, content = content)
    }
}

@Composable
private fun Palette.animated(): Palette {
    @Composable
    fun Color.shift(name: String): Color {
        val color by animateColorAsState(this, spring(dampingRatio = 1f, stiffness = 160f), label = name)
        return color
    }
    return copy(
        ground = ground.shift("ground"),
        surface = surface.shift("surface"),
        ink = ink.shift("ink"),
        mute = mute.shift("mute"),
        line = line.shift("line"),
        accent = accent.shift("accent"),
        onAccent = onAccent.shift("onAccent"),
        accentInk = accentInk.shift("accentInk"),
    )
}
