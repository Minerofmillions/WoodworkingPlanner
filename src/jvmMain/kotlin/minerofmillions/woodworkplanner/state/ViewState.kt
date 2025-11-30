package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import minerofmillions.woodworkplanner.BoardLayout
import java.awt.Desktop

data class ViewState(private val prevState: SetupState, val stripName: String, val layouts: List<BoardLayout>) :
    AppState() {
    var columnCount by mutableStateOf(4)
    var showError by mutableStateOf(false)
        private set

    fun back(onStateChange: (AppState) -> Unit) = onStateChange(prevState)

    fun openExplorer() {
        try {
            Desktop.getDesktop().open(BoardLayout.boardLayoutDirectory.resolve(stripName))
        } catch (e: IllegalArgumentException) {
            showError = true
        }
    }
}