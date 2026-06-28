package com.example.proyectofinal.actividades

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectofinal.R
import com.example.proyectofinal.utilidades.NavHelper
import com.example.proyectofinal.viewmodels.EstadisticasViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.firebase.auth.FirebaseAuth

// EstadisticasActivity aplica el patron MVVM:
// - Toda la logica (cargar perfil, calcular metricas, agregar por dia) vive en EstadisticasViewModel
// - La Activity solo observa el estado y dibuja las graficas
class EstadisticasActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val viewModel: EstadisticasViewModel by viewModels()

    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var barChart: BarChart
    private lateinit var veredictosChart: BarChart

    private lateinit var txtEnfoqueTitulo: TextView
    private lateinit var txtEnfoqueSubtitulo: TextView
    private lateinit var txtTotalPrincipal: TextView
    private lateinit var txtMetaPrincipal: TextView

    private lateinit var txtTotalAzucar: TextView
    private lateinit var txtTotalSodio: TextView
    private lateinit var txtTotalGrasa: TextView
    private lateinit var txtTotalKcal: TextView
    private lateinit var txtEstadoAzucar: TextView
    private lateinit var txtEstadoSodio: TextView
    private lateinit var txtEstadoGrasa: TextView
    private lateinit var txtEstadoKcal: TextView

    private lateinit var txtTopProducto: TextView
    private lateinit var txtTopProductoDetalle: TextView
    private lateinit var txtMejorDia: TextView
    private lateinit var txtMejorDiaDetalle: TextView
    private lateinit var txtRacha: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estadisticas)

        auth = FirebaseAuth.getInstance()

        vincularVistas()
        observarViewModel()

        NavHelper.setupBottomNav(this, R.id.nav_estadisticas)

        val user = auth.currentUser
        if (user != null) {
            viewModel.cargar(user.uid)
        }
    }

    private fun vincularVistas() {
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)
        barChart = findViewById(R.id.barChart)
        veredictosChart = findViewById(R.id.veredictosChart)

        txtEnfoqueTitulo = findViewById(R.id.txtEnfoqueTitulo)
        txtEnfoqueSubtitulo = findViewById(R.id.txtEnfoqueSubtitulo)
        txtTotalPrincipal = findViewById(R.id.txtTotalPrincipal)
        txtMetaPrincipal = findViewById(R.id.txtMetaPrincipal)

        txtTotalAzucar = findViewById(R.id.txtTotalAzucar)
        txtTotalSodio = findViewById(R.id.txtTotalSodio)
        txtTotalGrasa = findViewById(R.id.txtTotalGrasa)
        txtTotalKcal = findViewById(R.id.txtTotalKcal)
        txtEstadoAzucar = findViewById(R.id.txtEstadoAzucar)
        txtEstadoSodio = findViewById(R.id.txtEstadoSodio)
        txtEstadoGrasa = findViewById(R.id.txtEstadoGrasa)
        txtEstadoKcal = findViewById(R.id.txtEstadoKcal)

        txtTopProducto = findViewById(R.id.txtTopProducto)
        txtTopProductoDetalle = findViewById(R.id.txtTopProductoDetalle)
        txtMejorDia = findViewById(R.id.txtMejorDia)
        txtMejorDiaDetalle = findViewById(R.id.txtMejorDiaDetalle)
        txtRacha = findViewById(R.id.txtRacha)
    }

    private fun observarViewModel() {
        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.vacio.observe(this) { vacio ->
            txtEmpty.visibility = if (vacio) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { msg ->
            if (msg != null) Toast.makeText(this, "Error: $msg", Toast.LENGTH_LONG).show()
        }

        viewModel.estado.observe(this) { estado ->
            if (estado != null) dibujar(estado)
        }
    }

    private fun dibujar(e: EstadisticasViewModel.EstadisticasEstado) {
        // Enfoque principal
        txtEnfoqueTitulo.text = e.enfoqueTitulo
        txtEnfoqueSubtitulo.text = e.enfoqueSubtitulo
        txtTotalPrincipal.text = e.totalPrincipal
        txtMetaPrincipal.text = e.metaPrincipal

        // Grafico principal
        dibujarGraficoPrincipal(e.valoresPrincipalPorDia, e.diasLabels, e.metrica)

        // Resumen nutricional
        txtTotalAzucar.text = "%.1f g".format(e.totalAzucar)
        txtTotalSodio.text = "%.2f g".format(e.totalSodio)
        txtTotalGrasa.text = "%.1f g".format(e.totalGrasa)
        txtTotalKcal.text = "${e.totalKcal.toInt()} kcal"

        aplicarEstado(txtTotalAzucar, txtEstadoAzucar, e.totalAzucar, 175.0)
        aplicarEstado(txtTotalSodio, txtEstadoSodio, e.totalSodio, 35.0)
        aplicarEstado(txtTotalGrasa, txtEstadoGrasa, e.totalGrasa, 420.0)
        aplicarEstado(txtTotalKcal, txtEstadoKcal, e.totalKcal, 14000.0)

        // Grafico de veredictos
        dibujarGraficoVeredictos(e.verdesPorDia, e.amarillosPorDia, e.rojosPorDia, e.diasLabels)

        // Insights
        if (e.topProducto != null) {
            txtTopProducto.text = e.topProducto.first
            val veces = e.topProducto.second
            txtTopProductoDetalle.text = if (veces == 1) "1 vez" else "$veces veces"
        } else {
            txtTopProducto.text = "Sin datos"
            txtTopProductoDetalle.text = ""
        }

        if (e.mejorDia != null) {
            txtMejorDia.text = e.mejorDia.first
            val aptos = e.mejorDia.second
            txtMejorDiaDetalle.text = if (aptos == 1) "1 apto" else "$aptos aptos"
        } else {
            txtMejorDia.text = "Sin aptos"
            txtMejorDiaDetalle.text = ""
        }

        txtRacha.text = "${e.diasSaludables} días"
    }

    private fun aplicarEstado(txtValor: TextView, txtEstado: TextView, valor: Double, meta: Double) {
        val porcentaje = if (meta > 0) valor / meta else 0.0
        val (color, etiqueta) = when {
            porcentaje > 1.0 -> Color.parseColor("#C62828") to "Superado"
            porcentaje > 0.8 -> Color.parseColor("#EF6C00") to "Cerca del límite"
            porcentaje > 0.0 -> Color.parseColor("#2E7D32") to "Dentro del límite"
            else -> Color.parseColor("#6B7280") to "Sin datos"
        }
        txtValor.setTextColor(color)
        txtEstado.text = etiqueta
        txtEstado.setTextColor(color)
    }

    private fun dibujarGraficoPrincipal(
        valores: FloatArray,
        diasLabels: List<String>,
        metrica: EstadisticasViewModel.MetricaPrincipal
    ) {
        val (label, colorBarra) = when (metrica) {
            EstadisticasViewModel.MetricaPrincipal.AZUCAR -> "Azúcar (g)" to Color.parseColor("#EF6C00")
            EstadisticasViewModel.MetricaPrincipal.SODIO -> "Sodio (g)" to Color.parseColor("#1976D2")
            EstadisticasViewModel.MetricaPrincipal.GRASA -> "Grasas (g)" to Color.parseColor("#8E24AA")
            EstadisticasViewModel.MetricaPrincipal.CALORIAS -> "Calorías (kcal)" to Color.parseColor("#43A047")
        }

        val entries = valores.mapIndexed { idx, v -> BarEntry(idx.toFloat(), v) }
        val dataSet = BarDataSet(entries, label).apply {
            color = colorBarra
            valueTextSize = 10f
        }
        val data = BarData(dataSet)
        data.barWidth = 0.7f

        barChart.data = data
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(diasLabels)
        barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        barChart.xAxis.granularity = 1f
        barChart.xAxis.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.description.isEnabled = false
        barChart.setFitBars(true)
        barChart.animateY(500)
        barChart.invalidate()
    }

    private fun dibujarGraficoVeredictos(
        verdes: FloatArray, amarillos: FloatArray, rojos: FloatArray, diasLabels: List<String>
    ) {
        val entries = mutableListOf<BarEntry>()
        for (i in 0..6) {
            entries.add(
                BarEntry(
                    i.toFloat(),
                    floatArrayOf(verdes[i], amarillos[i], rojos[i])
                )
            )
        }

        val dataSet = BarDataSet(entries, "").apply {
            colors = listOf(
                Color.parseColor("#2E7D32"),
                Color.parseColor("#F57F17"),
                Color.parseColor("#C62828")
            )
            stackLabels = arrayOf("Aptos", "Moderados", "A evitar")
            valueTextSize = 9f
        }
        val data = BarData(dataSet)
        data.barWidth = 0.6f
        data.setValueFormatter(object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return if (value > 0) value.toInt().toString() else ""
            }
        })

        veredictosChart.data = data
        veredictosChart.xAxis.valueFormatter = IndexAxisValueFormatter(diasLabels)
        veredictosChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        veredictosChart.xAxis.granularity = 1f
        veredictosChart.xAxis.setDrawGridLines(false)
        veredictosChart.axisRight.isEnabled = false
        veredictosChart.description.isEnabled = false
        veredictosChart.setFitBars(true)
        veredictosChart.legend.textSize = 11f
        veredictosChart.animateY(500)
        veredictosChart.invalidate()
    }
}
