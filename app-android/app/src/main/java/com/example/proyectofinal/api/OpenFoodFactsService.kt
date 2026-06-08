package com.example.proyectofinal.api

import com.example.proyectofinal.modelos.ProductoDetailResponse
import com.example.proyectofinal.modelos.ProductoSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsService {

    @GET("api/v2/product/{barcode}.json")
    suspend fun getByBarcode(
        @Path("barcode") barcode: String
    ): ProductoDetailResponse

    @GET("cgi/search.pl?search_simple=1&json=1")
    suspend fun searchByName(
        @Query("search_terms") query: String,
        @Query("page_size") pageSize: Int = 20
    ): ProductoSearchResponse
}