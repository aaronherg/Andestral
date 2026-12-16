package com.gooservis.andestral.presentation.screens.customer.perfil.seguridad

import com.gooservis.andestral.data.repository.customer.sesion.SesionAbierta
import com.gooservis.andestral.data.repository.customer.sesion.AccesoCuenta
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Regla
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.BarraAvance
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.BotonSostenido
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.ReglasClave
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.TresColumnas
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.presentation.screens.customer.perfil.SeccionPerfil
import com.gooservis.andestral.ui.theme.lapiz

val IconosSeguridad = mapOf(
    "Contraseña" to Icono.Candado,
    "Dos pasos" to Icono.Escudo,
    "Huella" to Icono.Huella,
    "Dispositivos" to Icono.Dispositivo,
    "Accesos" to Icono.Reloj
)

@Composable
fun PortadaSeguridad(state: CUSPerfilSeguridadUiState) {
    val color = if (state.puntaje >= 85) lapiz.verde else if (state.puntaje >= 60) lapiz.naranja else lapiz.rojo
    val rechazados = state.accesos.count { !it.permitido }
    val cifras = listOf(
        Triple("${state.sesiones.size}", "Sesiones abiertas", Icono.Dispositivo),
        Triple("$rechazados", "Intentos rechazados", Icono.Alerta),
        Triple("${state.accesos.size - rechazados}", "Accesos permitidos", Icono.Check),
        Triple("${listOf(true, state.dosFactores, state.huella).count { it }} de 3", "Métodos activos", Icono.Llave)
    )
    BoxWithConstraints(Modifier.fillMaxWidth().boceto(color = color, radio = 28.dp, relleno = lapiz.hoja, rayado = color.copy(alpha = 0.08f), grosor = 2.2.dp, semilla = 829, dibujar = true).padding(22.dp)) {
        val amplio = maxWidth >= 1000.dp
        val resumen: @Composable (Modifier) -> Unit = { modifier ->
            Row(modifier, verticalAlignment = Alignment.CenterVertically) {
                AnilloProgreso(state.puntaje / 100f, tamano = 120.dp, color = color, texto = "${state.puntaje}", detalle = "de 100")
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Titulo(if (state.puntaje >= 85) "Tu cuenta está bien protegida" else "Puedes protegerte mejor", tamano = 22)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Etiqueta(if (state.dosFactores) "Dos pasos" else "Sin dos pasos", if (state.dosFactores) lapiz.verde else lapiz.rojo, Icono.Escudo)
                        Etiqueta(if (state.huella) "Huella" else "Sin huella", if (state.huella) lapiz.verde else lapiz.rojo, Icono.Huella)
                    }
                }
            }
        }
        val tablero: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cifras.chunked(if (amplio) 4 else 2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        fila.forEach { (valor, nombre, icono) ->
                            Column(Modifier.weight(1f).boceto(color = lapiz.tenue, radio = 18.dp, relleno = lapiz.papel, semilla = nombre.hashCode()).padding(vertical = 14.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                IconoLapiz(icono, color = color, tamano = 24.dp)
                                Titulo(valor, tamano = 24, alineacion = TextAlign.Center)
                                Texto(nombre, tamano = 13, color = lapiz.suave, alineacion = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        if (amplio) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            resumen(Modifier.weight(1f))
            tablero(Modifier.weight(1.3f))
        } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            resumen(Modifier.fillMaxWidth())
            tablero(Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun HistorialAccesos(state: CUSPerfilSeguridadUiState, onFiltro: (Filtro) -> Unit) {
    val resultados = listOf("Permitidos", "Rechazados")
    val metodos = state.accesos.map { it.metodo }.distinct()
    val equipos = state.accesos.map { it.equipo }.distinct()
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoLapiz(Icono.Reloj, color = lapiz.azul, tamano = 24.dp)
        Spacer(Modifier.width(10.dp))
        Titulo("Historial de accesos", tamano = 19)
    }
    BarraFiltros(state.filtro, onFiltro, listOf("Resultado" to resultados, "Método" to metodos, "Equipo" to equipos), fechas = true)
    val visibles = state.accesos.filter {
        state.filtro.texto(it.equipo, it.lugar, it.metodo) && state.filtro.elige(resultados, if (it.permitido) resultados[0] else resultados[1]) &&
            state.filtro.elige(metodos, it.metodo) && state.filtro.elige(equipos, it.equipo) && state.filtro.fecha(fechaDe(it.cuando))
    }
    if (visibles.isEmpty()) Vacio("Sin accesos", "Nada coincide con los filtros.", Icono.Escudo)
    Rejilla(visibles, 340.dp) { a ->
        val color = if (a.permitido) lapiz.verde else lapiz.rojo
        Fila(a.equipo, "${a.metodo} · ${a.lugar}\n${a.cuando}", if (a.metodo == "Huella") Icono.Huella else Icono.Llave, semilla = a.cuando.hashCode(), color = color, final = { Etiqueta(if (a.permitido) "Permitido" else "Rechazado", color) })
    }
}

@Composable
fun SeguridadClave(state: CUSPerfilSeguridadUiState, onCambio: ((CUSPerfilSeguridadUiState) -> CUSPerfilSeguridadUiState) -> Unit, onGuardar: () -> Unit) {
    TresColumnas(
        primera = {
            SeccionPerfil("Cambiar contraseña", Icono.Candado, 830) {
                Input(state.actual, { v -> onCambio { it.copy(actual = v) } }, "Contraseña actual *", isPassword = true)
                Input(state.nueva, { v -> onCambio { it.copy(nueva = v) } }, "Nueva contraseña *", isPassword = true)
                Input(state.repetir, { v -> onCambio { it.copy(repetir = v) } }, "Confirmar contraseña *", isPassword = true)
                Button("Actualizar contraseña", onGuardar)
            }
        },
        segunda = {
            SeccionPerfil("Debe cumplir", Icono.Check, 835) {
                val cumplidas = listOf(state.nueva.length >= 8, state.nueva.any(Char::isUpperCase), state.nueva.any(Char::isLowerCase), state.nueva.any(Char::isDigit), state.nueva.any { !it.isLetterOrDigit() && !it.isWhitespace() }, state.nueva.isNotEmpty() && state.nueva == state.repetir).count { it }
                BarraAvance(cumplidas / 6f, color = if (cumplidas == 6) lapiz.verde else lapiz.naranja)
                ReglasClave(state.nueva, state.repetir)
            }
        },
        tercera = {
            SeccionPerfil("Recomendaciones", Icono.Info, 833) {
                Puntos(listOf("No compartas tu contraseña con otras personas.", "No uses la misma en otros servicios.", "Cámbiala si ves un acceso que no reconoces."))
            }
        }
    )
}

@Composable
fun SeguridadDosPasos(state: CUSPerfilSeguridadUiState, onCompletar: () -> Unit) {
    TresColumnas(
        primera = {
            SeccionPerfil("Verificación en dos pasos", Icono.Escudo, 834) {
                BotonSostenido(
                    texto = if (state.dosFactores) "Desactivar la verificación" else "Activar la verificación",
                    icono = if (state.dosFactores) Icono.Candado else Icono.Escudo,
                    color = if (state.dosFactores) lapiz.rojo else lapiz.verde,
                    onCompletar = onCompletar
                )
            }
        },
        segunda = {
            SeccionPerfil("Estado", Icono.Info, 836) {
                Etiqueta(if (state.dosFactores) "Activada" else "Desactivada", if (state.dosFactores) lapiz.verde else lapiz.naranja)
                Texto("Además de tu contraseña, se pide un código que llega a tu correo.", color = lapiz.suave)
            }
        },
        tercera = {
            SeccionPerfil("Cómo funciona", Icono.Regla, 837) {
                Puntos(listOf("Escribes tu usuario y tu contraseña.", "Eliges dónde recibir el código.", "Lo escribes y entras."))
            }
        }
    )
}

@Composable
fun SeguridadHuella(state: CUSPerfilSeguridadUiState, onHuella: (Boolean) -> Unit) {
    TresColumnas(
        primera = {
            SeccionPerfil("Acceso con huella", Icono.Huella, 831) {
                IconoLapiz(Icono.Huella, Modifier.align(Alignment.CenterHorizontally), color = if (state.huella) lapiz.verde else lapiz.tenue, tamano = 140.dp)
                Ajuste("Entrar con huella", "Usa la huella de este equipo.", state.huella, onHuella)
            }
        },
        segunda = {
            SeccionPerfil("Accesos con huella", Icono.Reloj, 838) {
                state.accesos.filter { it.metodo == "Huella" }.forEach { a ->
                    Fila(a.equipo, "${a.lugar} · ${a.cuando}", Icono.Huella, semilla = a.cuando.hashCode(), color = if (a.permitido) lapiz.verde else lapiz.rojo)
                }
            }
        },
        tercera = {
            SeccionPerfil("Cómo funciona", Icono.Regla, 839) {
                Puntos(listOf("La huella se queda en tu equipo; la app no la guarda.", "Puedes entrar sin escribir la contraseña.", "Si no la reconoce, usa tu contraseña."))
            }
        }
    )
}

@Composable
fun SeguridadDispositivos(state: CUSPerfilSeguridadUiState, onCerrar: (SesionAbierta) -> Unit, onCerrarOtras: () -> Unit) {
    Rejilla(state.sesiones, 320.dp) { s ->
        val color = if (s.actual) lapiz.verde else lapiz.grafito
        Tarjeta(semilla = s.nombre.hashCode(), color = color) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconoLapiz(if (s.computadora) Icono.Computadora else Icono.Dispositivo, color = color, tamano = 62.dp)
                Titulo(s.nombre, tamano = 18, alineacion = TextAlign.Center)
                Texto(s.detalle, tamano = 14, color = lapiz.suave, alineacion = TextAlign.Center)
                if (s.actual) Etiqueta("Este es tu equipo", lapiz.verde, Icono.Check)
                else Button("Cerrar sesión", { onCerrar(s) }, peligro = true, principal = false)
            }
        }
    }
    if (state.sesiones.size > 1) Button("Cerrar las demás sesiones", onCerrarOtras, peligro = true, principal = false, icono = Icono.Salir)
}

@Composable
private fun Puntos(textos: List<String>) {
    textos.forEach {
        Row {
            IconoLapiz(Icono.Check, color = lapiz.verde, tamano = 16.dp)
            Spacer(Modifier.width(8.dp))
            Texto(it, tamano = 14)
        }
    }
}
