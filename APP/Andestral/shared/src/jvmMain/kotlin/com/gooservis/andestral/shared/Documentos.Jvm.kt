package com.gooservis.andestral.shared

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.skia.*
import java.awt.Desktop
import java.io.File
import java.io.FileOutputStream

private const val VISUAL_CARD_RECEIPT = "POSOREON_VISUAL_CARD_RECEIPT_V1"

actual class DocumentoController actual constructor() {

    private val paddingPt = 24.0f
    private val fontSizePt = 13.0f
    private val lineSpacingPt = 4.0f
    private val lineChars = 40

    actual fun generarImagen(doc: ByteArray, papel: Papel, onResult: (DocumentoResultado) -> Unit) {
        CoroutineScope(Dispatchers.Default).launch {
            val resultado = try {
                val text = doc.toString(Charsets.UTF_8)
                val png = if (text.startsWith(VISUAL_CARD_RECEIPT)) {
                    val data = parseVisualReceipt(text)
                    if (data.template.equals("SOLICITUD", true)) renderizarSolicitud(data) else renderizarTransaccion(data)
                } else {
                    renderizarLineas(parsearEscPos(doc))
                }
                DocumentoResultado.Exitoso(png)
            } catch (e: Exception) {
                DocumentoResultado.Error(e.message ?: "Error al generar la imagen")
            }
            withContext(Dispatchers.Main) { onResult(resultado) }
        }
    }

    actual fun descargarImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val exitoso = try {
                val carpeta = File(System.getProperty("user.home"), "Pictures")
                if (!carpeta.exists()) carpeta.mkdirs()
                val archivo = File(carpeta, "$nombre.png")
                FileOutputStream(archivo).use { it.write(imagen) }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            withContext(Dispatchers.Main) { onResult(exitoso) }
        }
    }

    actual fun compartirImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val exitoso = try {
                val temp = File(System.getProperty("java.io.tmpdir"), "$nombre.png")
                FileOutputStream(temp).use { it.write(imagen) }
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(temp)
                    true
                } else false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            withContext(Dispatchers.Main) { onResult(exitoso) }
        }
    }

    private fun parseVisualReceipt(text: String): VisualReceiptData {
        val values = text.lineSequence()
            .drop(1)
            .mapNotNull { line ->
                val index = line.indexOf('=')
                if (index <= 0) null else line.substring(0, index) to line.substring(index + 1)
            }
            .toMap()

        return VisualReceiptData(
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

    private fun renderizarTransaccion(data: VisualReceiptData): ByteArray {
        val width = 1080
        val height = 1920
        val bitmap = crearBitmap(width, height)
        val canvas = Canvas(bitmap)
        val typeface = Typeface.makeEmpty()
        val textColor = Color.makeRGB(38, 38, 42)
        val muted = Color.makeRGB(112, 112, 118)
        val green = Color.makeRGB(69, 206, 138)

        dibujarFondo(canvas, width, height, data.background)
        canvas.drawRRect(
            RRect.makeXYWH(138f, 195f, 804f, 1393f, 46f),
            Paint().apply { color = Color.makeRGB(250, 250, 250) }
        )

        canvas.drawCircle(540f, 285f, 42f, Paint().apply { color = green })
        drawCentered(canvas, "✓", 299f, 38f, Color.WHITE, typeface)
        drawCentered(canvas, data.title.ifBlank { "Transacción completada" }, 375f, 43f, textColor, typeface)

        dibujarQr(canvas, data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON" } }, 455, 430f, data.logo)
        drawCentered(canvas, data.qrLabel.ifBlank { "Código QR para confirmar la transacción" }, 920f, 27f, muted, typeface)

        val separator = Paint().apply { color = Color.makeRGB(205, 205, 208) }
        canvas.drawRect(Rect.makeXYWH(205f, 960f, 670f, 2f), separator)
        drawCentered(canvas, data.amountLabel.ifBlank { "Monto total de la transacción" }, 1010f, 30f, muted, typeface)
        drawCentered(canvas, data.amount, 1080f, 56f, textColor, typeface)
        canvas.drawRect(Rect.makeXYWH(205f, 1125f, 670f, 2f), separator)

        drawField(canvas, "Plan", data.plan, 1185f, 205f, typeface, muted, textColor)
        drawField(canvas, "Modalidad", data.modality, 1275f, 205f, typeface, muted, textColor)
        drawField(canvas, "Método", data.method, 1365f, 205f, typeface, muted, textColor)
        if (data.last4.isNotBlank()) drawField(canvas, "Tarjeta", "•••• •••• •••• ${data.last4}", 1455f, 205f, typeface, muted, textColor)
        drawText(canvas, "Fecha: ${data.date}", 205f, 1565f, 22f, muted, typeface)
        drawText(canvas, "Confirmación: ${data.confirmation}", 555f, 1565f, 22f, muted, typeface)
        dibujarMarca(canvas, typeface, width, height, data.logo, data.brand)

        return Image.makeFromBitmap(bitmap).encodeToData(EncodedImageFormat.PNG)!!.bytes
    }

    private fun renderizarSolicitud(data: VisualReceiptData): ByteArray {
        val width = 1080
        val height = 1920
        val bitmap = crearBitmap(width, height)
        val canvas = Canvas(bitmap)
        val typeface = Typeface.makeEmpty()
        val textColor = Color.makeRGB(38, 38, 42)
        val muted = Color.makeRGB(112, 112, 118)
        val accent = Color.makeRGB(244, 184, 96)

        dibujarFondo(canvas, width, height, data.background)
        canvas.drawRRect(
            RRect.makeXYWH(165f, 245f, 750f, 1260f, 42f),
            Paint().apply { color = Color.makeRGB(250, 250, 250) }
        )

        canvas.drawCircle(540f, 353f, 42f, Paint().apply { color = accent })
        drawCentered(canvas, data.title.ifBlank { "Solicitud pendiente" }, 445f, 46f, textColor, typeface)
        if (data.subtitle.isNotBlank()) drawCentered(canvas, data.subtitle, 493f, 27f, muted, typeface)

        dibujarQr(canvas, data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON|SOLICITUD" } }, 410, 545f, data.logo)
        drawCentered(canvas, data.qrLabel.ifBlank { "Código QR de la solicitud" }, 997f, 27f, muted, typeface)

        val separator = Paint().apply { color = Color.makeRGB(205, 205, 208) }
        canvas.drawRect(Rect.makeXYWH(230f, 1045f, 620f, 2f), separator)
        drawCentered(canvas, data.amountLabel.ifBlank { "Monto de la solicitud" }, 1100f, 28f, muted, typeface)
        drawCentered(canvas, data.amount, 1170f, 52f, textColor, typeface)
        canvas.drawRect(Rect.makeXYWH(230f, 1210f, 620f, 2f), separator)

        drawField(canvas, "Plan", data.plan, 1265f, 230f, typeface, muted, textColor)
        drawField(canvas, "Modalidad", data.modality, 1345f, 230f, typeface, muted, textColor)
        drawField(canvas, "Método", data.method, 1425f, 230f, typeface, muted, textColor)
        drawCentered(canvas, "${data.confirmation}  ·  ${data.date}", 1585f, 27f, Color.WHITE, typeface)
        drawCentered(canvas, "Conserva este comprobante mientras tu solicitud es validada", 1630f, 23f, Color.makeARGB(165, 255, 255, 255), typeface)
        dibujarMarca(canvas, typeface, width, height, data.logo, data.brand)

        return Image.makeFromBitmap(bitmap).encodeToData(EncodedImageFormat.PNG)!!.bytes
    }

    private fun crearBitmap(width: Int, height: Int): Bitmap {
        val colorInfo = ColorInfo(ColorType.BGRA_8888, ColorAlphaType.PREMUL, ColorSpace.sRGB)
        return Bitmap().apply { allocPixels(ImageInfo(colorInfo, width, height)) }
    }

    private fun dibujarFondo(canvas: Canvas, width: Int, height: Int, nombre: String) {
        val image = cargarImagenCompose(nombre.ifBlank { "bg_principal.png" })
        if (image == null) {
            canvas.drawRect(Rect.makeWH(width.toFloat(), height.toFloat()), Paint().apply { color = Color.makeRGB(24, 19, 29) })
            return
        }
        val srcRatio = image.width.toFloat() / image.height.toFloat()
        val dstRatio = width.toFloat() / height.toFloat()
        val src = if (srcRatio > dstRatio) {
            val visible = image.height * dstRatio
            val left = (image.width - visible) / 2f
            Rect.makeLTRB(left, 0f, left + visible, image.height.toFloat())
        } else {
            val visible = image.width / dstRatio
            val top = (image.height - visible) / 2f
            Rect.makeLTRB(0f, top, image.width.toFloat(), top + visible)
        }
        canvas.drawImageRect(image, src, Rect.makeWH(width.toFloat(), height.toFloat()), SamplingMode.LINEAR, null, true)
    }

    private fun dibujarMarca(canvas: Canvas, typeface: Typeface, width: Int, height: Int, logoNombre: String, marca: String) {
        val logo = cargarImagenCompose(logoNombre.ifBlank { "logotipo_clean.png" })
        val texto = marca.ifBlank { "Andestral" }
        val textLine = TextLine.make(texto, Font(typeface, 48f))
        val right = width - 30f
        val bottom = height - 28f
        val logoMax = 112f
        val gap = 18f

        if (logo != null) {
            val scale = minOf(logoMax / logo.width.toFloat(), logoMax / logo.height.toFloat())
            val w = logo.width * scale
            val h = logo.height * scale
            val logoLeft = right - w
            val logoTop = bottom - h
            val textRight = logoLeft - gap
            val textLeft = textRight - textLine.width
            val baseline = logoTop + h * 0.68f
            canvas.drawTextLine(textLine, textLeft, baseline, Paint().apply { color = Color.WHITE })
            canvas.drawImageRect(
                logo,
                Rect.makeWH(logo.width.toFloat(), logo.height.toFloat()),
                Rect.makeXYWH(logoLeft, logoTop, w, h),
                SamplingMode.LINEAR,
                null,
                true
            )
        } else {
            canvas.drawTextLine(textLine, right - textLine.width, bottom - 24f, Paint().apply { color = Color.WHITE })
        }
    }

    private fun cargarImagenCompose(nombre: String): Image? {
        val candidatos = listOf(
            "composeResources/andestral.shared.generated.resources/drawable/$nombre",
            "composeResources/app/shared/generated/resources/drawable/$nombre",
            "composeResources/drawable/$nombre",
            "drawable/$nombre",
            nombre
        )
        val loader = Thread.currentThread().contextClassLoader ?: javaClass.classLoader
        for (ruta in candidatos) {
            val bytes = runCatching { loader.getResourceAsStream(ruta)?.use { it.readBytes() } }.getOrNull()
            if (bytes != null) {
                val image = runCatching { Image.makeFromEncoded(bytes) }.getOrNull()
                if (image != null) return image
            }
        }
        return null
    }

    private fun dibujarQr(canvas: Canvas, payload: String, size: Int, top: Float, logoNombre: String) {
        val matrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            size,
            size,
            mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.MARGIN to 1
            )
        )
        val left = (1080 - size) / 2f
        canvas.drawRect(Rect.makeXYWH(left, top, size.toFloat(), size.toFloat()), Paint().apply { color = Color.WHITE })
        val paint = Paint().apply { color = Color.BLACK }
        for (y in 0 until size) {
            var x = 0
            while (x < size) {
                if (!matrix[x, y]) {
                    x++
                    continue
                }
                val start = x
                while (x < size && matrix[x, y]) x++
                canvas.drawRect(Rect.makeXYWH(left + start, top + y, (x - start).toFloat(), 1f), paint)
            }
        }

        val logo = cargarImagenCompose(logoNombre.ifBlank { "logotipo_clean.png" }) ?: return
        if (logo.width <= 0 || logo.height <= 0) return
        val logoMax = size * .16f
        val scale = minOf(logoMax / logo.width.toFloat(), logoMax / logo.height.toFloat())
        val logoWidth = logo.width * scale
        val logoHeight = logo.height * scale
        val logoLeft = left + (size - logoWidth) / 2f
        val logoTop = top + (size - logoHeight) / 2f
        val padding = size * .025f
        val plate = RRect.makeXYWH(
            logoLeft - padding,
            logoTop - padding,
            logoWidth + padding * 2f,
            logoHeight + padding * 2f,
            size * .025f
        )
        canvas.drawRRect(plate, Paint().apply { color = Color.WHITE })
        canvas.drawImageRect(
            logo,
            Rect.makeWH(logo.width.toFloat(), logo.height.toFloat()),
            Rect.makeXYWH(logoLeft, logoTop, logoWidth, logoHeight),
            SamplingMode.LINEAR,
            Paint().apply {
                colorFilter = ColorFilter.makeBlend(Color.makeRGB(38, 38, 42), BlendMode.SRC_IN)
            },
            true
        )
    }

    private fun drawText(canvas: Canvas, value: String, x: Float, baseline: Float, size: Float, color: Int, typeface: Typeface) {
        canvas.drawTextLine(TextLine.make(value, Font(typeface, size)), x, baseline, Paint().apply { this.color = color })
    }

    private fun drawCentered(canvas: Canvas, value: String, baseline: Float, size: Float, color: Int, typeface: Typeface) {
        val line = TextLine.make(value, Font(typeface, size))
        canvas.drawTextLine(line, (1080f - line.width) / 2f, baseline, Paint().apply { this.color = color })
    }

    private fun drawField(canvas: Canvas, label: String, value: String, y: Float, left: Float, typeface: Typeface, labelColor: Int, valueColor: Int) {
        drawText(canvas, label, left, y, 27f, labelColor, typeface)
        drawText(canvas, value.ifBlank { "—" }, left, y + 38f, 31f, valueColor, typeface)
    }

    private fun parsearEscPos(doc: ByteArray): List<LineaRender> {
        val lineas = mutableListOf<LineaRender>()
        val sb = StringBuilder()
        var bold = false
        var doble = false
        var alineacion = Alineacion.IZQUIERDA
        var i = 0

        fun flushLinea() {
            lineas.add(LineaRender(sb.toString(), bold, doble, alineacion))
            sb.clear()
        }

        while (i < doc.size) {
            val b = doc[i].toInt() and 0xFF
            when (b) {
                0x1B -> {
                    val cmd = if (i + 1 < doc.size) doc[i + 1].toInt() and 0xFF else -1
                    when (cmd) {
                        0x40 -> i += 1
                        0x45 -> {
                            bold = (i + 2 < doc.size) && (doc[i + 2].toInt() and 0xFF) != 0
                            i += 2
                        }
                        0x21 -> {
                            val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0
                            bold = (n and 0x08) != 0
                            doble = (n and 0x30) != 0
                            i += 2
                        }
                        0x61 -> {
                            val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0
                            alineacion = when (n) {
                                1 -> Alineacion.CENTRO
                                2 -> Alineacion.DERECHA
                                else -> Alineacion.IZQUIERDA
                            }
                            i += 2
                        }
                        else -> i++
                    }
                }
                0x1D -> {
                    val cmd = if (i + 1 < doc.size) doc[i + 1].toInt() and 0xFF else -1
                    when (cmd) {
                        0x21 -> {
                            val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0
                            doble = n != 0
                            i += 2
                        }
                        0x56 -> i += 3
                        else -> i++
                    }
                }
                0x0A, 0x0D -> flushLinea()
                else -> if (b in 0x20..0xFF) sb.append(b.toChar())
            }
            i++
        }
        flushLinea()
        return lineas
    }

    private fun renderizarLineas(lineas: List<LineaRender>): ByteArray {
        val charWidth = fontSizePt * 0.6f
        val contentWidth = charWidth * lineChars
        val paperWidth = contentWidth + paddingPt * 2
        val typeface = Typeface.makeEmpty()

        fun fontFor(linea: LineaRender): Font {
            val size = if (linea.doble) fontSizePt * 1.6f else fontSizePt
            return Font(typeface, size)
        }

        fun lineHeightFor(linea: LineaRender): Float =
            if (linea.doble) fontSizePt * 1.6f + lineSpacingPt else fontSizePt + lineSpacingPt

        val lineasExpandidas = mutableListOf<LineaRender>()
        for (linea in lineas) {
            if (linea.texto.isBlank()) {
                lineasExpandidas.add(linea)
                continue
            }
            val maxC = if (linea.doble) 20 else lineChars
            for (sub in wrapTexto(linea.texto, maxC)) lineasExpandidas.add(linea.copy(texto = sub))
        }

        var totalHeight = paddingPt * 2
        for (linea in lineasExpandidas) totalHeight += lineHeightFor(linea)
        totalHeight = totalHeight.coerceAtLeast(100f)

        val width = paperWidth.toInt()
        val height = totalHeight.toInt()
        val colorInfo = ColorInfo(ColorType.BGRA_8888, ColorAlphaType.PREMUL, ColorSpace.sRGB)
        val bitmap = Bitmap().apply { allocPixels(ImageInfo(colorInfo, width, height)) }
        val canvas = Canvas(bitmap)
        canvas.drawRect(Rect.makeWH(width.toFloat(), height.toFloat()), Paint().apply { color = Color.WHITE })

        val fgPaint = Paint().apply { color = Color.BLACK }
        var y = paddingPt
        for (linea in lineasExpandidas) {
            val font = fontFor(linea)
            val lineHeight = lineHeightFor(linea)
            if (linea.texto.isNotBlank()) {
                val textLine = TextLine.make(linea.texto, font)
                val textW = textLine.width
                val metrics = font.metrics
                val baseline = y - metrics.ascent
                val x = when (linea.alineacion) {
                    Alineacion.CENTRO -> paddingPt + (contentWidth - textW) / 2f
                    Alineacion.DERECHA -> paddingPt + contentWidth - textW
                    Alineacion.IZQUIERDA -> paddingPt
                }
                canvas.drawTextLine(textLine, x, baseline, fgPaint)
            }
            y += lineHeight
        }

        return Image.makeFromBitmap(bitmap).encodeToData(EncodedImageFormat.PNG)!!.bytes
    }

    private fun wrapTexto(texto: String, maxChars: Int): List<String> {
        if (texto.length <= maxChars) return listOf(texto)
        val resultado = mutableListOf<String>()
        var inicio = 0
        while (inicio < texto.length) {
            val fin = (inicio + maxChars).coerceAtMost(texto.length)
            resultado.add(texto.substring(inicio, fin))
            inicio = fin
        }
        return resultado
    }
}

private enum class Alineacion { IZQUIERDA, CENTRO, DERECHA }

private data class LineaRender(
    val texto: String,
    val bold: Boolean,
    val doble: Boolean,
    val alineacion: Alineacion
)

private data class VisualReceiptData(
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
