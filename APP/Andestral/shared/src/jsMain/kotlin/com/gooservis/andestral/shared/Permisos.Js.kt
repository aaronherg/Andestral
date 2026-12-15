package com.gooservis.andestral.shared

import kotlinx.browser.window
import web.globals.isSecureContext
import web.notifications.Notification
import web.notifications.NotificationPermission
import web.notifications.default
import web.notifications.denied
import web.notifications.granted
import web.notifications.requestPermission

////////////////////////////////////////////////////////
// UBICACIÓN
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoUbicacionPrecisa() = permisoWeb("geolocation")
actual suspend fun solicitarPermisoUbicacionPrecisa() = permisoWeb("geolocation")

actual suspend fun verificarPermisoUbicacionAproximada() = permisoWeb("geolocation")
actual suspend fun solicitarPermisoUbicacionAproximada() = permisoWeb("geolocation")

actual suspend fun verificarPermisoUbicacionBackground() =
    PermisoRespuesta(true, "No aplica en web")

actual suspend fun solicitarPermisoUbicacionBackground() =
    PermisoRespuesta(true, "No aplica en web")

actual suspend fun verificarPermisoUbicacionSiempre() =
    PermisoRespuesta(true, "No aplica en web")

actual suspend fun solicitarPermisoUbicacionSiempre() =
    PermisoRespuesta(true, "No aplica en web")


////////////////////////////////////////////////////////
// MICROFONO
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoMicrofono() = permisoWeb("microphone")
actual suspend fun solicitarPermisoMicrofono() = permisoWeb("microphone")


////////////////////////////////////////////////////////
// CAMARA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoCamara() = permisoWeb("camera")
actual suspend fun solicitarPermisoCamara() = permisoWeb("camera")


////////////////////////////////////////////////////////
// BLUETOOTH
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoBluetooth() =
    PermisoRespuesta(true, "Bluetooth no soportado directamente en todos los navegadores")

actual suspend fun solicitarPermisoBluetooth() =
    PermisoRespuesta(true, "Bluetooth no soportado directamente en todos los navegadores")

actual suspend fun verificarPermisoBluetoothScan() =
    PermisoRespuesta(true, "No aplica en web")

actual suspend fun solicitarPermisoBluetoothScan() =
    PermisoRespuesta(true, "No aplica en web")


////////////////////////////////////////////////////////
// ARCHIVOS / MEDIA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoArchivos() =
    PermisoRespuesta(true, "Acceso gestionado por input file")

actual suspend fun solicitarPermisoArchivos() =
    PermisoRespuesta(true, "Acceso gestionado por input file")

actual suspend fun verificarPermisoVideo() = permisoWeb("camera")
actual suspend fun solicitarPermisoVideo() = permisoWeb("camera")

actual suspend fun verificarPermisoAudio() = permisoWeb("microphone")
actual suspend fun solicitarPermisoAudio() = permisoWeb("microphone")

actual suspend fun verificarPermisoFotos() =
    PermisoRespuesta(true, "Acceso gestionado por input file")

actual suspend fun solicitarPermisoFotos() =
    PermisoRespuesta(true, "Acceso gestionado por input file")


////////////////////////////////////////////////////////
// CONTACTOS
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoContactos() =
    PermisoRespuesta(false, "No disponible en web estándar")

actual suspend fun solicitarPermisoContactos() =
    PermisoRespuesta(false, "No disponible en web estándar")


////////////////////////////////////////////////////////
// TELEFONO / SMS
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoTelefono() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoTelefono() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun verificarPermisoSMS() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoSMS() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun verificarPermisoLlamadas() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoLlamadas() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun verificarPermisoHistorialLlamadas() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoHistorialLlamadas() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun verificarPermisoVoicemail() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoVoicemail() =
    PermisoRespuesta(false, "No disponible en web")


////////////////////////////////////////////////////////
// NOTIFICACIONES
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoNotificaciones(): PermisoRespuesta {
    if (!notificacionesDisponiblesEnEsteContexto()) {
        return PermisoRespuesta(true, "Las notificaciones no están disponibles en este contexto Web")
    }

    return permisoNotificacionesRespuesta(Notification.permission)
}

actual suspend fun solicitarPermisoNotificaciones(): PermisoRespuesta {
    if (!notificacionesDisponiblesEnEsteContexto()) {
        return PermisoRespuesta(true, "Las notificaciones no están disponibles en este contexto Web")
    }

    return try {
        permisoNotificacionesRespuesta(Notification.requestPermission())
    } catch (error: Throwable) {
        PermisoRespuesta(false, error.message ?: "No fue posible solicitar el permiso de notificaciones")
    }
}

internal actual suspend fun verificarPermisoNotificacionesRuntime(): PermisoRespuesta =
    verificarPermisoNotificaciones()

internal actual suspend fun solicitarPermisoNotificacionesRuntime(): PermisoRespuesta =
    solicitarPermisoNotificaciones()


