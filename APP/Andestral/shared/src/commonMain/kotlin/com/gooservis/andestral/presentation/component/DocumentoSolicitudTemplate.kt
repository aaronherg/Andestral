package com.gooservis.andestral.presentation.component

data class DocumentoSolicitudDatos(
    val monto: String,
    val plan: String,
    val modalidad: String,
    val metodo: String,
    val fecha: String,
    val referencia: String,
    val qr: String
)

object DocumentoSolicitudTemplate {
    fun crear(datos: DocumentoSolicitudDatos): DocumentoVisualTemplate = DocumentoVisualTemplate(
        tipo = DocumentoVisualTemplateTipo.SOLICITUD,
        fondo = "bg_principal.png",
        logo = "logotipo_clean.png",
        marca = "Andestral",
        titulo = "Solicitud pendiente",
        subtitulo = "Suscripción pendiente de validación",
        qrEtiqueta = "Código QR de la solicitud",
        montoEtiqueta = "Monto de la solicitud",
        monto = datos.monto,
        plan = datos.plan,
        modalidad = datos.modalidad,
        metodo = datos.metodo,
        tarjeta = "",
        fecha = datos.fecha,
        referencia = datos.referencia,
        qr = datos.qr
    )
}
