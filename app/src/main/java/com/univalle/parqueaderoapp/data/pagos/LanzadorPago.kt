package com.univalle.parqueaderoapp.data.pagos

import androidx.compose.runtime.Composable

interface LanzadorPago {
    fun cobrar(intencion: IntencionPago)
}

interface FabricaLanzadorPago {
    @Composable
    fun crear(onResultado: (ResultadoPago) -> Unit): LanzadorPago
}