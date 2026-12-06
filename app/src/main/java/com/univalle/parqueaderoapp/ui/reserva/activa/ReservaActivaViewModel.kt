package com.univalle.parqueaderoapp.ui.reserva.activa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.reserva.ReservaActiva
import com.univalle.parqueaderoapp.data.reserva.ReservaActivaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class ReservaActivaViewModel(
    private val repository: ReservaActivaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReservaActivaUiState())
    val uiState: StateFlow<ReservaActivaUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    fun iniciarConDatos(reservaInicial: ReservaActiva) {
        aplicarReserva(reservaInicial)
        cargarDesdeServidor(silencioso = true, respaldo = reservaInicial)
    }

    fun cargarDesdeServidor(silencioso: Boolean = false, respaldo: ReservaActiva? = null) {
        viewModelScope.launch {
            if (!silencioso) {
                _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            }
            repository.obtenerReservaActiva()
                .onSuccess { remota ->
                    val combinada = when {
                        remota != null && respaldo != null -> remota.copy(
                            parqueaderoDireccion = remota.parqueaderoDireccion.ifBlank { respaldo.parqueaderoDireccion },
                            latitud = remota.latitud ?: respaldo.latitud,
                            longitud = remota.longitud ?: respaldo.longitud,
                            duracionHoras = remota.duracionHoras ?: respaldo.duracionHoras,
                            tarifaHora = remota.tarifaHora ?: respaldo.tarifaHora,
                            montoPagado = remota.montoPagado ?: respaldo.montoPagado,
                            pagadoOnline = remota.pagadoOnline || respaldo.pagadoOnline,
                            venceEn = remota.venceEn ?: respaldo.venceEn,
                            creadaEn = remota.creadaEn ?: respaldo.creadaEn,
                        )
                        remota != null -> remota
                        respaldo != null -> respaldo
                        else -> null
                    }
                    if (combinada != null) {
                        aplicarReserva(combinada)
                    } else {
                        _uiState.update {
                            it.copy(
                                cargando = false,
                                reserva = null,
                                errorMensaje = "No tienes una reserva activa en este momento."
                            )
                        }
                    }
                }
                .onFailure { e ->
                    if (!silencioso) {
                        _uiState.update {
                            it.copy(
                                cargando = false,
                                errorMensaje = e.message ?: "No se pudo cargar tu reserva activa"
                            )
                        }
                    }
                }
        }
    }

    private fun aplicarReserva(reserva: ReservaActiva) {
        val ahora = Instant.now()
        val vence = reserva.venceEn ?: ahora.plusSeconds(900)
        val creada = reserva.creadaEn ?: ahora
        val totales = Duration.between(creada, vence).seconds.coerceAtLeast(1L).toInt()
        val restantes = Duration.between(ahora, vence).seconds.coerceAtLeast(0L).toInt()

        val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.forLanguageTag("es-CO"))
        val horaTexto = vence.atZone(ZoneId.systemDefault()).format(formatter)

        _uiState.update {
            it.copy(
                cargando = false,
                reserva = reserva,
                segundosTotales = totales.coerceAtLeast(restantes.coerceAtLeast(1)),
                segundosRestantes = restantes,
                horaLimiteTexto = horaTexto,
                errorMensaje = null
            )
        }
        iniciarTemporizador(vence)
    }

    private fun iniciarTemporizador(venceEn: Instant) {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val restantes = Duration.between(Instant.now(), venceEn).seconds.coerceAtLeast(0L).toInt()
                _uiState.update { it.copy(segundosRestantes = restantes) }
                if (restantes == 0) break
                delay(1000L)
            }
        }
    }

    fun abrirDialogoCancelar() {
        _uiState.update { it.copy(mostrarDialogoCancelar = true) }
    }

    fun cerrarDialogoCancelar() {
        _uiState.update { it.copy(mostrarDialogoCancelar = false) }
    }

    fun confirmarCancelacion() {
        val id = _uiState.value.reserva?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cancelando = true, mostrarDialogoCancelar = false, errorMensaje = null) }
            repository.cancelarReserva(id)
                .onSuccess {
                    tickerJob?.cancel()
                    _uiState.update { it.copy(cancelando = false, reservaCancelada = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            cancelando = false,
                            errorMensaje = e.message ?: "No se pudo cancelar la reserva"
                        )
                    }
                }
        }
    }
}