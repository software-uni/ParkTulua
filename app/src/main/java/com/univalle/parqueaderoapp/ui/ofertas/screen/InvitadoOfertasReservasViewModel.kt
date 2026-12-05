package com.univalle.parqueaderoapp.ui.ofertas.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.reserva.ReservaActivaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InvitadoOfertasReservasViewModel(
    private val reservaActivaRepository: ReservaActivaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvitadoOfertasReservasUiState())
    val uiState: StateFlow<InvitadoOfertasReservasUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = false) }
        viewModelScope.launch {
            reservaActivaRepository.obtenerReservaActiva()
                .onSuccess { reserva ->
                    _uiState.update { it.copy(cargando = false, reserva = reserva) }
                }
                .onFailure { causa ->
                    Log.w("InvitadoOfertas", "No se pudo cargar la reserva: ${causa.message}")
                    _uiState.update { it.copy(cargando = false, error = true) }
                }
        }
    }
}
