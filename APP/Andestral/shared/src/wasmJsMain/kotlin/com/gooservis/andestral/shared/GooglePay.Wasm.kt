package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable

@Composable
actual fun GooglePayLauncher(
    solicitud: GooglePaySolicitud?,
    onResultado: (GooglePayResultado) -> Unit
) = Unit
