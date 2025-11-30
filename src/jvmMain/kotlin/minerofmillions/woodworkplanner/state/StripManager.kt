package minerofmillions.woodworkplanner.state

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.completeWith
import kotlinx.coroutines.launch
import minerofmillions.woodworkplanner.BoardLayout
import minerofmillions.woodworkplanner.StripPart
import minerofmillions.woodworkplanner.render

class StripManager(private val scope: CoroutineScope) {
    val stripParts: MutableList<StripPart> = mutableStateListOf(
        //		StripPart(Color(123, 63, 0), 1.0, 45.0),
        //		StripPart(Color(225, 193, 110), 7.2, 45.0),
        //		StripPart(Color(123, 63, 0), 2.0, 45.0),
        //		StripPart(Color(225, 193, 110), 1.3, -45.0),
        //		StripPart(Color(123, 63, 0), 3.1),
        //		StripPart(Color(205, 127, 50), 4.7)
    )

    var stripName: String by mutableStateOf("")
    var stripHeight: Double by mutableStateOf(1.0)
    private val outputDirectory by derivedStateOf { BoardLayout.boardLayoutDirectory.resolve(stripName) }

    val stripRender by derivedStateOf {
        stripParts.takeIf(List<StripPart>::isNotEmpty)?.render(stripHeight)?.toComposeImageBitmap()
    }

    private var canOverwriteAsync: CompletableDeferred<Boolean>? by mutableStateOf(null)
    val showConfirmOverwriteSave by derivedStateOf {
        canOverwriteAsync != null
    }

    fun saveStrip(postSaveAction: () -> Unit = {}) {
        stripName = stripName.trim()
        canOverwriteAsync = if (outputDirectory.exists()) CompletableDeferred() else CompletableDeferred(true)
        scope.launch {
            if (canOverwriteAsync!!.await()) {
                save()
                postSaveAction()
            }
            canOverwriteAsync = null
        }
    }

    fun confirmOverwrite() {
        canOverwriteAsync!!.completeWith(Result.success(true))
    }

    fun denyOverwrite() {
        canOverwriteAsync!!.completeWith(Result.success(false))
    }

    private fun save() {
        if (!outputDirectory.exists() && !outputDirectory.mkdirs())
            error("Cannot make board directory: ${outputDirectory.absolutePath}")

        outputDirectory.resolve("$stripName.strip").bufferedWriter().use { writer ->
            writer.write("$stripName\n")
            stripParts.forEach {
                writer.appendLine(it.minimized)
            }
        }
    }
}