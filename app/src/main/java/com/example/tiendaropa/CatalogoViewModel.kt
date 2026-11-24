package com.example.tiendaropa

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// Guarda los datos del catálogo para que no se pierdan al girar la pantalla y maneja los filtros
class CatalogoViewModel : ViewModel() {

    // Lista de productos que ve la pantalla
    private val _productos = MutableLiveData<List<ProductoOnline>>()
    val productos: LiveData<List<ProductoOnline>> = _productos

    // Avisa si está cargando para enseñar o esconder la rueda de carga
    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    // Guarda el mensaje de error si falla Internet
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Copia con todos los productos descargados para poder filtrar sin volver a pedirlos a Internet
    private var listaCompleta: List<ProductoOnline> = emptyList()

    // Pide el catálogo al repositorio en segundo plano y actualiza la pantalla
    fun cargarCatalogo(repository: PrendaRepository) {
        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                listaCompleta = repository.obtenerCatalogoOnline()
                _productos.value = listaCompleta
            } catch (e: Exception) {
                _error.value = "Sin conexión o error al cargar el catálogo online."
            } finally {
                _cargando.value = false
            }
        }
    }

    // Filtra la lista completa según el botón elegido (Hombre, Mujer o Todo) y lo escrito en el buscador
    fun filtrar(categoria: String, texto: String) {
        val filtrada = listaCompleta.filter { producto ->
            val coincideCat = when (categoria) {
                "HOMBRE" -> producto.category == "men's clothing"
                "MUJER" -> producto.category == "women's clothing"
                else -> true
            }
            val coincideTexto = producto.title.contains(texto, ignoreCase = true)
            coincideCat && coincideTexto
        }
        _productos.value = filtrada
    }
}