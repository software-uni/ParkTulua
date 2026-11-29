package com.univalle.parqueaderoapp.ui.reserva.screen

import androidx.lifecycle.ViewModel
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.ui.vehiculo.screen.TipoVehiculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// 1. El estado: guarda lo que el usuario elige y la respuesta de Supabase
data class ReservaUiState(
    // Vienen de la pantalla anterior (detalle del parqueadero)
    val parqueaderoId: String = "",
    val tarifaPorHora: Double = 0.0,

    // Paso actual del flujo: 1 = tus datos, 2 = pago
    val paso: Int = 1,

    // Quién reserva
    val esInvitado: Boolean = true,

    // Vehículo: el invitado escribe tipo y placa
    val tipo: TipoVehiculo? = null,
    val placa: String = "",
    val placaValida: Boolean = false,
    val errorFormatoPlaca: String? = null,

    // Vehículo: con cuenta se elige uno ya guardado
    val vehiculoId: String? = null,

    // Lo que el usuario modifica en la pantalla
    val minutosParaLlegar: Int = 15,
    val duracionEstimadaHoras: Int = 2,

    // Lo que nos devuelve Supabase al crear la reserva
    val reservaId: String? = null,
    val venceEn: String? = null,
    val codigoQr: String? = null,

    // Control de la interfaz
    val estaCargando: Boolean = false,
    val errorMensaje: String? = null
) {
    val mostrarPlaca: Boolean
        get() = esInvitado && tipo?.requierePlaca == true

    val totalEstimado: Double
        get() = tarifaPorHora * duracionEstimadaHoras

    val puedeContinuar: Boolean
        get() = !estaCargando && if (esInvitado) {
            tipo != null && (tipo.requierePlaca.not() || placaValida)
        } else {
            vehiculoId != null
        }
}
class ReservaViewModel(
    private val reservaRepository: ReservaRepository
) : ViewModel(){
    private val _uiState = MutableStateFlow(ReservaUiState())
    val uiState: StateFlow<ReservaUiState> = _uiState.asStateFlow()

    fun seleccionarTiempoLlegada (minutos: Int){
        _uiState.update { it.copy(duracionEstimadaHoras = it.duracionEstimadaHoras + 1) }
    }
    fun aumentarDuracion() {
        _uiState.update { it.copy(duracionEstimadaHoras = it.duracionEstimadaHoras + 1) }
    }

    fun disminuirDuracion() {
        if (_uiState.value.duracionEstimadaHoras > 1) {
            _uiState.update { it.copy(duracionEstimadaHoras = it.duracionEstimadaHoras - 1) }
        }
    }
}