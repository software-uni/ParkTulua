package com.univalle.parqueaderoapp.data.reserva

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class ReservaActivaDto(
    val id: String,
    val estado: String,
    @SerialName("vence_en") val venceEn: String? = null,
    @SerialName("created_at") val creadaEn: String? = null,
    val parqueadero: ParqueaderoDetalleDto,
    val vehiculo: VehiculoReservaDto? = null,
) {
    fun aModelo() = ReservaActiva(
        id = id,
        parqueaderoNombre = parqueadero.nombre,
        parqueaderoDireccion = parqueadero.direccion.orEmpty(),
        latitud = parqueadero.latitud,
        longitud = parqueadero.longitud,
        tipoVehiculo = vehiculo?.tipoVehiculo?.nombre,
        placa = vehiculo?.placa,
        confirmada = estado == ESTADO_CONFIRMADA,
        pagadoOnline = estado == ESTADO_CONFIRMADA,
        venceEn = venceEn?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() },
        creadaEn = creadaEn?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() },
    )

    private companion object {
        const val ESTADO_CONFIRMADA = "confirmada"
    }
}

@Serializable
data class ParqueaderoDetalleDto(
    val nombre: String,
    val direccion: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
)

@Serializable
data class VehiculoReservaDto(
    val placa: String? = null,
    @SerialName("tipo_vehiculo") val tipoVehiculo: TipoVehiculoNombreDto? = null,
)
@Serializable
data class ParqueaderoNombreDto(val nombre: String)
@Serializable
data class TipoVehiculoNombreDto(val nombre: String)