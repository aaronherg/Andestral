package com.gooservis.andestral.data.repository.customer.sesion

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.cuandoTexto
import com.gooservis.andestral.data.repository.general.conexion.diaTexto
import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.presentation.component.Meses
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
private data class SesionDto(
    val sesionId: Int = 0,
    val dispositivo: String = "",
    val plataforma: String = "",
    val ip: String = "",
    val fechaCreacion: String = "",
    val actual: Boolean = false
)

@Serializable
private data class AccesoDto(
    val equipo: String = "",
    val metodo: String = "",
    val lugar: String = "",
    val permitido: Boolean = true,
    val fechaCreacion: String = ""
)

private const val AUTENTICACION = "/api/seguridad/autenticacion"
private const val CUENTA = "/api/seguridad/cuenta"
private const val DISPOSITIVO = "Andestral"

class SesionRepositoryImpl(private val conexion: Conexion) : SesionRepository {
    private val usuario = MutableStateFlow(Usuario())
    private val _seguridad = MutableStateFlow(EstadoSeguridad())
    override val seguridad = _seguridad.asStateFlow()
    private val _ajustes = MutableStateFlow("")
    override val ajustes = _ajustes.asStateFlow()

    override val estado = combine(conexion.guardado, usuario) { guardado, actual ->
        EstadoSesion(
            lista = guardado != null,
            introduccionVista = guardado?.introduccion == true,
            activa = !guardado?.token.isNullOrEmpty(),
            usuario = actual.copy(huella = !guardado?.huella.isNullOrEmpty())
        )
    }.stateIn(conexion.alcance, SharingStarted.Eagerly, EstadoSesion())

    init {
        conexion.observar(setOf("cuenta"), ::refrescar) {
            usuario.value = Usuario()
            _seguridad.value = EstadoSeguridad()
            _ajustes.value = ""
        }
    }

