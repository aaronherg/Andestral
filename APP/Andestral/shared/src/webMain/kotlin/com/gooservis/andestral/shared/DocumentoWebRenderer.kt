package com.gooservis.andestral.shared

import io.github.goquati.qr.QrCode

private const val WEB_VISUAL_HEADER = "POSOREON_VISUAL_CARD_RECEIPT_V1"
private const val WEB_RECEIPT_FONT = "Roboto,Arial,Helvetica,sans-serif"

internal data class DocumentoWebFormato(
    val mime: String,
    val extension: String
)

internal data class DocumentoWebSvg(
    val contenido: String,
    val ancho: Int,
    val alto: Int
)

internal data class DocumentoWebRecursos(
    val fondo: String,
    val logo: String
)

private data class VisualReceiptDataWeb(
    val template: String,
    val background: String,
    val logo: String,
    val brand: String,
    val title: String,
    val subtitle: String,
    val qrLabel: String,
    val amountLabel: String,
    val amount: String,
    val plan: String,
    val modality: String,
    val method: String,
    val last4: String,
    val date: String,
    val confirmation: String,
    val qr: String
)

internal object DocumentoWebRenderer {

    fun recursos(doc: ByteArray): DocumentoWebRecursos? {
        val texto = doc.decodeToString()
        if (!texto.startsWith(WEB_VISUAL_HEADER)) return null
        val data = parseVisualReceipt(texto)
        return DocumentoWebRecursos(data.background, data.logo)
    }

    fun generarSvg(
        doc: ByteArray,
        fondoDataUrl: String? = null,
        logoDataUrl: String? = null
    ): DocumentoWebSvg {
        val texto = doc.decodeToString()
        return if (texto.startsWith(WEB_VISUAL_HEADER)) {
            val data = parseVisualReceipt(texto)
            if (data.template.equals("SOLICITUD", true)) {
                renderizarSolicitud(data, fondoDataUrl, logoDataUrl)
            } else {
                renderizarTransaccion(data, fondoDataUrl, logoDataUrl)
            }
        } else {
            renderizarTexto(texto)
        }
    }

    fun formato(bytes: ByteArray): DocumentoWebFormato = when {
        esPng(bytes) -> DocumentoWebFormato("image/png", "png")
        esJpeg(bytes) -> DocumentoWebFormato("image/jpeg", "jpg")
        esGif(bytes) -> DocumentoWebFormato("image/gif", "gif")
        esWebp(bytes) -> DocumentoWebFormato("image/webp", "webp")
        esSvg(bytes) -> DocumentoWebFormato("image/svg+xml", "svg")
        else -> DocumentoWebFormato("application/octet-stream", "bin")
    }

    private fun parseVisualReceipt(text: String): VisualReceiptDataWeb {
        val values = text.lineSequence()
            .drop(1)
            .mapNotNull { line ->
                val index = line.indexOf('=')
                if (index <= 0) null else line.substring(0, index) to line.substring(index + 1)
            }
            .toMap()

        return VisualReceiptDataWeb(
            template = values["template"].orEmpty().ifBlank {
                if (values["status"].equals("PENDIENTE", true)) "SOLICITUD" else "TRANSACCION"
            },
            background = values["background"].orEmpty().ifBlank { "bg_principal.png" },
            logo = values["logo"].orEmpty().ifBlank { "logotipo_clean.png" },
            brand = values["brand"].orEmpty().ifBlank { "Andestral" },
            title = values["title"].orEmpty(),
            subtitle = values["subtitle"].orEmpty(),
            qrLabel = values["qrLabel"].orEmpty(),
            amountLabel = values["amountLabel"].orEmpty(),
            amount = values["amount"].orEmpty(),
            plan = values["plan"].orEmpty(),
            modality = values["modality"].orEmpty(),
            method = values["method"].orEmpty(),
            last4 = values["last4"].orEmpty(),
            date = values["date"].orEmpty(),
            confirmation = values["confirmation"].orEmpty(),
            qr = values["qr"].orEmpty()
        )
    }

