package com.univalle.parqueaderoapp.domain.pago

/**
 * Contrato del pago. Vive en `domain`: no sabe nada de Stripe, OkHttp, Firebase ni Supabase.
 * La implementación real está en `data/pago/PagoRepositoryImpl.kt`.
 */
interface PagoRepository {

    /** Le pide al servidor que prepare el cobro de una reserva. */
    suspend fun crearIntencion(reservaId: String): Result<IntencionPago>

    /** Estado actual de la reserva en el servidor (por ejemplo "confirmada"). */
    suspend fun obtenerEstadoReserva(reservaId: String): Result<String?>
}
