package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.ConsumoRegistro
import com.example.proyectofinal.modelos.UsuarioPerfil
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ViewModel para EstadisticasActivity.
// Ahora carga perfil y consumos desde el backend MySQL.
// Calcula todos los agregados semanales que se muestran en pantalla.
class EstadisticasViewModel : ViewModel() {

    private val TAG = "EstadisticasVM"

    enum class MetricaPrincipal { AZUCAR, SODIO, GRASA, CALORIAS }

    data class EstadisticasEstado(
        val perfil: UsuarioPerfil,
        val metrica: MetricaPrincipal,
        val consumos: List<ConsumoRegistro>,
        val enfoqueTitulo: String,
        val enfoqueSubtitulo: String,
        val totalPrincipal: String,
        val metaPrincipal: String,
        val valoresPrincipalPorDia: FloatArray,
        val diasLabels: List<String>,
        val totalAzucar: Double,
        val totalSodio: Double,
        val totalGrasa: Double,
        val totalKcal: Double,
        val verdesPorDia: FloatArray,
        val amarillosPorDia: FloatArray,
        val rojosPorDia: FloatArray,
        val topProducto: Pair<String, Int>?,
        val mejorDia: Pair<String, Int>?,
        val diasSaludables: Int
    )

    private val _estado = MutableLiveData<EstadisticasEstado?>()
    val estado: LiveData<EstadisticasEstado?> = _estado

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private val _vacio = MutableLiveData<Boolean>()
    val vacio: LiveData<Boolean> = _vacio

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun cargar(uid: String) {
        _cargando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                // 1. Cargar perfil desde MySQL
                val perfilResp = RetrofitClient.nutriBackendApi.obtenerPerfil(uid)
                val perfil = perfilResp.perfil?.let { backend ->
                    UsuarioPerfil(
                        uid = backend.firebase_uid ?: uid,
                        email = backend.email ?: "",
                        nombre = backend.nombre ?: "",
                        fechaNacimiento = backend.fecha_nacimiento?.substringBefore("T") ?: "",
                        sexo = backend.sexo ?: "",
                        pesoKg = backend.peso_kg?.toDoubleOrNull(),
                        alturaCm = backend.altura_cm,
                        condiciones = backend.condiciones.orEmpty(),
                        otrasCondiciones = "",
                        alergias = backend.alergias.orEmpty(),
                        otrasAlergias = "",
                        dieta = backend.dieta ?: "",
                        preferencias = backend.preferencias.orEmpty(),
                        fechaCreacion = 0L
                    )
                } ?: UsuarioPerfil()

                // 2. Cargar consumos desde MySQL
                val consumosResp = RetrofitClient.nutriBackendApi.listarConsumos(uid, limit = 300)
                val lista = consumosResp.consumos.orEmpty().map { backend ->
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

                _cargando.value = false
                if (lista.isEmpty()) {
                    _vacio.value = true
                    _estado.value = null
                } else {
                    _vacio.value = false
                    _estado.value = calcularEstado(perfil, lista)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando estadisticas: ${e.message}")
                _cargando.value = false
                _error.value = e.message ?: "Error de conexion"
            }
        }
    }

