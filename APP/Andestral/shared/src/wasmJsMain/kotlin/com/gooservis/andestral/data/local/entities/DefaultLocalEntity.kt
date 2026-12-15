package com.gooservis.andestral.data.local.entities

import kotlinx.serialization.Serializable

@Serializable
data class DefaultLocalEntity(
    val defaultId: Int,
    val nombre: String,
    val valor: String
)
