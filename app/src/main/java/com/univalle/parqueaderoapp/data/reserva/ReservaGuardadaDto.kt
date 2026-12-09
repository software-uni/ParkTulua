package com.univalle.parqueaderoapp.data.reserva

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

/** Fila de `reserva` con sus relaciones, tal como la devuelve Supabase. */
@Serializable
data class ReservaGuardadaDto(
    val id: String,
    val estado: String,
    @SerialName("vence_en") val venceEn: String,
    @SerialName("created_at") val creadaEn: String,
    val parqueadero: ParqueaderoNombreDto,
    /** Puede venir null si la política de seguridad no deja ver el vehículo. */
    val vehiculo: VehiculoReservaDto? = null,
    /** Solo sirve para filtrar por el dueño de la cuenta. */
    val usuario: UsuarioUidDto? = null,
) {
    /** null si el estado no se reconoce. */
    fun aModelo(): ReservaGuardada? {
        val estadoReserva = EstadoReserva.desdeCodigo(estado) ?: return null
        return ReservaGuardada(
            id = id,
            parqueaderoNombre = parqueadero.nombre,
            tipoVehiculo = vehiculo?.tipoVehiculo?.nombre,
            placa = vehiculo?.placa ?: "—",
            estado = estadoReserva,
            venceEn = OffsetDateTime.parse(venceEn).toInstant(),
            creadaEn = OffsetDateTime.parse(creadaEn).toInstant(),
        )
    }
}

@Serializable
data class EstanciaReservaDto(
    @SerialName("reserva_id") val reservaId: String,
)

@Serializable
data class UsuarioUidDto(
    @SerialName("firebase_uid") val firebaseUid: String? = null,
)
