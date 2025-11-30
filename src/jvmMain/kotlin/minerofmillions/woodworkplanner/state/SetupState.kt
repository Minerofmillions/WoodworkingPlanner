package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toAwtImage
import kotlinx.coroutines.CoroutineScope
import minerofmillions.woodworkplanner.BoardLayout
import minerofmillions.woodworkplanner.StripPart
import org.openpdf.text.*
import org.openpdf.text.pdf.PdfWriter
import java.awt.Color
import java.awt.Desktop
import java.io.File
import java.io.FileOutputStream
import javax.imageio.ImageIO
import javax.imageio.metadata.IIOMetadataFormatImpl
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.math.pow

class SetupState : AppState() {
    private val scope = CoroutineScope(EmptyCoroutineContext)
    val stripManager = StripManager(scope)

    var stripName by stripManager::stripName
    var stripHeight by stripManager::stripHeight
    val stripParts by stripManager::stripParts
    var period by mutableStateOf(4)

    val canGenerate: Boolean by derivedStateOf { period in 2..6 && stripParts.isNotEmpty() && stripNameValid }

    val stripRender by stripManager::stripRender

    val stripNameValid by derivedStateOf { stripName.isNotBlank() }

    val confirmOverwriteSave by stripManager::showConfirmOverwriteSave
    var openNoDesigns by mutableStateOf(false)
        private set

    fun saveStrip() = stripManager.saveStrip()

    fun generateBoards(onStateChange: (AppState) -> Unit) {
        stripManager.saveStrip {
            onStateChange(ViewState(this, stripName, (0 until 4.0.pow(period - 1).toInt()).filter { rule ->
                val currentRule = rule.toString(4).padStart(period, '0')
                (0 until rule).map { it.toString(4).padStart(period, '0') }.none { toCheck ->
                    (0 until period).any { shift ->
                        toCheck.cycle(shift) == currentRule
                    }
                }
            }.map {
                BoardLayout(stripParts, it, period, stripName, stripHeight)
            }))
        }
    }

    fun moveUp(part: StripPart) {
        val index = stripParts.indexOf(part)
        if (index == 0) return
        stripParts[index] = stripParts[index - 1]
        stripParts[index - 1] = part
    }

    fun moveDown(part: StripPart) {
        val index = stripParts.indexOf(part)
        if (index == stripParts.size - 1) return
        stripParts[index] = stripParts[index + 1]
        stripParts[index + 1] = part
    }

    fun hideNoDesigns() {
        openNoDesigns = false
    }

    fun loadStrip() {
        val chooser = JFileChooser(BoardLayout.boardLayoutDirectory)
        chooser.fileFilter = FileNameExtensionFilter("Board Layouts", "png", "strip")
        val optionType = chooser.showOpenDialog(JFrame())

        if (optionType == JFileChooser.APPROVE_OPTION) {
            val selected = chooser.selectedFile
            if (selected.extension == "png") {
                val reader = ImageIO.getImageReadersByFormatName("png").next()
                ImageIO.createImageInputStream(selected).use { iInputStream ->
                    reader.input = iInputStream

                    val metadata = reader.getImageMetadata(0)

                    val metaTree = metadata.getAsTree(IIOMetadataFormatImpl.standardMetadataFormatName)
                    var currentNode = metaTree.firstChild!!
                    while (currentNode.nodeName != "Text") currentNode = currentNode.nextSibling ?: return
                    currentNode = currentNode.firstChild!!

                    while (true) {
                        val key = currentNode.attributes.getNamedItem("keyword").nodeValue
                        val value = currentNode.attributes.getNamedItem("value").nodeValue

                        when (key) {
                            "period" -> period = value.toInt()
                            "strip" -> loadStripFromMinimized(value)
                            "name" -> stripName = value
                            "height" -> stripHeight = value.toDouble()
                        }

                        currentNode = currentNode.nextSibling ?: break
                    }
                }
            } else {
                stripParts.clear()
                val lines = selected.readLines()
                stripName = lines[0]
                val height = lines[1].toDoubleOrNull()
                stripHeight = height ?: 1.0
                stripParts.addAll((if (height == null) lines.drop(1) else lines.drop(2)).map(::loadPartFromMinimized))
            }
        }
    }

    private fun loadStripFromMinimized(minimizedStrip: String) {
        stripParts.clear()
        stripParts.addAll(minimizedStrip.split("%").map(::loadPartFromMinimized))
    }

    private fun loadPartFromMinimized(it: String): StripPart = it.split("$").let { (color, length, angle) ->
        StripPart(Color(color.drop(2).toInt(16)), length.toDouble(), angle.toDoubleOrNull() ?: 0.0)
    }

    fun openExplorer() {
        try {
            Desktop.getDesktop().open(BoardLayout.boardLayoutDirectory)
        } catch (e: IllegalArgumentException) {
            openNoDesigns = true
        }
    }

    fun printStrip() {
        val temp = File.createTempFile(stripName, "png").apply(File::deleteOnExit)
        ImageIO.write(stripRender!!.toAwtImage(), "png", temp)
        val outputFile = BoardLayout.boardLayoutDirectory.resolve(stripName).resolve("$stripName.pdf")
//        FileOutputStream(outputFile).use { output ->
//            PdfBuilder(output).build {
//                title("Strip: $stripName")
//                lineBreak()
//                image(temp.absolutePath, alignment = Element.ALIGN_CENTER)
//
//            }
//        }
        Document()
            .apply {
                PdfWriter.getInstance(
                    this,
                    FileOutputStream(outputFile)
                )

                open()
                add(Paragraph("Strip: $stripName", Font(Font.COURIER, 20f, Font.BOLD)).apply {
                    alignment = Element.ALIGN_CENTER
                })
                add(Paragraph(Chunk.NEWLINE))
                add(Image.getInstance(temp.absolutePath).apply {
                    alignment = Element.ALIGN_CENTER
                })
                add(Table(3).apply {
                    padding = 2f
                    spacing = 1f
                    width = 100f

                    addHeader("Color")
                    addHeader("Length")
                    addHeader("Right End Angle")

                    stripParts.forEach { strip ->
                        addCell(strip.colorFormatted)
                        addCell(strip.lengthFormatted)
                        addCell(strip.endAngleFormatted)
                    }
                })
                close()
            }
        if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(outputFile)
    }

}
