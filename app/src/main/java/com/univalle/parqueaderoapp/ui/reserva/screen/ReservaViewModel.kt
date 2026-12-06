package com.univalle.parqueaderoapp.ui.reserva.screen

import androidx.lifecycle.ViewModel
import android.util.Log
import com.univalle.parqueaderoapp.data.fidelizacion.SellosParqueadero
import com.univalle.parqueaderoapp.data.fidelizacion.SellosRepository
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.domain.model.ReglasPlaca
import com.univalle.parqueaderoapp.ui.vehiculo.screen.TipoVehiculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.vehiculos.VehiculoEntity
import com.univalle.parqueaderoapp.data.vehiculos.VehiculoRepository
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
    val vehiculosGuardados: List<VehiculoEntity> = emptyList(),
    val cargandoVehiculos: Boolean = false,

    // Lo que el usuario modifica en la pantalla
    val minutosParaLlegar: Int = 15,
    val duracionEstimadaHoras: Int = 2,

    // Hora gratis por sellos (solo con cuenta; el servidor decide)
    val sellos: SellosParqueadero? = null,
    val usarHoraGratis: Boolean = false,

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

    val vehiculoSeleccionado: VehiculoEntity?
        get() = vehiculosGuardados.firstOrNull { it.id == vehiculoId }

    /** ¿Este parqueadero admite el tipo de este vehículo? */
    fun admite(vehiculo: VehiculoEntity): Boolean =
        tiposDelParqueadero.any { it.tipoNombre.equals(vehiculo.tipo, ignoreCase = true) }

    private val disponibilidadDelTipo: TipoDisponibilidad?
        get() = if (esInvitado) {
            tiposDelParqueadero.firstOrNull { it.tipoCodigo.equals(tipo?.codigo, ignoreCase = true) }
        } else {
            tiposDelParqueadero.firstOrNull { it.tipoNombre.equals(vehiculoSeleccionado?.tipo, ignoreCase = true) }
        }
    /** Tarifa del tipo elegido; null si aún no eligió tipo o el parqueadero no la publicó. */
    val tarifaPorHora: Double?
        get() = disponibilidadDelTipo?.tarifaHora

    val horaGratisDisponible: Boolean
        get() = !esInvitado && sellos?.recompensaDisponible == true

    /** Igual que el servidor: min(horas de recompensa, horas estimadas). */
    val horasGratisAplicadas: Int
        get() = if (usarHoraGratis && horaGratisDisponible) {
            minOf(sellos?.horasRecompensa ?: 0, duracionEstimadaHoras)
        } else 0

    val totalEstimado: Double?
        get() = tarifaPorHora?.let { it * (duracionEstimadaHoras - horasGratisAplicadas) }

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
    private val reservaRepository: ReservaRepository,
    private val vehiculoRepository: VehiculoRepository,
    private val sellosRepository: SellosRepository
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
        if (!esInvitado) {
            cargarVehiculos()
            cargarSellos(parqueadero.id)
        }
    }
    private fun cargarSellos(parqueaderoId: String) {
        viewModelScope.launch {
            sellosRepository.obtenerSellosDe(parqueaderoId)
                .onSuccess { s -> _uiState.update { it.copy(sellos = s) } }
                .onFailure { Log.w("Reserva", "Sellos no cargados: ${it.message}") }
        }
    }

    fun onUsarHoraGratis(usar: Boolean) {
        _uiState.update { it.copy(usarHoraGratis = usar) }
    }

    private fun cargarVehiculos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoVehiculos = true) }
            vehiculoRepository.obtenerVehiculosUsuario()
                .onSuccess { lista ->
                    _uiState.update { it.copy(vehiculosGuardados = lista, cargandoVehiculos = false) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            cargandoVehiculos = false,
                            errorMensaje = e.message ?: "No se pudieron cargar tus vehículos"
                        )
                    }
                }
        }
    }

    // Solo para quien tiene cuenta: elige uno de sus vehículos guardados
    fun onVehiculoSeleccionado(vehiculoId: String) {
        _uiState.update { it.copy(vehiculoId = vehiculoId, errorMensaje = null) }
    }

    // --- Confirmar ---

    fun confirmarReserva(alConfirmarSinPago: ((String) -> Unit)? = null, alCrearse: (String) -> Unit) {
        val estado = _uiState.value

        // Reintento (por ejemplo, canceló Stripe): reutiliza la reserva ya creada
        estado.reservaId?.let { alCrearse(it); return }
        if (!estado.puedeContinuar || estado.estaCargando) return

        val tipo = estado.tipo
        val vehiculoId = estado.vehiculoId
        if (estado.esInvitado && tipo == null) return
        if (!estado.esInvitado && vehiculoId == null) return

        val minutosEstancia = estado.duracionEstimadaHoras * 60

        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, errorMensaje = null) }
            try {
                val resultado = if (estado.esInvitado) {
                    reservaRepository.crearReservaInvitada(
                        parqueaderoId = estado.parqueaderoId,
                        tipoCodigo = checkNotNull(tipo).codigo,
                        placa = estado.placa.takeIf { tipo.requierePlaca },
                        duracionEstimadaMin = minutosEstancia,
                        minutosParaLlegar = estado.minutosParaLlegar
                    )
                } else {
                    reservaRepository.crearReserva(
                        parqueaderoId = estado.parqueaderoId,
                        vehiculoId = checkNotNull(vehiculoId),
                        duracionEstimadaMin = minutosEstancia,
                        minutosParaLlegar = estado.minutosParaLlegar,
                        usarHoraGratis = estado.horasGratisAplicadas > 0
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
                        // Si la hora gratis cubre todo, la reserva ya viene confirmada y no hay pago.
                        if (respuesta.estado == "confirmada" && alConfirmarSinPago != null) {
                            alConfirmarSinPago(respuesta.reservaId)
                        } else {
                            alCrearse(respuesta.reservaId)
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
            } finally {
                _uiState.update { it.copy(estaCargando = false) }
            }
        }
    }
}