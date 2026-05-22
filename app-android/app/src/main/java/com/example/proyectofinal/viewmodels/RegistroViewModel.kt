package com.example.proyectofinal.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth

// ViewModel para RegistroActivity
// Maneja creacion de cuenta con Firebase Auth y validaciones basicas
class RegistroViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    sealed class ResultadoRegistro {
        object Cargando : ResultadoRegistro()
        object Exitoso : ResultadoRegistro()
        data class ValidacionFallida(val mensaje: String) : ResultadoRegistro()
        data class Error(val mensaje: String) : ResultadoRegistro()
    }

    private val _resultado = MutableLiveData<ResultadoRegistro>()
    val resultado: LiveData<ResultadoRegistro> = _resultado

    fun registrar(correo: String, contrasenia: String, confirmar: String) {
        // Validaciones locales
        if (correo.isEmpty() || contrasenia.isEmpty() || confirmar.isEmpty()) {
            _resultado.value = ResultadoRegistro.ValidacionFallida("Completa todos los campos")
            return
        }
        if (contrasenia != confirmar) {
            _resultado.value = ResultadoRegistro.ValidacionFallida("Las contraseñas no coinciden")
            return
        }
        if (contrasenia.length < 6) {
            _resultado.value = ResultadoRegistro.ValidacionFallida("La contraseña debe tener al menos 6 caracteres")
            return
        }

        _resultado.value = ResultadoRegistro.Cargando

        auth.createUserWithEmailAndPassword(correo, contrasenia)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _resultado.value = ResultadoRegistro.Exitoso
                } else {
                    val msg = task.exception?.message ?: "no se pudo registrar"
                    _resultado.value = ResultadoRegistro.Error("Error: $msg")
                }
            }
    }
}
