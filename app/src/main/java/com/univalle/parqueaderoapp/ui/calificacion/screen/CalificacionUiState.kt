package com.univalle.parqueaderoapp.ui.calificacion.screen

const val MAX_CARACTERES_COMENTARIO = 500
enum class ErrorCalificacion {
    SIN_CONEXION,
    YA_CALIFICADA,
    SIN_PERMISO,
    GENERICO
}

data class CalificacionUiState(
    val parqueaderoNombre: String = "",
    val servicioNombre: String = "",
    val valoracion: Valoracion? = null,
    val motivos: Set<MotivoCalificacion> = emptySet(),
    val comentario: String = "",
    val isLoading: Boolean = false,
    val error: ErrorCalificacion? = null,
    val enviado: Boolean = false
) {
    val puedeEnviar: Boolean
        get() = valoracion != null && !isLoading
}