package com.example.proyectofinal.actividades

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.proyectofinal.R
import com.example.proyectofinal.api.ConsejoDia
import com.example.proyectofinal.viewmodels.UcsmViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText

// UcsmActivity con MVVM: la logica de red (consejos, sugerencias) vive en UcsmViewModel
class UcsmActivity : AppCompatActivity() {

    private val viewModel: UcsmViewModel by viewModels()

    private lateinit var cardConsejoDestacado: MaterialCardView
    private lateinit var txtCategoriaDestacado: TextView
    private lateinit var txtTituloDestacado: TextView
    private lateinit var txtTextoDestacado: TextView
    private lateinit var txtFuenteDestacado: TextView
    private lateinit var progressBiblioteca: ProgressBar
    private lateinit var contenedorConsejos: LinearLayout
    private lateinit var btnEnviarSugerencia: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ucsm)

        vincularVistas()

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        btnEnviarSugerencia.setOnClickListener { abrirDialogoSugerencia() }

        observarViewModel()

        viewModel.cargarNombreUsuario()
        viewModel.cargarConsejoDestacado()
        viewModel.cargarBiblioteca()
    }

    private fun vincularVistas() {
        cardConsejoDestacado = findViewById(R.id.cardConsejoDestacado)
        txtCategoriaDestacado = findViewById(R.id.txtCategoriaDestacado)
        txtTituloDestacado = findViewById(R.id.txtTituloDestacado)
        txtTextoDestacado = findViewById(R.id.txtTextoDestacado)
        txtFuenteDestacado = findViewById(R.id.txtFuenteDestacado)
        progressBiblioteca = findViewById(R.id.progressBiblioteca)
        contenedorConsejos = findViewById(R.id.contenedorConsejos)
        btnEnviarSugerencia = findViewById(R.id.btnEnviarSugerencia)
    }

    private fun observarViewModel() {
        viewModel.consejoDestacado.observe(this) { consejo ->
            if (consejo != null && !consejo.titulo.isNullOrBlank() && !consejo.consejo.isNullOrBlank()) {
                cardConsejoDestacado.visibility = View.VISIBLE
                txtCategoriaDestacado.text = consejo.categoria?.uppercase() ?: "CONSEJO"
                txtTituloDestacado.text = consejo.titulo
                txtTextoDestacado.text = consejo.consejo
                txtFuenteDestacado.text = if (!consejo.fuente.isNullOrBlank()) "Fuente: ${consejo.fuente}" else ""
            } else {
                cardConsejoDestacado.visibility = View.GONE
            }
        }

        viewModel.cargandoBiblioteca.observe(this) { cargando ->
            progressBiblioteca.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.bibliotecaConsejos.observe(this) { consejos ->
            mostrarBiblioteca(consejos)
        }

        viewModel.errorBiblioteca.observe(this) { hayError ->
            if (hayError) mostrarErrorBiblioteca()
        }
    }

    private fun mostrarBiblioteca(consejos: List<ConsejoDia>) {
        contenedorConsejos.removeAllViews()
        if (consejos.isEmpty()) {
            mostrarErrorBiblioteca()
            return
        }
        for (c in consejos) {
            contenedorConsejos.addView(crearCardConsejo(c))
        }
    }

    private fun mostrarErrorBiblioteca() {
        contenedorConsejos.removeAllViews()
        val errorText = TextView(this).apply {
            text = "No se pudieron cargar los consejos. Verifica tu conexión a la red UCSM."
            setTextColor(ContextCompat.getColor(this@UcsmActivity, R.color.texto_secundario))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dpToPx(20), 0, dpToPx(20))
        }
        contenedorConsejos.addView(errorText)
    }

    private fun crearCardConsejo(c: ConsejoDia): View {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dpToPx(12)) }
            radius = dpToPx(16).toFloat()
            cardElevation = dpToPx(2).toFloat()
            setCardBackgroundColor(ContextCompat.getColor(this@UcsmActivity, R.color.blanco))
            strokeColor = ContextCompat.getColor(this@UcsmActivity, R.color.verde_muy_claro)
            strokeWidth = dpToPx(1)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14))
        }

        val badgeContainer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dpToPx(8)) }
            background = ContextCompat.getDrawable(this@UcsmActivity, R.drawable.bg_circle_verde)
            setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3))
        }
        val badge = TextView(this).apply {
            text = (c.categoria ?: "").uppercase()
            setTextColor(ContextCompat.getColor(this@UcsmActivity, R.color.blanco))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            setTypeface(null, Typeface.BOLD)
        }
        badgeContainer.addView(badge)

        val titulo = TextView(this).apply {
            text = c.titulo ?: ""
            setTextColor(ContextCompat.getColor(this@UcsmActivity, R.color.texto_primario))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(null, Typeface.BOLD)
        }

        val texto = TextView(this).apply {
            text = c.consejo ?: ""
            setTextColor(ContextCompat.getColor(this@UcsmActivity, R.color.texto_secundario))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dpToPx(4), 0, 0) }
        }

        val fuente = TextView(this).apply {
            text = if (!c.fuente.isNullOrBlank()) "Fuente: ${c.fuente}" else ""
            setTextColor(ContextCompat.getColor(this@UcsmActivity, R.color.verde_oscuro))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTypeface(null, Typeface.ITALIC)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dpToPx(6), 0, 0) }
        }

        container.addView(badgeContainer)
        container.addView(titulo)
        container.addView(texto)
        if (!c.fuente.isNullOrBlank()) container.addView(fuente)

        card.addView(container)
        return card
    }

    private fun abrirDialogoSugerencia() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_sugerencia, null)
        val edtMensaje = dialogView.findViewById<TextInputEditText>(R.id.edtSugerenciaMensaje)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Enviar", null)
            .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val btnEnviar = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnEnviar.setOnClickListener {
                val mensaje = edtMensaje.text?.toString()?.trim() ?: ""
                if (mensaje.length < 5) {
                    edtMensaje.error = "Escribe al menos 5 caracteres"
                    return@setOnClickListener
                }
                btnEnviar.isEnabled = false
                viewModel.enviarSugerencia(mensaje)

                viewModel.resultadoSugerencia.observe(this) { resultado ->
                    if (resultado != null) {
                        btnEnviar.isEnabled = true
                        when (resultado) {
                            is UcsmViewModel.ResultadoSugerencia.Exitosa -> {
                                Toast.makeText(this, "Sugerencia enviada. Gracias por tu aporte.", Toast.LENGTH_LONG).show()
                                dialog.dismiss()
                            }
                            is UcsmViewModel.ResultadoSugerencia.Fallida -> {
                                Toast.makeText(this, "No se pudo enviar. Intenta de nuevo.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        viewModel.limpiarResultadoSugerencia()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun dpToPx(dp: Int): Int {
        val scale = resources.displayMetrics.density
        return (dp * scale + 0.5f).toInt()
    }
}
