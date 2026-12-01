package com.univalle.parqueaderoapp.data.pagos

interface PagoRepository {
    suspend fun crearIntencion(reservaId: String): Result<IntencionPago>
    suspend fun estadoReserva(reservaId: String): Result<String>
}