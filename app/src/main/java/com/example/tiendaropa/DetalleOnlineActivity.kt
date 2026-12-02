package com.example.tiendaropa

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// Pantalla que enseña toda la información de una prenda de Internet y deja guardarla en el móvil
class DetalleOnlineActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_online)

        // Prepara la base de datos y el repositorio para poder guardar la prenda
        val dao = AppDatabase.obtener(this).prendaDao()
        val repository = PrendaRepository(dao)

        // Enlaza la foto, los textos y los botones del diseño
        val ivFoto = findViewById<ImageView>(R.id.ivDetalleFoto)
        val tvTitulo = findViewById<TextView>(R.id.tvDetalleTitulo)
        val tvCategoria = findViewById<TextView>(R.id.tvDetalleCategoria)
        val tvPrecio = findViewById<TextView>(R.id.tvDetallePrecio)
        val tvDescripcion = findViewById<TextView>(R.id.tvDetalleDescripcion)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarOnlineEnRoom)
        val btnVolver = findViewById<Button>(R.id.btnVolverDetalle)

        // Recoge los datos de la prenda que nos manda la pantalla del catálogo
        val titulo = intent.getStringExtra("TITULO") ?: ""
        val precio = intent.getDoubleExtra("PRECIO", 0.0)
        val categoria = intent.getStringExtra("CATEGORIA") ?: ""
        val descripcion = intent.getStringExtra("DESCRIPCION") ?: ""
        val imagenUrl = intent.getStringExtra("IMAGEN") ?: ""

        // Rellena los textos en pantalla con esos datos
        tvTitulo.text = titulo
        tvCategoria.text = "Categoría: $categoria"
        tvPrecio.text = "Precio: $precio €"
        tvDescripcion.text = descripcion

        // Descarga y enseña la foto grande desde Internet usando Glide
        Glide.with(this)
            .load(imagenUrl)
            .into(ivFoto)

        // Crea una prenda con los datos de Internet y la guarda en Room para verla sin conexión
        btnGuardar.setOnClickListener {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

            val prendaParaRoom = Prenda(
                userId = uid,
                nombre = titulo,
                talla = categoria,
                precio = precio,
                imagenUrl = imagenUrl,
                descripcion = descripcion
            )

            lifecycleScope.launch {
                repository.guardarEnRoom(prendaParaRoom)
                Toast.makeText(
                    this@DetalleOnlineActivity,
                    "Guardada en Room para ver sin conexión",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Cierra esta pantalla y vuelve al catálogo online
        btnVolver.setOnClickListener {
            finish()
        }
    }
}