package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable

@Composable
actual fun ApplePayLauncher(
    solicitud: ApplePaySolicitud?,
    onResultado: (ApplePayResultado) -> Unit
) = Unit
