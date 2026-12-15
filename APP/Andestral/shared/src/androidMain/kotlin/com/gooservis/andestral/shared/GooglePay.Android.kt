package com.gooservis.andestral.shared

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.Wallet
import com.google.android.gms.wallet.WalletConstants
import com.google.android.gms.wallet.contract.TaskResultContracts.GetPaymentDataResult
import org.json.JSONArray
import org.json.JSONObject

@Composable
actual fun GooglePayLauncher(
    solicitud: GooglePaySolicitud?,
    onResultado: (GooglePayResultado) -> Unit
) {
    val context = LocalContext.current
    val environment = if (solicitud?.environment.equals("PRODUCTION", ignoreCase = true)) {
        WalletConstants.ENVIRONMENT_PRODUCTION
    } else {
        WalletConstants.ENVIRONMENT_TEST
    }

    val paymentsClient = remember(context, environment) {
        Wallet.getPaymentsClient(
            context,
            Wallet.WalletOptions.Builder()
                .setEnvironment(environment)
                .build()
        )
    }

    val launcher = rememberLauncherForActivityResult(GetPaymentDataResult()) { taskResult ->
        when (taskResult.status.statusCode) {
            CommonStatusCodes.SUCCESS -> {
                val paymentData = taskResult.result
                val raw = paymentData?.toJson()
                if (raw.isNullOrBlank()) {
                    onResultado(GooglePayResultado.Error("Google Pay no devolvió los datos del pago"))
                } else {
                    runCatching {
                        extraerResultadoGooglePay(
                            raw = raw,
                            tokenSimulado = solicitud?.gateway.equals("example", ignoreCase = true)
                        )
                    }
                        .onSuccess { onResultado(GooglePayResultado.Aprobado(it)) }
                        .onFailure {
                            onResultado(
                                GooglePayResultado.Error(
                                    it.message ?: "No fue posible leer la respuesta de Google Pay"
                                )
                            )
                        }
                }
            }

            CommonStatusCodes.CANCELED -> onResultado(GooglePayResultado.Cancelado)

            else -> onResultado(
                GooglePayResultado.Error(
                    taskResult.status.statusMessage
                        ?: "Google Pay no pudo completar la operación (${taskResult.status.statusCode})"
                )
            )
        }
    }

    LaunchedEffect(solicitud?.requestId) {
        val actual = solicitud ?: return@LaunchedEffect

        runCatching {
            val readyRequest = IsReadyToPayRequest.fromJson(crearIsReadyToPayJson(actual).toString())
            paymentsClient.isReadyToPay(readyRequest).addOnCompleteListener { readyTask ->
                if (!readyTask.isSuccessful || readyTask.result != true) {
                    onResultado(
                        GooglePayResultado.Error(
                            "Google Pay no está disponible en este dispositivo o no tiene un método de pago compatible"
                        )
                    )
                    return@addOnCompleteListener
                }

                runCatching {
                    val paymentRequest = PaymentDataRequest.fromJson(crearPaymentDataRequestJson(actual).toString())
                    paymentsClient.loadPaymentData(paymentRequest)
                }.onSuccess { task ->
                    task.addOnCompleteListener { completed -> launcher.launch(completed) }
                }.onFailure {
                    onResultado(
                        GooglePayResultado.Error(
                            it.message ?: "No fue posible abrir Google Pay"
                        )
                    )
                }
            }
        }.onFailure {
            onResultado(
                GooglePayResultado.Error(
                    it.message ?: "No fue posible preparar Google Pay"
                )
            )
        }
    }
}

private fun crearIsReadyToPayJson(solicitud: GooglePaySolicitud): JSONObject = JSONObject()
    .put("apiVersion", 2)
    .put("apiVersionMinor", 0)
    .put(
        "allowedPaymentMethods",
        JSONArray().put(
            JSONObject()
                .put("type", "CARD")
                .put(
                    "parameters",
                    JSONObject()
                        .put("allowedAuthMethods", JSONArray(solicitud.allowedAuthMethods))
                        .put("allowedCardNetworks", JSONArray(solicitud.allowedCardNetworks))
                )
        )
    )

