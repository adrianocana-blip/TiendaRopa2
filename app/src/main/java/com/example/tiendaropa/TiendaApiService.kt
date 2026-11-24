package com.example.tiendaropa

import retrofit2.http.GET

// Aquí ponemos las rutas de la web de donde sacamos la ropa
interface TiendaApiService {

    // Pide la lista de ropa de hombre a Internet
    @GET("products/category/men's clothing")
    suspend fun obtenerRopaHombre(): List<ProductoOnline>

    // Pide la lista de ropa de mujer a Internet
    @GET("products/category/women's clothing")
    suspend fun obtenerRopaMujer(): List<ProductoOnline>
}