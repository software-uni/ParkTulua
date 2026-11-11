package com.univalle.parqueaderoapp.data.calificacion

interface CalificacionRepository {
    /**
     * Guarda la calificación de una estancia finalizada.
     * Los motivos de «¿Qué fue lo mejor?» todavía no se envían: falta decidir dónde se guardan (UNI-134, punto 2).
     */
    suspend fun enviarCalificacion(
        estanciaId: String,
        valoracion: Int,
        comentario: String?
    ): Result<Unit>
}