package com.gooservis.andestral.shared

actual class ImpresoraController actual constructor() {


    actual fun obtenerImpresorasDisponibles(onResult: (List<DispositivoBluetooth>) -> Unit) {

    }
    actual fun verificarImpresora(mac: String, onResult: (EstadoImpresora) -> Unit) {

    }

    actual fun verificarImpresoraEmparejamiento(mac: String, onResult: (EstadoImpresora) -> Unit) {

    }

    actual fun imprimir(mac: String, doc: ByteArray, onResult: (Boolean) -> Unit) {

    }
}