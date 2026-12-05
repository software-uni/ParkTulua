package com.univalle.parqueaderoapp.ui.ofertas.screen

import com.univalle.parqueaderoapp.data.fidelizacion.SellosParqueadero
import com.univalle.parqueaderoapp.data.reserva.ReservaGuardada

data class CuentaReservasUiState(
    val cargando: Boolean = true,
    val error: Boolean = false,
    val activa: ReservaGuardada? = null,
    val anteriores: List<ReservaGuardada> = emptyList(),
    val sellos: List<SellosParqueadero> = emptyList(),
) {
    val vacio: Boolean
        get() = !cargando && !error && activa == null && anteriores.isEmpty()
}
