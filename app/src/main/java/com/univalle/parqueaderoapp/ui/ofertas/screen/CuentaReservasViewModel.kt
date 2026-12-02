package com.univalle.parqueaderoapp.ui.ofertas.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.reserva.ReservasCuentaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CuentaReservasViewModel(
    private val repositorio: ReservasCuentaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuentaReservasUiState())
    val uiState: StateFlow<CuentaReservasUiState> = _uiState.asStateFlow()

    private var cargaEnCurso: Job? = null

    /** Si ya hay datos en pantalla, se refrescan sin volver a mostrar el indicador de carga. */
    fun cargar() {
        cargaEnCurso?.cancel()
        _uiState.update {
            it.copy(cargando = it.activa == null && it.anteriores.isEmpty(), error = false)
        }
        cargaEnCurso = viewModelScope.launch {
            repositorio.obtenerReservas()
                .onSuccess { reservas ->
                    val activa = reservas.firstOrNull { it.estado.activa }
                    val anteriores = reservas.filter { it.id != activa?.id }.take(MAX_ANTERIORES)
                    _uiState.update {
                        it.copy(cargando = false, error = false, activa = activa, anteriores = anteriores)
                    }
                }
                .onFailure { causa ->
                    Log.w("CuentaReservas", "No se pudieron cargar las reservas: ${causa.message}")
                    _uiState.update { it.copy(cargando = false, error = true) }
                }
        }
    }

    private companion object {
        const val MAX_ANTERIORES = 5
    }
}
