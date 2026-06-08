package com.example.proyectofinal.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.Producto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// ViewModel para BuscarActivity: gestiona busquedas por nombre y por codigo de barras
// con logica de reintentos y estados de UI
class BuscarViewModel : ViewModel() {

    // Estado del resultado de una busqueda
    sealed class EstadoBusqueda {
        object Idle : EstadoBusqueda()
        data class Cargando(val mensaje: String) : EstadoBusqueda()
        data class Exito(val productos: List<Producto>, val mensaje: String) : EstadoBusqueda()
        data class ProductoEncontrado(val producto: Producto, val mensaje: String) : EstadoBusqueda()
        data class SinResultados(val mensaje: String) : EstadoBusqueda()
        data class Error(val mensaje: String) : EstadoBusqueda()
    }

    private val _estado = MutableLiveData<EstadoBusqueda>(EstadoBusqueda.Idle)
    val estado: LiveData<EstadoBusqueda> = _estado

    fun buscarPorNombre(nombre: String) {
        if (nombre.isEmpty()) {
            _estado.value = EstadoBusqueda.Error("Escribe un nombre para buscar")
            return
        }
        _estado.value = EstadoBusqueda.Cargando("Buscando \"$nombre\"...")

        viewModelScope.launch {
            try {
                val response = conReintentos { RetrofitClient.offApi.searchByName(nombre) }
                val lista = response.products ?: emptyList()
                _estado.value = if (lista.isEmpty()) {
                    EstadoBusqueda.SinResultados("No se encontraron productos con ese nombre")
                } else {
                    EstadoBusqueda.Exito(lista, "Se encontraron ${lista.size} productos (total: ${response.count ?: 0})")
                }
            } catch (e: HttpException) {
                _estado.value = EstadoBusqueda.Error(mensajeErrorHttp(e, "en la búsqueda"))
            } catch (e: Exception) {
                _estado.value = EstadoBusqueda.Error("Sin conexión a Internet")
            }
        }
    }

    fun buscarPorCodigo(codigo: String) {
        _estado.value = EstadoBusqueda.Cargando("Buscando código $codigo...")

        viewModelScope.launch {
            try {
                val response = conReintentos { RetrofitClient.offApi.getByBarcode(codigo) }
                if (response.status == 1 && response.product != null) {
                    _estado.value = EstadoBusqueda.ProductoEncontrado(
                        response.product,
                        "Producto encontrado: ${response.product.productName ?: codigo}"
                    )
                } else {
                    _estado.value = EstadoBusqueda.SinResultados(
                        "Este producto no está en nuestra base de datos"
                    )
                }
            } catch (e: HttpException) {
                _estado.value = EstadoBusqueda.Error(
                    "El servidor está lento ahora mismo. Vuelve a intentar en un momento."
                )
            } catch (e: Exception) {
                _estado.value = EstadoBusqueda.Error("Sin conexión a Internet")
            }
        }
    }

    // Reintentos con backoff exponencial ante fallos transitorios de Open Food Facts
    private suspend fun <T> conReintentos(
        veces: Int = 4,
        esperaInicialMs: Long = 700,
        bloque: suspend () -> T
    ): T {
        var esperaActual = esperaInicialMs
        repeat(veces - 1) {
            try {
                return bloque()
            } catch (e: HttpException) {
                if (e.code() !in listOf(404, 429, 500, 502, 503, 504)) throw e
                delay(esperaActual)
                esperaActual *= 2
            } catch (e: IOException) {
                delay(esperaActual)
                esperaActual *= 2
            }
        }
        return bloque()
    }

    private fun mensajeErrorHttp(e: HttpException, contexto: String): String = when (e.code()) {
        in 500..599 -> "El servidor está lento ahora mismo. Vuelve a intentar en un momento."
        429 -> "Estamos consultando demasiado rápido. Espera unos segundos."
        else -> "Error $contexto (${e.code()})"
    }
}