private fun crearPaymentDataRequestJson(solicitud: GooglePaySolicitud): JSONObject {
    require(solicitud.gateway.isNotBlank()) { "cPay no devolvió el gateway de Google Pay" }
    require(solicitud.gatewayMerchantId.isNotBlank()) {
        "cPay no devolvió el gatewayMerchantId de Google Pay"
    }

    val cardParameters = JSONObject()
        .put("allowedAuthMethods", JSONArray(solicitud.allowedAuthMethods))
        .put("allowedCardNetworks", JSONArray(solicitud.allowedCardNetworks))
        .put("billingAddressRequired", true)
        .put(
            "billingAddressParameters",
            JSONObject()
                .put("format", "FULL")
                .put("phoneNumberRequired", true)
        )

    val tokenization = JSONObject()
        .put("type", "PAYMENT_GATEWAY")
        .put(
            "parameters",
            JSONObject()
                .put("gateway", solicitud.gateway)
                .put("gatewayMerchantId", solicitud.gatewayMerchantId)
        )

    val merchantInfo = JSONObject().put("merchantName", solicitud.merchantName)
    if (!solicitud.merchantId.isNullOrBlank()) {
        merchantInfo.put("merchantId", solicitud.merchantId)
    }

    return JSONObject()
        .put("apiVersion", 2)
        .put("apiVersionMinor", 0)
        .put("emailRequired", true)
        .put("merchantInfo", merchantInfo)
        .put(
            "allowedPaymentMethods",
            JSONArray().put(
                JSONObject()
                    .put("type", "CARD")
                    .put("parameters", cardParameters)
                    .put("tokenizationSpecification", tokenization)
            )
        )
        .put(
            "transactionInfo",
            JSONObject()
                .put("totalPriceStatus", "FINAL")
                .put("totalPrice", formatearMontoGooglePay(solicitud.monto))
                .put("currencyCode", solicitud.moneda)
                .put("countryCode", solicitud.pais)
        )
}

private fun extraerResultadoGooglePay(
    raw: String,
    tokenSimulado: Boolean
): GooglePayDatosPago {
    val root = JSONObject(raw)
    val paymentMethodData = root.getJSONObject("paymentMethodData")
    val tokenOriginal = paymentMethodData
        .getJSONObject("tokenizationData")
        .getString("token")
        .trim()

    require(tokenOriginal.isNotBlank()) { "Google Pay no devolvió un token de pago" }

    val token = if (tokenSimulado && !tokenOriginal.startsWith("{")) {
        JSONObject()
            .put("testToken", tokenOriginal)
            .put("simulated", true)
            .toString()
    } else {
        tokenOriginal
    }

    val info = paymentMethodData.optJSONObject("info")
    val billing = info?.optJSONObject("billingAddress")

    return GooglePayDatosPago(
        tokenJson = token,
        email = root.optString("email").takeIf { it.isNotBlank() },
        nombre = billing?.optString("name")?.takeIf { it.isNotBlank() },
        telefono = billing?.optString("phoneNumber")?.takeIf { it.isNotBlank() },
        provincia = billing?.optString("administrativeArea")?.takeIf { it.isNotBlank() },
        ciudad = billing?.optString("locality")?.takeIf { it.isNotBlank() },
        codigoPostal = billing?.optString("postalCode")?.takeIf { it.isNotBlank() },
        calle = billing?.optString("address1")?.takeIf { it.isNotBlank() },
        numero = billing?.optString("address2")?.takeIf { it.isNotBlank() },
        tarjetaUltimos4 = info?.optString("cardDetails")?.takeIf { it.isNotBlank() }
    )
}

private fun formatearMontoGooglePay(monto: Double): String =
    ((monto * 100.0).toLong() / 100.0).toString().let { valor ->
        if ('.' !in valor) "$valor.00"
        else {
            val decimales = valor.substringAfter('.')
            when (decimales.length) {
                0 -> "${valor}00"
                1 -> "${valor}0"
                else -> valor
            }
        }
    }
