package com.example.proyectofinal.actividades

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectofinal.R
import com.example.proyectofinal.utilidades.NavHelper
import com.example.proyectofinal.viewmodels.MenuViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// MenuActivity aplica el patron MVVM:
// - La lógica de negocio (Firebase, backend, cálculos) vive en MenuViewModel
// - La Activity SOLO gestiona la UI y observa el estado del ViewModel
class MenuActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val viewModel: MenuViewModel by viewModels()

    private lateinit var txtSaludo: TextView
    private lateinit var cardExclusivoUcsm: MaterialCardView

    private lateinit var txtFechaHoy: TextView
    private lateinit var txtAzucarProgreso: TextView
    private lateinit var progressAzucar: ProgressBar
    private lateinit var txtSodioProgreso: TextView
    private lateinit var progressSodio: ProgressBar
    private lateinit var txtCaloriasProgreso: TextView
    private lateinit var progressCalorias: ProgressBar
    private lateinit var txtEstadoObjetivos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        auth = FirebaseAuth.getInstance()

        vincularVistas()
        configurarListeners()
        observarViewModel()

        NavHelper.setupBottomNav(this, R.id.nav_inicio)
        mostrarFechaHoy()
        cargarDatosIniciales()
    }

    override fun onResume() {
        super.onResume()
        // Al volver de otras pantallas, refrescar el estado
        mostrarFechaHoy()
        cargarDatosIniciales()
    }

    private fun vincularVistas() {
        txtSaludo = findViewById(R.id.txtSaludo)
        cardExclusivoUcsm = findViewById(R.id.cardExclusivoUcsm)
        txtFechaHoy = findViewById(R.id.txtFechaHoy)
        txtAzucarProgreso = findViewById(R.id.txtAzucarProgreso)
        progressAzucar = findViewById(R.id.progressAzucar)
        txtSodioProgreso = findViewById(R.id.txtSodioProgreso)
        progressSodio = findViewById(R.id.progressSodio)
        txtCaloriasProgreso = findViewById(R.id.txtCaloriasProgreso)
        progressCalorias = findViewById(R.id.progressCalorias)
        txtEstadoObjetivos = findViewById(R.id.txtEstadoObjetivos)
    }

    private fun configurarListeners() {
        val btnCerrarSesion = findViewById<MaterialButton>(R.id.txtCerrarSesion)
        val cardBuscar = findViewById<MaterialCardView>(R.id.cardBuscar)
        val cardEscanear = findViewById<MaterialCardView>(R.id.cardEscanear)

        cardBuscar.setOnClickListener {
            startActivity(Intent(this, BuscarActivity::class.java).apply {
                putExtra("modo", "buscar")
            })
        }
        cardEscanear.setOnClickListener {
            startActivity(Intent(this, BuscarActivity::class.java).apply {
                putExtra("modo", "escanear")
            })
        }
        cardExclusivoUcsm.setOnClickListener {
            startActivity(Intent(this, UcsmActivity::class.java))
        }
        btnCerrarSesion.setOnClickListener { cerrarSesion() }
    }

    // Se suscribe a los cambios del ViewModel y actualiza la UI
    private fun observarViewModel() {
        viewModel.nombreUsuario.observe(this) { nombre ->
            txtSaludo.text = "Hola, $nombre"
        }

        viewModel.ucsmDisponible.observe(this) { disponible ->
            cardExclusivoUcsm.visibility = if (disponible) View.VISIBLE else View.GONE
        }

        viewModel.objetivosHoy.observe(this) { objetivos ->
            actualizarProgresoUi(objetivos)
        }
    }

    private fun cargarDatosIniciales() {
        val user = auth.currentUser ?: return
        viewModel.cargarNombreUsuario(user.uid)
        viewModel.verificarAccesoUcsm()
        viewModel.cargarObjetivosDelDia(user.uid)
    }

    private fun mostrarFechaHoy() {
        val fmt = SimpleDateFormat("EEEE d 'de' MMMM", Locale("es", "ES"))
        val texto = fmt.format(Date()).replaceFirstChar { it.uppercase() }
        txtFechaHoy.text = texto
    }

    private fun actualizarProgresoUi(o: MenuViewModel.ObjetivosDelDia) {
        txtAzucarProgreso.text = "%.1f / 25 g".format(o.totalAzucar)
        progressAzucar.progress = o.porcentajeAzucar

        txtSodioProgreso.text = "%.2f / 5 g".format(o.totalSodio)
        progressSodio.progress = o.porcentajeSodio

        txtCaloriasProgreso.text = "${o.totalCalorias.toInt()} / 2000 kcal"
        progressCalorias.progress = o.porcentajeCalorias

        txtEstadoObjetivos.text = o.mensajeEstado
    }

    private fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, InicioSesionActivity::class.java))
        finishAffinity()
    }
}
