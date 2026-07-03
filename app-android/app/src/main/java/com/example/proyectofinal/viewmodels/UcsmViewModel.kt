package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.ConsejoDia
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.api.SugerenciaRequest
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ViewModel para UcsmActivity: carga consejos del backend y envia sugerencias
class UcsmViewModel : ViewModel() {

    private val TAG = "UcsmViewModel"

    private val _consejoDestacado = MutableLiveData<ConsejoDia?>()
    val consejoDestacado: LiveData<ConsejoDia?> = _consejoDestacado

    private val _bibliotecaConsejos = MutableLiveData<List<ConsejoDia>>()
    val bibliotecaConsejos: LiveData<List<ConsejoDia>> = _bibliotecaConsejos

    private val _cargandoBiblioteca = MutableLiveData<Boolean>()
    val cargandoBiblioteca: LiveData<Boolean> = _cargandoBiblioteca

    private val _errorBiblioteca = MutableLiveData<Boolean>()
    val errorBiblioteca: LiveData<Boolean> = _errorBiblioteca

    private val _nombreUsuario = MutableLiveData<String?>()
    val nombreUsuario: LiveData<String?> = _nombreUsuario

    sealed class ResultadoSugerencia {
        object Exitosa : ResultadoSugerencia()
        object Fallida : ResultadoSugerencia()
    }

    private val _resultadoSugerencia = MutableLiveData<ResultadoSugerencia?>()
    val resultadoSugerencia: LiveData<ResultadoSugerencia?> = _resultadoSugerencia

    fun cargarNombreUsuario() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(user.uid)
                _nombreUsuario.value = response.perfil?.nombre
            } catch (e: Exception) {
                Log.w(TAG, "Error cargando nombre: ${e.message}")
                _nombreUsuario.value = null
            }
        }
    }

    fun cargarConsejoDestacado() {
        viewModelScope.launch {
            try {
                val c = RetrofitClient.nutriBackendApi.obtenerConsejoDelDia()
                _consejoDestacado.value = c
            } catch (e: Exception) {
                Log.w(TAG, "Error cargando consejo destacado: ${e.message}")
                _consejoDestacado.value = null
            }
        }
    }

    fun cargarBiblioteca() {
        _cargandoBiblioteca.value = true
        _errorBiblioteca.value = false
        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerTodosLosConsejos()
                _bibliotecaConsejos.value = response.consejos.orEmpty()
                _cargandoBiblioteca.value = false
            } catch (e: Exception) {
                Log.w(TAG, "Error cargando biblioteca: ${e.message}")
                _cargandoBiblioteca.value = false
                _errorBiblioteca.value = true
            }
        }
    }

    fun enviarSugerencia(mensaje: String) {
        val user = FirebaseAuth.getInstance().currentUser
        val correo = user?.email
        val nombre = _nombreUsuario.value

        viewModelScope.launch {
            try {
                val req = SugerenciaRequest(
                    mensaje = mensaje,
                    usuario = nombre,
                    correo = correo
                )
                val res = RetrofitClient.nutriBackendApi.enviarSugerencia(req)
                _resultadoSugerencia.value = if (res.ok == true) ResultadoSugerencia.Exitosa
                else ResultadoSugerencia.Fallida
            } catch (e: Exception) {
                Log.w(TAG, "Error enviando sugerencia: ${e.message}")
                _resultadoSugerencia.value = ResultadoSugerencia.Fallida
            }
        }
    }

    fun limpiarResultadoSugerencia() {
        _resultadoSugerencia.value = null
    }
}
