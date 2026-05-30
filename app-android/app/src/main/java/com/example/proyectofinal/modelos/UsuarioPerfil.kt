package com.example.proyectofinal.modelos

data class UsuarioPerfil(
    val uid: String = "",
    val email: String = "",
    val nombre: String = "",
    val fechaNacimiento: String = "",
    val sexo: String = "",
    val pesoKg: Double? = null,
    val alturaCm: Int? = null,
    val condiciones: List<String> = emptyList(),
    val otrasCondiciones: String = "",
    val alergias: List<String> = emptyList(),
    val otrasAlergias: String = "",
    val dieta: String = "",
    val preferencias: List<String> = emptyList(),
    val fechaCreacion: Long = 0L
)