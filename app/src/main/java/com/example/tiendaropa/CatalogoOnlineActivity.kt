package com.example.tiendaropa

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// Pantalla que enseña el catálogo de ropa sacado de Internet y deja buscar o filtrar
class CatalogoOnlineActivity : ComponentActivity() {

    private lateinit var viewModel: CatalogoViewModel
    private lateinit var repository: PrendaRepository
    private var categoriaActual = "TODO"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalogo_online)

        // Prepara la base de datos, el repositorio y el ViewModel
        val dao = AppDatabase.obtener(this).prendaDao()
        repository = PrendaRepository(dao)
        viewModel = ViewModelProvider(this)[CatalogoViewModel::class.java]

        // Enlaza la lista, la rueda de carga, el aviso de error y los botones del diseño
        val recycler = findViewById<RecyclerView>(R.id.recyclerOnline)
        val progress = findViewById<ProgressBar>(R.id.progressCatalogo)
        val layoutError = findViewById<LinearLayout>(R.id.layoutErrorOnline)
        val tvError = findViewById<TextView>(R.id.tvErrorOnline)
        val btnReintentar = findViewById<Button>(R.id.btnReintentarOnline)
        val btnOffline = findViewById<Button>(R.id.btnVerGuardadasOffline)
        val etBuscar = findViewById<EditText>(R.id.etBuscarOnline)

        val btnTodo = findViewById<Button>(R.id.btnFiltroTodo)
        val btnHombre = findViewById<Button>(R.id.btnFiltroHombre)
        val btnMujer = findViewById<Button>(R.id.btnFiltroMujer)
        val btnVolver = findViewById<Button>(R.id.btnVolverCatalogo)

        // Pone la lista en vertical
        recycler.layoutManager = LinearLayoutManager(this)

        // Enseña o esconde la rueda de carga mientras descarga de Internet
        viewModel.cargando.observe(this) { estaCargando ->
            progress.visibility = if (estaCargando) View.VISIBLE else View.GONE
            if (estaCargando) {
                layoutError.visibility = View.GONE
                recycler.visibility = View.GONE
            }
        }

        // Cuando llegan los productos los mete en la lista y abre su detalle al pulsar uno
        viewModel.productos.observe(this) { lista ->
            recycler.visibility = View.VISIBLE
            recycler.adapter = ProductoOnlineAdapter(lista) { producto ->
                val intent = Intent(this, DetalleOnlineActivity::class.java)
                intent.putExtra("TITULO", producto.title)
                intent.putExtra("PRECIO", producto.price)
                intent.putExtra("CATEGORIA", producto.category)
                intent.putExtra("DESCRIPCION", producto.description)
                intent.putExtra("IMAGEN", producto.image)
                startActivity(intent)
            }
        }

        // Si falla Internet enseña el mensaje de error y esconde la lista
        viewModel.error.observe(this) { mensajeError ->
            if (mensajeError != null) {
                tvError.text = mensajeError
                layoutError.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                layoutError.visibility = View.GONE
            }
        }

        // Botones para filtrar por Todo, Hombre o Mujer
        btnTodo.setOnClickListener {
            categoriaActual = "TODO"
            viewModel.filtrar(categoriaActual, etBuscar.text.toString())
        }
        btnHombre.setOnClickListener {
            categoriaActual = "HOMBRE"
            viewModel.filtrar(categoriaActual, etBuscar.text.toString())
        }
        btnMujer.setOnClickListener {
            categoriaActual = "MUJER"
            viewModel.filtrar(categoriaActual, etBuscar.text.toString())
        }

        // Filtra la lista según vas escribiendo en el buscador
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.filtrar(categoriaActual, s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Vuelve a intentar descargar el catálogo si hubo un fallo
        btnReintentar.setOnClickListener {
            viewModel.cargarCatalogo(repository)
        }

        // Abre el historial guardado en el móvil para verlo sin Internet
        btnOffline.setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }

        // Vuelve a la pantalla principal
        btnVolver.setOnClickListener {
            finish()
        }

        // Pide el catálogo nada más entrar a esta pantalla
        viewModel.cargarCatalogo(repository)
    }
}