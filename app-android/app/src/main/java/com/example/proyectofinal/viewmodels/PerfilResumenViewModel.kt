package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.example.proyectofinal.modelos.UsuarioPerfil
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ViewModel para PerfilResumenActivity
// Ahora carga el perfil desde el backend MySQL via Retrofit
class PerfilResumenViewModel : ViewModel() {

    private val TAG = "PerfilResumenVM"

    data class DatosPerfil(
        val perfil: UsuarioPerfil,
        val correoUsuario: String?
    )

    private val _datos = MutableLiveData<DatosPerfil?>()
    val datos: LiveData<DatosPerfil?> = _datos

    fun cargarPerfil() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Log.w(TAG, "Sin sesion activa")
            _datos.value = null
            return
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(user.uid)
                val backend = response.perfil ?: run {
                    _datos.value = DatosPerfil(UsuarioPerfil(), user.email)
                    return@launch
                }

                val perfil = UsuarioPerfil(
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

                _datos.value = DatosPerfil(perfil, user.email)
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando perfil: ${e.message}")
                _datos.value = null
            }
        }
    }

    private fun extraerFecha(fechaIso: String?): String {
        if (fechaIso.isNullOrBlank()) return ""
        return fechaIso.substringBefore("T")
    }
}
