package com.gooservis.andestral.shared

data class DispositivoBluetooth(
    val nombre: String,
    val mac: String
)

enum class EstadoImpresora {
    Disponible,
    Desconectada
}

expect class ImpresoraController() {

    fun obtenerImpresorasDisponibles(onResult: (List<DispositivoBluetooth>) -> Unit)

    fun verificarImpresora(mac: String, onResult: (EstadoImpresora) -> Unit)

    fun verificarImpresoraEmparejamiento(mac: String, onResult: (EstadoImpresora) -> Unit)

    fun imprimir(mac: String, doc: ByteArray, onResult: (Boolean) -> Unit)

}