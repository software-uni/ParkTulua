// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/reserva/llegada/LlegadaUiState.kt
package com.univalle.parqueaderoapp.ui.reserva.llegada

import java.time.Instant

/**
 * Estado de la pantalla "¡Llegaste!".
 * El QR y el código de retiro viven solo en memoria: no se guardan en disco ni en el estado
 * guardado de la app, y siempre se piden de nuevo al servidor (R-15).
 */
data class LlegadaUiState(
    val cargando: Boolean = true,
    val parqueaderoNombre: String = "",
    val placa: String? = null,
    val pagado: Boolean = false,
    val qr: String? = null,
    val codigoRetiro: String? = null,
    val horaEntrada: Instant? = null,
    val estanciaId: String? = null,
    val estanciaFinalizada: Boolean = false,
    val codigoVisible: Boolean = true,
    /** La reserva se canceló o venció y no hay estancia: no hay nada que mostrar. */
    val reservaNoVigente: Boolean = false,
    val hayError: Boolean = false,
)