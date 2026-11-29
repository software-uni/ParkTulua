package com.univalle.parqueaderoapp.ui.reserva.screen

import androidx.lifecycle.ViewModel
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.domain.model.ReglasPlaca
import com.univalle.parqueaderoapp.ui.vehiculo.screen.TipoVehiculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.domain.model.ParqueaderoMapa
import com.univalle.parqueaderoapp.domain.model.TipoDisponibilidad
import kotlinx.coroutines.launch

// 1. El estado: guarda lo que el usuario elige y la respuesta de Supabase
data class ReservaUiState(
    // Datos del parqueadero (vienen del detalle)
    val parqueaderoId: String = "",
    val nombreParqueadero: String = "",
    val direccionParqueadero: String = "",
    val tarifaDesde: Double? = null,
    val tiposDelParqueadero: List<TipoDisponibilidad> = emptyList(),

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
    /** Solo los tipos que este parqueadero admite. */
    val tiposPermitidos: List<TipoVehiculo>
        get() = TipoVehiculo.entries.filter { t ->
            tiposDelParqueadero.any { it.tipoCodigo.equals(t.codigo, ignoreCase = true) }
        }

    private val disponibilidadDelTipo: TipoDisponibilidad?
        get() = tiposDelParqueadero.firstOrNull { it.tipoCodigo.equals(tipo?.codigo, ignoreCase = true) }

    /** Tarifa del tipo elegido; null si aún no eligió tipo o el parqueadero no la publicó. */
    val tarifaPorHora: Double?
        get() = disponibilidadDelTipo?.tarifaHora

    val totalEstimado: Double?
        get() = tarifaPorHora?.let { it * duracionEstimadaHoras }

    val mostrarPlaca: Boolean
        get() = esInvitado && tipo?.requierePlaca == true

    val puedeContinuar: Boolean
        get() = !estaCargando && if (esInvitado) {
            tipo != null && (tipo.requierePlaca.not() || placaValida)
        } else {
            vehiculoId != null
        }
}
class ReservaViewModel(
    private val reservaRepository: ReservaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReservaUiState())
    val uiState: StateFlow<ReservaUiState> = _uiState.asStateFlow()

    // --- Paso 1: tus datos ---

    fun onTipoSeleccionado(tipo: TipoVehiculo) {
        val (esValida, mensaje) = ReglasPlaca.validar(_uiState.value.placa, tipo.codigo, tipo.requierePlaca)
        _uiState.update {
            it.copy(tipo = tipo, placaValida = esValida, errorFormatoPlaca = mensaje, errorMensaje = null)
        }
    }

    fun onPlacaChange(texto: String) {
        val limpia = ReglasPlaca.normalizar(texto)
        val tipo = _uiState.value.tipo
        val (esValida, mensaje) = ReglasPlaca.validar(limpia, tipo?.codigo, tipo?.requierePlaca ?: false)
        _uiState.update {
            it.copy(placa = limpia, placaValida = esValida, errorFormatoPlaca = mensaje, errorMensaje = null)
        }
    }

    fun seleccionarTiempoLlegada(minutos: Int) {
        _uiState.update { it.copy(minutosParaLlegar = minutos) }
    }

    fun aumentarDuracion() {
        if (_uiState.value.duracionEstimadaHoras < 24) {
            _uiState.update { it.copy(duracionEstimadaHoras = it.duracionEstimadaHoras + 1) }
        }
    }

    fun disminuirDuracion() {
        if (_uiState.value.duracionEstimadaHoras > 1) {
            _uiState.update { it.copy(duracionEstimadaHoras = it.duracionEstimadaHoras - 1) }
        }
    }

    // --- Navegación entre pasos ---

    fun continuarAlPago() {
        if (_uiState.value.puedeContinuar) {
            _uiState.update { it.copy(paso = 2) }
        }
    }

    fun volverAlPaso1() {
        _uiState.update { it.copy(paso = 1) }
    }
    // --- Datos que llegan de la pantalla anterior ---

    fun iniciar(parqueadero: ParqueaderoMapa, esInvitado: Boolean) {
        _uiState.update {
            it.copy(
                parqueaderoId = parqueadero.id,
                nombreParqueadero = parqueadero.nombre,
                direccionParqueadero = parqueadero.direccion,
                tarifaDesde = parqueadero.tarifaDesde,
                tiposDelParqueadero = parqueadero.tipos,
                esInvitado = esInvitado
            )
        }
    }

    // Solo para quien tiene cuenta: elige uno de sus vehículos guardados
    fun onVehiculoSeleccionado(vehiculoId: String) {
        _uiState.update { it.copy(vehiculoId = vehiculoId, errorMensaje = null) }
    }

    // --- Confirmar ---

    fun confirmarReserva() {
        val estado = _uiState.value
        if (!estado.puedeContinuar) return

        val minutosEstancia = estado.duracionEstimadaHoras * 60

        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, errorMensaje = null) }

            val resultado = if (estado.esInvitado) {
                val tipo = estado.tipo ?: return@launch
                reservaRepository.crearReservaInvitada(
                    parqueaderoId = estado.parqueaderoId,
                    tipoCodigo = tipo.codigo,
                    placa = estado.placa.takeIf { tipo.requierePlaca },
                    duracionEstimadaMin = minutosEstancia,
                    minutosParaLlegar = estado.minutosParaLlegar
                )
            } else {
                val vehiculoId = estado.vehiculoId ?: return@launch
                reservaRepository.crearReserva(
                    parqueaderoId = estado.parqueaderoId,
                    vehiculoId = vehiculoId,
                    duracionEstimadaMin = minutosEstancia,
                    minutosParaLlegar = estado.minutosParaLlegar
                )
            }

            resultado
                .onSuccess { respuesta ->
                    _uiState.update {
                        it.copy(
                            estaCargando = false,
                            reservaId = respuesta.reservaId,
                            venceEn = respuesta.venceEn,
                            codigoQr = respuesta.qr
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            estaCargando = false,
                            errorMensaje = e.message ?: "No se pudo crear la reserva"
                        )
                    }
                }
        }
    }
}