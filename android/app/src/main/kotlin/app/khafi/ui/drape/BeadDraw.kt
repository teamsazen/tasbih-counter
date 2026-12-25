package app.khafi.ui.drape

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize
import app.khafi.ui.theme.Palette

private val Brass = Color(0xFFC79A3E)
private val BrassLight = Color(0xFFF3DC9A)
private val BrassDark = Color(0xFF7D5A1B)

fun DrawScope.bead(
    set: BeadSet?,
    index: Int,
    center: Offset,
    diameter: Float,
    palette: Palette,
    alpha: Float = 1f,
) {
    if (set == null) {
        drawCircle(palette.bead, diameter / 2, center, alpha = alpha)
        return
    }
    val shade = if (palette.dark) Color.Black else palette.ink
    val spread = diameter * 1.35f
    image(set.shadow, center + Offset(diameter * 0.13f, diameter * 0.2f), Size(spread, spread), alpha * 0.42f, ColorFilter.tint(shade))
    image(set[index], center, Size(diameter, diameter), alpha, null)
}

/** The brass collar that marks the end of a set, so the eye can find it too. */
fun DrawScope.collar(center: Offset, width: Float, height: Float, alpha: Float = 1f) {
    val topLeft = Offset(center.x - width / 2, center.y - height / 2)
    val radius = androidx.compose.ui.geometry.CornerRadius(height / 2)
    drawRoundRect(BrassDark, topLeft + Offset(0f, height * 0.14f), Size(width, height), radius, alpha = alpha)
    drawRoundRect(Brass, topLeft, Size(width, height), radius, alpha = alpha)
    drawRoundRect(BrassLight, topLeft + Offset(width * 0.14f, height * 0.18f), Size(width * 0.4f, height * 0.24f), radius, alpha = alpha)
}

private fun DrawScope.image(
    image: androidx.compose.ui.graphics.ImageBitmap,
    center: Offset,
    size: Size,
    alpha: Float,
    filter: ColorFilter?,
) = withTransform({
    // Not rounded to whole pixels, which would make slow beads tremble.
    translate(center.x - size.width / 2, center.y - size.height / 2)
    scale(size.width / image.width, size.height / image.height, Offset.Zero)
}) {
    drawImage(
        image = image,
        dstSize = IntSize(image.width, image.height),
        alpha = alpha,
        colorFilter = filter,
        filterQuality = FilterQuality.Medium,
    )
}
