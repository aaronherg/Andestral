package com.gooservis.andestral.presentation.component

enum class DocumentoVisualTemplateTipo {
    SOLICITUD,
    TRANSACCION
}

data class DocumentoVisualTemplate(
    val tipo: DocumentoVisualTemplateTipo,
    val fondo: String,
    val logo: String,
    val marca: String,
    val titulo: String,
    val subtitulo: String,
    val qrEtiqueta: String,
    val montoEtiqueta: String,
    val monto: String,
    val plan: String,
    val modalidad: String,
    val metodo: String,
    val tarjeta: String,
    val fecha: String,
    val referencia: String,
    val qr: String
) {
    fun encodeToByteArray(): ByteArray = buildString {
        append("template=").append(tipo.name).append('\n')
        append("status=").append(if (tipo == DocumentoVisualTemplateTipo.SOLICITUD) "PENDIENTE" else "COMPLETADA").append('\n')
        append("background=").append(limpiar(fondo)).append('\n')
        append("logo=").append(limpiar(logo)).append('\n')
        append("brand=").append(limpiar(marca)).append('\n')
        append("title=").append(limpiar(titulo)).append('\n')
        append("subtitle=").append(limpiar(subtitulo)).append('\n')
        append("qrLabel=").append(limpiar(qrEtiqueta)).append('\n')
        append("amountLabel=").append(limpiar(montoEtiqueta)).append('\n')
        append("amount=").append(limpiar(monto)).append('\n')
        append("plan=").append(limpiar(plan)).append('\n')
        append("modality=").append(limpiar(modalidad)).append('\n')
        append("method=").append(limpiar(metodo)).append('\n')
        append("last4=").append(limpiar(tarjeta)).append('\n')
        append("date=").append(limpiar(fecha)).append('\n')
        append("confirmation=").append(limpiar(referencia)).append('\n')
        append("qr=").append(limpiar(qr))
    }.encodeToByteArray()
}

private fun limpiar(value: String): String = value
    .replace("\n", " ")
    .replace("\r", " ")
    .trim()
