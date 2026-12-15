package com.gooservis.andestral.data.local.datasource

import com.gooservis.andestral.data.local.model.DefaultLocalModel
import kotlinx.coroutines.flow.Flow

interface DefaultLocalDataSource {

    suspend fun save(registro: DefaultLocalModel)
    suspend fun getDefault(): DefaultLocalModel?
    fun observeDefault(): Flow<DefaultLocalModel?>
    suspend fun updateValor(valor: String)
}
