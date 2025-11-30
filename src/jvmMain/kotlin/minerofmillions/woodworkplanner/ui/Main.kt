package minerofmillions.woodworkplanner.ui

// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import minerofmillions.woodworkplanner.state.*

@Composable
fun App(appState: AppState, onStateChange: (AppState) -> Unit) {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(style = MaterialTheme.typography.h2, text = "End-grain Cutting Board Layout Generator")
            Column(Modifier.weight(1f)) {
                when (appState) {
                    is SetupState -> Setup(appState, onStateChange)
                    is ViewState -> View(appState, onStateChange)
                    is EditState -> Edit(appState, onStateChange)
                    is RandomizeState -> Randomize(appState, onStateChange)
                    is ColorState -> Color(appState, onStateChange)
                }
            }
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Cutting Board Layout Tool",
        icon = painterResource("icon.png")
    ) {
        var appState: AppState by remember { mutableStateOf(SetupState()) }
        App(appState) { appState = it }
    }
}
