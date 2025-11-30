package minerofmillions.woodworkplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.godaddy.android.colorpicker.ClassicColorPicker
import minerofmillions.util.biMapOf
import minerofmillions.woodworkplanner.state.AppState
import minerofmillions.woodworkplanner.state.ColorState

val predefinedColors = biMapOf(
    "Cherry" to Color(0xff6a1616),
    "Walnut" to Color(0xff773f1a),
    "Oak" to Color(0xff806517),
    "Maple" to Color(0xffded0c1),
    "Beech" to Color(0xffc5c993),
    "Teak" to Color(0xffc29467),
    "Ash" to Color(0xffab9f8d)
)

@Composable
fun ColumnScope.Color(state: ColorState, onStateChange: (AppState) -> Unit) {
    Box(Modifier.fillMaxWidth().height(30.dp).border(1.dp, MaterialTheme.colors.primary).background(state.color))
    Row(Modifier.weight(1f)) {
        Column(Modifier.width(IntrinsicSize.Min).padding(start = 4.dp)) {
            predefinedColors.forEach { (name, color) ->
                Button(
                    { state.color = color },
                    Modifier.fillMaxWidth().weight(1f).padding(vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(color)
                ) {
                    Text(name)
                }
            }
        }
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            ClassicColorPicker(
                modifier = Modifier.weight(1f).padding(4.dp),
                color = state.color,
                onColorChanged = { state.color = it.toColor() },
                showAlphaBar = false
            )
            Row {
                TextField(state.red, { state.red = it }, label = { Text("Red") }, modifier = Modifier.weight(1f))
                TextField(state.green, { state.green = it }, label = { Text("Green") }, modifier = Modifier.weight(1f))
                TextField(state.blue, { state.blue = it }, label = { Text("Blue") }, modifier = Modifier.weight(1f))
            }
        }
    }
    Row {
        Button({ state.confirm(onStateChange) }, Modifier.padding(end = 4.dp)) { Text("Confirm color") }
        Button(
            { state.cancel(onStateChange) },
            Modifier.padding(start = 4.dp),
            colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error)
        ) { Text("Cancel") }
    }
}
