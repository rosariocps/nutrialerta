package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.FavoritoRegistro
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ViewModel para FavoritosActivity: ahora carga los favoritos desde MySQL via backend
class FavoritosViewModel : ViewModel() {

    private val TAG = "FavoritosVM"

    private val _favoritos = MutableLiveData<List<FavoritoRegistro>>()
    val favoritos: LiveData<List<FavoritoRegistro>> = _favoritos

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun cargarFavoritos() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        _cargando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.listarFavoritos(user.uid)
                _cargando.value = false

                val lista = response.favoritos.orEmpty().map { backend ->
                    FavoritoRegistro(
                        codigo = backend.codigo_barras ?: "",
                        nombre = backend.nombre_producto ?: "",
                        marca = backend.marca ?: "",
                        imagenUrl = backend.imagen_url ?: "",
                        nutriscoreGrade = backend.nutriscore ?: "",
                        ingredientesText = "",
                        kcal100g = null,
                        azucar100g = null,
                        sal100g = null,
                        grasa100g = null,
                        proteinas100g = null,
                        timestamp = parseTimestamp(backend.fecha_agregado)
                    )
                }
                _favoritos.value = lista
            } catch (e: Exception) {
                Log.e(TAG, "Error listando favoritos: ${e.message}")
                _cargando.value = false
                _error.value = e.message ?: "Error de conexion"
            }
        }
    }

    private fun parseTimestamp(fecha: String?): Long {
        if (fecha.isNullOrBlank()) return System.currentTimeMillis()
        return try {
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
                .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                .parse(fecha)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
