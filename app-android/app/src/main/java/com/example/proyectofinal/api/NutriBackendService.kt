package com.example.proyectofinal.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NutriBackendService {

    // =====================================================================
    // Consejos y sugerencias (endpoints publicos)
    // =====================================================================

    @GET("api/consejo-del-dia")
    suspend fun obtenerConsejoDelDia(): ConsejoDia

    @GET("api/consejos")
    suspend fun obtenerTodosLosConsejos(): TodosConsejosResponse

    @POST("api/veredicto")
    suspend fun registrarVeredicto(@Body req: VeredictoRequest): VeredictoResponse

    @POST("api/scan")
    suspend fun registrarScan(@Body req: ScanRequest): ScanResponse

    @POST("api/sugerencia")
    suspend fun enviarSugerencia(@Body req: SugerenciaRequest): SugerenciaResponse

    // =====================================================================
    // Perfil de usuario (MySQL)
    // =====================================================================

    @POST("api/perfil")
    suspend fun guardarPerfil(@Body req: PerfilRequest): PerfilGuardadoResponse

    @GET("api/perfil/{uid}")
    suspend fun obtenerPerfil(@Path("uid") uid: String): PerfilObtenidoResponse

    @PUT("api/perfil/{uid}")
    suspend fun actualizarPerfil(
        @Path("uid") uid: String,
        @Body req: PerfilRequest
    ): SimpleOkResponse

    // =====================================================================
    // Favoritos (MySQL)
    // =====================================================================

    @GET("api/favoritos/{uid}")
    suspend fun listarFavoritos(@Path("uid") uid: String): FavoritosListResponse

    @POST("api/favoritos/{uid}")
    suspend fun agregarFavorito(
        @Path("uid") uid: String,
        @Body req: FavoritoRequest
    ): SimpleOkResponse

    @DELETE("api/favoritos/{uid}/{codigo}")
    suspend fun eliminarFavorito(
        @Path("uid") uid: String,
        @Path("codigo") codigo: String
    ): SimpleOkResponse

    @GET("api/favoritos/{uid}/{codigo}")
    suspend fun verificarFavorito(
        @Path("uid") uid: String,
        @Path("codigo") codigo: String
    ): FavoritoCheckResponse

    // =====================================================================
    // Consumos / historial (MySQL)
    // =====================================================================

    @GET("api/consumos/{uid}")
    suspend fun listarConsumos(
        @Path("uid") uid: String,
        @Query("limit") limit: Int = 200,
        @Query("offset") offset: Int = 0
    ): ConsumosListResponse

    @POST("api/consumos/{uid}")
    suspend fun registrarConsumo(
        @Path("uid") uid: String,
        @Body req: ConsumoRequest
    ): ConsumoRegistradoResponse
}

// =====================================================================
// DATA CLASSES para consejos
// =====================================================================

data class TodosConsejosResponse(
    val total: Int?,
    val consejos: List<ConsejoDia>?
)

data class ConsejoDia(
    val categoria: String?,
    val titulo: String?,
    val consejo: String?,
    val fuente: String?
)

data class VeredictoRequest(
    val color: String,
    val producto: String?,
    val categoria: String?
)

data class VeredictoResponse(
    val ok: Boolean?,
    val mensaje: String?
)

data class ScanRequest(
    val codigo: String?,
    val nombre: String?
)

data class ScanResponse(
    val ok: Boolean?,
    val mensaje: String?
)

data class SugerenciaRequest(
    val mensaje: String,
    val usuario: String?,
    val correo: String?
)

data class SugerenciaResponse(
    val ok: Boolean?,
    val mensaje: String?
)

// =====================================================================
// DATA CLASSES para respuestas genericas
// =====================================================================

data class SimpleOkResponse(
    val ok: Boolean?,
    val mensaje: String?,
    val error: String?
)

// =====================================================================
// DATA CLASSES para perfil (mapeo snake_case <-> camelCase con GSON)
// =====================================================================

data class PerfilRequest(
    val firebase_uid: String,
    val nombre: String,
    val email: String,
    val fecha_nacimiento: String?,
    val sexo: String?,
    val peso_kg: Double?,
    val altura_cm: Int?,
    val dieta: String?,
    val condiciones: List<String>,
    val alergias: List<String>,
    val preferencias: List<String>
)

data class PerfilGuardadoResponse(
    val ok: Boolean?,
    val usuario_id: Int?,
    val mensaje: String?,
    val error: String?
)

data class PerfilObtenidoResponse(
    val ok: Boolean?,
    val perfil: PerfilBackend?,
    val error: String?
)

data class PerfilBackend(
    val id: Int?,
    val firebase_uid: String?,
    val nombre: String?,
    val email: String?,
    val fecha_nacimiento: String?,
    val sexo: String?,
    val peso_kg: String?,       // MySQL devuelve DECIMAL como string en JSON
    val altura_cm: Int?,
    val dieta: String?,
    val fecha_registro: String?,
    val condiciones: List<String>?,
    val alergias: List<String>?,
    val preferencias: List<String>?
)

// =====================================================================
// DATA CLASSES para favoritos
// =====================================================================

data class FavoritoRequest(
    val codigo_barras: String,
    val nombre_producto: String?,
    val marca: String?,
    val imagen_url: String?,
    val nutriscore: String?
)

data class FavoritosListResponse(
    val ok: Boolean?,
    val total: Int?,
    val favoritos: List<FavoritoBackend>?,
    val error: String?
)

data class FavoritoBackend(
    val id: Int?,
    val codigo_barras: String?,
    val nombre_producto: String?,
    val marca: String?,
    val imagen_url: String?,
    val nutriscore: String?,
    val fecha_agregado: String?
)

data class FavoritoCheckResponse(
    val ok: Boolean?,
    val esFavorito: Boolean?
)

// =====================================================================
// DATA CLASSES para consumos
// =====================================================================

data class ConsumoRequest(
    val codigo_barras: String?,
    val nombre_producto: String?,
    val marca: String?,
    val imagen_url: String?,
    val azucar_100g: Double?,
    val sodio_100g: Double?,
    val grasa_sat_100g: Double?,
    val calorias_100g: Double?,
    val veredicto_color: String?,
    val fecha_consulta: String?
)

data class ConsumoRegistradoResponse(
    val ok: Boolean?,
    val consumo_id: Int?,
    val mensaje: String?,
    val error: String?
)

data class ConsumosListResponse(
    val ok: Boolean?,
    val total: Int?,
    val consumos: List<ConsumoBackend>?,
    val error: String?
)

data class ConsumoBackend(
    val id: Int?,
    val codigo_barras: String?,
    val nombre_producto: String?,
    val marca: String?,
    val imagen_url: String?,
    val azucar_100g: String?,
    val sodio_100g: String?,
    val grasa_sat_100g: String?,
    val calorias_100g: String?,
    val veredicto_color: String?,
    val fecha_consulta: String?
)
