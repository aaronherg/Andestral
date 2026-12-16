package com.gooservis.andestral.librery



data class Filtro(
    val busqueda: String = "",
    val desde: String = "",
    val hasta: String = "",
    val personas: Set<Int> = emptySet(),
    val opciones: Set<String> = emptySet()
) {
    fun texto(vararg campos: String) = busqueda.isBlank() || campos.any { it.contains(busqueda.trim(), true) }
    fun persona(vararg ids: Int) = personas.isEmpty() || ids.any { it in personas }
    fun persona(ids: List<Int>) = personas.isEmpty() || ids.any { it in personas }
    fun elige(grupo: List<String>, valor: String): Boolean {
        val elegidas = grupo.filter { it in opciones }
        return elegidas.isEmpty() || valor in elegidas
    }
}
