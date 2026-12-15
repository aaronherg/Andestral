package com.gooservis.andestral

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.gooservis.andestral.di.initKoin
import kotlinx.browser.document
import kotlinx.browser.window

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin()

    ComposeViewport { App() }

    window.requestAnimationFrame {
        document.getElementById("loading-screen")?.remove()
    }
}
