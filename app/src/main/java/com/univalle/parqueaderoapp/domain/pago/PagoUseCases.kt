package com.univalle.parqueaderoapp.domain.pago

import kotlinx.coroutines.delay

/** Prepara el cobro de una reserva en el servidor. */
class CrearIntencionPagoUseCase(private val repositorio: PagoRepository) {
    suspend operator fun invoke(reservaId: String): Result<IntencionPago> =
        repositorio.crearIntencion(reservaId)
}

/**
 * Después de pagar en Stripe, el servidor confirma la reserva por webhook unos segundos más tarde.
 * La app NO decide si el pago fue exitoso: solo pregunta hasta que el servidor lo confirme.
 *
 * @return true si la reserva quedó confirmada, false si se acabaron los intentos (queda "en revisión").
 */
class EsperarConfirmacionPagoUseCase(
    private val repositorio: PagoRepository,
    private val intentos: Int = 10,
    private val pausaMs: Long = 1_500
) {
    suspend operator fun invoke(reservaId: String): Boolean {
        repeat(intentos) {
            val estado = repositorio.obtenerEstadoReserva(reservaId).getOrNull()
            if (estado == ESTADO_CONFIRMADA) return true
            delay(pausaMs)
        }
        return false
    }

    private companion object {
        const val ESTADO_CONFIRMADA = "confirmada"
    }
}
