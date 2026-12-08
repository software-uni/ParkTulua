// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/reserva/llegada/LlegadaViewModel.kt
package com.univalle.parqueaderoapp.ui.reserva.llegada

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.univalle.parqueaderoapp.data.reserva.LlegadaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Pantalla "¡Llegaste!". Recibe `reservaId` por la ruta de navegación (SavedStateHandle).
 *
 * Dos momentos:
 *  1. Antes del escaneo: la reserva está pendiente/confirmada. Se muestra el QR de ingreso.
 *  2. Después del escaneo: el servidor crea la estancia (con la hora de entrada) y activa el
 *     código de retiro. La pantalla lo detecta consultando cada pocos segundos.
 */
class LlegadaViewModel(
    private val repository: LlegadaRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val reservaId: String =
        checkNotNull(savedStateHandle.get<String>(ARG_RESERVA_ID)) { "Falta el argumento $ARG_RESERVA_ID" }

    private val _estado = MutableStateFlow(LlegadaUiState())
    val estado: StateFlow<LlegadaUiState> = _estado.asStateFlow()

    /**
     * Consulta al servidor cada [INTERVALO_MS] hasta tener el código de retiro (ya no cambia),
     * hasta saber que la reserva ya no está vigente, o hasta alcanzar el máximo de errores de red.
     */
    suspend fun sondear() {
        var erroresConsecutivos = 0
        while (true) {
            refrescar()
            val actual = _estado.value
            if (actual.estanciaFinalizada || actual.reservaNoVigente) return
            if (actual.hayError) {
                erroresConsecutivos++
                if (erroresConsecutivos >= MAX_ERRORES_CONSECUTIVOS) return
            } else {
                erroresConsecutivos = 0
            }
            delay(if (actual.codigoRetiro != null) INTERVALO_ESTANCIA_MS else INTERVALO_MS)
        }
    }

    fun alternarCodigo() {
        _estado.update { it.copy(codigoVisible = !it.codigoVisible) }
    }

    private suspend fun refrescar() {
        val datos = repository.obtenerLlegada(reservaId).getOrElse {
            _estado.update { s -> s.copy(cargando = false, hayError = true) }
            return
        }

        val vigente = datos.estadoReserva in ESTADOS_VIGENTES
        _estado.update { s ->
            s.copy(
                cargando = false,
                hayError = false,
                parqueaderoNombre = datos.parqueaderoNombre,
                placa = datos.placa,
                pagado = datos.pagado,
                horaEntrada = datos.horaEntrada,
                estanciaId = datos.estanciaId,
                estanciaFinalizada = datos.estanciaFinalizada,
                reservaNoVigente = !vigente && datos.estanciaId == null,
            )
        }

        // QR: solo mientras la reserva está vigente. Una vez cargado se conserva en memoria.
        if (vigente && _estado.value.qr == null) {
            repository.obtenerQr(reservaId)
                .onSuccess { qr -> _estado.update { it.copy(qr = qr) } }
                .onFailure { _estado.update { it.copy(hayError = true) } }
        }

        // Código de retiro: solo existe cuando ya hay estancia en curso.
        val estanciaId = datos.estanciaId
        if (estanciaId != null && !datos.estanciaFinalizada && _estado.value.codigoRetiro == null) {
            repository.obtenerCodigoRetiro(estanciaId)
                .onSuccess { codigo -> _estado.update { it.copy(codigoRetiro = codigo) } }
                .onFailure { _estado.update { it.copy(hayError = true) } }
        }
    }

    companion object {
        /** Nombre del argumento en la ruta de navegación. */
        const val ARG_RESERVA_ID = "reservaId"
        private const val INTERVALO_MS = 2_000L
        private const val INTERVALO_ESTANCIA_MS = 2_000L
        private const val MAX_ERRORES_CONSECUTIVOS = 5
        private val ESTADOS_VIGENTES = setOf("pendiente", "confirmada")

    }
}