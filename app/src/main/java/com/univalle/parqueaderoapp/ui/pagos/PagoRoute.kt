// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/pagos/PagoRoute.kt
package com.univalle.parqueaderoapp.ui.pagos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaUiState
import android.util.Log

/**
 * Pantalla "contenedora": es el ÚNICO archivo de UI que conoce el SDK de Stripe.
 * Une el ViewModel con la pantalla, abre la hoja de pago y avisa cuando el pago terminó.
 * (Reemplaza a `PagoConStripeHost` y a `HojaDePagoStripe`: ya no debe quedar ninguno de los dos.)
 */
@Composable
fun PagoRoute(
    estadoReserva: ReservaUiState,
    pagoViewModel: PagoViewModel,
    onVolver: () -> Unit,
    onPagarConTarjeta: () -> Unit,
    onPagarEnParqueadero: () -> Unit,
    onPagoExitoso: () -> Unit
) {
    val estadoPago by pagoViewModel.estado.collectAsState()
    val hojaDePago = rememberPaymentSheet { pagoViewModel.alResultado(it.aResultadoHoja()) }

    LaunchedEffect(estadoPago) {
        when (val actual = estadoPago) {
            is EstadoPago.ListoParaPagar -> {
                hojaDePago.presentWithPaymentIntent(
                    actual.clientSecret,
                    PaymentSheet.Configuration.Builder("Park Tuluá").build()
                )
                pagoViewModel.hojaPresentada()
            }
            is EstadoPago.Exitoso -> onPagoExitoso()
            else -> Unit
        }
    }

    PagoScreen(
        estadoReserva = estadoReserva,
        estadoPago = estadoPago,
        onVolver = onVolver,
        onPagarConTarjeta = onPagarConTarjeta,
        onPagarEnParqueadero = onPagarEnParqueadero
    )
}

/** Traduce el tipo de Stripe al tipo propio, para que el ViewModel no dependa del SDK. */
private fun PaymentSheetResult.aResultadoHoja(): ResultadoHoja = when (this) {
    is PaymentSheetResult.Completed -> ResultadoHoja.Completado
    is PaymentSheetResult.Canceled -> ResultadoHoja.Cancelado
    is PaymentSheetResult.Failed -> {
        Log.e("PagoStripe", "La hoja de pago falló: ${error.message}", error)
        ResultadoHoja.Fallido
    }
}