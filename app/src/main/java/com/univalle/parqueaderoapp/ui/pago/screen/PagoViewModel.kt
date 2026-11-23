package com.univalle.parqueaderoapp.ui.pago.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.pagos.EstadoConfirmacion
import com.univalle.parqueaderoapp.data.pagos.PagoRepository
import com.univalle.parqueaderoapp.data.pagos.ReservaNoDisponibleException
import com.univalle.parqueaderoapp.data.pagos.ResultadoPago
import com.univalle.parqueaderoapp.data.pagos.SesionNoDisponibleException
import com.univalle.parqueaderoapp.data.pagos.SinConexionPagoException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PagoViewModel(private val repositorio: PagoRepository) : ViewModel() {

    private val _estado = MutableStateFlow<PagoUiState>(PagoUiState.Inactivo)
    val estado: StateFlow<PagoUiState> = _estado.asStateFlow()

    private var reservaId: String? = null

    fun iniciar(reservaId: String) {
        when (_estado.value) {
            is PagoUiState.Preparando, is PagoUiState.HojaAbierta,
            is PagoUiState.Confirmando, is PagoUiState.Confirmado -> return
            else -> Unit
        }
        this.reservaId = reservaId
        _estado.value = PagoUiState.Preparando
        viewModelScope.launch {
            repositorio.crearIntencion(reservaId).fold(
                onSuccess = { _estado.value = PagoUiState.ListoParaCobrar(it) },
                onFailure = { _estado.value = PagoUiState.Error(clasificar(it)) },
            )
        }
    }

    fun hojaAbierta() {
        _estado.value = PagoUiState.HojaAbierta
    }

    fun reintentar() {
        reservaId?.let(::iniciar)
    }

    fun alResultado(resultado: ResultadoPago) {
        when (resultado) {
            ResultadoPago.Aprobado -> verificarConfirmacion()
            ResultadoPago.Cancelado -> _estado.value = PagoUiState.Cancelado
            is ResultadoPago.Fallido -> _estado.value = PagoUiState.Rechazado
        }
    }

    // La app no da por buena la reserva solo porque Stripe aprobó: espera al webhook.
    fun verificarConfirmacion() {
        val id = reservaId ?: return
        if (_estado.value is PagoUiState.Confirmando) return
        _estado.value = PagoUiState.Confirmando
        viewModelScope.launch {
            _estado.value = when (esperarConfirmacion(id)) {
                EstadoConfirmacion.CONFIRMADA -> PagoUiState.Confirmado
                EstadoConfirmacion.DEMORADA -> PagoUiState.ConfirmacionDemorada
                EstadoConfirmacion.NO_ACTIVA -> PagoUiState.Error(ErrorPago.RESERVA_NO_DISPONIBLE)
            }
        }
    }

    private suspend fun esperarConfirmacion(id: String): EstadoConfirmacion {
        repeat(INTENTOS_CONFIRMACION) {
            when (repositorio.estadoReserva(id).getOrNull()) {
                "confirmada" -> return EstadoConfirmacion.CONFIRMADA
                "cancelada", "vencida", "utilizada" -> return EstadoConfirmacion.NO_ACTIVA
            }
            delay(PAUSA_CONFIRMACION_MS)
        }
        return EstadoConfirmacion.DEMORADA
    }

    private fun clasificar(t: Throwable): ErrorPago = when (t) {
        is SinConexionPagoException -> ErrorPago.SIN_CONEXION
        is SesionNoDisponibleException -> ErrorPago.SESION
        is ReservaNoDisponibleException -> ErrorPago.RESERVA_NO_DISPONIBLE
        else -> ErrorPago.GENERICO
    }

    private companion object {
        const val INTENTOS_CONFIRMACION = 12
        const val PAUSA_CONFIRMACION_MS = 1_500L
    }
}

