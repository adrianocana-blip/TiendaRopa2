package com.example.tiendaropa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

// Adaptador que conecta la lista de productos de Internet con el RecyclerView
class ProductoOnlineAdapter(
    private val lista: List<ProductoOnline>, // Lista de prendas descargadas de la API
    private val alPulsar: (ProductoOnline) -> Unit // Acción al hacer clic en una prenda
) : RecyclerView.Adapter<ProductoOnlineAdapter.ViewHolder>() {

    // Guarda las referencias visuales de cada fila para no buscarlas todo el rato
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivOnlineFoto)
        val tvTitulo: TextView = view.findViewById(R.id.tvOnlineTitulo)
        val tvCategoria: TextView = view.findViewById(R.id.tvOnlineCategoria)
        val tvPrecio: TextView = view.findViewById(R.id.tvOnlinePrecio)
    }

    // Crea el diseño visual (XML) de una fila vacía
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_online, parent, false)
        return ViewHolder(view)
    }

    // Rellena cada fila con los datos del producto que toca en esa posición
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = lista[position]
        holder.tvTitulo.text = producto.title
        holder.tvCategoria.text = producto.category
        holder.tvPrecio.text = "${producto.price} €"

        // Descarga y pinta la foto desde la URL de Internet usando Glide
        Glide.with(holder.itemView.context)
            .load(producto.image)
            .into(holder.ivFoto)

        // Detecta el clic en la fila y avisa para abrir la pantalla de detalle
        holder.itemView.setOnClickListener {
            alPulsar(producto)
        }
    }

    // Indica al RecyclerView cuántos elementos totales tiene la lista
    override fun getItemCount(): Int = lista.size
}