    private fun calcularEstado(perfil: UsuarioPerfil, consumos: List<ConsumoRegistro>): EstadisticasEstado {
        val metrica = determinarMetricaPrincipal(perfil)
        val ultimos7 = filtrarUltimos7Dias(consumos)

        val totalAzucar = ultimos7.mapNotNull { it.azucar100g }.sum()
        val totalSodio = ultimos7.mapNotNull { it.sal100g }.sum()
        val totalGrasa = ultimos7.mapNotNull { it.grasa100g }.sum()
        val totalKcal = ultimos7.mapNotNull { it.kcal100g }.sum()

        val (enfoqueTitulo, enfoqueSubtitulo) = enfoquePorMetrica(perfil, metrica)
        val (totalPrincipal, metaPrincipal) = totalMetaPorMetrica(metrica, totalAzucar, totalSodio, totalGrasa, totalKcal)
        val (valoresPrincipal, diasLabels) = valoresPorDia(consumos, metrica)
        val (verdes, amarillos, rojos) = veredictosPorDia(consumos)
        val topProducto = topProducto(consumos)
        val mejorDia = mejorDia(consumos)
        val diasSaludables = consumos
            .filter { it.veredictoColor == "VERDE" }
            .map { fechaDia(it.timestamp) }
            .distinct()
            .size

        return EstadisticasEstado(
            perfil = perfil,
            metrica = metrica,
            consumos = ultimos7,
            enfoqueTitulo = enfoqueTitulo,
            enfoqueSubtitulo = enfoqueSubtitulo,
            totalPrincipal = totalPrincipal,
            metaPrincipal = metaPrincipal,
            valoresPrincipalPorDia = valoresPrincipal,
            diasLabels = diasLabels,
            totalAzucar = totalAzucar,
            totalSodio = totalSodio,
            totalGrasa = totalGrasa,
            totalKcal = totalKcal,
            verdesPorDia = verdes,
            amarillosPorDia = amarillos,
            rojosPorDia = rojos,
            topProducto = topProducto,
            mejorDia = mejorDia,
            diasSaludables = diasSaludables
        )
    }

    private fun determinarMetricaPrincipal(perfil: UsuarioPerfil): MetricaPrincipal {
        val cond = perfil.condiciones
        val pref = perfil.preferencias
        return when {
            cond.any { it.contains("diabetes") } -> MetricaPrincipal.AZUCAR
            cond.contains("hipertension") || cond.contains("cardiovascular") -> MetricaPrincipal.SODIO
            cond.contains("colesterol_alto") || cond.contains("colesterol") -> MetricaPrincipal.GRASA
            pref.contains("bajo_azucar") -> MetricaPrincipal.AZUCAR
            pref.contains("bajo_sodio") -> MetricaPrincipal.SODIO
            pref.contains("bajo_grasa") -> MetricaPrincipal.GRASA
            else -> MetricaPrincipal.CALORIAS
        }
    }

    private fun enfoquePorMetrica(perfil: UsuarioPerfil, metrica: MetricaPrincipal): Pair<String, String> {
        return when (metrica) {
            MetricaPrincipal.AZUCAR -> {
                val motivo = when {
                    perfil.condiciones.any { it.contains("diabetes") } -> "Por tu diabetes"
                    perfil.preferencias.contains("bajo_azucar") -> "Por tu preferencia de bajo azúcar"
                    else -> "Recomendado para tu perfil"
                }
                "Control de azúcar" to motivo
            }
            MetricaPrincipal.SODIO -> {
                val motivo = when {
                    perfil.condiciones.contains("hipertension") -> "Por tu hipertensión"
                    perfil.condiciones.contains("cardiovascular") -> "Por tu condición cardiovascular"
                    perfil.preferencias.contains("bajo_sodio") -> "Por tu preferencia de bajo sodio"
                    else -> "Recomendado para tu perfil"
                }
                "Control de sodio" to motivo
            }
            MetricaPrincipal.GRASA -> {
                val motivo = when {
                    perfil.condiciones.contains("colesterol_alto") ||
                        perfil.condiciones.contains("colesterol") -> "Por tu colesterol alto"
                    perfil.preferencias.contains("bajo_grasa") -> "Por tu preferencia de bajo en grasa"
                    else -> "Recomendado para tu perfil"
                }
                "Control de grasas" to motivo
            }
            MetricaPrincipal.CALORIAS -> {
                "Balance calórico general" to "Sin condiciones específicas registradas"
            }
        }
    }

    private fun totalMetaPorMetrica(
        metrica: MetricaPrincipal,
        totalAzucar: Double, totalSodio: Double, totalGrasa: Double, totalKcal: Double
    ): Pair<String, String> = when (metrica) {
        MetricaPrincipal.AZUCAR -> "%.1f g".format(totalAzucar) to "Menos de 175 g / semana"
        MetricaPrincipal.SODIO -> "%.2f g".format(totalSodio) to "Menos de 35 g / semana"
        MetricaPrincipal.GRASA -> "%.1f g".format(totalGrasa) to "Menos de 420 g / semana"
        MetricaPrincipal.CALORIAS -> "${totalKcal.toInt()} kcal" to "Alrededor de 14,000 kcal / semana"
    }

