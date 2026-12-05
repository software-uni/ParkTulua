package com.univalle.parqueaderoapp.ui.recibo

import com.univalle.parqueaderoapp.data.recibo.Recibo
import com.univalle.parqueaderoapp.ui.shared.estados.TipoErrorCarga

data class ReciboUiState(
    val recibo: Recibo? = null,
    val cargando: Boolean = true,
    val error: TipoErrorCarga? = null,
    val noEncontrado: Boolean = false
)