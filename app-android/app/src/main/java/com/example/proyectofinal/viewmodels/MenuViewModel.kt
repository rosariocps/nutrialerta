package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.ConsumoRegistro
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ViewModel para MenuActivity: mantiene el estado de la pantalla de menu
// Ahora consume perfil y consumos desde el backend MySQL
class MenuViewModel : ViewModel() {

    private val TAG = "MenuViewModel"

    data class ObjetivosDelDia(
        val totalAzucar: Double,
        val totalSodio: Double,
        val totalCalorias: Double,
        val porcentajeAzucar: Int,
        val porcentajeSodio: Int,
        val porcentajeCalorias: Int,
        val mensajeEstado: String
    )

    private val _nombreUsuario = MutableLiveData<String>()
    val nombreUsuario: LiveData<String> = _nombreUsuario

    private val _ucsmDisponible = MutableLiveData<Boolean>()
    val ucsmDisponible: LiveData<Boolean> = _ucsmDisponible

    private val _objetivosHoy = MutableLiveData<ObjetivosDelDia>()
    val objetivosHoy: LiveData<ObjetivosDelDia> = _objetivosHoy

    fun cargarNombreUsuario(uid: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(uid)
                val nombre = response.perfil?.nombre
                if (!nombre.isNullOrBlank()) {
                    _nombreUsuario.value = nombre
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error cargando nombre: ${e.message}")
            }
        }
    }

    fun verificarAccesoUcsm() {
        viewModelScope.launch {
            try {
                RetrofitClient.nutriBackendApi.obtenerConsejoDelDia()
                _ucsmDisponible.value = true
                Log.d(TAG, "Backend accesible")
            } catch (e: Exception) {
                _ucsmDisponible.value = false
                Log.d(TAG, "Backend no accesible: ${e.message}")
            }
        }
    }

    fun cargarObjetivosDelDia(uid: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.listarConsumos(uid, limit = 100)
                val consumosHoy = response.consumos.orEmpty().mapNotNull { backend ->
                    val ts = parseTimestamp(backend.fecha_consulta)
                    if (esDeHoy(ts)) {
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
                            timestamp = ts
                        )
                    } else null
                }
                _objetivosHoy.value = calcularObjetivos(consumosHoy)
            } catch (e: Exception) {
                Log.w(TAG, "Error cargando consumos: ${e.message}")
                _objetivosHoy.value = calcularObjetivos(emptyList())
            }
        }
    }

    private fun calcularObjetivos(consumos: List<ConsumoRegistro>): ObjetivosDelDia {
        val metaAzucar = 25.0
        val metaSodio = 5.0
        val metaCalorias = 2000.0

        val totalAzucar = consumos.mapNotNull { it.azucar100g }.sum()
        val totalSodio = consumos.mapNotNull { it.sal100g }.sum()
        val totalCalorias = consumos.mapNotNull { it.kcal100g }.sum()

        val mensaje = when {
            consumos.isEmpty() -> "Aún no has registrado consumos hoy"
            totalAzucar > metaAzucar || totalSodio > metaSodio -> "Has superado algún límite recomendado"
            totalAzucar > metaAzucar * 0.8 || totalSodio > metaSodio * 0.8 -> "Cuidado, te estás acercando a los límites"
            else -> "Vas dentro de los límites recomendados"
        }

        return ObjetivosDelDia(
            totalAzucar = totalAzucar,
            totalSodio = totalSodio,
            totalCalorias = totalCalorias,
            porcentajeAzucar = calcularPorcentaje(totalAzucar, metaAzucar),
            porcentajeSodio = calcularPorcentaje(totalSodio, metaSodio),
            porcentajeCalorias = calcularPorcentaje(totalCalorias, metaCalorias),
            mensajeEstado = mensaje
        )
    }

    private fun calcularPorcentaje(valor: Double, meta: Double): Int {
        if (meta <= 0) return 0
        return ((valor / meta * 100).toInt()).coerceIn(0, 100)
    }

    private fun esDeHoy(ts: Long): Boolean {
        val hoy = Calendar.getInstance()
        val cal = Calendar.getInstance().apply { time = Date(ts) }
        return hoy.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            hoy.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun parseTimestamp(fecha: String?): Long {
        if (fecha.isNullOrBlank()) return System.currentTimeMillis()
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                .apply { timeZone = TimeZone.getTimeZone("UTC") }
                .parse(fecha)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
