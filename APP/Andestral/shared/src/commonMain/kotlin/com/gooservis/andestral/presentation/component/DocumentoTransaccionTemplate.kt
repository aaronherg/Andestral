package com.gooservis.andestral.presentation.component

data class DocumentoTransaccionDatos(
    val monto: String,
    val plan: String,
    val modalidad: String,
    val metodo: String,
    val tarjeta: String,
    val fecha: String,
    val referencia: String,
    val qr: String
)

object DocumentoTransaccionTemplate {
    fun crear(datos: DocumentoTransaccionDatos): DocumentoVisualTemplate = DocumentoVisualTemplate(
        tipo = DocumentoVisualTemplateTipo.TRANSACCION,
        fondo = "bg_principal.png",
        logo = "logotipo_clean.png",
        marca = "Andestral",
        titulo = "Transacción completada",
        subtitulo = "",
        qrEtiqueta = "Código QR para confirmar la transacción",
        montoEtiqueta = "Monto total de la transacción",
        monto = datos.monto,
        plan = datos.plan,
        modalidad = datos.modalidad,
        metodo = datos.metodo,
        tarjeta = datos.tarjeta,
        fecha = datos.fecha,
        referencia = datos.referencia,
        qr = datos.qr
    )
}
