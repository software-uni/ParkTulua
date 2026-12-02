package com.univalle.parqueaderoapp.ui.ofertas.screen

import com.univalle.parqueaderoapp.data.reserva.ReservaActiva

data class InvitadoOfertasReservasUiState(
    val cargando: Boolean = true,
    val error: Boolean = false,
    val reserva: ReservaActiva? = null,
)
