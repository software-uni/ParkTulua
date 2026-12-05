package com.univalle.parqueaderoapp.ui.pago.screen

import com.univalle.parqueaderoapp.data.pagos.IntencionPago

enum class ErrorPago { SIN_CONEXION, SESION, RESERVA_NO_DISPONIBLE, GENERICO }

sealed interface PagoUiState {
    data object Inactivo : PagoUiState
    data object Preparando : PagoUiState
    data class ListoParaCobrar(val intencion: IntencionPago) : PagoUiState
    data object HojaAbierta : PagoUiState
    data object Confirmando : PagoUiState
    data object Confirmado : PagoUiState
    data object Cancelado : PagoUiState
    data object Rechazado : PagoUiState
    data object ConfirmacionDemorada : PagoUiState
    data class Error(val tipo: ErrorPago) : PagoUiState
}
