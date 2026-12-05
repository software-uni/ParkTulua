// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/pagos/PagoViewModel.kt
package com.univalle.parqueaderoapp.ui.pagos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.domain.pago.CrearIntencionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.EsperarConfirmacionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.PagoException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoPago {
    data object Inactivo : EstadoPago
    data object Preparando : EstadoPago
    data class ListoParaPagar(val clientSecret: String) : EstadoPago
    data object EnHojaDePago : EstadoPago
    data object Confirmando : EstadoPago

    /** El pago se hizo en Stripe pero el servidor aún no lo confirma. No se permite pagar otra vez. */
    data object EnRevision : EstadoPago
    data object Exitoso : EstadoPago
    data class Error(val mensaje: String) : EstadoPago

    val ocupado: Boolean
        get() = this is Preparando || this is ListoParaPagar || this is EnHojaDePago ||
                this is Confirmando || this is EnRevision || this is Exitoso
}

/**
 * Resultado de la hoja de pago con un tipo PROPIO.
 * Así el ViewModel no importa nada de Stripe: quien traduce es `PagoRoute`.
 */
sealed interface ResultadoHoja {
    data object Completado : ResultadoHoja
    data object Cancelado : ResultadoHoja
    data object Fallido : ResultadoHoja
}

class PagoViewModel(
    private val crearIntencionPago: CrearIntencionPagoUseCase,
    private val esperarConfirmacionPago: EsperarConfirmacionPagoUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoPago>(EstadoPago.Inactivo)
    val estado: StateFlow<EstadoPago> = _estado.asStateFlow()

    // Se guarda en SavedStateHandle: si Android mata la app mientras Stripe está abierto, no se pierde.
    private var reservaEnPago: String?
        get() = savedStateHandle[CLAVE_RESERVA]
        set(valor) { savedStateHandle[CLAVE_RESERVA] = valor }

    fun iniciarPago(reservaId: String) {
        if (_estado.value.ocupado) return // evita doble toque
        reservaEnPago = reservaId
        _estado.value = EstadoPago.Preparando
        viewModelScope.launch {
            crearIntencionPago(reservaId)
                .onSuccess { _estado.value = EstadoPago.ListoParaPagar(it.clientSecret) }
                .onFailure { _estado.value = EstadoPago.Error(mensajeParaElUsuario(it)) }
        }
    }

    fun hojaPresentada() {
        _estado.value = EstadoPago.EnHojaDePago
    }

    fun alResultado(resultado: ResultadoHoja) {
        when (resultado) {
            ResultadoHoja.Cancelado -> _estado.value = EstadoPago.Inactivo
            ResultadoHoja.Fallido ->
                _estado.value = EstadoPago.Error("No se pudo completar el pago. Intenta de nuevo")
            ResultadoHoja.Completado -> esperarConfirmacion()
        }
    }

    // El webhook confirma la reserva unos segundos después: la app solo pregunta, nunca decide.
    private fun esperarConfirmacion() {
        val reservaId = reservaEnPago
        if (reservaId == null) {
            _estado.value = EstadoPago.EnRevision // pagó, pero no sabemos qué reserva: que revise
            return
        }
        _estado.value = EstadoPago.Confirmando
        viewModelScope.launch {
            val confirmada = esperarConfirmacionPago(reservaId)
            _estado.value = if (confirmada) EstadoPago.Exitoso else EstadoPago.EnRevision
        }
    }

    private fun mensajeParaElUsuario(e: Throwable): String = when (e) {
        is PagoException -> e.message ?: "No se pudo preparar el pago"
        is IOException -> "Sin conexión. Revisa tu internet e intenta de nuevo"
        else -> "No se pudo preparar el pago"
    }

    private companion object {
        const val CLAVE_RESERVA = "reserva_en_pago"
    }
}
