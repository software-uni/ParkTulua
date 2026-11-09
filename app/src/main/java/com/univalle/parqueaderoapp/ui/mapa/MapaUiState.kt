package com.univalle.parqueaderoapp.ui.mapa

import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion

data class MapaUiState(

    val permiso: PermisoUbicacion = PermisoUbicacion.PENDIENTE,
    val gpsActivo: Boolean = true,
    val cargandoUbicacion: Boolean = false,
    val ubicacion: Coordenada? = null,
    val cargandoParqueaderos: Boolean = false,
    val parqueaderos: List<ParqueaderoCercano> = emptyList(),
    val seleccionado: ParqueaderoCercano? = null,
    val errorParqueaderos: Boolean = false,
    val tipoSeleccionado: String? = null,
    val tiposFiltro: Map<String, String> = emptyMap()   // codigo -> nombre, ordenado por nombre
)