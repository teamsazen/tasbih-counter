package app.khafi.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import app.khafi.data.Material

@Immutable
data class Palette(
    val dark: Boolean,
    val ground: Color,
    val surface: Color,
    val raised: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    /** Fill for the main action and for progress. */
    val accent: Color,
    val onAccent: Color,
    /** The accent when it has to be read as text. */
    val accentInk: Color,
)

fun lerp(a: Palette, b: Palette, t: Float) = Palette(
    dark = if (t < 0.5f) a.dark else b.dark,
    ground = lerp(a.ground, b.ground, t),
    surface = lerp(a.surface, b.surface, t),
    raised = lerp(a.raised, b.raised, t),
    ink = lerp(a.ink, b.ink, t),
    mute = lerp(a.mute, b.mute, t),
    line = lerp(a.line, b.line, t),
    accent = lerp(a.accent, b.accent, t),
    onAccent = lerp(a.onAccent, b.onAccent, t),
    accentInk = lerp(a.accentInk, b.accentInk, t),
)

/** Ring keeps the evergreen and brass from the original idea. */
fun ringPalette(dark: Boolean) = if (dark) {
    Palette(
        dark = true,
        ground = Color(0xFF0F2A27),
        surface = Color(0xFF173A35),
        raised = Color(0xFF1F4842),
        ink = Color(0xFFEEF4EF),
        mute = Color(0xFFA9C2B9),
        line = Color(0xFF2E564E),
        accent = Color(0xFFD9B25C),
        onAccent = Color(0xFF0F2A27),
        accentInk = Color(0xFFE3C27A),
    )
} else {
    Palette(
        dark = false,
        ground = Color(0xFFF1F5F1),
        surface = Color(0xFFFFFFFF),
        raised = Color(0xFFFFFFFF),
        ink = Color(0xFF0F2A27),
        mute = Color(0xFF55706A),
        line = Color(0xFFD9E4DD),
        accent = Color(0xFFD9B25C),
        onAccent = Color(0xFF0F2A27),
        accentInk = Color(0xFF7A5A12),
    )
}

/** Soft tints that tell dhikr apart in Ring. */
fun Material.tint(dark: Boolean): Color = when (this) {
    Material.Jade -> if (dark) Color(0xFF1E4B3C) else Color(0xFFDCEFE2)
    Material.Amber -> if (dark) Color(0xFF4A3A1B) else Color(0xFFFBEBC8)
    Material.Carnelian -> if (dark) Color(0xFF4C2B26) else Color(0xFFFADFD6)
    Material.Turquoise -> if (dark) Color(0xFF15484C) else Color(0xFFD3EEEE)
    Material.Olive -> if (dark) Color(0xFF41392A) else Color(0xFFEEE6D4)
    Material.Onyx -> if (dark) Color(0xFF2B3436) else Color(0xFFE4E7E8)
    Material.Rose -> if (dark) Color(0xFF4A2C38) else Color(0xFFFBE1E8)
    Material.Lapis -> if (dark) Color(0xFF25355F) else Color(0xFFDDE5FA)
}

/** Strand has no palette of its own. The whole screen takes the colour of the beads. */
fun strandPalette(material: Material, dark: Boolean): Palette {
    val bead = material.bead
    val field: Color
    val deep: Color
    when (material) {
        Material.Jade -> { field = Color(0xFFC4E3CC); deep = Color(0xFF0A2417) }
        Material.Amber -> { field = Color(0xFFF9CF79); deep = Color(0xFF2A1503) }
        Material.Carnelian -> { field = Color(0xFFF6C3B1); deep = Color(0xFF2C0B07) }
        Material.Turquoise -> { field = Color(0xFFAEE0DE); deep = Color(0xFF052528) }
        Material.Olive -> { field = Color(0xFFE2D3B2); deep = Color(0xFF211508) }
        Material.Onyx -> { field = Color(0xFFD3D4D8); deep = Color(0xFF131316) }
        Material.Rose -> { field = Color(0xFFF7CAD5); deep = Color(0xFF2A0E17) }
        Material.Lapis -> { field = Color(0xFFB9CAF4); deep = Color(0xFF0A1130) }
    }
    return if (dark) {
        val glow = lerp(field, Color.White, 0.25f)
        // Dark beads can't light a dark surface on their own.
        val lift = lerp(bead, field, 0.3f)
        Palette(
            dark = true,
            ground = deep,
            surface = lerp(deep, lift, 0.16f),
            raised = lerp(deep, lift, 0.28f),
            ink = glow,
            mute = lerp(glow, deep, 0.32f),
            line = lerp(deep, field, 0.18f),
            accent = field,
            onAccent = deep,
            accentInk = field,
        )
    } else {
        Palette(
            dark = false,
            ground = field,
            surface = lerp(field, Color.White, 0.42f),
            raised = lerp(field, Color.White, 0.7f),
            ink = deep,
            mute = lerp(deep, field, 0.28f),
            line = lerp(field, deep, 0.14f),
            accent = deep,
            onAccent = lerp(field, Color.White, 0.5f),
            accentInk = deep,
        )
    }
}

/** The base colour of the bead itself. */
val Material.bead: Color
    get() = when (this) {
        Material.Jade -> Color(0xFF2F8F63)
        Material.Amber -> Color(0xFFD06A08)
        Material.Carnelian -> Color(0xFFB62C16)
        Material.Turquoise -> Color(0xFF16A0A1)
        Material.Olive -> Color(0xFF9C6B35)
        Material.Onyx -> Color(0xFF1E1E24)
        Material.Rose -> Color(0xFFDD7C96)
        Material.Lapis -> Color(0xFF2443B4)
    }
