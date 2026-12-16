package com.gooservis.andestral.data.repository.customer.reuniones



data class Acuerdo(val texto: String, val responsableId: Int)

data class Reunion(
    val id: Int,
    val titulo: String,
    val dia: String,
    val hora: String,
    val participantes: List<Int>,
    val temas: List<String>,
    val pasada: Boolean = false,
    val acuerdos: List<Acuerdo> = emptyList()
)
