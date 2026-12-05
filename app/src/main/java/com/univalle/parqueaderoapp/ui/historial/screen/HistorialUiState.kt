package com.univalle.parqueaderoapp.ui.historial.screen

import com.univalle.parqueaderoapp.data.historial.OperacionHistorial
import com.univalle.parqueaderoapp.ui.shared.estados.TipoErrorCarga

data class HistorialUiState(
    val operaciones: List<OperacionHistorial> = emptyList(),
    val cargandoInicial: Boolean = true,
    val cargandoMas: Boolean = false,
    val error: TipoErrorCarga? = null,
    val errorAlCargarMas: Boolean = false,
    val hayMas: Boolean = false
)