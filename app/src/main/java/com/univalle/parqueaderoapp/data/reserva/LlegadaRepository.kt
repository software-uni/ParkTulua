// Ruta: app/src/main/java/com/univalle/parqueaderoapp/data/reserva/LlegadaRepository.kt
package com.univalle.parqueaderoapp.data.reserva

import java.time.Instant

/** Lo que necesita la pantalla "¡Llegaste!" de una reserva concreta. */
data class DatosLlegada(
    val reservaId: String,
    val estadoReserva: String,
    val parqueaderoNombre: String,
    val placa: String?,
    val pagado: Boolean,
    /** Solo existe después de que el personal del parqueadero escaneó el QR de entrada. */
    val estanciaId: String?,
    /** El personal ya registró la salida: la estancia terminó. */
    val estanciaFinalizada: Boolean = false,
    /** La pone el servidor al crear la estancia. */
    val horaEntrada: Instant?,

)

interface LlegadaRepository {
    suspend fun obtenerLlegada(reservaId: String): Result<DatosLlegada>

    /** QR de ingreso (función `obtener_qr_reserva`). Falla si la reserva ya no está activa. */
    suspend fun obtenerQr(reservaId: String): Result<String>

    /** Código de retiro de 6 dígitos (función `obtener_codigo_retiro`). Solo con la estancia en curso. */
    suspend fun obtenerCodigoRetiro(estanciaId: String): Result<String>
}