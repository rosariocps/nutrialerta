package com.example.proyectofinal.modelos

data class ConsumoRegistro(
    val codigo: String = "",
    val nombre: String = "",
    val marca: String = "",
    val imagenUrl: String = "",
    val nutriscoreGrade: String = "",
    val ingredientesText: String = "",
    val kcal100g: Double? = null,
    val azucar100g: Double? = null,
    val sal100g: Double? = null,
    val grasa100g: Double? = null,
    val proteinas100g: Double? = null,
    val veredictoColor: String = "",
    val timestamp: Long = 0L
)