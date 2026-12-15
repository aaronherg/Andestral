package com.gooservis.andestral.data.remote.dto.andestral

import kotlinx.serialization.Serializable

@Serializable
data class DefaultDto(
    val nombre: String = "",
    val valor: String = ""
)
