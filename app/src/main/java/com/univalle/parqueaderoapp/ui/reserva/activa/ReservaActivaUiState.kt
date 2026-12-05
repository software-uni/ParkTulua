package com.univalle.parqueaderoapp.ui.reserva.activa

import com.univalle.parqueaderoapp.data.reserva.ReservaActiva

data class ReservaActivaUiState(
    val cargando: Boolean = true,
    val reserva: ReservaActiva? = null,
    val segundosRestantes: Int = 0,
    val segundosTotales: Int = 900,
    val horaLimiteTexto: String = "",
    val mostrarDialogoCancelar: Boolean = false,
    val cancelando: Boolean = false,
    val reservaCancelada: Boolean = false,
    val errorMensaje: String? = null,
)