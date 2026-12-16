package com.gooservis.andestral.data.repository.customer.sesion

import com.gooservis.andestral.librery.Resource
import kotlinx.coroutines.flow.StateFlow

interface SesionRepository {
    val estado: StateFlow<EstadoSesion>
    val seguridad: StateFlow<EstadoSeguridad>
    val ajustes: StateFlow<String>
    fun completarIntroduccion()
    suspend fun registrar(registro: Registro): Resource<String>
    suspend fun confirmarRegistro(registro: Registro, desafio: String, codigo: String): Resource<Unit>
    suspend fun ingresar(correo: String, clave: String): Resource<String>
    suspend fun confirmarIngreso(desafio: String, codigo: String): Resource<Unit>
    suspend fun ingresarConHuella(): Resource<Unit>
    suspend fun recuperar(correo: String): Resource<String>
    suspend fun validarRecuperacion(desafio: String, codigo: String): Resource<Unit>
    suspend fun restablecer(desafio: String, codigo: String, clave: String): Resource<Unit>
    suspend fun actualizar(usuario: Usuario): Resource<Unit>
    suspend fun cambiarClave(actual: String, nueva: String): Resource<Unit>
    suspend fun pedirCodigoDosFactores(): Resource<String>
    suspend fun dosFactores(activo: Boolean, desafio: String, codigo: String): Resource<Unit>
    suspend fun activarHuella(): Resource<Unit>
    suspend fun desactivarHuella(): Resource<Unit>
    suspend fun cargarSeguridad()
    suspend fun cerrarSesion(id: Int): Resource<Unit>
    suspend fun cerrarOtras(): Resource<Unit>
    fun guardarAjustes(ajustes: String)
    fun cerrar()
}
