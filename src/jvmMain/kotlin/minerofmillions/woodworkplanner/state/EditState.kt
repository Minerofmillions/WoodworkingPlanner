package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import minerofmillions.util.toJavaColor
import minerofmillions.woodworkplanner.StripPart

class EditState(private val prevState: SetupState, private val currentPart: StripPart? = null) : AppState() {
    private val parts: MutableList<StripPart> = prevState.stripParts

    var color: java.awt.Color by mutableStateOf(currentPart?.color ?: java.awt.Color.WHITE)
        private set
    val composeColor by derivedStateOf {
        Color(color.rgb)
    }

    var lengthString by mutableStateOf(currentPart?.length?.toString() ?: "1")
    private val length by derivedStateOf { lengthString.toDoubleOrNull() }

    var endAngleString by mutableStateOf(currentPart?.endAngle?.toString() ?: "0")
    private val endAngle by derivedStateOf { endAngleString.toDoubleOrNull() }

    val canChangePart by derivedStateOf {
        length?.let { it > 0 } == true && endAngle?.let { -90.0 < it && it < 90.0 } == true
    }
    private val part by derivedStateOf {
        if (canChangePart) StripPart(color, length!!, endAngle!!) else null
    }

    fun cancelChange(onStateChange: (AppState) -> Unit) = onStateChange(prevState)

    fun submitChange(onStateChange: (AppState) -> Unit) {
        if (currentPart == null) parts.add(part!!)
        else parts[parts.indexOf(currentPart)] = part!!

        onStateChange(prevState)
    }

    fun acceptColor(color: Color) {
        this.color = color.toJavaColor()
    }
}