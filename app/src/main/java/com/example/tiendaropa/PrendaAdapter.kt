package com.example.tiendaropa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

// Adaptador que mete las prendas guardadas en la lista del historial
class PrendaAdapter(
    private val lista: List<Prenda>,
    private val alMantenerPulsado: (Prenda) -> Unit
) : RecyclerView.Adapter<PrendaAdapter.PrendaViewHolder>() {

    // Guarda los textos y la imagen de cada fila para reutilizarlos
    class PrendaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPrenda: TextView = view.findViewById(R.id.tvItemPrenda)
        val tvTalla: TextView = view.findViewById(R.id.tvItemTalla)
        val tvPrecio: TextView = view.findViewById(R.id.tvItemPrecio)
        val tvUbicacion: TextView = view.findViewById(R.id.tvItemUbicacion)
        val ivFoto: ImageView = view.findViewById(R.id.ivItemFoto)
    }

    // Crea el diseño de una fila usando item_prenda.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrendaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prenda, parent, false)
        return PrendaViewHolder(view)
    }

    // Rellena cada fila con los datos de su prenda
    override fun onBindViewHolder(holder: PrendaViewHolder, position: Int) {
        val prenda = lista[position]
        holder.tvPrenda.text = prenda.nombre
        holder.tvTalla.text = "Talla / Cat: ${prenda.talla}"
        holder.tvPrecio.text = "Precio: ${prenda.precio} €"

        // Si tiene foto del móvil la enseña, si viene de Internet la carga con Glide y si no la oculta
        val bitmap = Fotos.cargar(prenda.fotoPath)
        if (bitmap != null) {
            holder.ivFoto.setImageBitmap(bitmap)
            holder.ivFoto.visibility = View.VISIBLE
        } else if (!prenda.imagenUrl.isNullOrEmpty()) {
            holder.ivFoto.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(prenda.imagenUrl)
                .into(holder.ivFoto)
        } else {
            holder.ivFoto.visibility = View.GONE
        }

        // Si tiene coordenadas GPS guardadas las muestra, y si no esconde el texto
        if (prenda.latitud != null && prenda.longitud != null) {
            holder.tvUbicacion.text = "Ubicación: %.4f, %.4f".format(prenda.latitud, prenda.longitud)
            holder.tvUbicacion.visibility = View.VISIBLE
        } else {
            holder.tvUbicacion.visibility = View.GONE
        }

        // Al mantener pulsada la fila avisa para borrar la prenda
        holder.itemView.setOnLongClickListener {
            alMantenerPulsado(prenda)
            true
        }
    }

    // Dice cuántas prendas hay en total en la lista
    override fun getItemCount(): Int = lista.size
}