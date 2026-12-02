package com.example.tiendaropa

// Clase intermediaria que centraliza el acceso a los datos (Internet y base de datos local)
class PrendaRepository(private val dao: PrendaDao) {

    // Descarga de Internet la ropa de hombre y de mujer y las junta en una sola lista
    suspend fun obtenerCatalogoOnline(): List<ProductoOnline> {
        val hombre = ClienteApi.api.obtenerRopaHombre()
        val mujer = ClienteApi.api.obtenerRopaMujer()
        return hombre + mujer
    }

    // Guarda una prenda en la base de datos local (Room) para verla sin conexión
    suspend fun guardarEnRoom(prenda: Prenda) {
        dao.insertar(prenda)
    }

    // Recupera las prendas guardadas en Room del usuario conectado
    suspend fun obtenerGuardadasEnRoom(uid: String): List<Prenda> {
        return dao.obtenerPorUsuario(uid)
    }
}