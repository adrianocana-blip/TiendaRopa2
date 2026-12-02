package com.example.tiendaropa

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Crea la base de datos local de Room con la tabla de prendas
@Database(entities = [Prenda::class], version = 4)
abstract class AppDatabase : RoomDatabase() {

    // Da acceso a las consultas (insertar, borrar, leer)
    abstract fun prendaDao(): PrendaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        // Abre la base de datos una sola vez y la reutiliza en toda la app
        fun obtener(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                val nueva = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tienda_ropa_db"
                )
                    // Si cambia la versión de la tabla, la recrea limpia para que no falle
                    .fallbackToDestructiveMigration(true)
                    .build()
                instancia = nueva
                nueva
            }
        }
    }
}