    private suspend fun refrescar() {
        conexion.uno<Usuario>("$CUENTA/perfil")?.let(::recibir)
        val texto = (conexion.pedir(HttpMethod.Post, "$CUENTA/ajustes") as? Resource.Success)?.data
        _ajustes.value = (texto as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull.orEmpty()
    }

    private fun recibir(dato: Usuario) {
        val mes = dato.fechaCreacion.drop(5).take(2).toIntOrNull()
        val desde = if (mes == null) "" else "${Meses[mes - 1].take(3).lowercase()} ${dato.fechaCreacion.take(4)}"
        usuario.value = dato.copy(miembroDesde = desde)
    }

    override fun completarIntroduccion() = conexion.cambiar { it.copy(introduccion = true) }

    private fun datos(registro: Registro, mas: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit = {}) = buildJsonObject {
        put("nombres", registro.nombres)
        put("apellidos", registro.apellidos)
        put("correo", registro.correo)
        put("contrasena", registro.clave)
        put("empresa", registro.empresa)
        put("pais", registro.pais)
        put("prefijo", registro.prefijo)
        put("telefono", registro.telefono)
        put("dispositivo", DISPOSITIVO)
        mas()
    }

    private suspend fun publico(ruta: String, cuerpo: JsonObject): Resource<JsonElement> =
        conexion.pedir(HttpMethod.Post, "$AUTENTICACION/$ruta", cuerpo)

    private fun Resource<JsonElement>.texto(campo: String): String =
        (data as? JsonObject)?.get(campo)?.jsonPrimitive?.contentOrNull.orEmpty()

    private fun Resource<JsonElement>.vacio(): Resource<Unit> =
        if (this is Resource.Error) Resource.Error(message.orEmpty()) else Resource.Success(Unit)

    private fun entrar(respuesta: Resource<JsonElement>): Resource<Unit> {
        if (respuesta is Resource.Error) return Resource.Error(respuesta.message.orEmpty())
        val token = respuesta.texto("token")
        (respuesta.data as? JsonObject)?.get("usuario")?.let { nodo ->
            runCatching { conexion.json.decodeFromJsonElement(Usuario.serializer(), nodo.jsonObject) }.getOrNull()?.let(::recibir)
        }
        conexion.cambiar { it.copy(token = token) }
        return Resource.Success(Unit)
    }

    override suspend fun registrar(registro: Registro): Resource<String> {
        val respuesta = publico("registro", datos(registro))
        return if (respuesta is Resource.Error) Resource.Error(respuesta.message.orEmpty()) else Resource.Success(respuesta.texto("desafio"))
    }

    override suspend fun confirmarRegistro(registro: Registro, desafio: String, codigo: String): Resource<Unit> =
        entrar(publico("confirmarRegistro", datos(registro) { put("desafio", desafio); put("codigo", codigo) }))

    override suspend fun ingresar(correo: String, clave: String): Resource<String> {
        val respuesta = publico("login", buildJsonObject { put("correo", correo); put("contrasena", clave); put("dispositivo", DISPOSITIVO) })
        if (respuesta is Resource.Error) return Resource.Error(respuesta.message.orEmpty())
        val desafio = respuesta.texto("desafio")
        if (desafio.isEmpty()) entrar(respuesta)
        return Resource.Success(desafio)
    }

    override suspend fun confirmarIngreso(desafio: String, codigo: String): Resource<Unit> =
        entrar(publico("dosFactores", buildJsonObject { put("desafio", desafio); put("codigo", codigo); put("dispositivo", DISPOSITIVO) }))

    override suspend fun ingresarConHuella(): Resource<Unit> =
        entrar(publico("huella", buildJsonObject { put("tokenHuella", conexion.guardado.value?.huella.orEmpty()); put("dispositivo", DISPOSITIVO) }))

    override suspend fun recuperar(correo: String): Resource<String> {
        val respuesta = publico("recuperar", buildJsonObject { put("correo", correo) })
        return if (respuesta is Resource.Error) Resource.Error(respuesta.message.orEmpty()) else Resource.Success(respuesta.texto("desafio"))
    }

    override suspend fun validarRecuperacion(desafio: String, codigo: String): Resource<Unit> =
        publico("validarRecuperacion", buildJsonObject { put("desafio", desafio); put("codigo", codigo) }).vacio()

    override suspend fun restablecer(desafio: String, codigo: String, clave: String): Resource<Unit> =
        publico("restablecer", buildJsonObject { put("desafio", desafio); put("codigo", codigo); put("nuevaContrasena", clave) }).vacio()

    override suspend fun actualizar(usuario: Usuario): Resource<Unit> {
        val respuesta = conexion.pedir(HttpMethod.Put, "$CUENTA/perfil", buildJsonObject {
            put("nombres", usuario.nombres)
            put("apellidos", usuario.apellidos)
            put("documento", usuario.documento)
            put("correo", usuario.correo)
            put("empresa", usuario.empresa)
            put("pais", usuario.pais)
            put("prefijo", usuario.prefijo)
            put("telefono", usuario.telefono)
            put("whatsapp", usuario.whatsapp)
            put("direccion", usuario.direccion)
        })
        conexion.avisar("cuenta")
        return respuesta.vacio()
    }

    override suspend fun cambiarClave(actual: String, nueva: String): Resource<Unit> =
        conexion.pedir(HttpMethod.Put, "$CUENTA/clave", buildJsonObject { put("contrasenaActual", actual); put("nuevaContrasena", nueva) }).vacio()

    override suspend fun pedirCodigoDosFactores(): Resource<String> {
        val respuesta = conexion.pedir(HttpMethod.Post, "$CUENTA/dosFactores/codigo")
        return if (respuesta is Resource.Error) Resource.Error(respuesta.message.orEmpty()) else Resource.Success(respuesta.texto("desafio"))
    }

    override suspend fun dosFactores(activo: Boolean, desafio: String, codigo: String): Resource<Unit> {
        val respuesta = conexion.pedir(
            HttpMethod.Put,
            "$CUENTA/dosFactores",
            buildJsonObject { put("activo", activo); put("codigo", codigo) },
            mapOf("X-Desafio" to desafio)
        )
        conexion.avisar("cuenta")
        return respuesta.vacio()
    }

    override suspend fun activarHuella(): Resource<Unit> {
        val respuesta = conexion.pedir(HttpMethod.Post, "$CUENTA/huella")
        if (respuesta is Resource.Error) return Resource.Error(respuesta.message.orEmpty())
        val data = respuesta.data
        val token = (data as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull ?: respuesta.texto("tokenHuella")
        conexion.cambiar { it.copy(huella = token) }
        return Resource.Success(Unit)
    }

    override suspend fun desactivarHuella(): Resource<Unit> {
        val respuesta = conexion.pedir(HttpMethod.Delete, "$CUENTA/huella")
        if (respuesta !is Resource.Error) conexion.cambiar { it.copy(huella = "") }
        return respuesta.vacio()
    }

    override suspend fun cargarSeguridad() {
        val sesiones = conexion.lista<SesionDto>("$CUENTA/sesiones").orEmpty()
        val accesos = conexion.lista<AccesoDto>("$CUENTA/accesos").orEmpty()
        _seguridad.value = EstadoSeguridad(
            sesiones.map {
                SesionAbierta(
                    it.sesionId,
                    if (it.actual) "Este equipo" else it.dispositivo,
                    listOf(it.ip, "desde ${diaTexto(it.fechaCreacion).lowercase()}").filter(String::isNotBlank).joinToString(" · "),
                    !it.plataforma.contains("Android", true),
                    it.actual
                )
            },
            accesos.map { AccesoCuenta(it.equipo, it.metodo, it.lugar, cuandoTexto(it.fechaCreacion), it.permitido) }
        )
    }

    override suspend fun cerrarSesion(id: Int): Resource<Unit> {
        val respuesta = conexion.pedir(HttpMethod.Delete, "$CUENTA/sesiones", buildJsonObject { put("sesionId", id) })
        cargarSeguridad()
        return respuesta.vacio()
    }

    override suspend fun cerrarOtras(): Resource<Unit> {
        val respuesta = conexion.pedir(HttpMethod.Delete, "$CUENTA/sesiones/otras")
        cargarSeguridad()
        return respuesta.vacio()
    }

    override fun guardarAjustes(ajustes: String) {
        _ajustes.value = ajustes
        conexion.alcance.launch { conexion.pedir(HttpMethod.Put, "$CUENTA/ajustes", buildJsonObject { put("ajustes", ajustes) }) }
    }

    override fun cerrar() {
        conexion.alcance.launch {
            conexion.pedir(HttpMethod.Post, "$CUENTA/salir")
            conexion.cambiar { it.copy(token = "") }
        }
    }
}