    /** Coordenadas, tamaños y baselines replican Documentos.Android.kt. */
    private fun renderizarTransaccion(
        data: VisualReceiptDataWeb,
        fondoDataUrl: String?,
        logoDataUrl: String?
    ): DocumentoWebSvg {
        val width = 1080
        val height = 1920
        val green = "#45CE8A"
        val text = "#26262A"
        val muted = "#707076"
        val qrPayload = data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON" } }

        val svg = buildString {
            append(svgInicio(width, height, fondoDataUrl))
            append(definicionesSvg())
            append("<rect x=\"138\" y=\"195\" width=\"804\" height=\"1393\" rx=\"46\" fill=\"#FAFAFA\"/>")

            append("<circle cx=\"540\" cy=\"285\" r=\"42\" fill=\"none\" stroke=\"")
                .append(green).append("\" stroke-width=\"7\"/>")
            append("<path d=\"M522 285 L536 299 L561 268\" fill=\"none\" stroke=\"")
                .append(green).append("\" stroke-width=\"5\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>")

            append(textoCentrado(data.title.ifBlank { "Transacción completada" }, 375, 43, text, true))
            append(qrSvg(qrPayload, 455, 312.5, 430.0, logoDataUrl))
            append(textoCentrado(data.qrLabel.ifBlank { "Código QR para confirmar la transacción" }, 920, 27, muted, false))

            append("<line x1=\"205\" y1=\"960\" x2=\"875\" y2=\"960\" stroke=\"#CDCDD0\" stroke-width=\"2\"/>")
            append(textoCentrado(data.amountLabel.ifBlank { "Monto total de la transacción" }, 1010, 30, muted, false))
            append(textoCentrado(data.amount, 1080, 56, text, false))
            append("<line x1=\"205\" y1=\"1125\" x2=\"875\" y2=\"1125\" stroke=\"#CDCDD0\" stroke-width=\"2\"/>")

            append(campo("Plan", data.plan, 1185, 205, 875, 27, 31))
            append(campo("Modalidad", data.modality, 1275, 205, 875, 27, 31))
            append(campo("Método", data.method, 1365, 205, 875, 27, 31))
            if (data.last4.isNotBlank()) {
                append(campo("Tarjeta", "•••• •••• •••• ${data.last4}", 1455, 205, 875, 27, 31))
            }
            append(campo("Fecha", data.date, 1530, 205, 520, 22, 24))
            append(campo("Confirmación", data.confirmation, 1530, 555, 875, 22, 24))

            append(marcaSvg(data.brand, logoDataUrl))
            append("</svg>")
        }

        return DocumentoWebSvg(svg, width, height)
    }

