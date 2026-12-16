package com.gooservis.andestral.shared

import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

actual suspend fun autenticarHuella(titulo: String): Boolean {
    val actividad = ActivityProvider.currentActivity ?: return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
    return suspendCancellableCoroutine { continuacion ->
        val cancelar = CancellationSignal()
        continuacion.invokeOnCancellation { cancelar.cancel() }
        val dialogo = BiometricPrompt.Builder(actividad)
            .setTitle(titulo)
            .setNegativeButton("Cancelar", actividad.mainExecutor) { _, _ -> if (continuacion.isActive) continuacion.resume(false) }
            .build()
        dialogo.authenticate(cancelar, actividad.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                if (continuacion.isActive) continuacion.resume(true)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (continuacion.isActive) continuacion.resume(false)
            }
        })
    }
}
