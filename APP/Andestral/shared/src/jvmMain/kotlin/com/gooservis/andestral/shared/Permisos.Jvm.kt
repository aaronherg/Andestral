package com.gooservis.andestral.shared

////////////////////////////////////////////////////////
// UBICACIÓN
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoUbicacionPrecisa() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoUbicacionPrecisa() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoUbicacionAproximada() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoUbicacionAproximada() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoUbicacionBackground() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoUbicacionBackground() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoUbicacionSiempre() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoUbicacionSiempre() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// MICROFONO
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoMicrofono() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoMicrofono() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// CAMARA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoCamara() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoCamara() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// BLUETOOTH
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoBluetooth() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoBluetooth() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoBluetoothScan() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoBluetoothScan() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// ARCHIVOS / MEDIA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoArchivos() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoArchivos() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoVideo() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoVideo() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoAudio() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoAudio() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoFotos() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoFotos() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// CONTACTOS
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoContactos() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoContactos() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// TELEFONO / SMS
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoTelefono() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoTelefono() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoSMS() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoSMS() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoLlamadas() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoLlamadas() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoHistorialLlamadas() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoHistorialLlamadas() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoVoicemail() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoVoicemail() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// NOTIFICACIONES
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoNotificaciones() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoNotificaciones() = PermisoRespuesta(true, "Permiso Otorgado")


////////////////////////////////////////////////////////
// CALENDARIO
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoCalendario() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoCalendario() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// SENSORES / ACTIVIDAD
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoSensores() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoSensores() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoActividadFisica() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoActividadFisica() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// PERMISOS ESPECIALES
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoAlarmasExactas() = PermisoRespuesta(false, "No aplica en desktop")
actual suspend fun solicitarPermisoAlarmasExactas() = PermisoRespuesta(false, "No aplica en desktop")

actual suspend fun verificarPermisoInstalarApps() = PermisoRespuesta(false, "No aplica en desktop")
actual suspend fun solicitarPermisoInstalarApps() = PermisoRespuesta(false, "No aplica en desktop")

actual suspend fun verificarPermisoOverlay() = PermisoRespuesta(false, "No aplica en desktop")
actual suspend fun solicitarPermisoOverlay() = PermisoRespuesta(false, "No aplica en desktop")

actual suspend fun verificarPermisoModificarAjustes() = PermisoRespuesta(false, "No aplica en desktop")
actual suspend fun solicitarPermisoModificarAjustes() = PermisoRespuesta(false, "No aplica en desktop")


////////////////////////////////////////////////////////
// BIOMETRIA
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoFaceID() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoFaceID() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// INTERNET / RED
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoInternet() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoInternet() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoWifi() = PermisoRespuesta(true, "Permiso Otorgado")
actual suspend fun solicitarPermisoWifi() = PermisoRespuesta(true, "Permiso Otorgado")

actual suspend fun verificarPermisoNFC() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoNFC() = PermisoRespuesta(false, "No disponible en desktop")

actual suspend fun verificarPermisoVibracion() = PermisoRespuesta(false, "No disponible en desktop")
actual suspend fun solicitarPermisoVibracion() = PermisoRespuesta(false, "No disponible en desktop")


////////////////////////////////////////////////////////
// IOS exclusivos (no aplican en desktop)
////////////////////////////////////////////////////////
actual suspend fun verificarPermisoUbicacionWhenInUse() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoUbicacionWhenInUse() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoTracking() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoTracking() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoRecordatorios() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoRecordatorios() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoSiri() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoSiri() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoMovimiento() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoMovimiento() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoHomeKit() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoHomeKit() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoMediaLibrary() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoMediaLibrary() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun verificarPermisoRedLocal() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")
actual suspend fun solicitarPermisoRedLocal() = PermisoRespuesta(true, "Este permiso no está disponible para este ecosistema")