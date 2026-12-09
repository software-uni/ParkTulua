package com.univalle.parqueaderoapp.ui.ofertas.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.fidelizacion.SellosRepository
import com.univalle.parqueaderoapp.data.reserva.ReservasCuentaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CuentaReservasViewModel(
    private val repositorio: ReservasCuentaRepository,
    private val sellosRepositorio: SellosRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuentaReservasUiState())
    val uiState: StateFlow<CuentaReservasUiState> = _uiState.asStateFlow()

    private var cargaEnCurso: Job? = null
    private var sellosEnCurso: Job? = null

    /** Si ya hay datos en pantalla, se refrescan sin volver a mostrar el indicador de carga. */
    fun cargar() {
        cargaEnCurso?.cancel()
        _uiState.update {
            it.copy(cargando = it.enParqueadero.isEmpty() && it.porLlegar.isEmpty() && it.anteriores.isEmpty(), error = false)
        }
        // Los sellos son un extra: si fallan, la pantalla de reservas sigue igual.
        sellosEnCurso?.cancel()
        sellosEnCurso = viewModelScope.launch {
            sellosRepositorio.obtenerMisSellos()
                .onSuccess { sellos -> _uiState.update { it.copy(sellos = sellos) } }
                .onFailure { causa ->
                    Log.w("CuentaReservas", "No se pudieron cargar los sellos: ${causa.message}")
                }
        }
        cargaEnCurso = viewModelScope.launch {
            repositorio.obtenerReservas()
                .onSuccess { reservas ->
                    val adentro = reservas.filter { it.enParqueadero }
                    val porLlegar = reservas.filter { it.estado.activa && !it.enParqueadero }
                    val anteriores = reservas
                        .filter { !it.estado.activa && !it.enParqueadero }
                        .take(MAX_ANTERIORES)
                    _uiState.update {
                        it.copy(cargando = false, error = false, enParqueadero = adentro, porLlegar = porLlegar, anteriores = anteriores)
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
