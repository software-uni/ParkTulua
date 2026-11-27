package com.univalle.parqueaderoapp.ui.historial.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.historial.HistorialRepository
import com.univalle.parqueaderoapp.ui.shared.estados.aTipoErrorCarga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistorialViewModel(
    private val historialRepository: HistorialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    private var paginaActual = 0

    init {
        cargarInicial()
    }

    fun cargarInicial() {
        paginaActual = 0
        _uiState.update { it.copy(cargandoInicial = true, error = null, errorAlCargarMas = false) }
        viewModelScope.launch {
            historialRepository.obtenerPagina(0, TAMANO_PAGINA)
                .onSuccess { pagina ->
                    _uiState.update {
                        it.copy(
                            operaciones = pagina.operaciones,
                            hayMas = pagina.hayMas,
                            cargandoInicial = false
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(cargandoInicial = false, error = e.aTipoErrorCarga()) }
                }
        }
    }

    fun cargarMas() {
        val estado = _uiState.value
        if (!estado.hayMas || estado.cargandoMas || estado.cargandoInicial) return

        _uiState.update { it.copy(cargandoMas = true, errorAlCargarMas = false) }
        viewModelScope.launch {
            historialRepository.obtenerPagina(paginaActual + 1, TAMANO_PAGINA)
                .onSuccess { pagina ->
                    paginaActual += 1
                    _uiState.update { actual ->
                        val conocidas = actual.operaciones.map { it.id }.toSet()
                        actual.copy(
                            operaciones = actual.operaciones + pagina.operaciones.filter { it.id !in conocidas },
                            hayMas = pagina.hayMas,
                            cargandoMas = false
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(cargandoMas = false, errorAlCargarMas = true) }
                }
        }
    }

    fun reintentar() {
        if (_uiState.value.operaciones.isEmpty()) cargarInicial() else cargarMas()
    }

    private companion object {
        const val TAMANO_PAGINA = 15
    }
}