package com.example.proyectofinal.actividades

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectofinal.R
import com.example.proyectofinal.modelos.UsuarioPerfil
import com.example.proyectofinal.viewmodels.PerfilSaludViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

// PerfilSaludActivity con MVVM
// La carga y el guardado del perfil viven en PerfilSaludViewModel.
// La Activity gestiona la UI del wizard (4 pasos), validaciones y bindings de views.
class PerfilSaludActivity : AppCompatActivity() {

    private val viewModel: PerfilSaludViewModel by viewModels()

    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar

    private var pasoActual = 1
    private val totalPasos = 4

    private var perfilExistente: UsuarioPerfil? = null

    private lateinit var txtIndicador: TextView
    private lateinit var paso1: LinearLayout
    private lateinit var paso2: LinearLayout
    private lateinit var paso3: LinearLayout
    private lateinit var paso4: LinearLayout
    private lateinit var btnAnterior: Button
    private lateinit var btnSiguiente: Button

    private lateinit var edtNombre: EditText
    private lateinit var edtFechaNacimiento: EditText
    private lateinit var rgSexo: RadioGroup
    private lateinit var edtPeso: EditText
    private lateinit var edtAltura: EditText

    private lateinit var cbDiabetes1: CheckBox
    private lateinit var cbDiabetes2: CheckBox
    private lateinit var cbHipertension: CheckBox
    private lateinit var cbColesterol: CheckBox
    private lateinit var cbCeliaquia: CheckBox
    private lateinit var cbCardiovascular: CheckBox
    private lateinit var cbObesidad: CheckBox
    private lateinit var cbHipotiroidismo: CheckBox
    private lateinit var cbAnemia: CheckBox
    private lateinit var cbIntestinoIrritable: CheckBox
    private lateinit var cbEmbarazo: CheckBox
    private lateinit var cbLactancia: CheckBox
    private lateinit var edtOtrasCondiciones: EditText

    private lateinit var cbGluten: CheckBox
    private lateinit var cbLacteos: CheckBox
    private lateinit var cbFrutosSecos: CheckBox
    private lateinit var cbHuevo: CheckBox
    private lateinit var cbMariscos: CheckBox
    private lateinit var cbSoja: CheckBox
    private lateinit var cbPescado: CheckBox
    private lateinit var cbMani: CheckBox
    private lateinit var cbSesamo: CheckBox
    private lateinit var cbSulfitos: CheckBox
    private lateinit var edtOtrasAlergias: EditText