    private fun valoresPorDia(consumos: List<ConsumoRegistro>, metrica: MetricaPrincipal): Pair<FloatArray, List<String>> {
        val hoy = Calendar.getInstance()
        val diasLabels = mutableListOf<String>()
        val valoresPorDia = FloatArray(7)
        val fmtDia = SimpleDateFormat("EEE d", Locale("es", "ES"))

        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_MONTH, -i)
            diasLabels.add(fmtDia.format(cal.time))
        }

        consumos.forEach { c ->
            val cal = Calendar.getInstance().apply { time = Date(c.timestamp) }
            val diff = diasEntre(cal, hoy)
            if (diff in 0..6) {
                val idx = 6 - diff
                val valor = when (metrica) {
                    MetricaPrincipal.AZUCAR -> c.azucar100g?.toFloat()
                    MetricaPrincipal.SODIO -> c.sal100g?.toFloat()
                    MetricaPrincipal.GRASA -> c.grasa100g?.toFloat()
                    MetricaPrincipal.CALORIAS -> c.kcal100g?.toFloat()
                } ?: 0f
                valoresPorDia[idx] += valor
            }
        }
        return valoresPorDia to diasLabels
    }

    private fun veredictosPorDia(consumos: List<ConsumoRegistro>): Triple<FloatArray, FloatArray, FloatArray> {
        val hoy = Calendar.getInstance()
        val verdes = FloatArray(7)
        val amarillos = FloatArray(7)
        val rojos = FloatArray(7)

        consumos.forEach { c ->
            val cal = Calendar.getInstance().apply { time = Date(c.timestamp) }
            val diff = diasEntre(cal, hoy)
            if (diff in 0..6) {
                val idx = 6 - diff
                when (c.veredictoColor) {
                    "VERDE" -> verdes[idx] += 1f
                    "AMARILLO" -> amarillos[idx] += 1f
                    "ROJO" -> rojos[idx] += 1f
                }
            }
        }
        return Triple(verdes, amarillos, rojos)
    }

    private fun topProducto(consumos: List<ConsumoRegistro>): Pair<String, Int>? {
        return consumos
            .filter { it.nombre.isNotBlank() }
            .groupingBy { it.nombre }
            .eachCount()
            .maxByOrNull { it.value }
            ?.let { it.key to it.value }
    }

    private fun mejorDia(consumos: List<ConsumoRegistro>): Pair<String, Int>? {
        val fmtDia = SimpleDateFormat("EEEE", Locale("es", "ES"))
        return consumos
            .filter { it.veredictoColor == "VERDE" }
            .groupingBy {
                fmtDia.format(Date(it.timestamp)).replaceFirstChar { c -> c.uppercase() }
            }
            .eachCount()
            .maxByOrNull { it.value }
            ?.let { it.key to it.value }
    }

    private fun filtrarUltimos7Dias(consumos: List<ConsumoRegistro>): List<ConsumoRegistro> {
        val hoy = Calendar.getInstance()
        return consumos.filter { c ->
            val cal = Calendar.getInstance().apply { time = Date(c.timestamp) }
            val diff = diasEntre(cal, hoy)
            diff in 0..6
        }
    }

    private fun fechaDia(ts: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(ts))
    }

    private fun diasEntre(from: Calendar, to: Calendar): Int {
        val fromCopy = (from.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val toCopy = (to.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val diffMs = toCopy.timeInMillis - fromCopy.timeInMillis
        return (diffMs / (1000L * 60 * 60 * 24)).toInt()
    }

    private fun parseTimestamp(fecha: String?): Long {
        if (fecha.isNullOrBlank()) return System.currentTimeMillis()
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                .parse(fecha)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
