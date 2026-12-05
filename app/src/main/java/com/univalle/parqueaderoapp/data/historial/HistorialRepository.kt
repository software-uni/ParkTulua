package com.univalle.parqueaderoapp.data.historial

interface HistorialRepository {
    suspend fun obtenerPagina(pagina: Int, tamano: Int): Result<PaginaHistorial>
}