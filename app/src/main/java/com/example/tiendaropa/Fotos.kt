package com.example.tiendaropa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

// Clase de ayuda para crear, copiar y cargar las fotos de las prendas
object Fotos {

    // Crea un archivo vacío nuevo dentro de la carpeta "fotos" de la app
    fun crearArchivo(context: Context): File {
        val carpeta = File(context.filesDir, "fotos")
        if (!carpeta.exists()) carpeta.mkdirs()
        return File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
    }

    // Saca el enlace seguro (Uri) del archivo para que la cámara pueda guardar la foto ahí
    fun uriDe(context: Context, archivo: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
    }

    // Copia una foto elegida de la galería a la carpeta interna de nuestra app y devuelve su ruta
    fun copiarDesdeUri(context: Context, uri: Uri): String? {
        return try {
            val destino = crearArchivo(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destino).use { output ->
                    input.copyTo(output)
                }
            }
            destino.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    // Lee el archivo desde su ruta y lo convierte en imagen para enseñarlo en pantalla
    fun cargar(ruta: String?): Bitmap? {
        if (ruta.isNullOrEmpty()) return null
        val archivo = File(ruta)
        if (!archivo.exists()) return null
        return BitmapFactory.decodeFile(ruta)
    }
}