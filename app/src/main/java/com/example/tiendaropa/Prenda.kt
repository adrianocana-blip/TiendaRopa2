package com.example.tiendaropa

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prendas")
data class Prenda(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val nombre: String,
    val talla: String,
    val precio: Double,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val fotoPath: String? = null,
    val imagenUrl: String? = null,
    val descripcion: String? = null
)