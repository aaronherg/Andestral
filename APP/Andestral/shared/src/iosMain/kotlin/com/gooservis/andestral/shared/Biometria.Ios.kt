package com.gooservis.andestral.shared



actual suspend fun autenticarHuella(titulo: String): Boolean = solicitarPermisoFaceID().status
