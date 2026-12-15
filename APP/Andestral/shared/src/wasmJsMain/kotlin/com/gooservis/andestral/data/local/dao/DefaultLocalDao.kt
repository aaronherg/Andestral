package com.gooservis.andestral.data.local.dao

import com.gooservis.andestral.data.local.database.IndexedDbInterop
import com.gooservis.andestral.data.local.database.AndestralDB
import com.gooservis.andestral.data.local.entities.DefaultLocalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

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
        private const val DB_NAME = "app_db"
        private const val STORE_NAME = "default"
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
        val fixed = registro.copy(defaultId = DEFAULT_KEY)
        IndexedDbInterop.put(DB_NAME, STORE_NAME, json.encodeToString(fixed))
        _flow.value = fixed
    }

    suspend fun getDefault(): DefaultLocalEntity? { ensureInit(); return _flow.value }

    suspend fun updateValor(valor: String) {
        val current = _flow.value ?: DefaultLocalEntity(defaultId = DEFAULT_KEY, nombre = "", valor = "")
        save(current.copy(valor = valor))
    }

    private suspend fun load(): DefaultLocalEntity? {
        val entity = try {
            IndexedDbInterop.get(DB_NAME, STORE_NAME, DEFAULT_KEY)?.let { json.decodeFromString<DefaultLocalEntity>(it) }
        } catch (_: Exception) {
            null
        }
        _flow.value = entity
        return entity
    }
}
