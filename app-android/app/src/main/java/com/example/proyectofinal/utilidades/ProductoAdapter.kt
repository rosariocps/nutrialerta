package com.example.proyectofinal.utilidades

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.proyectofinal.R
import com.example.proyectofinal.modelos.Producto

class ProductoAdapter(
    private val onItemClick: (Producto) -> Unit = {}
) : RecyclerView.Adapter<ProductoAdapter.ProdViewHolder>() {

    private val items = mutableListOf<Producto>()

    fun setData(nuevos: List<Producto>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }

    fun addProducto(p: Producto) {
        items.add(0, p)
        notifyItemInserted(0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProdViewHolder(v)
    }

    override fun onBindViewHolder(holder: ProdViewHolder, position: Int) {
        val producto = items[position]
        holder.bind(producto)
        holder.itemView.setOnClickListener { onItemClick(producto) }
    }

    override fun getItemCount(): Int = items.size

    class ProdViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val img: ImageView = view.findViewById(R.id.imgProducto)
        private val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        private val txtMarca: TextView = view.findViewById(R.id.txtMarca)
        private val txtNutri: TextView = view.findViewById(R.id.txtNutri)
        private val txtDatos: TextView = view.findViewById(R.id.txtDatos)

        fun bind(p: Producto) {
            txtNombre.text = if (p.productName.isNullOrBlank()) "(sin nombre)" else p.productName
            txtMarca.text = "Marca: ${p.brands ?: "-"}"

            val nutri = p.nutriscoreGrade?.uppercase()
            if (!nutri.isNullOrBlank() && nutri != "UNKNOWN" && nutri != "NOT-APPLICABLE") {
                txtNutri.text = "  Nutri-Score: $nutri  "
                txtNutri.setBackgroundColor(colorForNutriscore(nutri))
                txtNutri.setTextColor(Color.WHITE)
            } else {
                txtNutri.text = "  Nutri-Score: N/D  "
                txtNutri.setBackgroundColor(Color.GRAY)
                txtNutri.setTextColor(Color.WHITE)
            }

            val n = p.nutriments
            val kcal = n?.energyKcal100g?.let { "${it.toInt()} kcal" } ?: "-"
            val azucar = n?.sugars100g?.let { "%.1f g azúcar".format(it) } ?: "-"
            val sal = n?.salt100g?.let { "%.2f g sal".format(it) } ?: "-"
            txtDatos.text = "Por 100 g: $kcal · $azucar · $sal"

            val url = p.imageFrontUrl ?: p.imageUrl
            if (!url.isNullOrBlank()) {
                Glide.with(img).load(url).into(img)
            } else {
                img.setImageDrawable(null)
            }
        }

        private fun colorForNutriscore(letter: String): Int = when (letter) {
            "A" -> Color.parseColor("#2E7D32")
            "B" -> Color.parseColor("#66BB6A")
            "C" -> Color.parseColor("#FBC02D")
            "D" -> Color.parseColor("#EF6C00")
            "E" -> Color.parseColor("#C62828")
            else -> Color.GRAY
        }
    }
}