package com.example.tiendaropa

import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

// Pantalla que enseña la lista de prendas guardadas en el móvil
class HistorialActivity : ComponentActivity() {

    private lateinit var dao: PrendaDao
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        // Prepara la base de datos
        dao = AppDatabase.obtener(this).prendaDao()

        // Configura la lista para que salga en vertical
        recyclerView = findViewById(R.id.recyclerHistorial)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Vuelve a la pantalla anterior al pulsar el botón
        val botonVolver = findViewById<Button>(R.id.botonVolverHistorial)
        botonVolver.setOnClickListener {
            finish()
        }
    }

    // Cada vez que entras o vuelves a esta pantalla, actualiza la lista
    override fun onResume() {
        super.onResume()
        cargarHistorial()
    }

    // Saca todas las prendas de Room y las mete en la lista
    private fun cargarHistorial() {
        lifecycleScope.launch {
            val prendasGuardadas = dao.obtenerTodas()
            recyclerView.adapter = PrendaAdapter(prendasGuardadas) { prendaABorrar ->
                borrarDeHistorial(prendaABorrar)
            }
        }
    }

    // Borra la prenda que hayas mantenido pulsada y recarga la lista
    private fun borrarDeHistorial(prenda: Prenda) {
        lifecycleScope.launch {
            dao.borrar(prenda)
            cargarHistorial()
        }
    }
}