    /** Coordenadas, tamaños y baselines replican Documentos.Android.kt. */
    private fun renderizarSolicitud(
        data: VisualReceiptDataWeb,
        fondoDataUrl: String?,
        logoDataUrl: String?
    ): DocumentoWebSvg {
        val width = 1080
        val height = 1920
        val accent = "#F4B860"
        val text = "#26262A"
        val muted = "#707076"
        val qrPayload = data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON|SOLICITUD" } }

        val svg = buildString {
            append(svgInicio(width, height, fondoDataUrl))
            append(definicionesSvg())
            append("<rect x=\"165\" y=\"245\" width=\"750\" height=\"1260\" rx=\"42\" fill=\"#FAFAFA\"/>")

            append("<circle cx=\"540\" cy=\"353\" r=\"42\" fill=\"none\" stroke=\"")
                .append(accent).append("\" stroke-width=\"7\"/>")
            append("<path d=\"M540 353 L540 327 M540 353 L558 365\" fill=\"none\" stroke=\"")
                .append(accent).append("\" stroke-width=\"7\" stroke-linecap=\"round\"/>")

            append(textoCentrado(data.title.ifBlank { "Solicitud pendiente" }, 445, 46, text, true))
            if (data.subtitle.isNotBlank()) {
                append(textoCentrado(data.subtitle, 493, 27, muted, false))
            }

            append(qrSvg(qrPayload, 410, 335.0, 545.0, logoDataUrl))
            append(textoCentrado(data.qrLabel.ifBlank { "Código QR de la solicitud" }, 997, 27, muted, false))

            append("<line x1=\"230\" y1=\"1045\" x2=\"850\" y2=\"1045\" stroke=\"#CDCDD0\" stroke-width=\"2\"/>")
            append(textoCentrado(data.amountLabel.ifBlank { "Monto de la solicitud" }, 1100, 28, muted, false))
            append(textoCentrado(data.amount, 1170, 52, text, false))
            append("<line x1=\"230\" y1=\"1210\" x2=\"850\" y2=\"1210\" stroke=\"#CDCDD0\" stroke-width=\"2\"/>")

            append(campo("Plan", data.plan, 1265, 230, 850, 27, 31))
            append(campo("Modalidad", data.modality, 1345, 230, 850, 27, 31))
            append(campo("Método", data.method, 1425, 230, 850, 27, 31))

            append(textoCentrado("${data.confirmation}  ·  ${data.date}", 1585, 27, "#FFFFFF", true))
            append(textoCentrado("Conserva este comprobante mientras tu solicitud es validada", 1630, 23, "#FFFFFF", false, 0.65))
            append(marcaSvg(data.brand, logoDataUrl))
            append("</svg>")
        }

        return DocumentoWebSvg(svg, width, height)
    }

