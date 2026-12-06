package com.univalle.parqueaderoapp.data.reserva

interface ReservaActivaRepository {
    suspend fun obtenerReservaActiva(): Result<ReservaActiva?>
    suspend fun cancelarReserva(reservaId: String): Result<Unit>
}