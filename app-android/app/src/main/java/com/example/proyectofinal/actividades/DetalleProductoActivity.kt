package com.example.proyectofinal.actividades

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.proyectofinal.R
import com.example.proyectofinal.logica.VeredictoEngine
import com.example.proyectofinal.modelos.Producto
import com.example.proyectofinal.viewmodels.DetalleProductoViewModel
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// DetalleProductoActivity con MVVM: toda la lógica (perfil, veredicto,
// favoritos, consumos, alternativas, envío al backend) vive en DetalleProductoViewModel.
class DetalleProductoActivity : AppCompatActivity() {

    private val viewModel: DetalleProductoViewModel by viewModels()

    private var producto: Producto? = null

    private lateinit var imgProducto: ImageView
    private lateinit var txtNombre: TextView
    private lateinit var txtMarca: TextView
    private lateinit var txtNutriScore: TextView
    private lateinit var cardVeredicto: MaterialCardView
    private lateinit var txtVeredictoTitulo: TextView
    private lateinit var txtVeredictoRazones: TextView
    private lateinit var progressVeredicto: ProgressBar
    private lateinit var seccionAlternativas: LinearLayout
    private lateinit var progressAlternativas: ProgressBar
    private lateinit var contenedorAlternativas: LinearLayout
    private lateinit var txtSinAlternativas: TextView
    private lateinit var txtKcal: TextView
    private lateinit var txtAzucar: TextView
    private lateinit var txtSal: TextView
    private lateinit var txtGrasa: TextView
    private lateinit var txtProteina: TextView
    private lateinit var btnConsumi: Button
    private lateinit var btnFavorito: Button
    private lateinit var progressConsumo: ProgressBar
    private lateinit var rgFechaConsumo: RadioGroup
    private lateinit var txtFechaSeleccionada: TextView

