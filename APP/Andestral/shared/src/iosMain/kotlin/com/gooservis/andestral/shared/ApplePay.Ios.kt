package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import platform.Foundation.NSData
import platform.Foundation.NSDecimalNumber
import platform.PassKit.PKMerchantCapability3DS
import platform.PassKit.PKMerchantCapabilityCredit
import platform.PassKit.PKMerchantCapabilityDebit
import platform.PassKit.PKMerchantCapabilityEMV
import platform.PassKit.PKPayment
import platform.PassKit.PKPaymentAuthorizationStatusFailure
import platform.PassKit.PKPaymentAuthorizationStatusSuccess
import platform.PassKit.PKPaymentAuthorizationViewController
import platform.PassKit.PKPaymentAuthorizationViewControllerDelegateProtocol
import platform.PassKit.PKPaymentNetworkAmex
import platform.PassKit.PKPaymentNetworkDiscover
import platform.PassKit.PKPaymentNetworkMasterCard
import platform.PassKit.PKPaymentNetworkVisa
import platform.PassKit.PKPaymentRequest
import platform.PassKit.PKPaymentSummaryItem
import platform.UIKit.UIApplication
import platform.darwin.NSObject
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private class ApplePayDelegate(
    private val onResultado: (ApplePayResultado) -> Unit
) : NSObject(), PKPaymentAuthorizationViewControllerDelegateProtocol {

    private var autorizacionIniciada = false

    override fun paymentAuthorizationViewController(
        controller: PKPaymentAuthorizationViewController,
        didAuthorizePayment: PKPayment,
        completion: (platform.PassKit.PKPaymentAuthorizationStatus) -> Unit
    ) {
        autorizacionIniciada = true

        val tokenJson = didAuthorizePayment.token.paymentData.toUtf8String()
        val transactionIdentifier = didAuthorizePayment.token.transactionIdentifier.orEmpty().trim()

        if (tokenJson.isBlank() || transactionIdentifier.isBlank()) {
            completion(PKPaymentAuthorizationStatusFailure)
            onResultado(ApplePayResultado.Error("Apple Pay no devolvió un token de pago válido"))
            return
        }

        var completada = false
        val displayName = didAuthorizePayment.token.paymentMethod.displayName.orEmpty()
        val ultimos4 = displayName.filter(Char::isDigit).takeLast(4).takeIf { it.length == 4 }

        onResultado(
            ApplePayResultado.Aprobado(
                ApplePayDatosPago(
                    tokenJson = tokenJson,
                    transaccionIdentificador = transactionIdentifier,
                    tarjetaUltimos4 = ultimos4,
                    completarAutorizacion = { aprobada ->
                        if (!completada) {
                            completada = true
                            completion(
                                if (aprobada) PKPaymentAuthorizationStatusSuccess
                                else PKPaymentAuthorizationStatusFailure
                            )
                        }
                    }
                )
            )
        )
    }

    override fun paymentAuthorizationViewControllerDidFinish(
        controller: PKPaymentAuthorizationViewController
    ) {
        controller.dismissViewControllerAnimated(true, null)
        if (!autorizacionIniciada) {
            onResultado(ApplePayResultado.Cancelado)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ApplePayLauncher(
    solicitud: ApplePaySolicitud?,
    onResultado: (ApplePayResultado) -> Unit
) {
    var delegate by remember { mutableStateOf<ApplePayDelegate?>(null) }

    LaunchedEffect(solicitud?.requestId) {
        val actual = solicitud ?: return@LaunchedEffect

        if (actual.merchantIdentifier.isBlank()) {
            onResultado(ApplePayResultado.Error("Apple Pay no tiene configurado el Merchant ID"))
            return@LaunchedEffect
        }

        val redes = actual.supportedNetworks.mapNotNull(::mapearRedApplePay)
        if (redes.isEmpty()) {
            onResultado(ApplePayResultado.Error("Apple Pay no tiene redes de tarjeta configuradas"))
            return@LaunchedEffect
        }

        val request = PKPaymentRequest().apply {
            merchantIdentifier = actual.merchantIdentifier
            countryCode = actual.pais.uppercase()
            currencyCode = actual.moneda.uppercase()
            supportedNetworks = redes
            merchantCapabilities = mapearCapacidadesApplePay(actual.merchantCapabilities)
            paymentSummaryItems = listOf(
                PKPaymentSummaryItem.summaryItemWithLabel(
                    actual.merchantName,
                    NSDecimalNumber(string = actual.monto.toApplePayAmount())
                )
            )
        }

        val controller = PKPaymentAuthorizationViewController(paymentRequest = request)
        if (controller == null) {
            onResultado(
                ApplePayResultado.Error(
                    "Apple Pay no está disponible o no tiene una tarjeta compatible configurada"
                )
            )
            return@LaunchedEffect
        }

        val nuevoDelegate = ApplePayDelegate(onResultado)
        delegate = nuevoDelegate
        controller.delegate = nuevoDelegate

        var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController
        while (presenter?.presentedViewController != null) {
            presenter = presenter.presentedViewController
        }

        if (presenter == null) {
            delegate = null
            onResultado(ApplePayResultado.Error("No se pudo abrir Apple Pay"))
        } else {
            presenter.presentViewController(controller, animated = true, completion = null)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toUtf8String(): String {
    val bytes = ByteArray(length.toInt())
    if (bytes.isNotEmpty()) {
        memcpy(bytes.refTo(0), this.bytes, length)
    }
    return bytes.decodeToString()
}

private fun mapearRedApplePay(red: String): String? = when (red.trim().uppercase()) {
    "VISA" -> PKPaymentNetworkVisa
    "MASTERCARD", "MASTER_CARD" -> PKPaymentNetworkMasterCard
    "AMEX", "AMERICAN_EXPRESS" -> PKPaymentNetworkAmex
    "DISCOVER" -> PKPaymentNetworkDiscover
    else -> null
}

@OptIn(ExperimentalForeignApi::class)
private fun mapearCapacidadesApplePay(capacidades: List<String>): ULong {
    var resultado = 0UL

    capacidades.forEach { capacidad ->
        resultado = resultado or when (capacidad.trim().uppercase()) {
            "3DS", "3D_SECURE", "3DSECURE" -> PKMerchantCapability3DS
            "EMV" -> PKMerchantCapabilityEMV
            "CREDIT", "CREDITO" -> PKMerchantCapabilityCredit
            "DEBIT", "DEBITO" -> PKMerchantCapabilityDebit
            else -> 0UL
        }
    }

    return if (resultado == 0UL) PKMerchantCapability3DS else resultado
}

private fun Double.toApplePayAmount(): String =
    ((this * 100.0).toLong() / 100.0).toString()
