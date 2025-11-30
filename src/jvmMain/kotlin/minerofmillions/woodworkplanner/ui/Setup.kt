package minerofmillions.woodworkplanner.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import minerofmillions.woodworkplanner.BoardLayout
import minerofmillions.woodworkplanner.state.AppState
import minerofmillions.woodworkplanner.state.EditState
import minerofmillions.woodworkplanner.state.RandomizeState
import minerofmillions.woodworkplanner.state.SetupState
import java.awt.Desktop

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ColumnScope.Setup(state: SetupState, onStateChange: (AppState) -> Unit) {
    if (state.openNoDesigns)
        AlertDialog(
            title = { Text("Error") },
            text = { Text("No strips/designs saved.") },
            onDismissRequest = state::hideNoDesigns,
            confirmButton = { Button(state::hideNoDesigns) { Text("Okay") } },
            backgroundColor = MaterialTheme.colors.primaryVariant
        )
    if (state.confirmOverwriteSave)
        AlertDialog(
            title = { Text("Caution!") },
            text = {
                Text("Do you want to save over the previous strip of the same name?")
            },
            onDismissRequest = state.stripManager::denyOverwrite,
            confirmButton = {
                Button(
                    onClick = state.stripManager::confirmOverwrite
                ) { Text("Yes, overwrite.") }
            },
            dismissButton = {
                Button(
                    onClick = state.stripManager::denyOverwrite,
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error)
                ) { Text("No, do not.") }
            },
            backgroundColor = MaterialTheme.colors.primaryVariant
        )
    Row {
        var period by remember { mutableStateOf(state.period.toString()) }
        var stripHeight by remember { mutableStateOf(state.stripHeight.toString()) }
        TextField(
            state.stripName,
            { state.stripName = it },
            label = { Text("Strip name") },
            modifier = Modifier.weight(1f).padding(end = 4.dp),
            isError = !state.stripNameValid
        )
        TextField(
            stripHeight,
            {
                stripHeight = it
                it.toDoubleOrNull()?.let { if (it > 0) state.stripHeight = it }
            },
            label = { Text("Strip height") },
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            isError = stripHeight != state.stripHeight.toString() || state.stripHeight <= 0
        )
        TextField(
            period,
            {
                period = it
                it.toIntOrNull()?.let { if (it in 2..6) state.period = it }
            },
            label = { Text("Strip count before repeat (2-6)") },
            modifier = Modifier.weight(1f).padding(start = 4.dp),
            isError = period != state.period.toString()
        )
    }
    Row {
        Button({ onStateChange(RandomizeState(state)) }, Modifier.padding(horizontal = 4.dp)) {
            Text("Generate random strip")
        }
        Button({ onStateChange(EditState(state, null)) }, Modifier.padding(horizontal = 4.dp)) {
            Text("Add strip part")
        }
        Button({ state.loadStrip() }, Modifier.padding(horizontal = 4.dp)) {
            Text("Load strip")
        }
        if (state.stripParts.isNotEmpty())
            Button({ state.stripParts.clear() }, Modifier.padding(horizontal = 4.dp)) {
                Text("Clear strip")
            }
    }
    if (state.stripParts.isNotEmpty()) {
        ScrollableColumn(Modifier.weight(1f)) {
            item {
                Row {
                    IconButton({}, enabled = false) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White) }
                    IconButton({}, enabled = false) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White) }
                    Text("Color", Modifier.weight(2f).align(Alignment.CenterVertically))
                    Text("Length", Modifier.weight(2f).align(Alignment.CenterVertically))
                    Text("Right End Angle", Modifier.weight(2f).align(Alignment.CenterVertically))
                    Text("", Modifier.weight(1f).align(Alignment.CenterVertically))
                }
            }
            items(state.stripParts) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable { onStateChange(EditState(state, it)) }
                    .padding(vertical = 4.dp)) {
                    IconButton({ state.moveUp(it) }) {
                        Icon(Icons.Default.KeyboardArrowUp, null, Modifier.fillMaxHeight())
                    }
                    IconButton({ state.moveDown(it) }) {
                        Icon(Icons.Default.KeyboardArrowDown, null, Modifier.fillMaxHeight())
                    }
                    Row(Modifier.weight(2f)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(it.composeColor)) {}
                        Text(
                            it.colorFormatted,
                            Modifier.align(Alignment.CenterVertically).weight(3f).padding(start = 8.dp)
                        )
                    }
                    Text(
                        it.lengthFormatted,
                        Modifier.align(Alignment.CenterVertically).weight(2f)
                    )
                    Text(it.endAngleFormatted, Modifier.align(Alignment.CenterVertically).weight(2f))
                    Button(
                        onClick = { state.stripParts.remove(it) },
                        Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error)
                    ) {
                        Text("Remove")
                    }
                }
            }
        }
        state.stripRender?.let {
            Image(it, "Strip Preview", Modifier.fillMaxWidth().height((BoardLayout.STRIP_HEIGHT * 3).dp))
        }
    }
    Row {
        if (state.stripParts.isNotEmpty()) {
            Button(
                { state.saveStrip() },
                enabled = state.canGenerate,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text("Save strip")
            }
            Button(
                { state.generateBoards(onStateChange) },
                enabled = state.canGenerate,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text("Generate layouts")
            }
            Button(
                { state.printStrip() },
                enabled = state.canGenerate,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text("Print strip")
            }
        }
        if (Desktop.isDesktopSupported())
            Button({ state.openExplorer() }, Modifier.padding(horizontal = 4.dp)) {
                Text("Show saved arrangements")
            }
    }
    Text("Programmer note: I believe that even strip counts produce the most beautiful patterns.")
}
