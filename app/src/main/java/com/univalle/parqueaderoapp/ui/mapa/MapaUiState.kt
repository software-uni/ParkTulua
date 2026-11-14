package com.univalle.parqueaderoapp.ui.mapa

import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion

data class MapaUiState(
    val permiso: PermisoUbicacion = PermisoUbicacion.PENDIENTE,
    val permisoEvaluado: Boolean = false,
    val gpsActivo: Boolean = true,
    val cargandoUbicacion: Boolean = false,
    val ubicacion: Coordenada? = null,
    val cargandoParqueaderos: Boolean = false,
    val parqueaderos: List<ParqueaderoCercano> = emptyList(),
    val seleccionado: ParqueaderoCercano? = null,
    val errorParqueaderos: Boolean = false,
    val tipoSeleccionado: String? = null,
    val tiposFiltro: Map<String, String> = emptyMap(),
    val contextoMostrado: Boolean = false,
    val ubicacionOmitida: Boolean = false,
    val verTodos: Boolean = false,
    val dialogo: DialogoUbicacion? = null,
    val solicitarPermiso: Boolean = false
) {
    val mostrarContexto: Boolean
        get() = permisoEvaluado && permiso == PermisoUbicacion.PENDIENTE && !contextoMostrado

    /** Sin coordenadas: se muestra la lista A–Z de todos los parqueaderos. */
    val modoLista: Boolean
        get() = permisoEvaluado && !mostrarContexto && ubicacion == null && !cargandoUbicacion

    val sinParqueaderosCerca: Boolean
        get() = ubicacion != null && !cargandoParqueaderos && !errorParqueaderos &&
            !verTodos && tipoSeleccionado == null && parqueaderos.isEmpty()

    val sinResultadosPorFiltro: Boolean
        get() = ubicacion != null && !cargandoParqueaderos && !errorParqueaderos &&
            tipoSeleccionado != null && parqueaderos.isEmpty()
}