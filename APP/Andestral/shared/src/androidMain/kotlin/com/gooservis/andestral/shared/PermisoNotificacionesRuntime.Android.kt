package com.gooservis.andestral.shared

internal actual suspend fun verificarPermisoNotificacionesRuntime(): PermisoRespuesta =
    verificarPermisoNotificaciones()

internal actual suspend fun solicitarPermisoNotificacionesRuntime(): PermisoRespuesta =
    solicitarPermisoNotificaciones()
