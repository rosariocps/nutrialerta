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
import com.example.proyectofinal.viewmodels.RegistroViewModel

// RegistroActivity con MVVM: la validacion y el registro estan en RegistroViewModel
class RegistroActivity : AppCompatActivity() {

    private val viewModel: RegistroViewModel by viewModels()

    private lateinit var edtCorreo: EditText
    private lateinit var edtContrasenia: EditText
    private lateinit var edtConfirmarContrasenia: EditText
    private lateinit var btnCrearCuenta: Button
    private lateinit var txtIrIniciarSesion: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        edtCorreo = findViewById(R.id.edtCorreo)
        edtContrasenia = findViewById(R.id.edtContrasenia)
        edtConfirmarContrasenia = findViewById(R.id.edtConfirmarContrasenia)
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)
        txtIrIniciarSesion = findViewById(R.id.txtIrIniciarSesion)
        progressBar = findViewById(R.id.progressBar)

        btnCrearCuenta.setOnClickListener {
            val correo = edtCorreo.text.toString().trim()
            val contrasenia = edtContrasenia.text.toString().trim()
            val confirmar = edtConfirmarContrasenia.text.toString().trim()
            viewModel.registrar(correo, contrasenia, confirmar)
        }
        txtIrIniciarSesion.setOnClickListener { finish() }

        observarViewModel()
    }

    private fun observarViewModel() {
        viewModel.resultado.observe(this) { resultado ->
            when (resultado) {
                is RegistroViewModel.ResultadoRegistro.Cargando -> {
                    progressBar.visibility = View.VISIBLE
                    btnCrearCuenta.isEnabled = false
                }
                is RegistroViewModel.ResultadoRegistro.Exitoso -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Cuenta creada. Completa tu perfil.", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, PerfilSaludActivity::class.java))
                    finishAffinity()
                }
                is RegistroViewModel.ResultadoRegistro.ValidacionFallida -> {
                    Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
                }
                is RegistroViewModel.ResultadoRegistro.Error -> {
                    progressBar.visibility = View.GONE
                    btnCrearCuenta.isEnabled = true
                    Toast.makeText(this, resultado.mensaje, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
