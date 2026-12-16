package com.gooservis.andestral.presentation.screens.customer.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun PortadaPerfil(state: CUSPerfilUiState) {
    val u = state.usuario
    Column(
        Modifier.fillMaxWidth().boceto(color = lapiz.azul, radio = 28.dp, relleno = lapiz.hoja, rayado = lapiz.azul.copy(alpha = 0.09f), grosor = 2.2.dp, semilla = 819, dibujar = true).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                AnilloProgreso(state.porcentaje / 100f, tamano = 122.dp, color = colorAvance(state.porcentaje / 100f), texto = "")
                Avatar(u.completo, false, tamano = 80.dp)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Titulo(u.completo.ifBlank { "Usuario" }, tamano = 28)
                Texto("${u.correo} · Líder de ${u.empresa}", color = lapiz.suave)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta("Activo", lapiz.verde, Icono.Check)
                    if (u.dosFactores) Etiqueta("Dos pasos", lapiz.azul, Icono.Escudo)
                    if (u.huella) Etiqueta("Huella", lapiz.naranja, Icono.Huella)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("${state.proyectos}" to "Proyectos", "${state.agentes}" to "Agentes", u.miembroDesde to "Miembro desde", "${state.porcentaje}%" to "Perfil completo").forEach { (valor, nombre) ->
                Column(Modifier.weight(1f).boceto(color = lapiz.tenue, radio = 16.dp, relleno = lapiz.papel, semilla = nombre.hashCode()).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Titulo(valor, tamano = 19, alineacion = TextAlign.Center)
                    Texto(nombre, tamano = 12, color = lapiz.suave, alineacion = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun SeccionPerfil(titulo: String, icono: Icono, semilla: Int, contenido: @Composable ColumnScope.() -> Unit) {
    Tarjeta(semilla = semilla) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoLapiz(icono, color = lapiz.azul, tamano = 24.dp)
            Spacer(Modifier.width(10.dp))
            Titulo(titulo, tamano = 18)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
    }
}

@Composable
fun DatoCuenta(nombre: String, valor: String) {
    Row(Modifier.fillMaxWidth()) {
        Texto(nombre, Modifier.weight(1f), color = lapiz.suave)
        Titulo(valor, tamano = 14)
    }
}
