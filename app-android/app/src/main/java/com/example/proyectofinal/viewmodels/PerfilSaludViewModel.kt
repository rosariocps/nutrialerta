package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.PerfilRequest
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.UsuarioPerfil
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ViewModel para PerfilSaludActivity
// Ahora guarda/lee el perfil desde el backend MySQL vez de Firebase Realtime Database
class PerfilSaludViewModel : ViewModel() {

    private val TAG = "PerfilSaludVM"

    private val _perfilExistente = MutableLiveData<UsuarioPerfil?>()
    val perfilExistente: LiveData<UsuarioPerfil?> = _perfilExistente

    sealed class ResultadoGuardado {
        object Cargando : ResultadoGuardado()
        data class Exitoso(val eraEdicion: Boolean) : ResultadoGuardado()
        data class Error(val mensaje: String) : ResultadoGuardado()
        object SinSesion : ResultadoGuardado()
    }

    private val _resultadoGuardado = MutableLiveData<ResultadoGuardado?>()
    val resultadoGuardado: LiveData<ResultadoGuardado?> = _resultadoGuardado

    fun cargarPerfilExistente() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(user.uid)
                val backend = response.perfil
                if (backend != null) {
                    _perfilExistente.value = UsuarioPerfil(
                        uid = backend.firebase_uid ?: user.uid,
                        email = backend.email ?: (user.email ?: ""),
                        nombre = backend.nombre ?: "",
                        fechaNacimiento = extraerFecha(backend.fecha_nacimiento),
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
                } else {
                    _perfilExistente.value = null
                }
            } catch (e: Exception) {
                Log.w(TAG, "Perfil aun no existe o error de red: ${e.message}")
                _perfilExistente.value = null
            }
        }
    }

    fun guardarPerfil(perfil: UsuarioPerfil) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _resultadoGuardado.value = ResultadoGuardado.SinSesion
            return
        }

        _resultadoGuardado.value = ResultadoGuardado.Cargando
        val eraEdicion = _perfilExistente.value != null

        viewModelScope.launch {
            try {
                val condicionesFinales = combinarLista(perfil.condiciones, perfil.otrasCondiciones)
                val alergiasFinales = combinarLista(perfil.alergias, perfil.otrasAlergias)

                val req = PerfilRequest(
                    firebase_uid = user.uid,
                    nombre = perfil.nombre,
                    email = perfil.email.ifBlank { user.email ?: "" },
                    fecha_nacimiento = perfil.fechaNacimiento.takeIf { it.isNotBlank() },
                    sexo = perfil.sexo.takeIf { it.isNotBlank() },
                    peso_kg = perfil.pesoKg,
                    altura_cm = perfil.alturaCm,
                    dieta = perfil.dieta.takeIf { it.isNotBlank() },
                    condiciones = condicionesFinales,
                    alergias = alergiasFinales,
                    preferencias = perfil.preferencias
                )

                val response = RetrofitClient.nutriBackendApi.guardarPerfil(req)
                if (response.ok == true) {
                    _resultadoGuardado.value = ResultadoGuardado.Exitoso(eraEdicion)
                } else {
                    _resultadoGuardado.value = ResultadoGuardado.Error(
                        response.error ?: "No se pudo guardar el perfil"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar perfil", e)
                _resultadoGuardado.value = ResultadoGuardado.Error(e.message ?: "Error de conexion")
            }
        }
    }

    fun limpiarResultado() {
        _resultadoGuardado.value = null
    }

    // Combina la lista predefinida con las "otras" ingresadas manualmente
    private fun combinarLista(lista: List<String>, otras: String): List<String> {
        val resultado = lista.toMutableList()
        otras.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach {
            if (!resultado.contains(it)) resultado.add(it)
        }
        return resultado
    }

    // MySQL devuelve fecha_nacimiento como "2000-01-01T00:00:00.000Z"
    private fun extraerFecha(fechaIso: String?): String {
        if (fechaIso.isNullOrBlank()) return ""
        return fechaIso.substringBefore("T")
    }
}
