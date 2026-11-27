package com.univalle.parqueaderoapp.ui.recibo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.recibo.ReciboError
import com.univalle.parqueaderoapp.data.recibo.ReciboRepository
import com.univalle.parqueaderoapp.ui.shared.estados.aTipoErrorCarga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReciboViewModel(
    private val reciboRepository: ReciboRepository,
    private val pagoId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReciboUiState())
    val uiState: StateFlow<ReciboUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null, noEncontrado = false) }
        viewModelScope.launch {
            reciboRepository.obtenerRecibo(pagoId)
                .onSuccess { recibo -> _uiState.update { it.copy(recibo = recibo, cargando = false) } }
                .onFailure { e ->
                    _uiState.update {
                        if (e is ReciboError.NoEncontrado) {
                            it.copy(cargando = false, noEncontrado = true)
                        } else {
                            it.copy(cargando = false, error = e.aTipoErrorCarga())
                        }
                    }
                }
        }
    }
}