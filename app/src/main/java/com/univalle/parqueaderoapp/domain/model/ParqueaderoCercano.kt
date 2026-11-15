package com.univalle.parqueaderoapp.domain.model

import com.univalle.parqueaderoapp.core.maps.MapaConfig

data class ParqueaderoCercano(
    val parqueadero: ParqueaderoMapa,
    val distanciaMetros: Int?,
    val tiposVisibles: List<TipoDisponibilidad>
) {
    val cuposLibres: Int get() = tiposVisibles.sumOf { it.libres }
    val tarifaDesde: Double? get() = tiposVisibles.mapNotNull { it.tarifaHora }.minOrNull()
}