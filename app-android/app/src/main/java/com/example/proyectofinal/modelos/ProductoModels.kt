package com.example.proyectofinal.modelos

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ProductoDetailResponse(
    val code: String?,
    val product: Producto?,
    val status: Int?,
    @SerializedName("status_verbose") val statusVerbose: String?
)

data class ProductoSearchResponse(
    val count: Int?,
    val page: Int?,
    @SerializedName("page_count") val pageCount: Int?,
    @SerializedName("page_size") val pageSize: Int?,
    val products: List<Producto>?
)

data class Producto(
    val code: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    val brands: String? = null,
    val categories: String? = null,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("image_front_url") val imageFrontUrl: String? = null,
    @SerializedName("ingredients_text") val ingredientsText: String? = null,
    val nutriments: Nutrimentos? = null
) : Serializable

data class Nutrimentos(
    @SerializedName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerializedName("sugars_100g") val sugars100g: Double? = null,
    @SerializedName("salt_100g") val salt100g: Double? = null,
    @SerializedName("fat_100g") val fat100g: Double? = null,
    @SerializedName("proteins_100g") val proteins100g: Double? = null
) : Serializable