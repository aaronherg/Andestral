package com.gooservis.andestral.shared

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.*
import java.util.UUID

private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

actual class ImpresoraController actual constructor() {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socketActivo: BluetoothSocket? = null
    private var macActiva: String? = null

    private fun obtenerSocket(mac: String): BluetoothSocket {
        val socketExistente = socketActivo
        if (socketExistente != null && socketExistente.isConnected && macActiva == mac) {
            return socketExistente
        }

        runCatching { socketActivo?.close() }
        socketActivo = null
        macActiva = null

        val device = bluetoothAdapter?.getRemoteDevice(mac)
            ?: throw Exception("Bluetooth no disponible")

        val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
        socket.connect()

        socketActivo = socket
        macActiva = mac
        return socket
    }

    fun cerrarSocket() {
        runCatching { socketActivo?.close() }
        socketActivo = null
        macActiva = null
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    actual fun obtenerImpresorasDisponibles(onResult: (List<DispositivoBluetooth>) -> Unit) {
        val adapter = bluetoothAdapter ?: run { onResult(emptyList()); return }
        if (!adapter.isEnabled) { onResult(emptyList()); return }

        val dispositivos = adapter.bondedDevices
            ?.filter { device ->
                val nombre = device.name?.lowercase() ?: ""
                nombre.contains("printer") || nombre.contains("impresora") ||
                        nombre.contains("pos") || nombre.contains("thermal") ||
                        nombre.contains("tm-") || nombre.contains("xp-") ||
                        nombre.contains("zj-") || nombre.contains("bt-") ||
                        nombre.contains("gp-") || nombre.contains("58") ||
                        nombre.contains("80") || nombre.contains("smart") ||
                        nombre.contains("mpt")
            }
            ?.map { DispositivoBluetooth(nombre = it.name ?: "Desconocido", mac = it.address) }
            ?: emptyList()

        onResult(dispositivos)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    actual fun verificarImpresora(mac: String, onResult: (EstadoImpresora) -> Unit) {
        val estado = try {
            val estaEnLista = bluetoothAdapter?.bondedDevices?.any { it.address == mac } == true
            if (estaEnLista) EstadoImpresora.Disponible else EstadoImpresora.Desconectada
        } catch (e: Exception) {
            EstadoImpresora.Desconectada
        }
        onResult(estado)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    actual fun verificarImpresoraEmparejamiento(mac: String, onResult: (EstadoImpresora) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val estado = try {
                withTimeout(2_000) {
                    val device = bluetoothAdapter?.getRemoteDevice(mac)
                        ?: return@withTimeout EstadoImpresora.Desconectada
                    if (device.bondState != BluetoothDevice.BOND_BONDED)
                        return@withTimeout EstadoImpresora.Desconectada
                    val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                    try { socket.connect(); EstadoImpresora.Disponible }
                    finally { runCatching { socket.close() } }
                }
            } catch (e: Exception) { EstadoImpresora.Desconectada }
            withContext(Dispatchers.Main) { onResult(estado) }
        }
    }

    actual fun imprimir(mac: String, doc: ByteArray, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val exitoso = try {
                val socket = obtenerSocket(mac)
                socket.outputStream.write(doc)
                socket.outputStream.flush()
                true
            } catch (e: Exception) {
                cerrarSocket()
                e.printStackTrace()
                false
            }
            withContext(Dispatchers.Main) { onResult(exitoso) }
        }
    }
}