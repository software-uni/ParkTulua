package com.univalle.parqueaderoapp.domain.model

data class Servicio(
    val id: String,
    val nombre: String,
    val precio: Double,
    val duracionEstimadaMin: Int?
)