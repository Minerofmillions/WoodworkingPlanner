package minerofmillions.woodworkplanner.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import minerofmillions.woodworkplanner.state.AppState
import minerofmillions.woodworkplanner.state.ViewState
import java.awt.Desktop

@Composable
fun ColumnScope.View(state: ViewState, onStateChange: (AppState) -> Unit) {
    Dialog(visible = state.showError, create = ::ComposeDialog, dispose = ComposeDialog::dispose) {
        Text("No strips/designs have been saved.")
    }
    Row {
        Text("Click an arrangement to save it to your computer.")
        Box(Modifier.weight(1f))
        Button({ state.columnCount-- }) {
            Text("-")
        }
        TextField(
            state.columnCount.toString(),
            {},
            readOnly = true,
            modifier = Modifier.align(Alignment.CenterVertically),
            label = {
                Text("Columns")
            }
        )
        Button({ state.columnCount++ }) {
            Text("+")
        }
    }
    ScrollableColumn(Modifier.weight(1f)) {
        items(state.layouts.chunked(state.columnCount).withIndex().toList()) { (chunkIndex, it) ->
            Row {
                it.forEachIndexed { subIndex, layout ->
                    layout.View(chunkIndex * state.columnCount + subIndex + 1, Modifier.weight(1f))
                }
                (it.size until state.columnCount).forEach {
                    Box(Modifier.weight(1f))
                }
            }
        }
    }
    Row {
        Button({ state.back(onStateChange) }, Modifier.padding(end = 4.dp)) {
            Text("Back to setup")
        }
        if (Desktop.isDesktopSupported())
            Button({ state.openExplorer() }, Modifier.padding(start = 4.dp)) {
                Text("Show saved arrangements")
            }
    }
}
