package com.gooservis.andestral

import androidx.compose.ui.window.ComposeUIViewController
import com.gooservis.andestral.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) { App() }
