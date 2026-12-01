package com.univalle.parqueaderoapp.data.pagos.stripe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import com.univalle.parqueaderoapp.data.pagos.FabricaLanzadorPago
import com.univalle.parqueaderoapp.data.pagos.IntencionPago
import com.univalle.parqueaderoapp.data.pagos.LanzadorPago
import com.univalle.parqueaderoapp.data.pagos.ResultadoPago

class FabricaLanzadorPagoStripe(private val nombreComercio: String) : FabricaLanzadorPago {

    @Composable
    override fun crear(onResultado: (ResultadoPago) -> Unit): LanzadorPago {
        val hoja = rememberPaymentSheet { resultado ->
            onResultado(
                when (resultado) {
                    is PaymentSheetResult.Completed -> ResultadoPago.Aprobado
                    is PaymentSheetResult.Canceled -> ResultadoPago.Cancelado
                    is PaymentSheetResult.Failed -> ResultadoPago.Fallido()
                }
            )
        }
        return remember(hoja) {
            object : LanzadorPago {
                override fun cobrar(intencion: IntencionPago) {
                    hoja.presentWithPaymentIntent(
                        intencion.datosCliente.getValue("clientSecret"),
                        PaymentSheet.Configuration(merchantDisplayName = nombreComercio),
                    )
                }
            }
        }
    }
}