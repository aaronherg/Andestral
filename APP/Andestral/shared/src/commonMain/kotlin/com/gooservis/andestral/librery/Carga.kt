package com.gooservis.andestral.librery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.presentation.component.mostrarCargaGlobal
import com.gooservis.andestral.presentation.component.ocultarCargaGlobal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

fun ViewModel.cargaInicial(): StateFlow<Boolean> {
    val cargando = MutableStateFlow(true)
    viewModelScope.launch {
        delay(550)
        cargando.value = false
    }
    return cargando
}

fun ViewModel.accion(mensaje: String, bloque: suspend () -> Unit) {
    viewModelScope.launch {
        mostrarCargaGlobal(mensaje)
        try {
            delay(200)
            bloque()
        } finally {
            ocultarCargaGlobal()
        }
    }
}

fun <T> ViewModel.estado(flujo: Flow<T>, inicial: T): StateFlow<T> = flujo.stateIn(viewModelScope, SharingStarted.Eagerly, inicial)
