package com.gooservis.andestral.shared

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes
import platform.CoreBluetooth.*
import platform.Foundation.*
import kotlinx.coroutines.*
import platform.darwin.NSObject

private val PRINTER_SERVICE_UUIDS = listOf(
    "00001101-0000-1000-8000-00805F9B34FB",
    "0000FF00-0000-1000-8000-00805F9B34FB",
    "0000FFE0-0000-1000-8000-00805F9B34FB",
    "0000FFF0-0000-1000-8000-00805F9B34FB",
    "00001800-0000-1000-8000-00805F9B34FB",
    "0000180A-0000-1000-8000-00805F9B34FB",
    "E7810A71-73AE-499D-8C15-FAA9AEF0C3F2",
    "000018F0-0000-1000-8000-00805F9B34FB",
    "00001101-0000-1000-8000-00805F9B34FB",
).map { CBUUID.UUIDWithString(it) }

private val WRITE_CHAR_UUIDS = listOf(
    "0000FF02-0000-1000-8000-00805F9B34FB",
    "0000FFE1-0000-1000-8000-00805F9B34FB",
    "0000FFF2-0000-1000-8000-00805F9B34FB",
    "00002AF1-0000-1000-8000-00805F9B34FB",
    "BEF8D6C9-9C21-4C9E-B632-BD58C1009F9F",
    "E7810A71-73AE-499D-8C15-FAA9AEF0C3F2",
).map { CBUUID.UUIDWithString(it) }

actual class ImpresoraController actual constructor() {

    private val delegate = ImpresoraControllerDelegate()

    init {
        delegate.centralManager = CBCentralManager(delegate = delegate, queue = null)
    }

    actual fun obtenerImpresorasDisponibles(onResult: (List<DispositivoBluetooth>) -> Unit) {
        delegate.onImpresorasResult = onResult
        delegate.dispositivosEncontrados.clear()
        val manager = delegate.centralManager ?: run { onResult(emptyList()); return }
        if (manager.state != CBManagerStatePoweredOn) { onResult(emptyList()); return }
        manager.scanForPeripheralsWithServices(null, null)
        CoroutineScope(Dispatchers.Main).launch {
            delay(3_000)
            manager.stopScan()
            val filtros = listOf("printer", "impresora", "pos", "thermal", "tm-", "xp-", "zj-", "bt-", "gp-", "58", "80")
            val dispositivos = delegate.dispositivosEncontrados.entries
                .filter { (_, peripheral) -> filtros.any { (peripheral.name?.lowercase() ?: "").contains(it) } }
                .map { (uuid, peripheral) -> DispositivoBluetooth(nombre = peripheral.name ?: "Desconocido", mac = uuid) }
            onResult(dispositivos)
            delegate.onImpresorasResult = null
        }
    }

    actual fun verificarImpresora(mac: String, onResult: (EstadoImpresora) -> Unit) {
        val encontrado = delegate.dispositivosEncontrados.containsKey(mac)
        if (encontrado) {
            onResult(EstadoImpresora.Disponible)
            return
        }

        val manager = delegate.centralManager ?: run { onResult(EstadoImpresora.Desconectada); return }
        val uuid = NSUUID(uUIDString = mac) ?: run { onResult(EstadoImpresora.Desconectada); return }
        val conocidos = manager.retrievePeripheralsWithIdentifiers(listOf(uuid)) as? List<*>
        onResult(if (!conocidos.isNullOrEmpty()) EstadoImpresora.Disponible else EstadoImpresora.Desconectada)
    }

    actual fun verificarImpresoraEmparejamiento(mac: String, onResult: (EstadoImpresora) -> Unit) {
        val manager = delegate.centralManager ?: run { onResult(EstadoImpresora.Desconectada); return }

        val peripheral = delegate.dispositivosEncontrados[mac]
            ?: run {
                val uuid = NSUUID(uUIDString = mac) ?: run { onResult(EstadoImpresora.Desconectada); return }
                (manager.retrievePeripheralsWithIdentifiers(listOf(uuid)) as? List<CBPeripheral>)?.firstOrNull()
            }
            ?: run {
                onResult(EstadoImpresora.Desconectada)
                return
            }

        delegate.onVerificarResult = onResult
        delegate.peripheralActivo = peripheral

        CoroutineScope(Dispatchers.Main).launch {
            manager.connectPeripheral(peripheral, null)
            delay(8_000)
            if (peripheral.state != CBPeripheralStateConnected) {
                manager.cancelPeripheralConnection(peripheral)
                delegate.onVerificarResult?.invoke(EstadoImpresora.Desconectada)
                delegate.onVerificarResult = null
                delegate.peripheralActivo = null
            }
        }
    }

    actual fun imprimir(mac: String, doc: ByteArray, onResult: (Boolean) -> Unit) {
        val manager = delegate.centralManager ?: run { onResult(false); return }

        val peripheral = delegate.dispositivosEncontrados[mac]
            ?: run {
                val uuid = NSUUID(uUIDString = mac) ?: run { onResult(false); return }
                (manager.retrievePeripheralsWithIdentifiers(listOf(uuid)) as? List<CBPeripheral>)?.firstOrNull()
            }
            ?: run { onResult(false); return }

        delegate.onImprimirResult = onResult
        delegate.docPendiente = doc
        delegate.peripheralActivo = peripheral
        delegate.macActiva = mac
        delegate.yaImprimio = false
        peripheral.delegate = delegate

        if (peripheral.state == CBPeripheralStateConnected) {
            peripheral.discoverServices(null)
        } else {
            manager.connectPeripheral(peripheral, null)
        }

        CoroutineScope(Dispatchers.Main).launch {
            delay(10_000)
            if (delegate.onImprimirResult != null) {
                manager.cancelPeripheralConnection(peripheral)
                delegate.onImprimirResult?.invoke(false)
                delegate.onImprimirResult = null
                delegate.docPendiente = null
                delegate.peripheralActivo = null
                delegate.yaImprimio = false
            }
        }
    }
}

