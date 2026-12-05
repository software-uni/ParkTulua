// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/pagos/PagoScreen.kt
package com.univalle.parqueaderoapp.ui.pagos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Primario
// Estos tres componentes y ReservaUiState venían del paquete de reserva (mismo paquete que la pantalla vieja).
// Si alguno es `private`, quítale el private. Si está en otro paquete, ajusta el import con Alt+Enter.
import com.univalle.parqueaderoapp.ui.reserva.screen.EncabezadoReserva
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaUiState
import com.univalle.parqueaderoapp.ui.reserva.screen.ResumenCosto
import com.univalle.parqueaderoapp.ui.reserva.screen.TarjetaParqueadero

/**
 * Pantalla "sin estado": solo dibuja lo que recibe y avisa con callbacks.
 * No conoce ViewModels, Stripe ni navegación.
 */
@Composable
fun PagoScreen(
    estadoReserva: ReservaUiState,
    estadoPago: EstadoPago,
    onVolver: () -> Unit,
    onPagarConTarjeta: () -> Unit,
    onPagarEnParqueadero: () -> Unit
) {
    val ocupado = estadoReserva.estaCargando || estadoPago.ocupado
    val mensajeError = (estadoPago as? EstadoPago.Error)?.mensaje ?: estadoReserva.errorMensaje

    Column(modifier = Modifier.fillMaxSize().background(FondoApp)) {
        EncabezadoReserva(
            onVolver = onVolver,
            titulo = "Pagar reserva",
            subtitulo = "Paso 2 de 2 · Pago",
            pasoActual = 2
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            TarjetaParqueadero(estadoReserva)
            ResumenCosto(estadoReserva)
            Text(
                text = "Al elegir una opción se guarda tu cupo y empieza a contar el tiempo para llegar.",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Neutro600
            )
            when (estadoPago) {
                is EstadoPago.Confirmando -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Confirmando tu pago…", fontSize = 13.sp, color = Neutro600)
                }
                is EstadoPago.EnRevision -> Text(
                    text = "Recibimos tu pago y lo estamos confirmando. Revisa tu reserva en unos minutos.",
                    fontSize = 13.sp,
                    color = Neutro600
                )
                else -> Unit
            }
            if (mensajeError != null) {
                Text(
                    text = mensajeError,
                    color = LlenoTexto,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Neutro0)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onPagarConTarjeta,
                enabled = !ocupado,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primario)
            ) {
                if (ocupado) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Pagar con tarjeta", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            OutlinedButton(
                onClick = onPagarEnParqueadero,
                enabled = !ocupado,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Pagar en el parqueadero", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}