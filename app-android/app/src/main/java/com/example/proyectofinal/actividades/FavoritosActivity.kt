package com.example.proyectofinal.actividades

import android.content.Intent
import android.graphics.Color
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
import com.example.proyectofinal.modelos.FavoritoRegistro
import com.example.proyectofinal.modelos.Nutrimentos
import com.example.proyectofinal.modelos.Producto
import com.example.proyectofinal.utilidades.NavHelper
import com.example.proyectofinal.viewmodels.FavoritosViewModel

// FavoritosActivity con MVVM: la carga de datos vive en FavoritosViewModel
class FavoritosActivity : AppCompatActivity() {

    private val viewModel: FavoritosViewModel by viewModels()

    private lateinit var recycler: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var adapter: FavoritosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favoritos)

        recycler = findViewById(R.id.recyclerFavoritos)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)

        adapter = FavoritosAdapter { favorito -> abrirDetalle(favorito) }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        NavHelper.setupBottomNav(this, R.id.nav_favoritos)

        observarViewModel()
        viewModel.cargarFavoritos()
    }

    private fun observarViewModel() {
        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
        }
        viewModel.favoritos.observe(this) { lista ->
            if (lista.isEmpty()) {
                txtEmpty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                txtEmpty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.setData(lista)
            }
        }
        viewModel.error.observe(this) { msg ->
            if (msg != null) Toast.makeText(this, "Error: $msg", Toast.LENGTH_LONG).show()
        }
    }

    private fun abrirDetalle(fav: FavoritoRegistro) {
        val producto = Producto(
            code = fav.codigo,
            productName = fav.nombre,
            brands = fav.marca,
            categories = null,
            nutriscoreGrade = fav.nutriscoreGrade,
            imageUrl = fav.imagenUrl,
            imageFrontUrl = fav.imagenUrl,
            ingredientsText = fav.ingredientesText,
            nutriments = Nutrimentos(
                energyKcal100g = fav.kcal100g,
                sugars100g = fav.azucar100g,
                salt100g = fav.sal100g,
                fat100g = fav.grasa100g,
                proteins100g = fav.proteinas100g
            )
        )
        val intent = Intent(this, DetalleProductoActivity::class.java)
        intent.putExtra("producto", producto)
        startActivity(intent)
    }
}

class FavoritosAdapter(
    private val onItemClick: (FavoritoRegistro) -> Unit = {}
) : RecyclerView.Adapter<FavoritosAdapter.VH>() {

    private val items = mutableListOf<FavoritoRegistro>()

    fun setData(nuevos: List<FavoritoRegistro>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorito, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.bind(item)
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val img: ImageView = view.findViewById(R.id.imgProducto)
        private val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        private val txtMarca: TextView = view.findViewById(R.id.txtMarca)
        private val txtNutri: TextView = view.findViewById(R.id.txtNutri)

        fun bind(fav: FavoritoRegistro) {
            txtNombre.text = fav.nombre.ifBlank { "(sin nombre)" }
            txtMarca.text = "Marca: ${fav.marca.ifBlank { "-" }}"

            val nutri = fav.nutriscoreGrade.uppercase()
            if (nutri.isNotBlank() && nutri != "UNKNOWN" && nutri != "NOT-APPLICABLE") {
                txtNutri.text = "  Nutri-Score: $nutri  "
                txtNutri.setBackgroundColor(colorNutriscore(nutri))
                txtNutri.setTextColor(Color.WHITE)
            } else {
                txtNutri.text = "  Nutri-Score: N/D  "
                txtNutri.setBackgroundColor(Color.GRAY)
                txtNutri.setTextColor(Color.WHITE)
            }

            if (fav.imagenUrl.isNotBlank()) {
                Glide.with(img).load(fav.imagenUrl).into(img)
            } else {
                img.setImageDrawable(null)
            }
        }

        private fun colorNutriscore(letter: String): Int = when (letter) {
            "A" -> Color.parseColor("#2E7D32")
            "B" -> Color.parseColor("#66BB6A")
            "C" -> Color.parseColor("#FBC02D")
            "D" -> Color.parseColor("#EF6C00")
            "E" -> Color.parseColor("#C62828")
            else -> Color.GRAY
        }
    }
}