    private fun renderizarTexto(texto: String): DocumentoWebSvg {
        val lineas = texto.lineSequence()
            .map { it.replace(Regex("[\\u0000-\\u001F&&[^\\n\\r\\t]]"), "") }
            .filter { it.isNotBlank() }
            .flatMap { cortar(it, 58).asSequence() }
            .take(55)
            .toList()

        val width = 760
        val height = maxOf(900, 180 + lineas.size * 32)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width)
                .append("\" height=\"").append(height).append("\" viewBox=\"0 0 ").append(width).append(' ').append(height).append("\">")
            append("<rect width=\"").append(width).append("\" height=\"").append(height).append("\" fill=\"#FFFFFF\"/>")
            append("<style>text{font-family:monospace;font-size:22px;fill:#111}</style>")
            lineas.forEachIndexed { index, linea ->
                append("<text x=\"35\" y=\"").append(65 + index * 32).append("\">")
                    .append(xml(linea)).append("</text>")
            }
            append("</svg>")
        }
        return DocumentoWebSvg(svg, width, height)
    }

    private fun svgInicio(width: Int, height: Int, fondoDataUrl: String?): String = buildString {
        append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"")
            .append(width).append("\" height=\"").append(height).append("\" viewBox=\"0 0 ")
            .append(width).append(' ').append(height).append("\">")
        append("<rect width=\"").append(width).append("\" height=\"").append(height).append("\" fill=\"#18131D\"/>")
        if (!fondoDataUrl.isNullOrBlank()) {
            append("<image x=\"0\" y=\"0\" width=\"").append(width).append("\" height=\"").append(height)
                .append("\" preserveAspectRatio=\"xMidYMid slice\" href=\"").append(xml(fondoDataUrl)).append("\"/>")
        }
    }

    private fun definicionesSvg(): String =
        "<defs>" +
            "<filter id=\"darkLogo\" color-interpolation-filters=\"sRGB\">" +
            "<feFlood flood-color=\"#26262A\" result=\"flood\"/>" +
            "<feComposite in=\"flood\" in2=\"SourceAlpha\" operator=\"in\"/>" +
            "</filter>" +
            "</defs>"

    private fun qrSvg(payload: String, size: Int, left: Double, top: Double, logoDataUrl: String?): String {
        val qr = QrCode.encodeText(payload, QrCode.Ecc.HIGH)
        val margin = 1
        val inputSize = qr.size + margin * 2
        val multiple = (size / inputSize).coerceAtLeast(1)
        val leftPadding = (size - qr.size * multiple) / 2.0
        val topPadding = (size - qr.size * multiple) / 2.0
        val cleanSize = size * 0.34
        val cleanLeft = left + size / 2.0 - cleanSize / 2.0
        val cleanTop = top + size / 2.0 - cleanSize / 2.0
        val plateSize = size * 0.31
        val plateLeft = left + size / 2.0 - plateSize / 2.0
        val plateTop = top + size / 2.0 - plateSize / 2.0
        val logoSize = size * 0.165
        val logoLeft = left + size / 2.0 - logoSize / 2.0
        val logoTop = top + size / 2.0 - logoSize / 2.0

        return buildString {
            append("<rect x=\"").append(decimal(left)).append("\" y=\"").append(decimal(top)).append("\" width=\"")
                .append(size).append("\" height=\"").append(size).append("\" fill=\"#FFFFFF\"/>")

            for (y in 0 until qr.size) {
                for (x in 0 until qr.size) {
                    if (!qr[x, y]) continue
                    append("<rect x=\"").append(decimal(left + leftPadding + x * multiple))
                        .append("\" y=\"").append(decimal(top + topPadding + y * multiple))
                        .append("\" width=\"").append(multiple)
                        .append("\" height=\"").append(multiple)
                        .append("\" fill=\"#000000\"/>")
                }
            }

            append("<rect x=\"").append(decimal(cleanLeft)).append("\" y=\"").append(decimal(cleanTop))
                .append("\" width=\"").append(decimal(cleanSize)).append("\" height=\"").append(decimal(cleanSize))
                .append("\" fill=\"#FFFFFF\"/>")
            append("<rect x=\"").append(decimal(plateLeft)).append("\" y=\"").append(decimal(plateTop))
                .append("\" width=\"").append(decimal(plateSize)).append("\" height=\"").append(decimal(plateSize))
                .append("\" rx=\"").append(decimal(size * 0.04)).append("\" fill=\"#FFFFFF\"/>")
            if (!logoDataUrl.isNullOrBlank()) {
                append("<image x=\"").append(decimal(logoLeft)).append("\" y=\"").append(decimal(logoTop))
                    .append("\" width=\"").append(decimal(logoSize)).append("\" height=\"").append(decimal(logoSize))
                    .append("\" preserveAspectRatio=\"xMidYMid meet\" href=\"").append(xml(logoDataUrl))
                    .append("\" filter=\"url(#darkLogo)\"/>")
            }
        }
    }

    private fun campo(
        label: String,
        value: String,
        y: Int,
        left: Int,
        right: Int,
        labelSize: Int,
        valueSize: Int
    ): String {
        val safe = value.ifBlank { "—" }
        val available = right - left
        val fittedSize = ajustarFuente(safe, valueSize, available)
        return buildString {
            append("<text x=\"").append(left).append("\" y=\"").append(y)
                .append("\" font-family=\"").append(WEB_RECEIPT_FONT).append("\" font-size=\"").append(labelSize)
                .append("\" fill=\"#707076\">").append(xml(label)).append("</text>")
            append("<text x=\"").append(left).append("\" y=\"").append(y + 38)
                .append("\" font-family=\"").append(WEB_RECEIPT_FONT).append("\" font-size=\"").append(fittedSize)
                .append("\" font-weight=\"700\" fill=\"#26262A\">").append(xml(safe)).append("</text>")
        }
    }

    private fun ajustarFuente(value: String, inicial: Int, ancho: Int): Int {
        var size = inicial
        while (size > 18 && estimarAncho(value, size) > ancho) size--
        return size
    }

    private fun estimarAncho(value: String, fontSize: Int): Double = value.sumOf { c ->
        when {
            c == ' ' -> fontSize * 0.28
            c.isUpperCase() -> fontSize * 0.64
            c.isDigit() -> fontSize * 0.56
            else -> fontSize * 0.52
        }
    }

    private fun textoCentrado(
        value: String,
        baseline: Int,
        size: Int,
        color: String,
        bold: Boolean,
        opacity: Double = 1.0
    ): String = buildString {
        append("<text x=\"540\" y=\"").append(baseline)
            .append("\" text-anchor=\"middle\" font-family=\"").append(WEB_RECEIPT_FONT).append("\" font-size=\"")
            .append(size).append("\" fill=\"").append(color).append("\"")
        if (bold) append(" font-weight=\"700\"")
        if (opacity < 1.0) append(" opacity=\"").append(decimal(opacity)).append("\"")
        append('>').append(xml(value)).append("</text>")
    }

    /** Footer alineado con right=1050, bottom=1892 y logoMax=112 de Android. */
    private fun marcaSvg(marca: String, logoDataUrl: String?): String {
        val text = marca.ifBlank { "Andestral" }
        return buildString {
            if (logoDataUrl.isNullOrBlank()) {
                append("<text x=\"1050\" y=\"1868\" text-anchor=\"end\" font-family=\"").append(WEB_RECEIPT_FONT)
                    .append("\" font-size=\"48\" font-weight=\"700\" fill=\"#FFFFFF\">")
                    .append(xml(text)).append("</text>")
            } else {
                append("<text x=\"920\" y=\"1856\" text-anchor=\"end\" font-family=\"").append(WEB_RECEIPT_FONT)
                    .append("\" font-size=\"48\" font-weight=\"700\" fill=\"#FFFFFF\">")
                    .append(xml(text)).append("</text>")
                append("<image x=\"938\" y=\"1780\" width=\"112\" height=\"112\" preserveAspectRatio=\"xMaxYMax meet\" href=\"")
                    .append(xml(logoDataUrl)).append("\"/>")
            }
        }
    }

    private fun cortar(value: String, max: Int): List<String> {
        if (value.isBlank()) return emptyList()
        val resultado = mutableListOf<String>()
        var restante = value.trim()
        while (restante.length > max) {
            var corte = restante.lastIndexOf(' ', max)
            if (corte <= 0) corte = max
            resultado += restante.substring(0, corte).trim()
            restante = restante.substring(corte).trim()
        }
        if (restante.isNotBlank()) resultado += restante
        return resultado
    }

    private fun xml(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun decimal(value: Double): String {
        val entero = value.toInt()
        return if (value == entero.toDouble()) entero.toString() else value.toString()
    }

    private fun esSvg(bytes: ByteArray): Boolean = bytes.size >= 4 &&
        bytes[0].toInt() == '<'.code && bytes[1].toInt() == 's'.code &&
        bytes[2].toInt() == 'v'.code && bytes[3].toInt() == 'g'.code

    private fun esPng(bytes: ByteArray): Boolean = bytes.size >= 4 &&
        (bytes[0].toInt() and 0xFF) == 0x89 && bytes[1].toInt() == 'P'.code &&
        bytes[2].toInt() == 'N'.code && bytes[3].toInt() == 'G'.code

    private fun esJpeg(bytes: ByteArray): Boolean = bytes.size >= 3 &&
        (bytes[0].toInt() and 0xFF) == 0xFF && (bytes[1].toInt() and 0xFF) == 0xD8 &&
        (bytes[2].toInt() and 0xFF) == 0xFF

    private fun esGif(bytes: ByteArray): Boolean = bytes.size >= 3 &&
        bytes[0].toInt() == 'G'.code && bytes[1].toInt() == 'I'.code && bytes[2].toInt() == 'F'.code

    private fun esWebp(bytes: ByteArray): Boolean = bytes.size >= 12 &&
        bytes[0].toInt() == 'R'.code && bytes[1].toInt() == 'I'.code &&
        bytes[2].toInt() == 'F'.code && bytes[3].toInt() == 'F'.code &&
        bytes[8].toInt() == 'W'.code && bytes[9].toInt() == 'E'.code &&
        bytes[10].toInt() == 'B'.code && bytes[11].toInt() == 'P'.code
}
