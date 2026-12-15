package com.gooservis.andestral.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gooservis.andestral.data.local.entities.DefaultLocalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DefaultLocalDao {

    @Upsert
    suspend fun save(registro: DefaultLocalEntity)

    @Query("SELECT * FROM `Default` LIMIT 1")
    suspend fun getDefault(): DefaultLocalEntity?

    @Query("SELECT * FROM `Default` LIMIT 1")
    fun observeDefault(): Flow<DefaultLocalEntity?>

    @Query("UPDATE `Default` SET valor = :valor")
    suspend fun updateValor(valor: String)
}
