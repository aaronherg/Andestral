package com.gooservis.andestral.shared

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

private const val FILE_PROVIDER_AUTHORITY = "com.gooservis.andestral.fileprovider"
private const val VISUAL_CARD_RECEIPT = "POSOREON_VISUAL_CARD_RECEIPT_V1"

actual class DocumentoController actual constructor() {
    private val context: Context get() = ActivityProvider.currentActivity ?: throw Exception("No hay Activity activa")
    private val paddingPx = 24
    private val fontSizePx = 22f
    private val lineSpacingPx = 6f
    private val bgColor = Color.WHITE
    private val fgColor = Color.BLACK

    actual fun generarImagen(doc: ByteArray, papel: Papel, onResult: (DocumentoResultado) -> Unit) {
        CoroutineScope(Dispatchers.Default).launch {
            val resultado = try {
                val text = doc.toString(Charsets.UTF_8)
                val bitmap = if (text.startsWith(VISUAL_CARD_RECEIPT)) {
                    val data = parseVisualReceipt(text)
                    if (data.template.equals("SOLICITUD", true)) renderizarSolicitud(data) else renderizarTransaccion(data)
                } else renderizarLineas(parsearEscPos(doc), papel.anchoPx)
                DocumentoResultado.Exitoso(bitmapToPng(bitmap))
            } catch (e: Exception) {
                DocumentoResultado.Error(e.message ?: "Error al generar la imagen")
            }
            withContext(Dispatchers.Main) { onResult(resultado) }
        }
    }

    actual fun descargarImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        val activity = ActivityProvider.currentActivity ?: run { onResult(false); return }
        CoroutineScope(Dispatchers.IO).launch {
            val ok = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, "$nombre.png")
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                    }
                    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: throw Exception("MediaStore error")
                    context.contentResolver.openOutputStream(uri)?.use { it.write(imagen) } ?: throw Exception("OutputStream error")
                } else {
                    if (activity.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        withContext(Dispatchers.Main) {
                            androidx.core.app.ActivityCompat.requestPermissions(activity, arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
                            onResult(false)
                        }
                        return@launch
                    }
                    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, "$nombre.png")
                    FileOutputStream(file).use { it.write(imagen); it.flush() }
                    android.media.MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/png"), null)
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            withContext(Dispatchers.Main) { onResult(ok) }
        }
    }

    actual fun compartirImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        val activity = ActivityProvider.currentActivity ?: run { onResult(false); return }
        CoroutineScope(Dispatchers.IO).launch {
            val file = File(activity.cacheDir, "$nombre.png")
            val uri: Uri? = try {
                FileOutputStream(file).use { it.write(imagen) }
                FileProvider.getUriForFile(activity, FILE_PROVIDER_AUTHORITY, file)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
            withContext(Dispatchers.Main) {
                if (uri == null) {
                    onResult(false)
                    return@withContext
                }
                try {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    activity.startActivity(Intent.createChooser(intent, "Compartir comprobante"))
                    onResult(true)
                } catch (e: Exception) {
                    e.printStackTrace()
                    onResult(false)
                }
            }
        }
    }

    private fun parseVisualReceipt(text: String): VisualReceiptData {
        val values = text.lineSequence().drop(1).mapNotNull {
            val i = it.indexOf('=')
            if (i <= 0) null else it.substring(0, i) to it.substring(i + 1)
        }.toMap()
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

    private fun renderizarTransaccion(data: VisualReceiptData): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val green = Color.rgb(69, 206, 138)
        val text = Color.rgb(38, 38, 42)
        val muted = Color.rgb(112, 112, 118)

        dibujarFondo(canvas, width, height, data.background)
        canvas.drawRoundRect(RectF(138f, 195f, 942f, 1588f), 46f, 46f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(250, 250, 250) })

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 43f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val normal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = muted; textSize = 27f }
        val value = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 31f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val check = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 7f; color = green }

        canvas.drawCircle(540f, 285f, 42f, check)
        check.strokeWidth = 5f
        canvas.drawPath(Path().apply { moveTo(522f, 285f); lineTo(536f, 299f); lineTo(561f, 268f) }, check)
        drawCenteredText(canvas, data.title.ifBlank { "Transacción completada" }, title, 375f)

        val qrSize = 455
        canvas.drawBitmap(createQrBitmap(data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON" } }, qrSize, data.logo), (width - qrSize) / 2f, 430f, null)
        drawCenteredText(canvas, data.qrLabel.ifBlank { "Código QR para confirmar la transacción" }, normal, 920f)

        val sep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(205, 205, 208); strokeWidth = 2f }
        canvas.drawLine(205f, 960f, 875f, 960f, sep)
        drawCenteredText(canvas, data.amountLabel.ifBlank { "Monto total de la transacción" }, Paint(normal).apply { textSize = 30f }, 1010f)
        drawCenteredText(canvas, data.amount, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 56f }, 1080f)
        canvas.drawLine(205f, 1125f, 875f, 1125f, sep)
        drawReceiptField(canvas, "Plan", data.plan, 1185f, normal, value, 205f, 875f)
        drawReceiptField(canvas, "Modalidad", data.modality, 1275f, normal, value, 205f, 875f)
        drawReceiptField(canvas, "Método", data.method, 1365f, normal, value, 205f, 875f)
        if (data.last4.isNotBlank()) drawReceiptField(canvas, "Tarjeta", "•••• •••• •••• ${data.last4}", 1455f, normal, value, 205f, 875f)
        val smallLabel = Paint(normal).apply { textSize = 22f }
        val smallValue = Paint(value).apply { textSize = 24f }
        drawReceiptField(canvas, "Fecha", data.date, 1530f, smallLabel, smallValue, 205f, 520f)
        drawReceiptField(canvas, "Confirmación", data.confirmation, 1530f, smallLabel, smallValue, 555f, 875f)
        dibujarMarca(canvas, width, height, data.logo, data.brand)
        return bitmap
    }

    private fun renderizarSolicitud(data: VisualReceiptData): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = Color.rgb(244, 184, 96)
        val text = Color.rgb(38, 38, 42)
        val muted = Color.rgb(112, 112, 118)

        dibujarFondo(canvas, width, height, data.background)
        canvas.drawRoundRect(RectF(165f, 245f, 915f, 1505f), 42f, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(250, 250, 250) })
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 46f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val normal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = muted; textSize = 27f }
        val value = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 31f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val status = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; style = Paint.Style.STROKE; strokeWidth = 7f }

        canvas.drawCircle(540f, 353f, 42f, status)
        canvas.drawLine(540f, 353f, 540f, 327f, status)
        canvas.drawLine(540f, 353f, 558f, 365f, status)
        drawCenteredText(canvas, data.title.ifBlank { "Solicitud pendiente" }, title, 445f)
        if (data.subtitle.isNotBlank()) drawCenteredText(canvas, data.subtitle, normal, 493f)

        val qrSize = 410
        canvas.drawBitmap(createQrBitmap(data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON|SOLICITUD" } }, qrSize, data.logo), (width - qrSize) / 2f, 545f, null)
        drawCenteredText(canvas, data.qrLabel.ifBlank { "Código QR de la solicitud" }, normal, 997f)

        val sep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(205, 205, 208); strokeWidth = 2f }
        canvas.drawLine(230f, 1045f, 850f, 1045f, sep)
        drawCenteredText(canvas, data.amountLabel.ifBlank { "Monto de la solicitud" }, Paint(normal).apply { textSize = 28f }, 1100f)
        drawCenteredText(canvas, data.amount, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text; textSize = 52f }, 1170f)
        canvas.drawLine(230f, 1210f, 850f, 1210f, sep)
        drawReceiptField(canvas, "Plan", data.plan, 1265f, normal, value, 230f, 850f)
        drawReceiptField(canvas, "Modalidad", data.modality, 1345f, normal, value, 230f, 850f)
        drawReceiptField(canvas, "Método", data.method, 1425f, normal, value, 230f, 850f)
        drawCenteredText(canvas, "${data.confirmation}  ·  ${data.date}", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 27f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }, 1585f)
        drawCenteredText(canvas, "Conserva este comprobante mientras tu solicitud es validada", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 165; textSize = 23f }, 1630f)
        dibujarMarca(canvas, width, height, data.logo, data.brand)
        return bitmap
    }

    private fun dibujarFondo(canvas: Canvas, width: Int, height: Int, nombre: String) {
        val fondo = cargarDrawableCompose(nombre.ifBlank { "bg_principal.png" })
        if (fondo != null) dibujarBitmapCover(canvas, fondo, width, height) else canvas.drawColor(Color.rgb(24, 19, 29))
    }

    private fun dibujarMarca(canvas: Canvas, anchoDocumento: Int, altoDocumento: Int, logoNombre: String, marca: String) {
        val logo = cargarDrawableCompose(logoNombre.ifBlank { "logotipo_clean.png" })
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 48f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val text = marca.ifBlank { "Andestral" }
        val textWidth = brandPaint.measureText(text)
        val logoMax = 112f
        val gap = 18f
        val right = anchoDocumento - 30f
        val bottom = altoDocumento - 28f
        if (logo != null) {
            val scale = minOf(logoMax / logo.width.toFloat(), logoMax / logo.height.toFloat())
            val w = logo.width * scale
            val h = logo.height * scale
            val logoLeft = right - w
            val logoTop = bottom - h
            val textRight = logoLeft - gap
            val textLeft = textRight - textWidth
            val baseline = logoTop + h * 0.68f
            canvas.drawText(text, textLeft, baseline, brandPaint)
            canvas.drawBitmap(logo, null, RectF(logoLeft, logoTop, right, bottom), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        } else canvas.drawText(text, right - textWidth, bottom - 24f, brandPaint)
    }

    private fun cargarDrawableCompose(nombre: String): Bitmap? {
        val candidatos = listOf("composeResources/andestral.shared.generated.resources/drawable/$nombre", "composeResources/app/shared/generated/resources/drawable/$nombre", "composeResources/drawable/$nombre", "drawable/$nombre", nombre)
        for (ruta in candidatos) {
            val bitmap = runCatching { context.assets.open(ruta).use { BitmapFactory.decodeStream(it) } }.getOrNull()
            if (bitmap != null) return bitmap
        }
        return null
    }

    private fun dibujarBitmapCover(canvas: Canvas, imagen: Bitmap, ancho: Int, alto: Int) {
        val ro = imagen.width.toFloat() / imagen.height
        val rd = ancho.toFloat() / alto
        val src = if (ro > rd) {
            val av = (imagen.height * rd).toInt(); val l = (imagen.width - av) / 2; Rect(l, 0, l + av, imagen.height)
        } else {
            val ah = (imagen.width / rd).toInt(); val t = (imagen.height - ah) / 2; Rect(0, t, imagen.width, t + ah)
        }
        canvas.drawBitmap(imagen, src, RectF(0f, 0f, ancho.toFloat(), alto.toFloat()), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawReceiptField(canvas: Canvas, label: String, value: String, y: Float, labelPaint: Paint, valuePaint: Paint, left: Float, right: Float) {
        canvas.drawText(label, left, y, labelPaint)
        val safe = value.ifBlank { "—" }
        val fitted = Paint(valuePaint)
        while (fitted.textSize > 18f && fitted.measureText(safe) > right - left) fitted.textSize -= 1f
        canvas.drawText(safe, left, y + 38f, fitted)
    }

    private fun drawCenteredText(canvas: Canvas, value: String, paint: Paint, baseline: Float) = canvas.drawText(value, (canvas.width - paint.measureText(value)) / 2f, baseline, paint)

    private fun createQrBitmap(payload: String, size: Int, logoNombre: String): Bitmap {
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
        val qr = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val center = size / 2f
        val cleanSize = size * .34f
        val cleanLeft = (center - cleanSize / 2f).toInt()
        val cleanTop = (center - cleanSize / 2f).toInt()
        val cleanRight = (center + cleanSize / 2f).toInt()
        val cleanBottom = (center + cleanSize / 2f).toInt()
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val o = y * size
            for (x in 0 until size) {
                val insideCleanCenter = x in cleanLeft until cleanRight && y in cleanTop until cleanBottom
                pixels[o + x] = if (!insideCleanCenter && matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        qr.setPixels(pixels, 0, size, 0, 0, size, size)

        val original = cargarDrawableCompose(logoNombre.ifBlank { "logotipo_clean.png" }) ?: return qr
        val logo = recortarTransparencia(original)
        if (logo.width <= 0 || logo.height <= 0) return qr

        val canvas = Canvas(qr)
        val visiblePlateSize = size * .31f
        val plateLeft = center - visiblePlateSize / 2f
        val plateTop = center - visiblePlateSize / 2f
        canvas.drawRoundRect(
            RectF(plateLeft, plateTop, plateLeft + visiblePlateSize, plateTop + visiblePlateSize),
            size * .04f,
            size * .04f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        )

        val logoMax = size * .165f
        val scale = minOf(logoMax / logo.width.toFloat(), logoMax / logo.height.toFloat())
        val logoWidth = logo.width * scale
        val logoHeight = logo.height * scale
        val logoLeft = center - logoWidth / 2f
        val logoTop = center - logoHeight / 2f
        val darkLogo = Bitmap.createBitmap(logo.width, logo.height, Bitmap.Config.ARGB_8888)
        val sourcePixels = IntArray(logo.width * logo.height)
        val darkPixels = IntArray(sourcePixels.size)
        logo.getPixels(sourcePixels, 0, logo.width, 0, 0, logo.width, logo.height)
        for (i in sourcePixels.indices) darkPixels[i] = Color.argb(Color.alpha(sourcePixels[i]), 38, 38, 42)
        darkLogo.setPixels(darkPixels, 0, logo.width, 0, 0, logo.width, logo.height)
        canvas.drawBitmap(
            darkLogo,
            null,
            RectF(logoLeft, logoTop, logoLeft + logoWidth, logoTop + logoHeight),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
        darkLogo.recycle()
        if (logo !== original) logo.recycle()
        return qr
    }

    private fun recortarTransparencia(bitmap: Bitmap): Bitmap {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        var minX = bitmap.width
        var minY = bitmap.height
        var maxX = -1
        var maxY = -1
        for (y in 0 until bitmap.height) {
            val offset = y * bitmap.width
            for (x in 0 until bitmap.width) {
                if (Color.alpha(pixels[offset + x]) > 8) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX < minX || maxY < minY) return bitmap
        if (minX == 0 && minY == 0 && maxX == bitmap.width - 1 && maxY == bitmap.height - 1) return bitmap
        return Bitmap.createBitmap(bitmap, minX, minY, maxX - minX + 1, maxY - minY + 1)
    }

    private fun parsearEscPos(doc: ByteArray): List<LineaRender> {
        val lines = mutableListOf<LineaRender>(); val sb = StringBuilder(); var bold = false; var doble = false; var align = Alineacion.IZQUIERDA; var i = 0
        fun flush() { lines.add(LineaRender(sb.toString(), bold, doble, align)); sb.clear() }
        while (i < doc.size) {
            val b = doc[i].toInt() and 0xFF
            when (b) {
                0x1B -> { val cmd = if (i + 1 < doc.size) doc[i + 1].toInt() and 0xFF else -1; when (cmd) { 0x40 -> i += 1; 0x45 -> { bold = (i + 2 < doc.size) && (doc[i + 2].toInt() and 0xFF) != 0; i += 2 }; 0x21 -> { val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0; bold = (n and 0x08) != 0; doble = (n and 0x30) != 0; i += 2 }; 0x61 -> { val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0; align = when (n) { 1 -> Alineacion.CENTRO; 2 -> Alineacion.DERECHA; else -> Alineacion.IZQUIERDA }; i += 2 }; else -> i++ } }
                0x1D -> { val cmd = if (i + 1 < doc.size) doc[i + 1].toInt() and 0xFF else -1; when (cmd) { 0x21 -> { val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0; doble = n != 0; i += 2 }; 0x56 -> i += 3; else -> i++ } }
                0x0A -> flush(); 0x0D -> Unit; else -> if (b in 0x20..0xFF) sb.append(b.toChar())
            }; i++
        }
        if (sb.isNotEmpty()) flush(); return lines
    }

    private fun renderizarLineas(lineas: List<LineaRender>, paperWidthPx: Int): Bitmap {
        val contentWidth = (paperWidthPx - paddingPx * 2).toFloat()
        val normal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fgColor; textSize = fontSizePx; typeface = Typeface.MONOSPACE }
        val doblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fgColor; textSize = fontSizePx * 1.6f; typeface = Typeface.MONOSPACE }
        fun paintFor(l: LineaRender): Paint { val p = if (l.doble) doblePaint else normal; p.isFakeBoldText = l.bold; return p }
        val expanded = mutableListOf<LineaRender>(); for (l in lineas) for (t in wrapTexto(l.texto, paintFor(l), contentWidth)) expanded.add(l.copy(texto = t))
        var total = paddingPx * 2f; for (l in expanded) { val fm = paintFor(l).fontMetrics; total += (fm.descent - fm.ascent) + lineSpacingPx }
        val bitmap = Bitmap.createBitmap(paperWidthPx, total.toInt().coerceAtLeast(100), Bitmap.Config.ARGB_8888); val canvas = Canvas(bitmap); canvas.drawColor(bgColor); var y = paddingPx.toFloat()
        for (l in expanded) { val p = paintFor(l); val fm = p.fontMetrics; val lh = (fm.descent - fm.ascent) + lineSpacingPx; val baseline = y - fm.ascent; if (l.texto.isNotBlank()) { val x = when (l.alineacion) { Alineacion.CENTRO -> paddingPx + (contentWidth - p.measureText(l.texto)) / 2f; Alineacion.DERECHA -> paddingPx + contentWidth - p.measureText(l.texto); Alineacion.IZQUIERDA -> paddingPx.toFloat() }; canvas.drawText(l.texto, x, baseline, p) }; y += lh }
        return bitmap
    }

    private fun wrapTexto(texto: String, paint: Paint, maxWidth: Float): List<String> {
        if (texto.isEmpty()) return listOf(""); if (paint.measureText(texto) <= maxWidth) return listOf(texto)
        val out = mutableListOf<String>(); val words = texto.split(" "); val current = StringBuilder()
        for (word in words) { val candidate = if (current.isEmpty()) word else "$current $word"; when { paint.measureText(word) > maxWidth -> { if (current.isNotEmpty()) { out.add(current.toString()); current.clear() }; val sub = StringBuilder(); for (c in word) { if (paint.measureText("$sub$c") > maxWidth) { out.add(sub.toString()); sub.clear() }; sub.append(c) }; if (sub.isNotEmpty()) current.append(sub) }; paint.measureText(candidate) <= maxWidth -> { current.clear(); current.append(candidate) }; else -> { out.add(current.toString()); current.clear(); current.append(word) } } }
        if (current.isNotEmpty()) out.add(current.toString()); return out
    }

    private fun bitmapToPng(bitmap: Bitmap): ByteArray { val out = ByteArrayOutputStream(); bitmap.compress(Bitmap.CompressFormat.PNG, 100, out); return out.toByteArray() }
}

private enum class Alineacion { IZQUIERDA, CENTRO, DERECHA }
private data class LineaRender(val texto: String, val bold: Boolean, val doble: Boolean, val alineacion: Alineacion)
private data class VisualReceiptData(val template: String, val background: String, val logo: String, val brand: String, val title: String, val subtitle: String, val qrLabel: String, val amountLabel: String, val amount: String, val plan: String, val modality: String, val method: String, val last4: String, val date: String, val confirmation: String, val qr: String)
