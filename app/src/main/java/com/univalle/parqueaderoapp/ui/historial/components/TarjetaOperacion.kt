package com.univalle.parqueaderoapp.ui.historial.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.historial.OperacionHistorial
import com.univalle.parqueaderoapp.ui.historial.screen.formatearDuracion
import com.univalle.parqueaderoapp.ui.historial.screen.formatearFechaOperacion
import com.univalle.parqueaderoapp.ui.historial.screen.formatearPesos
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText

@Composable
fun TarjetaOperacion(
    operacion: OperacionHistorial,
    onVerRecibo: (pagoId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Neutro0, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = operacion.parqueaderoNombre,
                style = ButtonText.copy(fontSize = 15.sp),
                color = Neutro900,
                modifier = Modifier.weight(1f)
            )
            EtiquetaEstadoOperacion(estado = operacion.estado)
        }
        Text(
            text = formatearFechaOperacion(operacion.fecha),
            style = BodyS.copy(fontSize = 13.sp),
            color = Neutro600
        )
        Text(
            text = detalleVehiculo(operacion),
            style = BodyS.copy(fontSize = 13.sp),
            color = Neutro600
        )
        HorizontalDivider(color = BordeSuave, modifier = Modifier.padding(vertical = 6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = operacion.total?.let { formatearPesos(it) } ?: "—",
                style = ButtonText.copy(fontWeight = FontWeight.Bold),
                color = Neutro900
            )
            val pago = operacion.pago
            if (pago == null) {
                Text(
                    text = stringResource(R.string.historial_sin_cobro),
                    style = BodyS.copy(fontSize = 13.sp),
                    color = Neutro600
                )
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${stringResource(etiquetaPago(pago.estado))} · ${pago.referencia}",
                        style = BodyS.copy(fontSize = 12.sp),
                        color = Neutro600
                    )
                    if (pago.estado == EstadoPagoHistorial.APROBADO) {
                        Text(
                            text = stringResource(R.string.historial_ver_recibo),
                            style = ButtonText.copy(fontSize = 13.sp),
                            color = Primario,
                            modifier = Modifier
                                .clickable { onVerRecibo(pago.id) }
                                .padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun etiquetaPago(estado: EstadoPagoHistorial): Int = when (estado) {
    EstadoPagoHistorial.APROBADO -> R.string.historial_pago_aprobado
    EstadoPagoHistorial.PENDIENTE -> R.string.historial_pago_pendiente
    EstadoPagoHistorial.RECHAZADO -> R.string.historial_pago_rechazado
}

private fun detalleVehiculo(operacion: OperacionHistorial): String =
    listOfNotNull(
        operacion.tipoVehiculo,
        operacion.placa,
        operacion.duracionMin?.let { formatearDuracion(it) }
    ).joinToString(" · ")