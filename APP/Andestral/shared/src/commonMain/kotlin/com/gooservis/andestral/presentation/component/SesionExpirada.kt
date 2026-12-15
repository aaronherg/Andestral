package com.gooservis.andestral.presentation.component

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object SesionExpirada {
    private val _eventos = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val eventos = _eventos.asSharedFlow()

    fun emitir() {
        _eventos.tryEmit(Unit)
    }
}
