package com.example.proyectofinal.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.api.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.launch
import retrofit2.HttpException

// ViewModel para InicioSesionActivity
// Login con Firebase Auth y verificacion del perfil contra el backend MySQL
class InicioSesionViewModel : ViewModel() {

    private val TAG = "InicioSesionVM"
    private val auth = FirebaseAuth.getInstance()

    sealed class ResultadoLogin {
        object Cargando : ResultadoLogin()
        data class IrAMenu(val uid: String) : ResultadoLogin()
        data class IrACompletarPerfil(val uid: String) : ResultadoLogin()
        data class Error(val mensaje: String) : ResultadoLogin()
    }

    private val _resultado = MutableLiveData<ResultadoLogin>()
    val resultado: LiveData<ResultadoLogin> = _resultado

    fun verificarUsuarioActual() {
        val usuario = auth.currentUser
        if (usuario != null) {
            Log.d(TAG, "Usuario ya autenticado: ${usuario.email}")
            verificarPerfil(usuario.uid)
        }
    }

    fun iniciarSesion(correo: String, contrasenia: String) {
        if (correo.isEmpty() || contrasenia.isEmpty()) {
            _resultado.value = ResultadoLogin.Error("Completa correo y contraseña")
            return
        }

        _resultado.value = ResultadoLogin.Cargando

        auth.signInWithEmailAndPassword(correo, contrasenia)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        verificarPerfil(user.uid)
                    } else {
                        _resultado.value = ResultadoLogin.Error("Login exitoso pero sin usuario")
                    }
                } else {
                    val ex = task.exception
                    Log.e(TAG, "Error de login", ex)
                    val mensaje = when (ex) {
                        is FirebaseAuthInvalidUserException -> "Este correo no está registrado"
                        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
                        else -> "Error: ${ex?.message ?: "no se pudo iniciar sesión"}"
                    }
                    _resultado.value = ResultadoLogin.Error(mensaje)
                }
            }
    }

    private fun verificarPerfil(uid: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.nutriBackendApi.obtenerPerfil(uid)
                if (response.perfil != null) {
                    _resultado.value = ResultadoLogin.IrAMenu(uid)
                } else {
                    _resultado.value = ResultadoLogin.IrACompletarPerfil(uid)
                }
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    // Perfil aun no creado, redirigir a completar perfil
                    _resultado.value = ResultadoLogin.IrACompletarPerfil(uid)
                } else {
                    Log.e(TAG, "Error HTTP al verificar perfil", e)
                    _resultado.value = ResultadoLogin.Error("Error al conectar con el servidor: ${e.message()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al verificar perfil", e)
                _resultado.value = ResultadoLogin.Error("Error de conexion: ${e.message}")
            }
        }
    }
}
