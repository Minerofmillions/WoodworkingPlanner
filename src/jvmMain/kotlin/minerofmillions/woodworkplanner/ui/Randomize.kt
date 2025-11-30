package minerofmillions.woodworkplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import minerofmillions.woodworkplanner.state.AppState
import minerofmillions.woodworkplanner.state.ColorState
import minerofmillions.woodworkplanner.state.RandomizeState
import minerofmillions.util.toComposeColor

@Composable
fun ColumnScope.Randomize(state: RandomizeState, onStateChange: (AppState) -> Unit) {
    TextField(state.divisions.toString(), { state.setDivisions(it) }, label = { Text("Divisions") })
    TextField(state.length.toString(), { state.setLength(it) }, label = { Text("Length") })
    Button({ onStateChange(ColorState(state)) }) { Text("Add color") }
    ScrollableColumn(Modifier.weight(1f)) {
        items(state.colors) {
            Box(
                Modifier.fillMaxWidth().background(it.toComposeColor())
                    .clickable { onStateChange(ColorState(state, it)) }
                    .height(IntrinsicSize.Min)) {
                Button(
                    { state.colors.remove(it) },
                    Modifier.align(Alignment.CenterEnd),
                    colors = buttonColors(MaterialTheme.colors.error)
                ) { Text("Remove color") }
            }
        }
    }
    Row {
        Button(
            { state.generate(onStateChange) },
            Modifier.padding(end = 4.dp),
            enabled = state.canGenerate
        ) { Text("Generate") }
        Button(
            { state.cancel(onStateChange) }, Modifier.padding(start = 4.dp),
            colors = buttonColors(MaterialTheme.colors.error)
        ) { Text("Cancel") }
    }
}
