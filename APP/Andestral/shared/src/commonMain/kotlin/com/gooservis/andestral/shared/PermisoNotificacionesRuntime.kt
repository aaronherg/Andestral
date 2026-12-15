package com.gooservis.andestral.shared

internal expect suspend fun verificarPermisoNotificacionesRuntime(): PermisoRespuesta
internal expect suspend fun solicitarPermisoNotificacionesRuntime(): PermisoRespuesta
