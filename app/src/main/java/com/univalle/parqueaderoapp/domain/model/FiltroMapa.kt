package com.univalle.parqueaderoapp.domain.model

import com.univalle.parqueaderoapp.core.maps.MapaConfig

data class FiltroMapa(
    val consulta: String = "",
    val tipoCodigo: String? = null,
    val soloDisponibles: Boolean = true,
    val precioMaximo: Double? = null,
    val soloConServicios: Boolean = false,
    val orden: OrdenParqueaderos = OrdenParqueaderos.CERCANIA,
    val radioMetros: Int = MapaConfig.RADIO_BUSQUEDA_M,
    val maxResultados: Int = MapaConfig.MAX_PARQUEADEROS_MAPA
) {
    /** Filtros del panel que difieren de su valor por defecto. */
    val filtrosAvanzadosActivos: Int
        get() = listOf(
            !soloDisponibles,
            precioMaximo != null,
            soloConServicios,
            orden != OrdenParqueaderos.CERCANIA
        ).count { it }

    val hayCriterios: Boolean
        get() = consulta.isNotBlank() || tipoCodigo != null || filtrosAvanzadosActivos > 0

    companion object {
        const val PASO_TARIFA = 500.0
    }
}