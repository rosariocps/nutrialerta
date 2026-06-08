package com.example.proyectofinal.actividades

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectofinal.R
import com.example.proyectofinal.utilidades.ProductoAdapter
import com.example.proyectofinal.viewmodels.BuscarViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

// BuscarActivity con MVVM: las llamadas a Open Food Facts y la logica de reintentos
// viven en BuscarViewModel. La Activity solo maneja UI y ML Kit.
class BuscarActivity : AppCompatActivity() {

    private val viewModel: BuscarViewModel by viewModels()

    private lateinit var adapter: ProductoAdapter
    private lateinit var edtBuscar: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEstado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar)

        edtBuscar = findViewById(R.id.edtBuscar)
        val btnBuscar = findViewById<Button>(R.id.btnBuscar)
        val btnEscanear = findViewById<Button>(R.id.btnEscanear)
        val recycler = findViewById<RecyclerView>(R.id.recyclerProductos)
        progressBar = findViewById(R.id.progressBar)
        txtEstado = findViewById(R.id.txtEstado)

        adapter = ProductoAdapter { producto ->
            val intent = Intent(this, DetalleProductoActivity::class.java)
            intent.putExtra("producto", producto)
            startActivity(intent)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        btnBuscar.setOnClickListener {
            viewModel.buscarPorNombre(edtBuscar.text.toString().trim())
        }
        btnEscanear.setOnClickListener { lanzarEscaner() }

        edtBuscar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.buscarPorNombre(edtBuscar.text.toString().trim())
                true
            } else false
        }

        observarViewModel()

        if (intent.getStringExtra("modo") == "escanear") {
            lanzarEscaner()
        }
    }

    private fun observarViewModel() {
        viewModel.estado.observe(this) { estado ->
            when (estado) {
                is BuscarViewModel.EstadoBusqueda.Idle -> {
                    progressBar.visibility = View.GONE
                }
                is BuscarViewModel.EstadoBusqueda.Cargando -> {
                    progressBar.visibility = View.VISIBLE
                    txtEstado.text = estado.mensaje
                }
                is BuscarViewModel.EstadoBusqueda.Exito -> {
                    progressBar.visibility = View.GONE
                    adapter.setData(estado.productos)
                    txtEstado.text = estado.mensaje
                }
                is BuscarViewModel.EstadoBusqueda.ProductoEncontrado -> {
                    progressBar.visibility = View.GONE
                    adapter.addProducto(estado.producto)
                    txtEstado.text = estado.mensaje
                }
                is BuscarViewModel.EstadoBusqueda.SinResultados -> {
                    progressBar.visibility = View.GONE
                    txtEstado.text = estado.mensaje
                }
                is BuscarViewModel.EstadoBusqueda.Error -> {
                    progressBar.visibility = View.GONE
                    txtEstado.text = estado.mensaje
                    Toast.makeText(this, estado.mensaje, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // El escaner ML Kit es una interaccion nativa de Android que necesita
    // el contexto de la Activity, por lo que se queda aqui (no en el ViewModel).
    private fun lanzarEscaner() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .enableAutoZoom()
            .build()

        GmsBarcodeScanning.getClient(this, options).startScan()
            .addOnSuccessListener { barcode ->
                val codigo = barcode.rawValue
                if (!codigo.isNullOrBlank()) {
                    Toast.makeText(this, "Código detectado: $codigo", Toast.LENGTH_SHORT).show()
                    viewModel.buscarPorCodigo(codigo)
                } else {
                    Toast.makeText(this, "No se pudo leer el código", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnCanceledListener { txtEstado.text = "Escaneo cancelado" }
            .addOnFailureListener { e ->
                txtEstado.text = "Error escáner: ${e.message}"
                Toast.makeText(this, "Error del escáner: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
