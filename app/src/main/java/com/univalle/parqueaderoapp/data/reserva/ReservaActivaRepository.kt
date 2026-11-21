package com.univalle.parqueaderoapp.data.reserva

interface ReservaActivaRepository {
    /**
     * Reserva vigente (pendiente o confirmada) de la sesión actual, o null si no tiene.
     * Sirve para invitados y para cuentas: la base solo devuelve las reservas del titular (RLS).
     */
    suspend fun obtenerReservaActiva(): Result<ReservaActiva?>
}
