package minerofmillions.woodworkplanner.state

import org.openpdf.text.Cell
import org.openpdf.text.Table
import java.awt.Color

sealed class AppState

fun Table.addHeader(header: String) {
    addCell(Cell(header).apply {
        isHeader = true
        backgroundColor = Color.LIGHT_GRAY
    })
}

fun String.cycle(n: Int) = substring(n) + substring(0 until n)
