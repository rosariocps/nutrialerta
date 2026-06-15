package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.ConsumoRequest
import com.example.proyectofinal.api.FavoritoRequest
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.api.VeredictoRequest
import com.example.proyectofinal.logica.VeredictoEngine
import com.example.proyectofinal.modelos.Producto
import com.example.proyectofinal.modelos.UsuarioPerfil
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ViewModel para DetalleProductoActivity
// Ahora se comunica con el backend MySQL para perfil, favoritos y consumos.
// Firebase Auth se mantiene solo para obtener el UID del usuario autenticado.
class DetalleProductoViewModel : ViewModel() {

    private val TAG = "DetalleProductoVM"

    sealed class EstadoVeredicto {
        object Cargando : EstadoVeredicto()
        data class Listo(val veredicto: VeredictoEngine.Veredicto) : EstadoVeredicto()
        data class Error(val mensaje: String) : EstadoVeredicto()
    }

    private val _estadoVeredicto = MutableLiveData<EstadoVeredicto>()
    val estadoVeredicto: LiveData<EstadoVeredicto> = _estadoVeredicto

    private val _esFavorito = MutableLiveData<Boolean>()
    val esFavorito: LiveData<Boolean> = _esFavorito

    sealed class ResultadoOperacion {
        data class Exito(val mensaje: String) : ResultadoOperacion()
        data class Error(val mensaje: String) : ResultadoOperacion()
    }

    private val _resultadoFavorito = MutableLiveData<ResultadoOperacion?>()
    val resultadoFavorito: LiveData<ResultadoOperacion?> = _resultadoFavorito

    private val _resultadoConsumo = MutableLiveData<ResultadoOperacion?>()
    val resultadoConsumo: LiveData<ResultadoOperacion?> = _resultadoConsumo

    private val _alternativas = MutableLiveData<List<Producto>>()
    val alternativas: LiveData<List<Producto>> = _alternativas

    private val _cargandoAlternativas = MutableLiveData<Boolean>()
    val cargandoAlternativas: LiveData<Boolean> = _cargandoAlternativas

    private val _sinAlternativas = MutableLiveData<Boolean>()
    val sinAlternativas: LiveData<Boolean> = _sinAlternativas

    private var perfil: UsuarioPerfil? = null
    private var productoActual: Producto? = null
    private var veredictoActual: VeredictoEngine.Veredicto? = null

    fun cargarPerfilYCalcularVeredicto(producto: Producto) {
        productoActual = producto
        _estadoVeredicto.value = EstadoVeredicto.Cargando

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _estadoVeredicto.value = EstadoVeredicto.Error("Sesión no válida")
            return
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(user.uid)
                val backend = response.perfil
                if (backend == null) {
                    _estadoVeredicto.value = EstadoVeredicto.Error("No se pudo cargar tu perfil")
                    return@launch
                }

                val perfilCargado = UsuarioPerfil(
                    uid = backend.firebase_uid ?: user.uid,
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

                perfil = perfilCargado
                val v = VeredictoEngine.evaluar(perfilCargado, producto)
                veredictoActual = v
                _estadoVeredicto.value = EstadoVeredicto.Listo(v)
                enviarVeredictoABackend(v, producto)
                if (v.color == VeredictoEngine.Color.ROJO) {
                    buscarAlternativas(producto, perfilCargado)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando perfil", e)
                _estadoVeredicto.value = EstadoVeredicto.Error(e.message ?: "Error al cargar perfil")
            }
        }
    }

