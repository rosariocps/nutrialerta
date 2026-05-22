package com.example.proyectofinal.actividades

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectofinal.R
import com.example.proyectofinal.viewmodels.InicioSesionViewModel

// InicioSesionActivity con MVVM: solo maneja UI y observa el InicioSesionViewModel
class InicioSesionActivity : AppCompatActivity() {

    private val viewModel: InicioSesionViewModel by viewModels()

    private lateinit var edtCorreo: EditText
    private lateinit var edtContrasenia: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var txtRegistrarse: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio_sesion)

        edtCorreo = findViewById(R.id.edtCorreo)
        edtContrasenia = findViewById(R.id.edtContrasenia)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        txtRegistrarse = findViewById(R.id.txtRegistrarse)
        progressBar = findViewById(R.id.progressBar)

        btnIniciarSesion.setOnClickListener {
            val correo = edtCorreo.text.toString().trim()
            val contrasenia = edtContrasenia.text.toString()
            viewModel.iniciarSesion(correo, contrasenia)
        }
        txtRegistrarse.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        observarViewModel()
    }

    override fun onStart() {
        super.onStart()
        viewModel.verificarUsuarioActual()
    }

    private fun observarViewModel() {
        viewModel.resultado.observe(this) { resultado ->
            when (resultado) {
                is InicioSesionViewModel.ResultadoLogin.Cargando -> {
                    progressBar.visibility = View.VISIBLE
                    btnIniciarSesion.isEnabled = false
                }
                is InicioSesionViewModel.ResultadoLogin.IrAMenu -> {
                    progressBar.visibility = View.GONE
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                }
                is InicioSesionViewModel.ResultadoLogin.IrACompletarPerfil -> {
                    progressBar.visibility = View.GONE
                    startActivity(Intent(this, PerfilSaludActivity::class.java))
                    finish()
                }
                is InicioSesionViewModel.ResultadoLogin.Error -> {
                    progressBar.visibility = View.GONE
                    btnIniciarSesion.isEnabled = true
                    Toast.makeText(this, resultado.mensaje, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
