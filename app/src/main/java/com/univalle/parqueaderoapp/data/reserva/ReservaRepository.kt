package com.univalle.parqueaderoapp.data.reserva

interface ReservaRepository {
    suspend fun crearReserva(
        parqueaderoId: String,
        vehiculoId: String,
        duracionEstimadaMin: Int,
        minutosParaLlegar: Int,
        usarHoraGratis: Boolean = false
    ): Result<ReservaResponse>

    suspend fun crearReservaInvitada(
        parqueaderoId: String,
        tipoCodigo: String,
        placa: String?,
        duracionEstimadaMin: Int,
        minutosParaLlegar: Int
    ): Result<ReservaResponse>

    suspend fun obtenerEstado(reservaId: String): Result<String>
}