package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable

data class GooglePaySolicitud(
    val requestId: String,
    val environment: String,
    val merchantName: String,
    val merchantId: String? = null,
    val gateway: String,
    val gatewayMerchantId: String,
    val pais: String,
    val moneda: String,
    val monto: Double,
    val allowedAuthMethods: List<String>,
    val allowedCardNetworks: List<String>
)

data class GooglePayDatosPago(
    val tokenJson: String,
    val email: String? = null,
    val nombre: String? = null,
    val telefono: String? = null,
    val provincia: String? = null,
    val ciudad: String? = null,
    val codigoPostal: String? = null,
    val calle: String? = null,
    val numero: String? = null,
    val tarjetaUltimos4: String? = null
)

sealed interface GooglePayResultado {
    data class Aprobado(val datos: GooglePayDatosPago) : GooglePayResultado
    data object Cancelado : GooglePayResultado
    data class Error(val mensaje: String) : GooglePayResultado
}

@Composable
expect fun GooglePayLauncher(
    solicitud: GooglePaySolicitud?,
    onResultado: (GooglePayResultado) -> Unit
)
