package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import minerofmillions.util.toComposeColor
import minerofmillions.util.toJavaColor

class ColorState(private val prevState: AppState, private val prevColor: java.awt.Color? = null) : AppState() {
    var color by mutableStateOf(prevColor?.toComposeColor() ?: Color.Red)
    private val javaColor by derivedStateOf { color.toJavaColor() }

    var red: String
        get() = javaColor.red.toString()
        set(value) {
            val new = value.toIntOrNull() ?: return
            if (new !in 0 until 256) return
            color = Color(new, javaColor.green, javaColor.blue)
        }
    var green: String
        get() = javaColor.green.toString()
        set(value) {
            val new = value.toIntOrNull() ?: return
            if (new !in 0 until 256) return
            color = Color(javaColor.red, new, javaColor.blue)
        }
    var blue: String
        get() = javaColor.blue.toString()
        set(value) {
            val new = value.toIntOrNull() ?: return
            if (new !in 0 until 256) return
            color = Color(javaColor.red, javaColor.green, new)
        }

    fun cancel(onStateChange: (AppState) -> Unit) = onStateChange(prevState)
    fun confirm(onStateChange: (AppState) -> Unit) {
        if (prevState is EditState) prevState.acceptColor(color)
        else if (prevState is RandomizeState) {
            if (prevColor == null) prevState.colors.add(color.toJavaColor())
            else prevState.colors[prevState.colors.indexOf(prevColor)] = color.toJavaColor()
        }

        onStateChange(prevState)
    }
}