    private lateinit var rgDieta: RadioGroup
    private lateinit var cbBajoSodio: CheckBox
    private lateinit var cbBajoAzucar: CheckBox
    private lateinit var cbSinGluten: CheckBox
    private lateinit var cbBajoGrasa: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_salud)

        auth = FirebaseAuth.getInstance()

        vincularVistas()
        configurarDatePicker()
        configurarNavegacion()
        configurarCerrarSesion()
        mostrarPaso(1)

        // Observamos el perfil existente y el resultado del guardado
        viewModel.perfilExistente.observe(this) { perfil ->
            if (perfil != null) {
                perfilExistente = perfil
                rellenarCampos(perfil)
            }
        }
        viewModel.resultadoGuardado.observe(this) { resultado ->
            when (resultado) {
                is PerfilSaludViewModel.ResultadoGuardado.Cargando -> {
                    progressBar.visibility = View.VISIBLE
                }
                is PerfilSaludViewModel.ResultadoGuardado.Exitoso -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Perfil guardado", Toast.LENGTH_SHORT).show()
                    if (resultado.eraEdicion) {
                        finish()
                    } else {
                        startActivity(Intent(this, MenuActivity::class.java))
                        finishAffinity()
                    }
                    viewModel.limpiarResultado()
                }
                is PerfilSaludViewModel.ResultadoGuardado.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Error al guardar: ${resultado.mensaje}", Toast.LENGTH_LONG).show()
                    viewModel.limpiarResultado()
                }
                is PerfilSaludViewModel.ResultadoGuardado.SinSesion -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Sesión no válida. Vuelve a iniciar sesión.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, InicioSesionActivity::class.java))
                    finish()
                }
                null -> { /* estado inicial, ignoramos */ }
            }
        }

        viewModel.cargarPerfilExistente()
    }

    private fun rellenarCampos(p: UsuarioPerfil) {
        edtNombre.setText(p.nombre)
        edtFechaNacimiento.setText(p.fechaNacimiento)
        when (p.sexo) {
            "masculino" -> rgSexo.check(R.id.rbMasculino)
            "femenino" -> rgSexo.check(R.id.rbFemenino)
            "otro" -> rgSexo.check(R.id.rbOtro)
        }
        p.pesoKg?.takeIf { it > 0 }?.let { edtPeso.setText(it.toString()) }
        p.alturaCm?.takeIf { it > 0 }?.let { edtAltura.setText(it.toString()) }

        cbDiabetes1.isChecked = "diabetes_tipo_1" in p.condiciones
        cbDiabetes2.isChecked = "diabetes_tipo_2" in p.condiciones
        cbHipertension.isChecked = "hipertension" in p.condiciones
        cbColesterol.isChecked = "colesterol_alto" in p.condiciones
        cbCeliaquia.isChecked = "celiaquia" in p.condiciones
        cbCardiovascular.isChecked = "cardiovascular" in p.condiciones
        cbObesidad.isChecked = "obesidad" in p.condiciones
        cbHipotiroidismo.isChecked = "hipotiroidismo" in p.condiciones
        cbAnemia.isChecked = "anemia" in p.condiciones
        cbIntestinoIrritable.isChecked = "intestino_irritable" in p.condiciones
        cbEmbarazo.isChecked = "embarazo" in p.condiciones
        cbLactancia.isChecked = "lactancia" in p.condiciones
        edtOtrasCondiciones.setText(p.otrasCondiciones)

        cbGluten.isChecked = "gluten" in p.alergias
        cbLacteos.isChecked = "lacteos" in p.alergias
        cbFrutosSecos.isChecked = "frutos_secos" in p.alergias
        cbHuevo.isChecked = "huevo" in p.alergias
        cbMariscos.isChecked = "mariscos" in p.alergias
        cbSoja.isChecked = "soja" in p.alergias
        cbPescado.isChecked = "pescado" in p.alergias
        cbMani.isChecked = "mani" in p.alergias
        cbSesamo.isChecked = "sesamo" in p.alergias
        cbSulfitos.isChecked = "sulfitos" in p.alergias
        edtOtrasAlergias.setText(p.otrasAlergias)

        when (p.dieta) {
            "sin_restricciones" -> rgDieta.check(R.id.rbSinRestricciones)
            "vegetariano" -> rgDieta.check(R.id.rbVegetariano)
            "vegano" -> rgDieta.check(R.id.rbVegano)
            "pescatariano" -> rgDieta.check(R.id.rbPescatariano)
            "keto" -> rgDieta.check(R.id.rbKeto)
        }
        cbBajoSodio.isChecked = "bajo_sodio" in p.preferencias
        cbBajoAzucar.isChecked = "bajo_azucar" in p.preferencias
        cbSinGluten.isChecked = "sin_gluten" in p.preferencias
        cbBajoGrasa.isChecked = "bajo_grasa" in p.preferencias
    }

    private fun vincularVistas() {
        txtIndicador = findViewById(R.id.txtIndicador)
        paso1 = findViewById(R.id.paso1)
        paso2 = findViewById(R.id.paso2)
        paso3 = findViewById(R.id.paso3)
        paso4 = findViewById(R.id.paso4)
        btnAnterior = findViewById(R.id.btnAnterior)
        btnSiguiente = findViewById(R.id.btnSiguiente)
        progressBar = findViewById(R.id.progressBar)

        edtNombre = findViewById(R.id.edtNombre)
        edtFechaNacimiento = findViewById(R.id.edtFechaNacimiento)
        rgSexo = findViewById(R.id.rgSexo)
        edtPeso = findViewById(R.id.edtPeso)
        edtAltura = findViewById(R.id.edtAltura)

        cbDiabetes1 = findViewById(R.id.cbDiabetes1)
        cbDiabetes2 = findViewById(R.id.cbDiabetes2)
        cbHipertension = findViewById(R.id.cbHipertension)
        cbColesterol = findViewById(R.id.cbColesterol)
        cbCeliaquia = findViewById(R.id.cbCeliaquia)
        cbCardiovascular = findViewById(R.id.cbCardiovascular)
        cbObesidad = findViewById(R.id.cbObesidad)
        cbHipotiroidismo = findViewById(R.id.cbHipotiroidismo)
        cbAnemia = findViewById(R.id.cbAnemia)
        cbIntestinoIrritable = findViewById(R.id.cbIntestinoIrritable)
        cbEmbarazo = findViewById(R.id.cbEmbarazo)
        cbLactancia = findViewById(R.id.cbLactancia)
        edtOtrasCondiciones = findViewById(R.id.edtOtrasCondiciones)

        cbGluten = findViewById(R.id.cbGluten)
        cbLacteos = findViewById(R.id.cbLacteos)
        cbFrutosSecos = findViewById(R.id.cbFrutosSecos)
        cbHuevo = findViewById(R.id.cbHuevo)
        cbMariscos = findViewById(R.id.cbMariscos)
        cbSoja = findViewById(R.id.cbSoja)
        cbPescado = findViewById(R.id.cbPescado)
        cbMani = findViewById(R.id.cbMani)
        cbSesamo = findViewById(R.id.cbSesamo)
        cbSulfitos = findViewById(R.id.cbSulfitos)
        edtOtrasAlergias = findViewById(R.id.edtOtrasAlergias)

        rgDieta = findViewById(R.id.rgDieta)
        cbBajoSodio = findViewById(R.id.cbBajoSodio)
        cbBajoAzucar = findViewById(R.id.cbBajoAzucar)
        cbSinGluten = findViewById(R.id.cbSinGluten)
        cbBajoGrasa = findViewById(R.id.cbBajoGrasa)
    }

    private fun configurarDatePicker() {
        edtFechaNacimiento.setOnClickListener { abrirDatePicker() }
        edtFechaNacimiento.isFocusable = false
        edtFechaNacimiento.isClickable = true
    }

    private fun abrirDatePicker() {
        val calendario = Calendar.getInstance()
        calendario.add(Calendar.YEAR, -25)
        DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val fecha = String.format("%04d-%02d-%02d", anio, mes + 1, dia)
                edtFechaNacimiento.setText(fecha)
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun configurarNavegacion() {
        btnSiguiente.setOnClickListener { avanzarPaso() }
        btnAnterior.setOnClickListener { retrocederPaso() }
    }

    private fun configurarCerrarSesion() {
        val btnCerrarSesion = findViewById<View>(R.id.txtCerrarSesion)
        btnCerrarSesion.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, InicioSesionActivity::class.java))
            finishAffinity()
        }
    }

    private fun mostrarPaso(paso: Int) {
        pasoActual = paso
        paso1.visibility = if (paso == 1) View.VISIBLE else View.GONE
        paso2.visibility = if (paso == 2) View.VISIBLE else View.GONE
        paso3.visibility = if (paso == 3) View.VISIBLE else View.GONE
        paso4.visibility = if (paso == 4) View.VISIBLE else View.GONE

        val titulos = listOf("Datos basicos", "Condiciones de salud", "Alergias", "Dieta y preferencias")
        txtIndicador.text = "Paso $paso de $totalPasos - ${titulos[paso - 1]}"

        btnAnterior.visibility = if (paso == 1) View.INVISIBLE else View.VISIBLE
        btnSiguiente.text = if (paso == totalPasos) "Guardar" else "Siguiente"
    }

    private fun avanzarPaso() {
        if (!validarPaso(pasoActual)) return
        if (pasoActual == totalPasos) {
            guardarPerfil()
        } else {
            mostrarPaso(pasoActual + 1)
        }
    }

    private fun retrocederPaso() {
        if (pasoActual > 1) mostrarPaso(pasoActual - 1)
    }

    private fun validarPaso(paso: Int): Boolean {
        when (paso) {
            1 -> {
                if (edtFechaNacimiento.text.toString().isBlank()) {
                    Toast.makeText(this, "Selecciona tu fecha de nacimiento", Toast.LENGTH_SHORT).show()
                    return false
                }
                if (rgSexo.checkedRadioButtonId == -1) {
                    Toast.makeText(this, "Selecciona tu sexo", Toast.LENGTH_SHORT).show()
                    return false
                }
            }
        }
        return true
    }

    private fun guardarPerfil() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Sesión no válida. Vuelve a iniciar sesión.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, InicioSesionActivity::class.java))
            finish()
            return
        }

        val perfil = construirPerfilDesdeVistas(user.uid, user.email ?: "")
        viewModel.guardarPerfil(perfil)
    }

    private fun construirPerfilDesdeVistas(uid: String, email: String): UsuarioPerfil {
        val sexo = when (rgSexo.checkedRadioButtonId) {
            R.id.rbMasculino -> "masculino"
            R.id.rbFemenino -> "femenino"
            R.id.rbOtro -> "otro"
            else -> ""
        }

        val condiciones = mutableListOf<String>()
        if (cbDiabetes1.isChecked) condiciones.add("diabetes_tipo_1")
        if (cbDiabetes2.isChecked) condiciones.add("diabetes_tipo_2")
        if (cbHipertension.isChecked) condiciones.add("hipertension")
        if (cbColesterol.isChecked) condiciones.add("colesterol_alto")
        if (cbCeliaquia.isChecked) condiciones.add("celiaquia")
        if (cbCardiovascular.isChecked) condiciones.add("cardiovascular")
        if (cbObesidad.isChecked) condiciones.add("obesidad")
        if (cbHipotiroidismo.isChecked) condiciones.add("hipotiroidismo")
        if (cbAnemia.isChecked) condiciones.add("anemia")
        if (cbIntestinoIrritable.isChecked) condiciones.add("intestino_irritable")
        if (cbEmbarazo.isChecked) condiciones.add("embarazo")
        if (cbLactancia.isChecked) condiciones.add("lactancia")

        val alergias = mutableListOf<String>()
        if (cbGluten.isChecked) alergias.add("gluten")
        if (cbLacteos.isChecked) alergias.add("lacteos")
        if (cbFrutosSecos.isChecked) alergias.add("frutos_secos")
        if (cbHuevo.isChecked) alergias.add("huevo")
        if (cbMariscos.isChecked) alergias.add("mariscos")
        if (cbSoja.isChecked) alergias.add("soja")
        if (cbPescado.isChecked) alergias.add("pescado")
        if (cbMani.isChecked) alergias.add("mani")
        if (cbSesamo.isChecked) alergias.add("sesamo")
        if (cbSulfitos.isChecked) alergias.add("sulfitos")

        val dieta = when (rgDieta.checkedRadioButtonId) {
            R.id.rbSinRestricciones -> "sin_restricciones"
            R.id.rbVegetariano -> "vegetariano"
            R.id.rbVegano -> "vegano"
            R.id.rbPescatariano -> "pescatariano"
            R.id.rbKeto -> "keto"
            else -> "sin_restricciones"
        }

        val preferencias = mutableListOf<String>()
        if (cbBajoSodio.isChecked) preferencias.add("bajo_sodio")
        if (cbBajoAzucar.isChecked) preferencias.add("bajo_azucar")
        if (cbSinGluten.isChecked) preferencias.add("sin_gluten")
        if (cbBajoGrasa.isChecked) preferencias.add("bajo_grasa")

        val fechaCreacionOriginal = perfilExistente?.fechaCreacion?.takeIf { it > 0L }
            ?: System.currentTimeMillis()

        return UsuarioPerfil(
            uid = uid,
            email = email,
            nombre = edtNombre.text.toString().trim(),
            fechaNacimiento = edtFechaNacimiento.text.toString().trim(),
            sexo = sexo,
            pesoKg = edtPeso.text.toString().trim().toDoubleOrNull(),
            alturaCm = edtAltura.text.toString().trim().toIntOrNull(),
            condiciones = condiciones,
            otrasCondiciones = edtOtrasCondiciones.text.toString().trim(),
            alergias = alergias,
            otrasAlergias = edtOtrasAlergias.text.toString().trim(),
            dieta = dieta,
            preferencias = preferencias,
            fechaCreacion = fechaCreacionOriginal
        )
    }
}
