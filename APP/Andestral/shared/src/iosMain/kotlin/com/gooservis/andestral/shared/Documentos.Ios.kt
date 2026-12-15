@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.gooservis.andestral.shared

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.CoreGraphics.*
import platform.CoreImage.CIContext
import platform.CoreImage.CIFilter
import platform.CoreImage.CIImage
import platform.CoreImage.createCGImage
import platform.CoreImage.filterWithName
import platform.Foundation.*
import platform.Foundation.setValue
import platform.UIKit.*

private const val PADDING_PT = 24.0
private const val FONT_SIZE_PT = 13.0
private const val LINE_SPACING_PT = 4.0
private const val VISUAL_CARD_RECEIPT = "POSOREON_VISUAL_CARD_RECEIPT_V1"

actual class DocumentoController actual constructor() {

    actual fun generarImagen(doc: ByteArray, papel: Papel, onResult: (DocumentoResultado) -> Unit) {
        CoroutineScope(Dispatchers.Default).launch {
            val resultado = try {
                val text = doc.decodeToString()
                val png = if (text.startsWith(VISUAL_CARD_RECEIPT)) {
                    val data = parseVisualReceipt(text)
                    if (data.template.equals("SOLICITUD", true)) renderizarSolicitud(data) else renderizarTransaccion(data)
                } else {
                    renderizarLineas(parsearEscPos(doc), papel.anchoPx.toDouble())
                } ?: throw Exception("No se pudo renderizar la imagen")
                DocumentoResultado.Exitoso(png)
            } catch (e: Exception) {
                DocumentoResultado.Error(e.message ?: "Error al generar la imagen")
            }
            withContext(Dispatchers.Main) { onResult(resultado) }
        }
    }

    actual fun descargarImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val exitoso = try {
                val uiImage = uiImageFromPng(imagen) ?: throw Exception("No se pudo crear UIImage")
                UIImageWriteToSavedPhotosAlbum(uiImage, null, null, null)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            onResult(exitoso)
        }
    }

    actual fun compartirImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val exitoso = try {
                val uiImage = uiImageFromPng(imagen) ?: throw Exception("No se pudo crear UIImage")
                val activityVC = UIActivityViewController(
                    activityItems = listOf(uiImage),
                    applicationActivities = null
                )
                val rootVC = UIApplication.sharedApplication.keyWindow?.rootViewController
                    ?: throw Exception("No hay rootViewController disponible")

                activityVC.popoverPresentationController?.let { popover ->
                    popover.sourceView = rootVC.view
                    popover.sourceRect = CGRectMake(
                        rootVC.view.bounds.useContents { origin.x + size.width / 2 },
                        rootVC.view.bounds.useContents { origin.y + size.height / 2 },
                        0.0,
                        0.0
                    )
                }

                rootVC.presentViewController(activityVC, animated = true, completion = null)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            onResult(exitoso)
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

    private fun renderizarTransaccion(data: VisualReceiptData): ByteArray? {
        val width = 1080.0
        val height = 1920.0
        UIGraphicsBeginImageContextWithOptions(CGSizeMake(width, height), false, 1.0)
        val ctx = UIGraphicsGetCurrentContext() ?: run {
            UIGraphicsEndImageContext()
            return null
        }

        val green = rgb(69, 206, 138)
        val textColor = rgb(38, 38, 42)
        val muted = rgb(112, 112, 118)
        val white = rgb(250, 250, 250)

        dibujarFondo(ctx, width, height, data.background)

        white.setFill()
        UIBezierPath.bezierPathWithRoundedRect(
            CGRectMake(138.0, 195.0, 804.0, 1393.0),
            cornerRadius = 46.0
        ).fill()

        CGContextSetStrokeColorWithColor(ctx, green.CGColor)
        CGContextSetLineCap(ctx, CGLineCap.kCGLineCapRound)
        CGContextSetLineJoin(ctx, CGLineJoin.kCGLineJoinRound)
        CGContextSetLineWidth(ctx, 7.0)
        CGContextStrokeEllipseInRect(ctx, CGRectMake(498.0, 243.0, 84.0, 84.0))
        CGContextSetLineWidth(ctx, 5.0)
        CGContextBeginPath(ctx)
        CGContextMoveToPoint(ctx, 522.0, 285.0)
        CGContextAddLineToPoint(ctx, 536.0, 299.0)
        CGContextAddLineToPoint(ctx, 561.0, 268.0)
        CGContextStrokePath(ctx)

        drawCenteredText(data.title.ifBlank { "Transacción completada" }, 375.0, 43.0, textColor, true, width)

        drawVisualQr(
            ctx = ctx,
            seed = data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON" } },
            left = 312.5,
            top = 430.0,
            size = 455.0,
            logoNombre = data.logo
        )
        drawCenteredText(
            data.qrLabel.ifBlank { "Código QR para confirmar la transacción" },
            920.0,
            27.0,
            muted,
            false,
            width
        )

        val separator = rgb(205, 205, 208)
        CGContextSetFillColorWithColor(ctx, separator.CGColor)
        CGContextFillRect(ctx, CGRectMake(205.0, 960.0, 670.0, 2.0))
        drawCenteredText(data.amountLabel.ifBlank { "Monto total de la transacción" }, 1010.0, 30.0, muted, false, width)
        drawCenteredText(data.amount, 1080.0, 56.0, textColor, false, width)
        CGContextFillRect(ctx, CGRectMake(205.0, 1125.0, 670.0, 2.0))

        drawField("Plan", data.plan, 205.0, 1185.0, 875.0, muted, textColor, 27.0, 31.0)
        drawField("Modalidad", data.modality, 205.0, 1275.0, 875.0, muted, textColor, 27.0, 31.0)
        drawField("Método", data.method, 205.0, 1365.0, 875.0, muted, textColor, 27.0, 31.0)
        if (data.last4.isNotBlank()) {
            drawField("Tarjeta", "•••• •••• •••• ${data.last4}", 205.0, 1455.0, 875.0, muted, textColor, 27.0, 31.0)
        }
        drawField("Fecha", data.date, 205.0, 1530.0, 520.0, muted, textColor, 22.0, 24.0)
        drawField("Confirmación", data.confirmation, 555.0, 1530.0, 875.0, muted, textColor, 22.0, 24.0)

        dibujarMarca(width, height, data.logo, data.brand)
        return finalizarImagen()
    }

    private fun renderizarSolicitud(data: VisualReceiptData): ByteArray? {
        val width = 1080.0
        val height = 1920.0
        UIGraphicsBeginImageContextWithOptions(CGSizeMake(width, height), false, 1.0)
        val ctx = UIGraphicsGetCurrentContext() ?: run {
            UIGraphicsEndImageContext()
            return null
        }

        val accent = rgb(244, 184, 96)
        val textColor = rgb(38, 38, 42)
        val muted = rgb(112, 112, 118)
        val white = rgb(250, 250, 250)

        dibujarFondo(ctx, width, height, data.background)

        white.setFill()
        UIBezierPath.bezierPathWithRoundedRect(
            CGRectMake(165.0, 245.0, 750.0, 1260.0),
            cornerRadius = 42.0
        ).fill()

        CGContextSetStrokeColorWithColor(ctx, accent.CGColor)
        CGContextSetLineCap(ctx, CGLineCap.kCGLineCapRound)
        CGContextSetLineJoin(ctx, CGLineJoin.kCGLineJoinRound)
        CGContextSetLineWidth(ctx, 7.0)
        CGContextStrokeEllipseInRect(ctx, CGRectMake(498.0, 311.0, 84.0, 84.0))
        CGContextBeginPath(ctx)
        CGContextMoveToPoint(ctx, 540.0, 353.0)
        CGContextAddLineToPoint(ctx, 540.0, 327.0)
        CGContextMoveToPoint(ctx, 540.0, 353.0)
        CGContextAddLineToPoint(ctx, 558.0, 365.0)
        CGContextStrokePath(ctx)

        drawCenteredText(data.title.ifBlank { "Solicitud pendiente" }, 445.0, 46.0, textColor, true, width)
        if (data.subtitle.isNotBlank()) {
            drawCenteredText(data.subtitle, 493.0, 27.0, muted, false, width)
        }

        drawVisualQr(
            ctx = ctx,
            seed = data.qr.ifBlank { data.confirmation.ifBlank { "POSOREON|SOLICITUD" } },
            left = 335.0,
            top = 545.0,
            size = 410.0,
            logoNombre = data.logo
        )
        drawCenteredText(data.qrLabel.ifBlank { "Código QR de la solicitud" }, 997.0, 27.0, muted, false, width)

        val separator = rgb(205, 205, 208)
        CGContextSetFillColorWithColor(ctx, separator.CGColor)
        CGContextFillRect(ctx, CGRectMake(230.0, 1045.0, 620.0, 2.0))
        drawCenteredText(data.amountLabel.ifBlank { "Monto de la solicitud" }, 1100.0, 28.0, muted, false, width)
        drawCenteredText(data.amount, 1170.0, 52.0, textColor, false, width)
        CGContextFillRect(ctx, CGRectMake(230.0, 1210.0, 620.0, 2.0))

        drawField("Plan", data.plan, 230.0, 1265.0, 850.0, muted, textColor, 27.0, 31.0)
        drawField("Modalidad", data.modality, 230.0, 1345.0, 850.0, muted, textColor, 27.0, 31.0)
        drawField("Método", data.method, 230.0, 1425.0, 850.0, muted, textColor, 27.0, 31.0)

        drawCenteredText("${data.confirmation}  ·  ${data.date}", 1585.0, 27.0, UIColor.whiteColor, true, width)
        drawCenteredText(
            "Conserva este comprobante mientras tu solicitud es validada",
            1630.0,
            23.0,
            UIColor.whiteColor.colorWithAlphaComponent(0.65),
            false,
            width
        )

        dibujarMarca(width, height, data.logo, data.brand)
        return finalizarImagen()
    }

    private fun rgb(r: Int, g: Int, b: Int): UIColor = UIColor(
        red = r / 255.0,
        green = g / 255.0,
        blue = b / 255.0,
        alpha = 1.0
    )

    private fun cargarImagen(nombre: String): UIImage? {
        val valor = nombre.ifBlank { "logotipo_clean.png" }
        val base = valor.substringBeforeLast('.', valor)

        UIImage.imageNamed(base)?.let { return it }
        UIImage.imageNamed(valor)?.let { return it }

        val resourcePath = NSBundle.mainBundle.resourcePath ?: return null
        val candidatos = listOf(
            "$resourcePath/compose-resources/composeResources/andestral.shared.generated.resources/drawable/$valor",
            "$resourcePath/compose-resources/andestral.shared.generated.resources/drawable/$valor",
            "$resourcePath/composeResources/andestral.shared.generated.resources/drawable/$valor",
            "$resourcePath/Frameworks/Shared.framework/compose-resources/composeResources/andestral.shared.generated.resources/drawable/$valor",
            "$resourcePath/Frameworks/Shared.framework/compose-resources/andestral.shared.generated.resources/drawable/$valor",
            "$resourcePath/drawable/$valor",
            "$resourcePath/$valor"
        )

        for (ruta in candidatos) {
            val imagen = UIImage.imageWithContentsOfFile(ruta)
            if (imagen != null) return imagen
        }
        return null
    }

    private fun dibujarFondo(ctx: CGContextRef, width: Double, height: Double, nombre: String) {
        val imagen = cargarImagen(nombre.ifBlank { "bg_principal.png" })
        if (imagen == null) {
            CGContextSetFillColorWithColor(ctx, rgb(24, 19, 29).CGColor)
            CGContextFillRect(ctx, CGRectMake(0.0, 0.0, width, height))
            return
        }

        val imageWidth = imagen.size.useContents { width }
        val imageHeight = imagen.size.useContents { height }
        if (imageWidth <= 0.0 || imageHeight <= 0.0) {
            CGContextSetFillColorWithColor(ctx, rgb(24, 19, 29).CGColor)
            CGContextFillRect(ctx, CGRectMake(0.0, 0.0, width, height))
            return
        }

        val scale = maxOf(width / imageWidth, height / imageHeight)
        val drawWidth = imageWidth * scale
        val drawHeight = imageHeight * scale
        val left = (width - drawWidth) / 2.0
        val top = (height - drawHeight) / 2.0

        CGContextSaveGState(ctx)
        CGContextClipToRect(ctx, CGRectMake(0.0, 0.0, width, height))
        imagen.drawInRect(CGRectMake(left, top, drawWidth, drawHeight))
        CGContextRestoreGState(ctx)
    }

    private fun dibujarMarca(width: Double, height: Double, logoNombre: String, marca: String) {
        val logo = cargarImagen(logoNombre)
        val texto = marca.ifBlank { "Andestral" }
        val font = UIFont.boldSystemFontOfSize(48.0)
        val attrs = atributos(font, UIColor.whiteColor)
        val textWidth = medirTexto(texto, attrs)
        val right = width - 30.0
        val bottom = height - 28.0
        val logoMax = 112.0
        val gap = 18.0

        if (logo != null) {
            val sourceWidth = logo.size.useContents { width }.coerceAtLeast(1.0)
            val sourceHeight = logo.size.useContents { height }.coerceAtLeast(1.0)
            val scale = minOf(logoMax / sourceWidth, logoMax / sourceHeight)
            val logoWidth = sourceWidth * scale
            val logoHeight = sourceHeight * scale
            val logoLeft = right - logoWidth
            val logoTop = bottom - logoHeight
            val textRight = logoLeft - gap
            val textLeft = textRight - textWidth
            val baseline = logoTop + logoHeight * 0.68

            drawTextBaseline(texto, textLeft, baseline, font, UIColor.whiteColor)
            logo.drawInRect(CGRectMake(logoLeft, logoTop, logoWidth, logoHeight))
        } else {
            drawTextBaseline(texto, right - textWidth, bottom - 24.0, font, UIColor.whiteColor)
        }
    }

    private fun drawVisualQr(
        ctx: CGContextRef,
        seed: String,
        left: Double,
        top: Double,
        size: Double,
        logoNombre: String
    ) {
        val bytes = seed.encodeToByteArray()
        if (bytes.isEmpty()) return
        val data = bytes.usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), length = bytes.size.toULong())
        }
        val filter = CIFilter.filterWithName("CIQRCodeGenerator") ?: return
        filter.setValue(data, forKey = "inputMessage")
        filter.setValue("H", forKey = "inputCorrectionLevel")
        val output: CIImage = filter.outputImage ?: return
        val extentWidth = CGRectGetWidth(output.extent)
        val extentHeight = CGRectGetHeight(output.extent)
        if (extentWidth <= 0.0 || extentHeight <= 0.0) return

        val multiple = (size / (maxOf(extentWidth, extentHeight) + 2.0)).toInt().coerceAtLeast(1).toDouble()
        val qrWidth = extentWidth * multiple
        val qrHeight = extentHeight * multiple
        val qrLeft = left + (size - qrWidth) / 2.0
        val qrTop = top + (size - qrHeight) / 2.0
        val transformed = output.imageByApplyingTransform(CGAffineTransformMakeScale(multiple, multiple))
        val ciContext = CIContext.contextWithOptions(null)
        val cgImage = ciContext.createCGImage(transformed, transformed.extent) ?: return

        CGContextSetFillColorWithColor(ctx, UIColor.whiteColor.CGColor)
        CGContextFillRect(ctx, CGRectMake(left, top, size, size))
        CGContextSetInterpolationQuality(ctx, kCGInterpolationNone)
        CGContextSaveGState(ctx)
        CGContextTranslateCTM(ctx, qrLeft, qrTop + qrHeight)
        CGContextScaleCTM(ctx, 1.0, -1.0)
        CGContextDrawImage(ctx, CGRectMake(0.0, 0.0, qrWidth, qrHeight), cgImage)
        CGContextRestoreGState(ctx)

        val cleanSize = size * 0.34
        val cleanLeft = left + size / 2.0 - cleanSize / 2.0
        val cleanTop = top + size / 2.0 - cleanSize / 2.0
        CGContextSetFillColorWithColor(ctx, UIColor.whiteColor.CGColor)
        CGContextFillRect(ctx, CGRectMake(cleanLeft, cleanTop, cleanSize, cleanSize))

        val plateSize = size * 0.31
        val plateLeft = left + size / 2.0 - plateSize / 2.0
        val plateTop = top + size / 2.0 - plateSize / 2.0
        UIColor.whiteColor.setFill()
        UIBezierPath.bezierPathWithRoundedRect(
            CGRectMake(plateLeft, plateTop, plateSize, plateSize),
            cornerRadius = size * 0.04
        ).fill()

        val logo = cargarImagen(logoNombre) ?: return
        val sourceWidth = logo.size.useContents { width }.coerceAtLeast(1.0)
        val sourceHeight = logo.size.useContents { height }.coerceAtLeast(1.0)
        val logoMax = size * 0.165
        val scale = minOf(logoMax / sourceWidth, logoMax / sourceHeight)
        val logoWidth = sourceWidth * scale
        val logoHeight = sourceHeight * scale
        val logoLeft = left + size / 2.0 - logoWidth / 2.0
        val logoTop = top + size / 2.0 - logoHeight / 2.0
        logo.drawInRect(CGRectMake(logoLeft, logoTop, logoWidth, logoHeight))
    }

    private fun drawField(
        label: String,
        value: String,
        left: Double,
        baseline: Double,
        right: Double,
        labelColor: UIColor,
        valueColor: UIColor,
        labelSize: Double,
        valueSize: Double
    ) {
        val labelFont = UIFont.systemFontOfSize(labelSize)
        drawTextBaseline(label, left, baseline, labelFont, labelColor)

        val safe = value.ifBlank { "—" }
        var fittedSize = valueSize
        var valueFont = UIFont.boldSystemFontOfSize(fittedSize)
        var attrs = atributos(valueFont, valueColor)
        while (fittedSize > 18.0 && medirTexto(safe, attrs) > right - left) {
            fittedSize -= 1.0
            valueFont = UIFont.boldSystemFontOfSize(fittedSize)
            attrs = atributos(valueFont, valueColor)
        }
        drawTextBaseline(safe, left, baseline + 38.0, valueFont, valueColor)
    }

    private fun drawCenteredText(
        value: String,
        baseline: Double,
        size: Double,
        color: UIColor,
        bold: Boolean,
        width: Double
    ) {
        val font = if (bold) UIFont.boldSystemFontOfSize(size) else UIFont.systemFontOfSize(size)
        val attrs = atributos(font, color)
        val textWidth = medirTexto(value, attrs)
        drawTextBaseline(value, (width - textWidth) / 2.0, baseline, font, color)
    }

    private fun drawTextBaseline(value: String, x: Double, baseline: Double, font: UIFont, color: UIColor) {
        val top = baseline - font.ascender
        (value as NSString).drawAtPoint(
            CGPointMake(x, top),
            withAttributes = atributos(font, color)
        )
    }

    private fun atributos(font: UIFont, color: UIColor): Map<Any?, *> = mapOf(
        NSFontAttributeName to font,
        NSForegroundColorAttributeName to color
    )

    private fun medirTexto(value: String, attrs: Map<Any?, *>): Double =
        (value as NSString).sizeWithAttributes(attrs).useContents { width }

    private fun finalizarImagen(): ByteArray? {
        val uiImage = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        val pngData = UIImagePNGRepresentation(uiImage ?: return null) ?: return null
        val length = pngData.length.toInt()
        val bytes = ByteArray(length)
        bytes.usePinned { pinned ->
            pngData.getBytes(pinned.addressOf(0), length = length.toULong())
        }
        return bytes
    }

    private fun parsearEscPos(doc: ByteArray): List<LineaRender> {
        val lineas = mutableListOf<LineaRender>()
        val sb = StringBuilder()
        var bold = false
        var doble = false
        var alineacion = Alineacion.IZQUIERDA
        var i = 0

        fun flushLinea() {
            val texto = sb.toString()
            if (texto.isNotBlank()) lineas.add(LineaRender(texto, bold, doble, alineacion))
            sb.clear()
        }

        while (i < doc.size) {
            val b = doc[i].toInt() and 0xFF
            when (b) {
                0x1B -> {
                    val cmd = if (i + 1 < doc.size) doc[i + 1].toInt() and 0xFF else -1
                    when (cmd) {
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
                    if (cmd == 0x21) {
                        val n = if (i + 2 < doc.size) doc[i + 2].toInt() and 0xFF else 0
                        doble = n != 0
                        i += 2
                    } else if (cmd == 0x56) {
                        i += 3
                    } else {
                        i++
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

    private fun renderizarLineas(lineas: List<LineaRender>, paperWidthPx: Double): ByteArray? {
        val charWidth = FONT_SIZE_PT * 0.6
        val lineChars = 40
        val contentWidth = charWidth * lineChars
        val paperWidth = contentWidth + PADDING_PT * 2
        val lineHeight = FONT_SIZE_PT + LINE_SPACING_PT
        var totalHeight = PADDING_PT * 2

        val lineasExpandidas = mutableListOf<LineaRender>()
        for (linea in lineas) {
            val wrapped = wrapTexto(linea.texto, lineChars)
            for (sub in wrapped) {
                lineasExpandidas.add(linea.copy(texto = sub))
                totalHeight += if (linea.doble) FONT_SIZE_PT * 1.6 + LINE_SPACING_PT else lineHeight
            }
        }
        totalHeight = totalHeight.coerceAtLeast(100.0)

        UIGraphicsBeginImageContextWithOptions(CGSizeMake(paperWidth, totalHeight), false, 0.0)
        val ctx = UIGraphicsGetCurrentContext() ?: run {
            UIGraphicsEndImageContext()
            return null
        }
        CGContextSetFillColorWithColor(ctx, UIColor.whiteColor.CGColor)
        CGContextFillRect(ctx, CGRectMake(0.0, 0.0, paperWidth, totalHeight))

        var y = PADDING_PT
        for (linea in lineasExpandidas) {
            val fontSize = if (linea.doble) FONT_SIZE_PT * 1.6 else FONT_SIZE_PT
            val curHeight = if (linea.doble) FONT_SIZE_PT * 1.6 + LINE_SPACING_PT else lineHeight
            val font = if (linea.bold) UIFont.boldSystemFontOfSize(fontSize) else UIFont.systemFontOfSize(fontSize)
            val attrs = atributos(font, UIColor.blackColor)
            val textWidth = medirTexto(linea.texto, attrs)
            val x = when (linea.alineacion) {
                Alineacion.CENTRO -> PADDING_PT + (contentWidth - textWidth) / 2.0
                Alineacion.DERECHA -> PADDING_PT + contentWidth - textWidth
                Alineacion.IZQUIERDA -> PADDING_PT
            }
            (linea.texto as NSString).drawAtPoint(CGPointMake(x, y), withAttributes = attrs)
            y += curHeight
        }

        val uiImage = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        val pngData = UIImagePNGRepresentation(uiImage ?: return null) ?: return null
        val length = pngData.length.toInt()
        val bytes = ByteArray(length)
        bytes.usePinned { pinned ->
            pngData.getBytes(pinned.addressOf(0), length = length.toULong())
        }
        return bytes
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

    private fun uiImageFromPng(png: ByteArray): UIImage? {
        if (png.isEmpty()) return null
        val data = png.usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), length = png.size.toULong())
        }
        return UIImage(data = data)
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
