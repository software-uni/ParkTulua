package com.univalle.parqueaderoapp.ui.calificacion.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.calificacion.CalificacionError
import com.univalle.parqueaderoapp.data.calificacion.CalificacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class CalificacionViewModel(
    private val calificacionRepository: CalificacionRepository,
    private val estanciaId: String,
    parqueaderoNombre: String,
    servicioNombre: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CalificacionUiState(
            parqueaderoNombre = parqueaderoNombre,
            servicioNombre = servicioNombre
        )
    )
    val uiState: StateFlow<CalificacionUiState> = _uiState.asStateFlow()

    fun onValoracionSeleccionada(valoracion: Valoracion) {
        _uiState.update { it.copy(valoracion = valoracion, error = null) }
    }

    fun onMotivoClick(motivo: MotivoCalificacion) {
        _uiState.update {
            val nuevos = if (motivo in it.motivos) it.motivos - motivo else it.motivos + motivo
            it.copy(motivos = nuevos)
        }
    }

    fun onComentarioChange(texto: String) {
        if (texto.length > MAX_CARACTERES_COMENTARIO) return
        _uiState.update { it.copy(comentario = texto, error = null) }
    }

    fun onEnviar() {
        val estado = _uiState.value
        val valoracion = estado.valoracion ?: return
        if (!estado.puedeEnviar) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val comentario = estado.comentario.trim().takeIf { it.isNotEmpty() }
            calificacionRepository.enviarCalificacion(estanciaId, valoracion.valor, comentario)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, enviado = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = aError(e)) }
                }
        }
    }

    private fun aError(e: Throwable): ErrorCalificacion = when (e) {
        is CalificacionError.YaCalificada -> ErrorCalificacion.YA_CALIFICADA
        is CalificacionError.SinPermiso -> ErrorCalificacion.SIN_PERMISO
        is CalificacionError.Servidor -> ErrorCalificacion.GENERICO
        is IOException -> ErrorCalificacion.SIN_CONEXION
        else -> ErrorCalificacion.GENERICO
    }
}