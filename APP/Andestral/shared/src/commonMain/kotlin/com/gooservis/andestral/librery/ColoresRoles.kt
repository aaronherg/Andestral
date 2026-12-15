package com.gooservis.andestral.librery

data class RolColorOption(
    val nombre: String,
    val hex: String
)

const val ROL_COLOR_POR_DEFECTO = "#8B5CF6"

val COLORES_ROLES = listOf(
    RolColorOption("Violeta", "#8B5CF6"),
    RolColorOption("Índigo", "#6366F1"),
    RolColorOption("Azul", "#3B82F6"),
    RolColorOption("Azul intenso", "#2563EB"),
    RolColorOption("Celeste", "#0EA5E9"),
    RolColorOption("Cian", "#06B6D4"),
    RolColorOption("Turquesa", "#14B8A6"),
    RolColorOption("Esmeralda", "#10B981"),
    RolColorOption("Verde", "#22C55E"),
    RolColorOption("Lima", "#84CC16"),
    RolColorOption("Amarillo", "#EAB308"),
    RolColorOption("Ámbar", "#F59E0B"),
    RolColorOption("Naranja", "#F97316"),
    RolColorOption("Coral", "#FB7185"),
    RolColorOption("Rojo", "#EF4444"),
    RolColorOption("Carmesí", "#DC2626"),
    RolColorOption("Rosa", "#EC4899"),
    RolColorOption("Fucsia", "#D946EF"),
    RolColorOption("Púrpura", "#A855F7"),
    RolColorOption("Lavanda", "#C084FC"),
    RolColorOption("Pizarra", "#64748B"),
    RolColorOption("Gris", "#6B7280"),
    RolColorOption("Zinc", "#71717A"),
    RolColorOption("Piedra", "#78716C")
)

fun normalizarRolColor(color: String?): String {
    val value = color?.trim()?.uppercase().orEmpty()
    return if (Regex("^#[0-9A-F]{6}$").matches(value)) value else ROL_COLOR_POR_DEFECTO
}