    private var fechaConsumoTimestamp: Long = System.currentTimeMillis()

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_producto)

        producto = intent.getSerializableExtra("producto") as? Producto
        if (producto == null) {
            Toast.makeText(this, "Producto no válido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        vincularVistas()
        mostrarInfoProducto()
        configurarSelectorFecha()

        btnConsumi.setOnClickListener {
            producto?.let { viewModel.registrarConsumo(it, fechaConsumoTimestamp) }
            progressConsumo.visibility = View.VISIBLE
            btnConsumi.isEnabled = false
        }
        btnFavorito.setOnClickListener {
            producto?.let { viewModel.alternarFavorito(it) }
            btnFavorito.isEnabled = false
        }

        observarViewModel()

        producto?.let {
            viewModel.cargarPerfilYCalcularVeredicto(it)
            it.code?.let { codigo -> viewModel.cargarEstadoFavorito(codigo) }
        }
    }

    private fun observarViewModel() {
        viewModel.estadoVeredicto.observe(this) { estado ->
            when (estado) {
                is DetalleProductoViewModel.EstadoVeredicto.Cargando -> {
                    progressVeredicto.visibility = View.VISIBLE
                    cardVeredicto.visibility = View.GONE
                }
                is DetalleProductoViewModel.EstadoVeredicto.Listo -> {
                    mostrarVeredicto(estado.veredicto)
                }
                is DetalleProductoViewModel.EstadoVeredicto.Error -> {
                    mostrarVeredictoError(estado.mensaje)
                }
            }
        }

        viewModel.esFavorito.observe(this) { esFav ->
            btnFavorito.text = if (esFav) "Quitar de favoritos" else "Agregar a favoritos"
            btnFavorito.isEnabled = true
        }

        viewModel.resultadoFavorito.observe(this) { resultado ->
            if (resultado != null) {
                btnFavorito.isEnabled = true
                val mensaje = when (resultado) {
                    is DetalleProductoViewModel.ResultadoOperacion.Exito -> resultado.mensaje
                    is DetalleProductoViewModel.ResultadoOperacion.Error -> resultado.mensaje
                }
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                viewModel.limpiarResultados()
            }
        }

        viewModel.resultadoConsumo.observe(this) { resultado ->
            if (resultado != null) {
                progressConsumo.visibility = View.GONE
                btnConsumi.isEnabled = true
                when (resultado) {
                    is DetalleProductoViewModel.ResultadoOperacion.Exito -> {
                        btnConsumi.text = "Consumo registrado"
                        Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
                    }
                    is DetalleProductoViewModel.ResultadoOperacion.Error -> {
                        Toast.makeText(this, resultado.mensaje, Toast.LENGTH_LONG).show()
                    }
                }
                viewModel.limpiarResultados()
            }
        }

        viewModel.cargandoAlternativas.observe(this) { cargando ->
            if (cargando) {
                seccionAlternativas.visibility = View.VISIBLE
                progressAlternativas.visibility = View.VISIBLE
                contenedorAlternativas.removeAllViews()
                txtSinAlternativas.visibility = View.GONE
            } else {
                progressAlternativas.visibility = View.GONE
            }
        }

        viewModel.alternativas.observe(this) { lista ->
            if (lista.isNotEmpty()) {
                seccionAlternativas.visibility = View.VISIBLE
                mostrarAlternativas(lista)
            }
        }

        viewModel.sinAlternativas.observe(this) { sin ->
            if (sin) {
                seccionAlternativas.visibility = View.VISIBLE
                txtSinAlternativas.visibility = View.VISIBLE
            }
        }
    }

    private fun configurarSelectorFecha() {
        actualizarFechaMostrada()

        rgFechaConsumo.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbHoy -> {
                    fechaConsumoTimestamp = System.currentTimeMillis()
                    actualizarFechaMostrada()
                }
                R.id.rbAyer -> {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.DAY_OF_MONTH, -1)
                    cal.set(Calendar.HOUR_OF_DAY, 12)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    fechaConsumoTimestamp = cal.timeInMillis
                    actualizarFechaMostrada()
                }
                R.id.rbOtra -> abrirDatePickerConsumo()
            }
        }
    }

    private fun actualizarFechaMostrada() {
        val fmt = SimpleDateFormat("EEEE dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
        txtFechaSeleccionada.text = "Fecha: ${fmt.format(Date(fechaConsumoTimestamp))}"
    }

    private fun abrirDatePickerConsumo() {
        val cal = Calendar.getInstance()
        cal.timeInMillis = fechaConsumoTimestamp
        val dialog = DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val nuevaCal = Calendar.getInstance()
                nuevaCal.set(anio, mes, dia, 12, 0, 0)
                nuevaCal.set(Calendar.MILLISECOND, 0)
                fechaConsumoTimestamp = nuevaCal.timeInMillis
                actualizarFechaMostrada()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.setOnCancelListener {
            rgFechaConsumo.check(R.id.rbHoy)
        }
        dialog.show()
    }

    private fun vincularVistas() {
        imgProducto = findViewById(R.id.imgProducto)
        txtNombre = findViewById(R.id.txtNombre)
        txtMarca = findViewById(R.id.txtMarca)
        txtNutriScore = findViewById(R.id.txtNutriScore)
        cardVeredicto = findViewById(R.id.cardVeredicto)
        txtVeredictoTitulo = findViewById(R.id.txtVeredictoTitulo)
        txtVeredictoRazones = findViewById(R.id.txtVeredictoRazones)
        progressVeredicto = findViewById(R.id.progressVeredicto)
        seccionAlternativas = findViewById(R.id.seccionAlternativas)
        progressAlternativas = findViewById(R.id.progressAlternativas)
        contenedorAlternativas = findViewById(R.id.contenedorAlternativas)
        txtSinAlternativas = findViewById(R.id.txtSinAlternativas)
        txtKcal = findViewById(R.id.txtKcal)
        txtAzucar = findViewById(R.id.txtAzucar)
        txtSal = findViewById(R.id.txtSal)
        txtGrasa = findViewById(R.id.txtGrasa)
        txtProteina = findViewById(R.id.txtProteina)
        btnConsumi = findViewById(R.id.btnConsumi)
        btnFavorito = findViewById(R.id.btnFavorito)
        progressConsumo = findViewById(R.id.progressConsumo)
        rgFechaConsumo = findViewById(R.id.rgFechaConsumo)
        txtFechaSeleccionada = findViewById(R.id.txtFechaSeleccionada)
    }

    private fun mostrarInfoProducto() {
        val p = producto ?: return

        txtNombre.text = if (p.productName.isNullOrBlank()) "(sin nombre)" else p.productName
        txtMarca.text = "Marca: ${p.brands ?: "-"}"

        val nutri = p.nutriscoreGrade?.uppercase()
        if (!nutri.isNullOrBlank() && nutri != "UNKNOWN" && nutri != "NOT-APPLICABLE") {
            txtNutriScore.text = "  Nutri-Score: $nutri  "
            txtNutriScore.setBackgroundColor(colorNutriscore(nutri))
            txtNutriScore.setTextColor(Color.WHITE)
        } else {
            txtNutriScore.text = "  Nutri-Score: N/D  "
            txtNutriScore.setBackgroundColor(Color.GRAY)
            txtNutriScore.setTextColor(Color.WHITE)
        }

        val url = p.imageFrontUrl ?: p.imageUrl
        if (!url.isNullOrBlank()) {
            Glide.with(imgProducto).load(url).into(imgProducto)
        }

        val n = p.nutriments
        txtKcal.text = n?.energyKcal100g?.let { "${it.toInt()} kcal" } ?: "N/D"
        txtAzucar.text = n?.sugars100g?.let { "%.1f g".format(it) } ?: "N/D"
        txtSal.text = n?.salt100g?.let { "%.2f g".format(it) } ?: "N/D"
        txtGrasa.text = n?.fat100g?.let { "%.1f g".format(it) } ?: "N/D"
        txtProteina.text = n?.proteins100g?.let { "%.1f g".format(it) } ?: "N/D"
    }

    private fun mostrarVeredicto(v: VeredictoEngine.Veredicto) {
        progressVeredicto.visibility = View.GONE
        cardVeredicto.visibility = View.VISIBLE

        val colorFondo = when (v.color) {
            VeredictoEngine.Color.VERDE -> Color.parseColor("#2E7D32")
            VeredictoEngine.Color.AMARILLO -> Color.parseColor("#F57F17")
            VeredictoEngine.Color.ROJO -> Color.parseColor("#C62828")
        }

        cardVeredicto.setCardBackgroundColor(colorFondo)
        txtVeredictoTitulo.text = v.titulo
        txtVeredictoRazones.text = v.razones.joinToString("\n") { "• $it" }
    }

    private fun mostrarVeredictoError(mensaje: String) {
        progressVeredicto.visibility = View.GONE
        cardVeredicto.visibility = View.VISIBLE
        cardVeredicto.setCardBackgroundColor(Color.GRAY)
        txtVeredictoTitulo.text = "No se pudo evaluar"
        txtVeredictoRazones.text = mensaje
    }

    private fun mostrarAlternativas(alternativas: List<Producto>) {
        contenedorAlternativas.removeAllViews()
        for (alt in alternativas) {
            contenedorAlternativas.addView(crearCardAlternativa(alt))
        }
    }

    private fun crearCardAlternativa(alt: Producto): View {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dpToPx(10)) }
            radius = dpToPx(16).toFloat()
            cardElevation = dpToPx(2).toFloat()
            setCardBackgroundColor(ContextCompat.getColor(this@DetalleProductoActivity, R.color.blanco))
            strokeColor = ContextCompat.getColor(this@DetalleProductoActivity, R.color.verde_claro)
            strokeWidth = dpToPx(1)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val intent = Intent(this@DetalleProductoActivity, DetalleProductoActivity::class.java)
                intent.putExtra("producto", alt)
                startActivity(intent)
            }
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
            gravity = Gravity.CENTER_VERTICAL
        }

        val imgView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(70), dpToPx(70))
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(ContextCompat.getColor(this@DetalleProductoActivity, R.color.verde_muy_claro))
        }
        val url = alt.imageFrontUrl ?: alt.imageUrl
        if (!url.isNullOrBlank()) {
            Glide.with(this).load(url).into(imgView)
        }

        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(dpToPx(12), 0, 0, 0) }
        }

        val nombre = TextView(this).apply {
            text = alt.productName ?: "Sin nombre"
            setTextColor(ContextCompat.getColor(this@DetalleProductoActivity, R.color.texto_primario))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }

        val marca = TextView(this).apply {
            text = if (!alt.brands.isNullOrBlank()) alt.brands else "Sin marca"
            setTextColor(ContextCompat.getColor(this@DetalleProductoActivity, R.color.texto_secundario))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dpToPx(2), 0, dpToPx(6)) }
        }

        val badgeContainer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.parseColor("#2E7D32"))
            setPadding(dpToPx(8), dpToPx(3), dpToPx(8), dpToPx(3))
        }
        val badge = TextView(this).apply {
            text = "APTO PARA TI"
            setTextColor(ContextCompat.getColor(this@DetalleProductoActivity, R.color.blanco))
            textSize = 9f
            setTypeface(null, Typeface.BOLD)
        }
        badgeContainer.addView(badge)

        textContainer.addView(nombre)
        textContainer.addView(marca)
        textContainer.addView(badgeContainer)

        container.addView(imgView)
        container.addView(textContainer)

        card.addView(container)
        return card
    }

    private fun colorNutriscore(letter: String): Int = when (letter) {
        "A" -> Color.parseColor("#2E7D32")
        "B" -> Color.parseColor("#66BB6A")
        "C" -> Color.parseColor("#FBC02D")
        "D" -> Color.parseColor("#EF6C00")
        "E" -> Color.parseColor("#C62828")
        else -> Color.GRAY
    }

    private fun dpToPx(dp: Int): Int {
        val scale = resources.displayMetrics.density
        return (dp * scale + 0.5f).toInt()
    }
}
