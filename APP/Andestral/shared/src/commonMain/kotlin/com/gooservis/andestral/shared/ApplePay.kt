package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable

data class ApplePaySolicitud(
    val requestId: String,
    val merchantName: String,
    val merchantIdentifier: String,
    val pais: String,
    val moneda: String,
    val monto: Double,
    val supportedNetworks: List<String>,
    val merchantCapabilities: List<String>
)

data class ApplePayDatosPago(
    val tokenJson: String,
    val transaccionIdentificador: String,
    val tarjetaUltimos4: String? = null,
    val completarAutorizacion: (Boolean) -> Unit
)

sealed interface ApplePayResultado {
    data class Aprobado(val datos: ApplePayDatosPago) : ApplePayResultado
    data object Cancelado : ApplePayResultado
    data class Error(val mensaje: String) : ApplePayResultado
}

@Composable
expect fun ApplePayLauncher(
    solicitud: ApplePaySolicitud?,
    onResultado: (ApplePayResultado) -> Unit
)
