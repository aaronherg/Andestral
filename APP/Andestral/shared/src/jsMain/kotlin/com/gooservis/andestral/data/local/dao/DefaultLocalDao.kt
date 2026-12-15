package com.gooservis.andestral.data.local.dao

import com.gooservis.andestral.data.local.database.AndestralDB
import com.gooservis.andestral.data.local.entities.DefaultLocalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlin.coroutines.resume

class DefaultLocalDao(
    private val database: AndestralDB
) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }
    private val _flow = MutableStateFlow<DefaultLocalEntity?>(null)
    private var initialized = false

    companion object {
        private const val DEFAULT_KEY = 1
    }

    private suspend fun ensureInit() {
        if (!initialized) {
            database.init()
            load()
            initialized = true
        }
    }

    fun observeDefault(): Flow<DefaultLocalEntity?> = flow {
        ensureInit()
        emitAll(_flow)
    }

    suspend fun save(registro: DefaultLocalEntity) {
        ensureInit()
        val db = database.db ?: return

        suspendCancellableCoroutine { cont ->
            val tx = db.transaction("default", "readwrite")
            val store = tx.objectStore("default")
            val fixed = registro.copy(defaultId = DEFAULT_KEY)
            val jsObj: dynamic = JSON.parse(json.encodeToString(fixed))
            jsObj.defaultId = DEFAULT_KEY
            store.put(jsObj)

            tx.oncomplete = { cont.resume(Unit) }
            tx.onerror = {
                console.error("Error guardando registro")
                cont.resume(Unit)
            }
        }

        load()
    }

    suspend fun getDefault(): DefaultLocalEntity? { ensureInit(); return _flow.value }

    suspend fun updateValor(valor: String) {
        val current = _flow.value ?: DefaultLocalEntity(defaultId = DEFAULT_KEY, nombre = "", valor = "")
        save(current.copy(valor = valor))
    }

    private suspend fun load(): DefaultLocalEntity? {
        val db = database.db ?: return null
        return suspendCancellableCoroutine { cont ->
            val tx = db.transaction("default", "readonly")
            val store = tx.objectStore("default")
            val request = store.get(DEFAULT_KEY)
            request.onsuccess = {
                val result = request.result
                val entity = if (result != null) runCatching { json.decodeFromString<DefaultLocalEntity>(JSON.stringify(result)) }.getOrNull() else null
                _flow.value = entity
                cont.resume(entity)
            }
            request.onerror = {
                console.error("Error cargando registro")
                cont.resume(null)
            }
        }
    }
}
