package com.univalle.parqueaderoapp.data.reserva

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Fila de `reserva` con sus relaciones (parqueadero y vehículo), tal como la devuelve Supabase. */
@Serializable
data class ReservaActivaDto(
    val id: String,
    val estado: String,
    val parqueadero: ParqueaderoNombreDto,
    val vehiculo: VehiculoReservaDto,
) {
    fun aModelo() = ReservaActiva(
        id = id,
        parqueaderoNombre = parqueadero.nombre,
        tipoVehiculo = vehiculo.tipoVehiculo?.nombre,
        placa = vehiculo.placa,
        confirmada = estado == ESTADO_CONFIRMADA,
    )

    private companion object {
        const val ESTADO_CONFIRMADA = "confirmada"
    }
}

@Serializable
data class ParqueaderoNombreDto(val nombre: String)

@Serializable
data class VehiculoReservaDto(
    val placa: String? = null,
    @SerialName("tipo_vehiculo") val tipoVehiculo: TipoVehiculoNombreDto? = null,
)

@Serializable
data class TipoVehiculoNombreDto(val nombre: String)
