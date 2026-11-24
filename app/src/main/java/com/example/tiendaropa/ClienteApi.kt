package com.example.tiendaropa

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Objeto que prepara la conexión con la página web de la tienda
object ClienteApi {

    // Dirección base de la web de donde sacamos la ropa
    private const val BASE_URL = "https://fakestoreapi.com/"

    // Crea la conexión con Retrofit y convierte los datos de Internet (JSON) para poder usarlos en Kotlin
    val api: TiendaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TiendaApiService::class.java)
    }
}