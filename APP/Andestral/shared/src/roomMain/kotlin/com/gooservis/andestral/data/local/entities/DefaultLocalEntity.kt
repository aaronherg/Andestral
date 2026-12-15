package com.gooservis.andestral.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Default")
data class DefaultLocalEntity(
    @PrimaryKey
    val defaultId: Int,
    val nombre: String,
    val valor: String
)
