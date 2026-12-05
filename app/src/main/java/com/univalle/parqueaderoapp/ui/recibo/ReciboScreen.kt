package com.univalle.parqueaderoapp.ui.recibo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Lleno
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.recibo.DescuentoRecibo
import com.univalle.parqueaderoapp.data.recibo.MedioPagoRecibo
import com.univalle.parqueaderoapp.data.recibo.Recibo
import com.univalle.parqueaderoapp.ui.componet.botones.botones.BotonPrincipal
import com.univalle.parqueaderoapp.ui.historial.screen.formatearDuracion
import com.univalle.parqueaderoapp.ui.historial.screen.formatearFechaRecibo
import com.univalle.parqueaderoapp.ui.historial.screen.formatearPesos
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoCargando
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoError
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoVacio
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText

private val VerdeAprobado = Color(0xFF17674A)
private val FondoVerde = Color(0xFFE4F6EE)

@Composable
fun ReciboScreen(
    estado: ReciboUiState,
    onVolver: () -> Unit,
    onCompartir: (Recibo) -> Unit,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .systemBarsPadding()
    ) {
        Encabezado(referencia = estado.recibo?.referencia, onVolver = onVolver)
        when {
            estado.cargando -> EstadoCargando(modifier = Modifier.weight(1f))
            estado.noEncontrado ->
                EstadoVacio(
                    titulo = R.string.recibo_no_encontrado_titulo,
                    descripcion = R.string.recibo_no_encontrado_descripcion,
                    modifier = Modifier.weight(1f)
                )
            estado.error != null ->
                EstadoError(
                    onReintentar = onReintentar,
                    descripcion = estado.error.descripcion,
                    modifier = Modifier.weight(1f)
                )
            estado.recibo != null -> ContenidoRecibo(estado.recibo, onCompartir, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Encabezado(referencia: String?, onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Neutro0, RoundedCornerShape(12.dp))
                .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
                .clickable(onClick = onVolver),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.historial_volver),
                tint = Neutro900
            )
        }
        Column {
            Text(text = stringResource(R.string.recibo_titulo), style = ButtonText.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Neutro900)
            if (referencia != null) {
                Text(text = referencia, style = BodyS.copy(fontSize = 13.sp), color = Neutro600)
            }
        }
    }
}

@Composable
private fun ContenidoRecibo(recibo: Recibo, onCompartir: (Recibo) -> Unit, modifier: Modifier) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ResumenDelPago(recibo)
            DetalleDelPago(recibo)
        }
        Box(modifier = Modifier.padding(24.dp)) {
            BotonPrincipal(
                texto = stringResource(R.string.recibo_compartir),
                onClick = { onCompartir(recibo) },
                enabled = true
            )
        }
    }
}

@Composable
private fun ResumenDelPago(recibo: Recibo) {
    val aprobado = recibo.estado == EstadoPagoHistorial.APROBADO
    val color = if (recibo.estado == EstadoPagoHistorial.RECHAZADO) Lleno else VerdeAprobado
    val forma = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Neutro0, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(if (aprobado) FondoVerde else Color.Transparent, RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = if (aprobado) "✓" else "!", fontSize = 22.sp, color = color, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                when (recibo.estado) {
                    EstadoPagoHistorial.APROBADO -> R.string.historial_pago_aprobado
                    EstadoPagoHistorial.PENDIENTE -> R.string.historial_pago_pendiente
                    EstadoPagoHistorial.RECHAZADO -> R.string.historial_pago_rechazado
                }
            ),
            style = ButtonText.copy(fontSize = 14.sp),
            color = color
        )
        Text(text = formatearPesos(recibo.monto), style = ButtonText.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold), color = Neutro900)
        Text(
            text = formatearFechaRecibo(recibo.fecha),
            style = BodyS.copy(fontSize = 13.sp),
            color = Neutro600,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DetalleDelPago(recibo: Recibo) {
    val forma = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Neutro0, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Fila(stringResource(R.string.recibo_parqueadero), recibo.parqueaderoNombre)
        Fila(
            stringResource(R.string.recibo_vehiculo),
            listOfNotNull(recibo.tipoVehiculo, recibo.placa).joinToString(" · ")
        )
        if (recibo.duracionMin != null && recibo.tarifaHora != null) {
            Fila("${formatearDuracion(recibo.duracionMin)} × ${formatearPesos(recibo.tarifaHora)}", "")
        }
        recibo.descuento?.let { Fila(it.etiqueta, formatearPesos(-it.monto), destacado = true) }
        HorizontalDivider(color = BordeSuave)
        Fila(stringResource(R.string.recibo_total_pagado), formatearPesos(recibo.monto), negrita = true)
        HorizontalDivider(color = BordeSuave)
        recibo.medioPago?.let { Fila(stringResource(R.string.recibo_medio_pago), "${it.marca} · ${it.ultimos4}") }
        Fila(stringResource(R.string.recibo_referencia), recibo.referencia)
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String, negrita: Boolean = false, destacado: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = etiqueta, style = BodyS.copy(fontSize = if (negrita) 15.sp else 13.sp), color = if (negrita) Neutro900 else Neutro600)
        Text(
            text = valor,
            style = ButtonText.copy(fontSize = if (negrita) 18.sp else 13.sp, fontWeight = FontWeight.Bold),
            color = if (destacado) VerdeAprobado else Neutro900,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReciboScreenPreview() {
    ReciboScreen(
        estado = ReciboUiState(
            cargando = false,
            recibo = Recibo(
                pagoId = "p1", referencia = "PT-000412", estado = EstadoPagoHistorial.APROBADO, monto = 5950,
                fecha = "2026-10-13T20:42:00+00:00", parqueaderoNombre = "Parqueadero Central",
                tipoVehiculo = "Automóvil", placa = "TUL482", duracionMin = 120, tarifaHora = 3500,
                descuento = DescuentoRecibo("Descuento primera reserva (15%)", 1050),
                medioPago = MedioPagoRecibo("Visa", "4417")
            )
        ),
        onVolver = {}, onCompartir = {}, onReintentar = {}
    )
}