////////////////////////////////////////////////////////
// CALENDARIO
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoCalendario() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoCalendario() =
    PermisoRespuesta(false, "No disponible en web")


////////////////////////////////////////////////////////
// SENSORES / ACTIVIDAD
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoSensores() =
    PermisoRespuesta(false, "Limitado en web")

actual suspend fun solicitarPermisoSensores() =
    PermisoRespuesta(false, "Limitado en web")

actual suspend fun verificarPermisoActividadFisica() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoActividadFisica() =
    PermisoRespuesta(false, "No disponible en web")


////////////////////////////////////////////////////////
// PERMISOS ESPECIALES
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoAlarmasExactas() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun solicitarPermisoAlarmasExactas() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun verificarPermisoInstalarApps() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun solicitarPermisoInstalarApps() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun verificarPermisoOverlay() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun solicitarPermisoOverlay() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun verificarPermisoModificarAjustes() =
    PermisoRespuesta(false, "No aplica en web")

actual suspend fun solicitarPermisoModificarAjustes() =
    PermisoRespuesta(false, "No aplica en web")


////////////////////////////////////////////////////////
// BIOMETRIA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoFaceID() =
    PermisoRespuesta(false, "No disponible en web")

actual suspend fun solicitarPermisoFaceID() =
    PermisoRespuesta(false, "No disponible en web")


////////////////////////////////////////////////////////
// INTERNET / RED
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoInternet() =
    PermisoRespuesta(true, "Siempre disponible en web")

actual suspend fun solicitarPermisoInternet() =
    PermisoRespuesta(true, "Siempre disponible en web")

actual suspend fun verificarPermisoWifi() =
    PermisoRespuesta(true, "No requiere permiso en web")

actual suspend fun solicitarPermisoWifi() =
    PermisoRespuesta(true, "No requiere permiso en web")

actual suspend fun verificarPermisoNFC() =
    PermisoRespuesta(false, "Limitado en web")

actual suspend fun solicitarPermisoNFC() =
    PermisoRespuesta(false, "Limitado en web")

actual suspend fun verificarPermisoVibracion() =
    PermisoRespuesta(true, "Disponible en algunos navegadores")

actual suspend fun solicitarPermisoVibracion() =
    PermisoRespuesta(true, "Disponible en algunos navegadores")


////////////////////////////////////////////////////////
// IOS exclusivos (no aplican en web)
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoUbicacionWhenInUse() = noAplica()
actual suspend fun solicitarPermisoUbicacionWhenInUse() = noAplica()
actual suspend fun verificarPermisoTracking() = noAplica()
actual suspend fun solicitarPermisoTracking() = noAplica()
actual suspend fun verificarPermisoRecordatorios() = noAplica()
actual suspend fun solicitarPermisoRecordatorios() = noAplica()
actual suspend fun verificarPermisoSiri() = noAplica()
actual suspend fun solicitarPermisoSiri() = noAplica()
actual suspend fun verificarPermisoMovimiento() = noAplica()
actual suspend fun solicitarPermisoMovimiento() = noAplica()
actual suspend fun verificarPermisoHomeKit() = noAplica()
actual suspend fun solicitarPermisoHomeKit() = noAplica()
actual suspend fun verificarPermisoMediaLibrary() = noAplica()
actual suspend fun solicitarPermisoMediaLibrary() = noAplica()
actual suspend fun verificarPermisoRedLocal() = noAplica()
actual suspend fun solicitarPermisoRedLocal() = noAplica()


////////////////////////////////////////////////////////
// HELPERS
////////////////////////////////////////////////////////

private suspend fun permisoWeb(nombre: String): PermisoRespuesta {
    return try {
        val status = js("navigator.permissions.query({ name: nombre })")
        PermisoRespuesta(true, "Permiso consultado")
    } catch (e: dynamic) {
        PermisoRespuesta(true, "Navegador no soporta permisos detallados")
    }
}

private fun permisoNotificacionesRespuesta(permission: NotificationPermission): PermisoRespuesta = when (permission) {
    NotificationPermission.granted -> PermisoRespuesta(true, "Permiso otorgado")
    NotificationPermission.denied -> PermisoRespuesta(
        false,
        "Permiso denegado. Actívalo desde la configuración del navegador."
    )
    NotificationPermission.default -> PermisoRespuesta(false, "Permiso no otorgado")
    else -> PermisoRespuesta(false, "No fue posible determinar el permiso de notificaciones")
}

private fun notificacionesDisponiblesEnEsteContexto(): Boolean {
    if (!isSecureContext) return false

    val userAgent = window.navigator.userAgent.lowercase()
    val esIos = userAgent.contains("iphone") ||
        userAgent.contains("ipad") ||
        userAgent.contains("ipod") ||
        (userAgent.contains("macintosh") && window.navigator.maxTouchPoints > 1)

    if (esIos && !window.matchMedia("(display-mode: standalone)").matches) {
        return false
    }

    return try {
        Notification.permission
        true
    } catch (_: Throwable) {
        false
    }
}

private fun noAplica() =
    PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")