package com.example.proyectofinal.actividades

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.proyectofinal.R
import com.example.proyectofinal.modelos.ConsumoRegistro
import com.example.proyectofinal.modelos.Nutrimentos
import com.example.proyectofinal.modelos.Producto
import com.example.proyectofinal.utilidades.NavHelper
import com.example.proyectofinal.viewmodels.HistorialViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// HistorialActivity con MVVM: la carga de consumos vive en el HistorialViewModel
class HistorialActivity : AppCompatActivity() {

    private val viewModel: HistorialViewModel by viewModels()

    private lateinit var recycler: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var txtResumen: TextView
    private lateinit var adapter: HistorialAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        recycler = findViewById(R.id.recyclerHistorial)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)
        txtResumen = findViewById(R.id.txtResumen)

        adapter = HistorialAdapter { consumo -> abrirDetalle(consumo) }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        NavHelper.setupBottomNav(this, R.id.nav_historial)

        observarViewModel()
        viewModel.cargarHistorial()
    }

    private fun observarViewModel() {
        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
        }
        viewModel.consumos.observe(this) { lista ->
            if (lista.isEmpty()) {
                txtEmpty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
                txtResumen.text = "Lo que has consumido"
            } else {
                txtEmpty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                txtResumen.text = "${lista.size} productos registrados"
                adapter.setData(lista)
            }
        }
        viewModel.error.observe(this) { msg ->
            if (msg != null) Toast.makeText(this, "Error: $msg", Toast.LENGTH_LONG).show()
        }
    }

    private fun abrirDetalle(c: ConsumoRegistro) {
        val producto = Producto(
            code = c.codigo,
            productName = c.nombre,
            brands = c.marca,
            categories = null,
            nutriscoreGrade = c.nutriscoreGrade,
            imageUrl = c.imagenUrl,
            imageFrontUrl = c.imagenUrl,
            ingredientsText = c.ingredientesText,
            nutriments = Nutrimentos(
                energyKcal100g = c.kcal100g,
                sugars100g = c.azucar100g,
                salt100g = c.sal100g,
                fat100g = c.grasa100g,
                proteins100g = c.proteinas100g
            )
        )
        val intent = Intent(this, DetalleProductoActivity::class.java)
        intent.putExtra("producto", producto)
        startActivity(intent)
    }
}

class HistorialAdapter(
    private val onItemClick: (ConsumoRegistro) -> Unit = {}
) : RecyclerView.Adapter<HistorialAdapter.VH>() {

    private val items = mutableListOf<ConsumoRegistro>()
    private val fmt = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale("es", "ES"))

    fun setData(nuevos: List<ConsumoRegistro>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_historial, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.bind(item, fmt)
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val img: ImageView = view.findViewById(R.id.imgProducto)
        private val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        private val txtFecha: TextView = view.findViewById(R.id.txtFecha)
        private val vwVeredicto: View = view.findViewById(R.id.vwVeredicto)
        private val txtDatos: TextView = view.findViewById(R.id.txtDatos)

        fun bind(c: ConsumoRegistro, fmt: SimpleDateFormat) {
            txtNombre.text = c.nombre.ifBlank { "(sin nombre)" }
            txtFecha.text = fmt.format(Date(c.timestamp))

            val color = when (c.veredictoColor) {
                "VERDE" -> Color.parseColor("#2E7D32")
                "AMARILLO" -> Color.parseColor("#F57F17")
                "ROJO" -> Color.parseColor("#C62828")
                else -> Color.parseColor("#9CA3AF")
            }
            val circulo = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
            }
            vwVeredicto.background = circulo

            val kcal = c.kcal100g?.let { "${it.toInt()} kcal" } ?: "-"
            val azucar = c.azucar100g?.let { "%.1f g azúcar".format(it) } ?: "-"
            txtDatos.text = "$kcal · $azucar"

            if (c.imagenUrl.isNotBlank()) {
                Glide.with(img).load(c.imagenUrl).into(img)
            } else {
                img.setImageDrawable(null)
            }
        }
    }
}
