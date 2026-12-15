package com.gooservis.andestral.shared

import kotlinx.browser.window

actual fun getInitialUrl(): String? {
    val href = window.location.href

    if (window.location.pathname.startsWith("/validar")) {
        val appUrl = "app://validar${window.location.search}"
        window.setTimeout(
            handler = {
                window.location.href = appUrl
                null
            },
            timeout = 250
        )
    }

    return href
}
