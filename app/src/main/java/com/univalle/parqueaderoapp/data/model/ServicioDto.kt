package com.univalle.parqueaderoapp.data.model

import com.google.gson.annotations.SerializedName
import com.univalle.parqueaderoapp.domain.model.Servicio

data class ServicioDto(
    @SerializedName("id") val id: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("precio") val precio: Double?,
    @SerializedName("duracion_estimada_min") val duracionEstimadaMin: Int?
)

fun ServicioDto.toDomainOrNull(): Servicio? {
    val idValido = id ?: return null
    val nombreValido = nombre ?: return null
    val precioValido = precio ?: return null
    return Servicio(
        id = idValido,
        nombre = nombreValido,
        precio = precioValido,
        duracionEstimadaMin = duracionEstimadaMin
    )
}