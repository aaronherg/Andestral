package com.gooservis.andestral.data.repository.general.conexion

import com.gooservis.andestral.data.local.datasource.DefaultLocalDataSource
import com.gooservis.andestral.data.local.model.DefaultLocalModel
import com.gooservis.andestral.data.remote.remotedatasource.andestral.AndestralSource
import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.librery.ResourceErrorType
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.Notificacion
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class Guardado(
    val token: String = "",
    val huella: String = "",
    val introduccion: Boolean = false,
    val vivo: String = ""
)

class Conexion(private val source: AndestralSource, private val local: DefaultLocalDataSource) {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
        isLenient = true
    }
    val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _guardado = MutableStateFlow<Guardado?>(null)
    val guardado = _guardado.asStateFlow()
    val activa = _guardado.filterNotNull().map { it.token.isNotEmpty() }.distinctUntilChanged()
    private val cambios = MutableSharedFlow<String>(extraBufferCapacity = 64)
    private val orden = Mutex()

    init {
        alcance.launch {
            val leido = runCatching { local.getDefault()?.valor?.let { json.decodeFromString<Guardado>(it) } }.getOrNull()
            _guardado.value = leido ?: Guardado()
        }
    }

    fun cambiar(cambio: (Guardado) -> Guardado) {
        _guardado.update { cambio(it ?: Guardado()) }
        alcance.launch {
            runCatching { local.save(DefaultLocalModel(1, "sesion", json.encodeToString(Guardado.serializer(), _guardado.value ?: Guardado()))) }
        }
    }

    suspend fun pedir(
        metodo: HttpMethod,
        ruta: String,
        cuerpo: JsonObject = JsonObject(emptyMap()),
        cabeceras: Map<String, String> = emptyMap()
    ): Resource<JsonElement> {
        val respuesta = source.pedir(metodo, ruta, cuerpo, _guardado.value?.token.orEmpty(), cabeceras)
        if (respuesta is Resource.Error && respuesta.type == ResourceErrorType.SESION) cambiar { it.copy(token = "") }
        return respuesta
    }

    suspend fun flujo(ruta: String, cuerpo: JsonObject, linea: suspend (String) -> Unit) =
        source.flujo(ruta, cuerpo, _guardado.value?.token.orEmpty(), linea)

    suspend inline fun <reified T> uno(ruta: String, cuerpo: JsonObject = JsonObject(emptyMap())): T? {
        val data = (pedir(HttpMethod.Post, ruta, cuerpo) as? Resource.Success)?.data ?: return null
        return runCatching { json.decodeFromJsonElement(kotlinx.serialization.serializer<T>(), data) }.getOrNull()
    }

    suspend inline fun <reified T> lista(ruta: String, cuerpo: JsonObject = JsonObject(emptyMap())): List<T>? =
        uno<List<T>>(ruta, cuerpo)

    fun avisar(modulo: String) {
        cambios.tryEmit(modulo)
    }

    fun enviar(metodo: HttpMethod, ruta: String, cuerpo: JsonObject, modulo: String) {
        alcance.launch {
            orden.withLock {
                val respuesta = pedir(metodo, ruta, cuerpo)
                if (respuesta is Resource.Error) Notificacion("No se guardó", respuesta.message.orEmpty(), NotificationType.Error)
                avisar(modulo)
            }
        }
    }

    fun observar(modulos: Set<String>, refrescar: suspend () -> Unit, limpiar: () -> Unit) {
        alcance.launch {
            activa.collectLatest { dentro ->
                if (dentro) {
                    refrescar()
                    cambios.filter { it in modulos || it == "todo" }.collect { refrescar() }
                } else {
                    limpiar()
                }
            }
        }
    }
}
