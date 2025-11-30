package minerofmillions.woodworkplanner

import minerofmillions.woodworkplanner.ui.predefinedColors
import java.awt.Color
import java.awt.image.BufferedImage
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.tan
import androidx.compose.ui.graphics.Color as ComposeColor

data class StripPart(val color: Color, val length: Double, val endAngle: Double = 0.0) {
    val composeColor = ComposeColor(color.rgb)
    val minimized = "%x$%.3f$%.3f".format(color.rgb, length, endAngle)

    val colorFormatted = predefinedColors.getKey(composeColor) ?: "(${color.red}, ${color.green}, ${color.blue})"

    val lengthFormatted = "%.2f".format(length)
    val endAngleFormatted = buildString {
        append("%.2f° ".format(endAngle.absoluteValue))
        if (endAngle > 0) append("counter-")
        append("clockwise from vertical")
    }
}

val List<StripPart>.length
    get() = sumOf(StripPart::length)

fun List<StripPart>.imageLength(height: Double) = length * BoardLayout.STRIP_HEIGHT / height

fun List<StripPart>.render(height: Double): BufferedImage =
    BufferedImage(imageLength(height).roundToInt(), BoardLayout.STRIP_HEIGHT, BufferedImage.TYPE_INT_RGB).apply {
        val graphics = createGraphics()

        var prevLowerX = 0.0
        var prevUpperX = 0.0
        forEach { part ->
            val xRetreat = BoardLayout.STRIP_HEIGHT * tan(Math.toRadians(part.endAngle))
            val newLowerX = prevLowerX + part.length / height * BoardLayout.STRIP_HEIGHT
            val newUpperX = newLowerX - xRetreat

            graphics.color = part.color
            graphics.fillPolygon(
                intArrayOf(
                    prevUpperX.roundToInt(),
                    prevLowerX.roundToInt(),
                    newLowerX.roundToInt(),
                    newUpperX.roundToInt()
                ),
                intArrayOf(
                    0,
                    BoardLayout.STRIP_HEIGHT,
                    BoardLayout.STRIP_HEIGHT,
                    0
                ),
                4
            )

            prevLowerX = newLowerX
            prevUpperX = newUpperX
        }
    }

fun Collection<StripPart>.mergeSameParts(): List<StripPart> {
    val results = mutableListOf<StripPart>()
    forEach {
        if (results.isEmpty() || results.last().color != it.color) results.add(it)
        else results.add(StripPart(it.color, results.removeLast().length + it.length, it.endAngle))
    }
    return results
}
