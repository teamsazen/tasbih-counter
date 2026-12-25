package app.khafi.ui.parts

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** One small line set, all drawn with the same pen. */
object Icons {
    val Back = icon("back", "M15 5 L8 12 L15 19")
    val Down = icon("down", "M6 9.5 L12 15.5 L18 9.5")
    val Undo = icon("undo", "M8.5 5 L4.5 9 L8.5 13", "M4.5 9 H14 a5 5 0 0 1 0 10 H9")
    val Restart = icon("restart", "M19.5 12 a7.5 7.5 0 1 1 -2.4 -5.5", "M19.5 3.5 V7.5 H15.5")
    val Pocket = icon("pocket", "M5 5 H19 V13 a7 7 0 0 1 -14 0 Z", "M5 9 H19")
    val History = icon("history", "M5 19 V13", "M10 19 V8", "M15 19 V11", "M20 19 V5")
    val Settings = icon("settings", "M4 8 H11", "M17 8 H20", "M14 5.5 a2.5 2.5 0 1 1 0 5 a2.5 2.5 0 1 1 0 -5", "M4 16 H7", "M13 16 H20", "M10 13.5 a2.5 2.5 0 1 1 0 5 a2.5 2.5 0 1 1 0 -5")
    val Plus = icon("plus", "M12 5 V19", "M5 12 H19")
    val Minus = icon("minus", "M5 12 H19")
    val Check = icon("check", "M5 12.5 L10 17.5 L19 7")
    val Edit = icon("edit", "M5 19 L6 15 L16 5 L19 8 L9 18 Z")
    val Close = icon("close", "M6 6 L18 18", "M18 6 L6 18")
    val Out = icon("out", "M8 16 L16.5 7.5", "M9.5 7 H17 V14.5")
    val Play = icon("play", "M8 5.5 L18 12 L8 18.5 Z")

    private fun icon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach {
                addPath(
                    pathData = addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.9f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