private class ImpresoraControllerDelegate : NSObject(),
    CBCentralManagerDelegateProtocol,
    CBPeripheralDelegateProtocol {

    var centralManager: CBCentralManager? = null
    var peripheralActivo: CBPeripheral? = null
    var macActiva: String? = null
    var characteristicActiva: CBCharacteristic? = null
    var onImpresorasResult: ((List<DispositivoBluetooth>) -> Unit)? = null
    var onVerificarResult: ((EstadoImpresora) -> Unit)? = null
    var onImprimirResult: ((Boolean) -> Unit)? = null
    var onEstadoEncendido: (() -> Unit)? = null
    var docPendiente: ByteArray? = null
    val dispositivosEncontrados = mutableMapOf<String, CBPeripheral>()
    var yaImprimio: Boolean = false

    override fun centralManagerDidUpdateState(central: CBCentralManager) {
        when (central.state) {
            CBManagerStatePoweredOn -> {
                onEstadoEncendido?.invoke()
                onEstadoEncendido = null
            }
            CBManagerStatePoweredOff,
            CBManagerStateUnauthorized,
            CBManagerStateUnsupported -> {
                peripheralActivo?.let { central.cancelPeripheralConnection(it) }
                peripheralActivo = null
                macActiva = null
                characteristicActiva = null
                onImprimirResult?.invoke(false)
                onImprimirResult = null
                onVerificarResult?.invoke(EstadoImpresora.Desconectada)
                onVerificarResult = null
            }
            else -> {}
        }
    }

    override fun centralManager(
        central: CBCentralManager,
        didDiscoverPeripheral: CBPeripheral,
        advertisementData: Map<Any?, *>,
        RSSI: NSNumber
    ) {
        val uuid = didDiscoverPeripheral.identifier.UUIDString
        dispositivosEncontrados[uuid] = didDiscoverPeripheral
    }

    override fun centralManager(central: CBCentralManager, didConnectPeripheral: CBPeripheral) {
        if (onVerificarResult != null) {
            onVerificarResult?.invoke(EstadoImpresora.Disponible)
            onVerificarResult = null
            central.cancelPeripheralConnection(didConnectPeripheral)
            peripheralActivo = null
            return
        }

        didConnectPeripheral.delegate = this
        didConnectPeripheral.discoverServices(null)
    }

    @ObjCSignatureOverride
    override fun centralManager(
        central: CBCentralManager,
        didFailToConnectPeripheral: CBPeripheral,
        error: NSError?
    ) {
        onVerificarResult?.invoke(EstadoImpresora.Desconectada)
        onVerificarResult = null
        onImprimirResult?.invoke(false)
        onImprimirResult = null
        peripheralActivo = null
    }

    @ObjCSignatureOverride
    override fun centralManager(
        central: CBCentralManager,
        didDisconnectPeripheral: CBPeripheral,
        error: NSError?
    ) {
        if (didDisconnectPeripheral == peripheralActivo) {
            if (onImprimirResult != null) {
                onImprimirResult?.invoke(false)
                onImprimirResult = null
                docPendiente = null
            }
            peripheralActivo = null
            characteristicActiva = null
            yaImprimio = false
        }
    }

    override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) {
        if (didDiscoverServices != null) {
            onImprimirResult?.invoke(false)
            onImprimirResult = null
            return
        }

        val services = peripheral.services as? List<CBService> ?: run {
            onImprimirResult?.invoke(false)
            onImprimirResult = null
            return
        }

        if (services.isEmpty()) {
            onImprimirResult?.invoke(false)
            onImprimirResult = null
            return
        }

        services.forEach { service ->
            peripheral.discoverCharacteristics(null, service)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun peripheral(
        peripheral: CBPeripheral,
        didDiscoverCharacteristicsForService: CBService,
        error: NSError?
    ) {
        if (error != null || onImprimirResult == null || yaImprimio) return

        val characteristics = didDiscoverCharacteristicsForService.characteristics as? List<CBCharacteristic>
            ?: return

        var characteristic = characteristics.firstOrNull { char ->
            WRITE_CHAR_UUIDS.any { it.UUIDString == char.UUID.UUIDString }
        }

        if (characteristic == null) {
            characteristic = characteristics.firstOrNull { char ->
                char.properties and CBCharacteristicPropertyWrite != 0UL ||
                        char.properties and CBCharacteristicPropertyWriteWithoutResponse != 0UL
            }
        }

        if (characteristic == null) return

        yaImprimio = true
        characteristicActiva = characteristic

        val doc = docPendiente ?: run {
            onImprimirResult?.invoke(false)
            onImprimirResult = null
            return
        }

        val data = doc.usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), doc.size.toULong())
        }

        val writeType = if (characteristic.properties and CBCharacteristicPropertyWrite != 0UL) {
            CBCharacteristicWriteWithResponse
        } else {
            CBCharacteristicWriteWithoutResponse
        }

        peripheral.writeValue(data, characteristic, writeType)

        if (writeType == CBCharacteristicWriteWithoutResponse) {
            onImprimirResult?.invoke(true)
            onImprimirResult = null
            docPendiente = null
        }
    }

    override fun peripheral(
        peripheral: CBPeripheral,
        didWriteValueForCharacteristic: CBCharacteristic,
        error: NSError?
    ) {
        onImprimirResult?.invoke(error == null)
        onImprimirResult = null
        docPendiente = null
    }
}