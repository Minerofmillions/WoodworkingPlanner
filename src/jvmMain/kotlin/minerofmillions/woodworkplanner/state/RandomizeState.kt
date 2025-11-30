package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.*
import minerofmillions.util.round
import minerofmillions.woodworkplanner.StripPart
import minerofmillions.woodworkplanner.mergeSameParts
import java.awt.Color
import kotlin.math.max
import kotlin.math.tan
import kotlin.random.Random

class RandomizeState(private val prevState: SetupState) : AppState() {
    val colors = mutableStateListOf<Color>()

    var divisions by mutableStateOf(1)
        private set

    var length by mutableStateOf(2.0)
        private set

    val canGenerate by derivedStateOf { divisions > 0 && length >= divisions + 1 && colors.isNotEmpty() }

    fun setDivisions(div: String) = div.toIntOrNull()?.takeIf { it > 1 }?.let {
        divisions = it
        if (length < it + 1) length = it + 1.0
    }

    fun setLength(len: String) = len.toDoubleOrNull()?.let {
        if (it > divisions + 1) length = it
    }

    fun cancel(onStateChange: (AppState) -> Unit) {
        onStateChange(prevState)
    }

    fun generate(onStateChange: (AppState) -> Unit) {
        if (!canGenerate) return
        val length = length
        val divisions = divisions

        var currentLength = 0.0
        var requiredExtraLength = 0.0
        val partsPreMerge = (0 until divisions).map {
            val partLength = Random.nextDouble(
                1 + requiredExtraLength, max(length - currentLength - divisions + it, 1.001 + requiredExtraLength)
            ).round(3)
            val partAngle = Random.nextDouble(-45.0, 45.0)
            val colorIndex = Random.nextInt(colors.size)

            requiredExtraLength = if (partAngle < 0) tan(Math.toRadians(-partAngle)) else 0.0

            currentLength += partLength

            StripPart(colors[colorIndex], partLength, partAngle)
        } + StripPart(colors[Random.nextInt(colors.size)], length - currentLength)

        prevState.stripParts.clear()
        prevState.stripParts.addAll(partsPreMerge.mergeSameParts())

        onStateChange(prevState)
    }
}