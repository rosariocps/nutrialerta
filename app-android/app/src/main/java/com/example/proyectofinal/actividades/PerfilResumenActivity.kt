package com.example.proyectofinal.actividades

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.proyectofinal.R
import com.example.proyectofinal.modelos.UsuarioPerfil
import com.example.proyectofinal.utilidades.NavHelper
import com.example.proyectofinal.viewmodels.PerfilResumenViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// PerfilResumenActivity con MVVM: la carga del perfil vive en el ViewModel
class PerfilResumenActivity : AppCompatActivity() {

    private val TAG = "PerfilResumen"

    private val viewModel: PerfilResumenViewModel by viewModels()

    private lateinit var txtInicial: TextView
    private lateinit var txtNombre: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var txtFechaNacimiento: TextView
    private lateinit var txtSexo: TextView
    private lateinit var txtPeso: TextView
    private lateinit var txtAltura: TextView
    private lateinit var contenedorImc: LinearLayout
    private lateinit var dividerImc: View
    private lateinit var txtImc: TextView
    private lateinit var flexCondiciones: ChipGroup
    private lateinit var flexAlergias: ChipGroup
    private lateinit var txtDieta: TextView
    private lateinit var flexPreferencias: ChipGroup
    private lateinit var btnEditar: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_resumen)

        vincularVistas()

        btnEditar.setOnClickListener {
            startActivity(Intent(this, PerfilSaludActivity::class.java))
        }

        NavHelper.setupBottomNav(this, R.id.nav_perfil)

        // Observamos el estado del ViewModel
        viewModel.datos.observe(this) { datos ->
            if (datos != null) {
                mostrarPerfil(datos.perfil, datos.correoUsuario)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarPerfil()
    }

    private fun vincularVistas() {
        txtInicial = findViewById(R.id.txtInicial)
        txtNombre = findViewById(R.id.txtNombre)
        txtCorreo = findViewById(R.id.txtCorreo)
        txtFechaNacimiento = findViewById(R.id.txtFechaNacimiento)
        txtSexo = findViewById(R.id.txtSexo)
        txtPeso = findViewById(R.id.txtPeso)
        txtAltura = findViewById(R.id.txtAltura)
        contenedorImc = findViewById(R.id.contenedorImc)
        dividerImc = findViewById(R.id.dividerImc)
        txtImc = findViewById(R.id.txtImc)
        flexCondiciones = findViewById(R.id.flexCondiciones)
        flexAlergias = findViewById(R.id.flexAlergias)
        txtDieta = findViewById(R.id.txtDieta)
        flexPreferencias = findViewById(R.id.flexPreferencias)
        btnEditar = findViewById(R.id.btnEditar)
    }

    private fun mostrarPerfil(perfil: UsuarioPerfil, correoUsuario: String?) {
        // Cabecera
        val nombre = perfil.nombre.ifBlank { "Sin nombre" }
        txtNombre.text = nombre
        txtInicial.text = obtenerInicial(nombre)
        txtCorreo.text = correoUsuario ?: perfil.email

        // Fecha de nacimiento
        val fechaTexto = if (perfil.fechaNacimiento.isBlank()) "—" else {
            val edad = calcularEdad(perfil.fechaNacimiento)
            if (edad != null) "${perfil.fechaNacimiento} ($edad años)" else perfil.fechaNacimiento
        }
        txtFechaNacimiento.text = fechaTexto

        // Sexo
        txtSexo.text = when (perfil.sexo.lowercase()) {
            "femenino", "f" -> "Femenino"
            "masculino", "m" -> "Masculino"
            "otro" -> "Otro"
            "" -> "—"
            else -> perfil.sexo
        }
        // (los códigos internos se mantienen sin tildes, solo cambia lo visible)

        // Peso
        txtPeso.text = perfil.pesoKg?.let { "%.1f kg".format(it) } ?: "—"

        // Altura
        txtAltura.text = perfil.alturaCm?.let {
            val metros = it / 100.0
            "%.2f m".format(metros)
        } ?: "—"

        // IMC
        if (perfil.pesoKg != null && perfil.alturaCm != null && perfil.alturaCm > 0) {
            val alturaM = perfil.alturaCm / 100.0
            val imc = perfil.pesoKg / (alturaM * alturaM)
            val categoria = categorizarImc(imc)
            txtImc.text = "%.1f  ·  %s".format(imc, categoria)
            contenedorImc.visibility = View.VISIBLE
            dividerImc.visibility = View.VISIBLE
        } else {
            contenedorImc.visibility = View.GONE
            dividerImc.visibility = View.GONE
        }

        // Condiciones
        mostrarChips(flexCondiciones, mapearCondiciones(perfil.condiciones, perfil.otrasCondiciones), "Ninguna condicion registrada")

        // Alergias
        mostrarChips(flexAlergias, mapearAlergias(perfil.alergias, perfil.otrasAlergias), "Ninguna alergia registrada")

        // Dieta
        txtDieta.text = mapearDieta(perfil.dieta)

        // Preferencias
        mostrarChips(flexPreferencias, mapearPreferencias(perfil.preferencias), "Sin preferencias adicionales")
    }

    private fun obtenerInicial(nombre: String): String {
        if (nombre.isBlank()) return "?"
        val partes = nombre.trim().split(" ").filter { it.isNotBlank() }
        return when {
            partes.isEmpty() -> "?"
            partes.size == 1 -> partes[0].first().uppercase()
            else -> "${partes[0].first().uppercase()}${partes[1].first().uppercase()}"
        }
    }

    private fun calcularEdad(fechaNac: String): Int? {
        return try {
            val posiblesFormatos = listOf(
                "dd/MM/yyyy",
                "yyyy-MM-dd",
                "dd-MM-yyyy",
                "MM/dd/yyyy"
            )
            var fecha: Date? = null
            for (formato in posiblesFormatos) {
                try {
                    fecha = SimpleDateFormat(formato, Locale.getDefault()).parse(fechaNac)
                    if (fecha != null) break
                } catch (e: Exception) { }
            }
            if (fecha == null) return null

            val ahora = Calendar.getInstance()
            val nac = Calendar.getInstance()
            nac.time = fecha
            var edad = ahora.get(Calendar.YEAR) - nac.get(Calendar.YEAR)
            if (ahora.get(Calendar.DAY_OF_YEAR) < nac.get(Calendar.DAY_OF_YEAR)) edad--
            edad
        } catch (e: Exception) { null }
    }

    private fun categorizarImc(imc: Double): String = when {
        imc < 18.5 -> "Bajo peso"
        imc < 25 -> "Normal"
        imc < 30 -> "Sobrepeso"
        imc < 35 -> "Obesidad grado I"
        imc < 40 -> "Obesidad grado II"
        else -> "Obesidad grado III"
    }

    private fun mostrarChips(container: ChipGroup, items: List<String>, mensajeVacio: String) {
        container.removeAllViews()

        if (items.isEmpty()) {
            val txt = TextView(this).apply {
                text = mensajeVacio
                setTextColor(ContextCompat.getColor(this@PerfilResumenActivity, R.color.texto_secundario))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setPadding(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4))
                setTypeface(null, Typeface.ITALIC)
            }
            container.addView(txt)
            return
        }

        for (item in items) {
            val chip = Chip(this).apply {
                text = item
                isCheckable = false
                isClickable = false
                setChipBackgroundColorResource(R.color.verde_muy_claro)
                setTextColor(ContextCompat.getColor(this@PerfilResumenActivity, R.color.verde_oscuro))
                setChipStrokeColorResource(R.color.verde_claro)
                chipStrokeWidth = dpToPx(1).toFloat()
                textSize = 12f
            }
            container.addView(chip)
        }
    }

    private fun mapearCondiciones(codigos: List<String>, otras: String): List<String> {
        val nombres = codigos.mapNotNull { codigo ->
            when (codigo) {
                "diabetes1", "diabetes_tipo_1" -> "Diabetes tipo 1"
                "diabetes2", "diabetes_tipo_2" -> "Diabetes tipo 2"
                "diabetes" -> "Diabetes"
                "hipertension" -> "Hipertensión"
                "colesterol_alto", "colesterol" -> "Colesterol alto"
                "celiaquia" -> "Celiaquía"
                "cardiovascular" -> "Cardiovascular"
                "obesidad" -> "Obesidad"
                "hipotiroidismo" -> "Hipotiroidismo"
                "anemia" -> "Anemia"
                "intestino_irritable" -> "Intestino irritable"
                "embarazo" -> "Embarazo"
                "lactancia" -> "Lactancia"
                else -> codigo
            }
        }
        val lista = nombres.toMutableList()
        if (otras.isNotBlank()) lista.add(otras)
        return lista
    }

    private fun mapearAlergias(codigos: List<String>, otras: String): List<String> {
        val nombres = codigos.mapNotNull { codigo ->
            when (codigo) {
                "gluten" -> "Gluten"
                "lacteos" -> "Lácteos"
                "frutos_secos" -> "Frutos secos"
                "huevo" -> "Huevo"
                "mariscos" -> "Mariscos"
                "soja" -> "Soja"
                "pescado" -> "Pescado"
                "mani" -> "Maní / cacahuete"
                "sesamo" -> "Sésamo"
                "sulfitos" -> "Sulfitos"
                else -> codigo
            }
        }
        val lista = nombres.toMutableList()
        if (otras.isNotBlank()) lista.add(otras)
        return lista
    }

    private fun mapearDieta(codigo: String): String = when (codigo.lowercase()) {
        "sin_restricciones", "" -> "Sin restricciones"
        "vegetariano", "vegetariana" -> "Vegetariana"
        "vegano", "vegana" -> "Vegana"
        "pescatariano", "pescatariana" -> "Pescatariana"
        else -> codigo
    }

    private fun mapearPreferencias(codigos: List<String>): List<String> {
        return codigos.mapNotNull { codigo ->
            when (codigo) {
                "bajo_sodio" -> "Bajo en sodio"
                "bajo_azucar" -> "Bajo en azúcar"
                "sin_gluten" -> "Sin gluten"
                "bajo_grasa" -> "Bajo en grasa"
                else -> codigo
            }
        }
    }

    private fun dpToPx(dp: Int): Int {
        val scale = resources.displayMetrics.density
        return (dp * scale + 0.5f).toInt()
    }
}
