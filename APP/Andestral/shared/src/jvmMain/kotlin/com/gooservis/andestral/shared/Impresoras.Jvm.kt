package com.gooservis.andestral.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.print.DocFlavor
import javax.print.PrintServiceLookup
import javax.print.SimpleDoc
import javax.print.attribute.HashPrintRequestAttributeSet

actual class ImpresoraController actual constructor() {

    actual fun obtenerImpresorasDisponibles(onResult: (List<DispositivoBluetooth>) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val servicios = PrintServiceLookup.lookupPrintServices(null, null)
            val dispositivos = servicios.map { servicio ->
                DispositivoBluetooth(
                    nombre = servicio.name,
                    mac = servicio.name
                )
            }
            withContext(Dispatchers.Main) { onResult(dispositivos) }
        }
    }

    actual fun verificarImpresora(mac: String, onResult: (EstadoImpresora) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val estado = try {
                val servicios = PrintServiceLookup.lookupPrintServices(null, null)
                val existe = servicios.any { it.name == mac }
                if (existe) EstadoImpresora.Disponible else EstadoImpresora.Desconectada
            } catch (_: Exception) {
                EstadoImpresora.Desconectada
            }
            withContext(Dispatchers.Main) { onResult(estado) }
        }
    }

    actual fun verificarImpresoraEmparejamiento(mac: String, onResult: (EstadoImpresora) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val estado = try {
                val servicios = PrintServiceLookup.lookupPrintServices(null, null)
                val servicio = servicios.firstOrNull { it.name == mac }
                if (servicio != null) EstadoImpresora.Disponible else EstadoImpresora.Desconectada
            } catch (_: Exception) {
                EstadoImpresora.Desconectada
            }
            withContext(Dispatchers.Main) { onResult(estado) }
        }
    }

    actual fun imprimir(mac: String, doc: ByteArray, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val exitoso = try {
                val servicios = PrintServiceLookup.lookupPrintServices(null, null)
                val servicio = servicios.firstOrNull { it.name == mac }
                    ?: PrintServiceLookup.lookupDefaultPrintService()
                    ?: throw Exception("No se encontró impresora")

                val flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE
                val documento = SimpleDoc(doc, flavor, null)
                val atributos = HashPrintRequestAttributeSet()
                val job = servicio.createPrintJob()
                job.print(documento, atributos)
                true
            } catch (_: Exception) {
                false
            }
            withContext(Dispatchers.Main) { onResult(exitoso) }
        }
    }
}