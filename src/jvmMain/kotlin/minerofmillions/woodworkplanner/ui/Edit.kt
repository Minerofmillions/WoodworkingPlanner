package minerofmillions.woodworkplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import minerofmillions.woodworkplanner.state.AppState
import minerofmillions.woodworkplanner.state.ColorState
import minerofmillions.woodworkplanner.state.EditState

@Composable
fun ColumnScope.Edit(state: EditState, onStateChange: (AppState) -> Unit) {
    TextField(state.lengthString, { state.lengthString = it }, label = { Text("Length") })
    TextField(state.endAngleString, { state.endAngleString = it }, label = { Text("End Angle") })
    Row(Modifier.height(IntrinsicSize.Min)) {
        Button({ onStateChange(ColorState(state, state.color)) }, modifier = Modifier.padding(end = 8.dp)) {
            Text("Change Color")
        }
        Box(Modifier.fillMaxHeight().weight(1f).background(state.composeColor))
    }
    Row {
        Button({ state.submitChange(onStateChange) }, Modifier.padding(end = 4.dp), enabled = state.canChangePart) {
            Text("Submit change")
        }
        Button(
            { state.cancelChange(onStateChange) }, Modifier.padding(start = 4.dp),
            colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error)
        ) {
            Text("Cancel")
        }
    }
}