    fun cargarEstadoFavorito(codigoProducto: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        if (codigoProducto.isBlank()) return

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.verificarFavorito(user.uid, codigoProducto)
                _esFavorito.value = response.esFavorito == true
            } catch (e: Exception) {
                Log.w(TAG, "Error verificando favorito: ${e.message}")
                _esFavorito.value = false
            }
        }
    }

    fun alternarFavorito(producto: Producto) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val codigo = producto.code?.takeIf { it.isNotBlank() }
        if (codigo == null) {
            _resultadoFavorito.value = ResultadoOperacion.Error("Producto sin código, no se puede guardar")
            return
        }

        val eraFavorito = _esFavorito.value == true

        viewModelScope.launch {
            try {
                if (eraFavorito) {
                    val response = RetrofitClient.nutriBackendApi.eliminarFavorito(user.uid, codigo)
                    if (response.ok == true) {
                        _esFavorito.value = false
                        _resultadoFavorito.value = ResultadoOperacion.Exito("Removido de favoritos")
                    } else {
                        _resultadoFavorito.value = ResultadoOperacion.Error(
                            response.error ?: "No se pudo remover"
                        )
                    }
                } else {
                    val req = FavoritoRequest(
                        codigo_barras = codigo,
                        nombre_producto = producto.productName,
                        marca = producto.brands,
                        imagen_url = producto.imageFrontUrl ?: producto.imageUrl,
                        nutriscore = producto.nutriscoreGrade
                    )
                    val response = RetrofitClient.nutriBackendApi.agregarFavorito(user.uid, req)
                    if (response.ok == true) {
                        _esFavorito.value = true
                        _resultadoFavorito.value = ResultadoOperacion.Exito("Agregado a favoritos")
                    } else {
                        _resultadoFavorito.value = ResultadoOperacion.Error(
                            response.error ?: "No se pudo agregar"
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error operando favorito", e)
                _resultadoFavorito.value = ResultadoOperacion.Error("Error: ${e.message}")
            }
        }
    }

    fun registrarConsumo(producto: Producto, fechaTimestamp: Long) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _resultadoConsumo.value = ResultadoOperacion.Error("Datos incompletos")
            return
        }

        viewModelScope.launch {
            try {
                val fechaIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                    .apply { timeZone = TimeZone.getTimeZone("UTC") }
                    .format(Date(fechaTimestamp))

                val req = ConsumoRequest(
                    codigo_barras = producto.code,
                    nombre_producto = producto.productName,
                    marca = producto.brands,
                    imagen_url = producto.imageFrontUrl ?: producto.imageUrl,
                    azucar_100g = producto.nutriments?.sugars100g,
                    sodio_100g = producto.nutriments?.salt100g,
                    grasa_sat_100g = producto.nutriments?.fat100g,
                    calorias_100g = producto.nutriments?.energyKcal100g,
                    veredicto_color = veredictoActual?.color?.name,
                    fecha_consulta = fechaIso
                )
                val response = RetrofitClient.nutriBackendApi.registrarConsumo(user.uid, req)
                if (response.ok == true) {
                    _resultadoConsumo.value = ResultadoOperacion.Exito("Consumo registrado en tu diario")
                } else {
                    _resultadoConsumo.value = ResultadoOperacion.Error(
                        response.error ?: "No se pudo registrar"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error registrando consumo", e)
                _resultadoConsumo.value = ResultadoOperacion.Error("Error al registrar: ${e.message}")
            }
        }
    }

    fun limpiarResultados() {
        _resultadoFavorito.value = null
        _resultadoConsumo.value = null
    }

    private fun enviarVeredictoABackend(v: VeredictoEngine.Veredicto, p: Producto) {
        viewModelScope.launch {
            try {
                val req = VeredictoRequest(
                    color = v.color.name,
                    producto = p.productName?.takeIf { it.isNotBlank() },
                    categoria = p.categories?.takeIf { it.isNotBlank() }?.split(",")?.firstOrNull()
                        ?.trim()
                )
                RetrofitClient.nutriBackendApi.registrarVeredicto(req)
                Log.d(TAG, "Veredicto ${v.color.name} enviado al backend")
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo enviar veredicto al backend: ${e.message}")
            }
        }
    }

    private fun buscarAlternativas(p: Producto, perfilActual: UsuarioPerfil) {
        val categoriaBusqueda = extraerCategoriaBusqueda(p) ?: run {
            Log.d(TAG, "No hay categoría útil para buscar alternativas")
            _sinAlternativas.value = true
            return
        }

        _cargandoAlternativas.value = true
        _sinAlternativas.value = false

        viewModelScope.launch {
            try {
                val response = RetrofitClient.offApi.searchByName(categoriaBusqueda, pageSize = 30)
                val candidatos = response.products.orEmpty()
                    .filter { !it.productName.isNullOrBlank() && it.code != p.code }

                val alternativasEncontradas = mutableListOf<Producto>()
                for (candidato in candidatos) {
                    if (alternativasEncontradas.size >= 3) break
                    try {
                        val ver = VeredictoEngine.evaluar(perfilActual, candidato)
                        if (ver.color == VeredictoEngine.Color.VERDE) {
                            alternativasEncontradas.add(candidato)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Error evaluando candidato: ${e.message}")
                    }
                }

                _cargandoAlternativas.value = false
                if (alternativasEncontradas.isEmpty()) {
                    _sinAlternativas.value = true
                    _alternativas.value = emptyList()
                } else {
                    _alternativas.value = alternativasEncontradas
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error buscando alternativas: ${e.message}")
                _cargandoAlternativas.value = false
                _sinAlternativas.value = true
                _alternativas.value = emptyList()
            }
        }
    }

    private fun extraerCategoriaBusqueda(p: Producto): String? {
        val categoriasRaw = p.categories ?: return null
        val partes = categoriasRaw.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.length > 3 }
        if (partes.isEmpty()) return null
        return when {
            partes.size >= 3 -> partes[partes.size / 2]
            partes.size == 2 -> partes[1]
            else -> partes[0]
        }
    }
}
