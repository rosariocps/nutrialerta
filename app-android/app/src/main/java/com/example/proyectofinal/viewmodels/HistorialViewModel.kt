package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.ConsumoRegistro
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ViewModel para HistorialActivity: ahora carga los consumos desde MySQL via backend
class HistorialViewModel : ViewModel() {

    private val TAG = "HistorialVM"

    private val _consumos = MutableLiveData<List<ConsumoRegistro>>()
    val consumos: LiveData<List<ConsumoRegistro>> = _consumos

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun cargarHistorial() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        _cargando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.listarConsumos(user.uid)
                _cargando.value = false

                val lista = response.consumos.orEmpty().map { backend ->
                    ConsumoRegistro(
                        codigo = backend.codigo_barras ?: "",
                        nombre = backend.nombre_producto ?: "",
                        marca = backend.marca ?: "",
                        imagenUrl = backend.imagen_url ?: "",
                        nutriscoreGrade = "",
                        ingredientesText = "",
                        kcal100g = backend.calorias_100g?.toDoubleOrNull(),
                        azucar100g = backend.azucar_100g?.toDoubleOrNull(),
                        sal100g = backend.sodio_100g?.toDoubleOrNull(),
                        grasa100g = backend.grasa_sat_100g?.toDoubleOrNull(),
                        proteinas100g = null,
                        veredictoColor = backend.veredicto_color ?: "",
                        timestamp = parseTimestamp(backend.fecha_consulta)
                    )
                }
                _consumos.value = lista
            } catch (e: Exception) {
                Log.e(TAG, "Error listando consumos: ${e.message}")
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
