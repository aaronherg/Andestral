package com.gooservis.andestral.data.repository.general.default

import com.gooservis.andestral.data.local.datasource.DefaultLocalDataSource
import com.gooservis.andestral.data.local.model.DefaultLocalModel
import com.gooservis.andestral.data.remote.remotedatasource.andestral.AndestralSource
import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.librery.ResourceErrorType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class DefaultRepository(
    private val local: DefaultLocalDataSource,
    private val remote: AndestralSource
) {

    private suspend fun getOrCreateDefault(): DefaultLocalModel {
        val registro = local.getDefault()
        if (registro != null) return registro

        val inicial = DefaultLocalModel(
            defaultId = 1,
            nombre = "",
            valor = ""
        )

        local.save(inicial)
        return local.getDefault() ?: inicial
    }

    fun getDefault(): Flow<Resource<DefaultLocalModel>> = flow<Resource<DefaultLocalModel>> {
        getOrCreateDefault()
        emitAll(
            local.observeDefault()
                .filterNotNull()
                .map { Resource.Success(data = it) }
        )
    }.catch { error ->
        emit(
            Resource.Error<DefaultLocalModel>(
                message = error.message ?: "Error al obtener el registro local"
            )
        )
    }

    fun updateValor(valor: String): Flow<Resource<String>> = flow<Resource<String>> {
        getOrCreateDefault()
        local.updateValor(valor)
        emit(Resource.Success(data = "Valor actualizado"))
    }.catch { error ->
        emit(
            Resource.Error<String>(
                message = error.message ?: "Error al actualizar el valor"
            )
        )
    }

    fun servidorDisponible(): Flow<Resource<Boolean>> = flow<Resource<Boolean>> {
        emit(Resource.Success(data = remote.servidorDisponible()))
    }.catch { error ->
        emit(
            Resource.Error<Boolean>(
                message = error.message ?: "No fue posible conectar con el servidor",
                type = ResourceErrorType.CONNECTION
            )
        )
    }
}
