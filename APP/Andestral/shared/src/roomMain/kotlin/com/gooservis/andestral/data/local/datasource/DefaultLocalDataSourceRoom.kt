package com.gooservis.andestral.data.local.datasource

import com.gooservis.andestral.data.local.dao.DefaultLocalDao
import com.gooservis.andestral.data.local.entities.DefaultLocalEntity
import com.gooservis.andestral.data.local.model.DefaultLocalModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultLocalDataSourceRoom(
    private val dao: DefaultLocalDao
) : DefaultLocalDataSource {

    override suspend fun save(registro: DefaultLocalModel) { dao.save(registro.toEntity()) }
    override suspend fun getDefault(): DefaultLocalModel? = dao.getDefault()?.toModel()
    override fun observeDefault(): Flow<DefaultLocalModel?> = dao.observeDefault().map { it?.toModel() }
    override suspend fun updateValor(valor: String) { dao.updateValor(valor) }

    private fun DefaultLocalEntity.toModel(): DefaultLocalModel = DefaultLocalModel(
        defaultId = defaultId,
        nombre = nombre,
        valor = valor
    )

    private fun DefaultLocalModel.toEntity(): DefaultLocalEntity = DefaultLocalEntity(
        defaultId = defaultId,
        nombre = nombre,
        valor = valor
    )
}
