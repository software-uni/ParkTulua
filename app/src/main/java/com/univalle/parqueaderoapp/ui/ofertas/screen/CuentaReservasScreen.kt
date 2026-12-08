package com.univalle.parqueaderoapp.ui.ofertas.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.AcentoClaro
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.DisponibleTexto
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.LlenoFondo
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PocaFondo
import co.parktulua.core.designsystem.PocaTexto
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.reserva.EstadoReserva
import com.univalle.parqueaderoapp.data.reserva.ReservaGuardada
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Texto sobre AcentoClaro del Figma; pendiente de oficializar en Color.kt.
private val CuentaTextoAcento = Color(0xFF0E5F6E)

/**
 * Reservas guardadas con cuenta (F-21 · UNI-120): la reserva activa, las anteriores y el acceso
 * al historial. Las reservas son las de la cuenta (RF-06.2).
 * "Ofertas para ti" no se muestra: no existe fuente de ofertas (UNI-121) y no se usan datos simulados.
 * "Ver cronómetro" (F-11) y "Ver historial completo" (F-20) quedan como callbacks hasta que
 * esas pantallas existan.
 */
@Composable
fun CuentaReservasScreen(
    estado: CuentaReservasUiState,
    nombre: String?,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    onVerCronometro: (ReservaGuardada) -> Unit,
    onVerHistorial: () -> Unit,
    onVerCodigo: (ReservaGuardada) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoApp)
            .statusBarsPadding()
    ) {
        CuentaEncabezado(nombre = nombre, onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                estado.cargando -> CuentaCargando()
                estado.error -> CuentaError(onReintentar = onReintentar)
                estado.vacio -> CuentaVacio()
                else -> {
                    SellosSeccion(sellos = estado.sellos)
                    if (estado.enParqueadero.isNotEmpty()) {
                        CuentaTitulo("En el parqueadero")
                        estado.enParqueadero.forEach { reserva ->
                            CuentaTarjetaBase {
                                CuentaResumen(reserva)
                                CuentaBoton("Ver código de retiro") { onVerCodigo(reserva) }
                            }
                        }
                    }
                    if (estado.porLlegar.isNotEmpty()) {
                        CuentaTitulo("Por llegar")
                        estado.porLlegar.forEachIndexed { indice, reserva ->
                            CuentaTarjetaPorLlegar(
                                reserva = reserva,
                                onVerCodigo = onVerCodigo,
                                onVerCronometro = onVerCronometro.takeIf { indice == 0 },
                            )
                        }
                    }
                    if (estado.anteriores.isNotEmpty()) {
                        CuentaTitulo("Anteriores")
                        estado.anteriores.forEach { CuentaFilaAnterior(it) }
                    }
                    TextButton(
                        onClick = onVerHistorial,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = stringResource(R.string.cuenta_reservas_ver_historial),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Acento
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CuentaEncabezado(nombre: String?, onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cuenta_reservas_volver),
                tint = Neutro900,
                modifier = Modifier.size(24.dp)
            )
        }
        Column {
            Text(
                text = if (nombre.isNullOrBlank()) {
                    stringResource(R.string.cuenta_reservas_saludo_sin_nombre)
                } else {
                    stringResource(R.string.cuenta_reservas_saludo, nombre)
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900
            )
            Text(
                text = stringResource(R.string.cuenta_reservas_subtitulo),
                fontSize = 12.sp,
                color = Neutro600
            )
        }
    }
}

@Composable
private fun CuentaTitulo(texto: String) {
    Text(
        text = texto,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Neutro900,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun CuentaTarjetaBase(contenido: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Neutro0,
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            contenido()
        }
    }
}

@Composable
private fun CuentaResumen(reserva: ReservaGuardada) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(14.dp), color = PrimarioClaro, modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "P", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Primario)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = reserva.parqueaderoNombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Neutro900)
            val vehiculo = listOfNotNull(reserva.tipoVehiculo, reserva.placa).joinToString(" · ")
            Text(text = vehiculo, fontSize = 13.sp, color = Neutro600)
        }
    }
}

@Composable
private fun CuentaBoton(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Primario, contentColor = Neutro0),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        Text(text = texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CuentaTarjetaPorLlegar(
    reserva: ReservaGuardada,
    onVerCodigo: (ReservaGuardada) -> Unit,
    onVerCronometro: ((ReservaGuardada) -> Unit)?,
) {
    val minutos by produceState(initialValue = minutosHasta(reserva.venceEn), reserva.venceEn) {
        while (true) {
            value = minutosHasta(reserva.venceEn)
            delay(15_000)
        }
    }

    CuentaTarjetaBase {
        CuentaResumen(reserva)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (minutos > 0) {
                    stringResource(R.string.cuenta_reservas_llega_en, minutos)
                } else {
                    stringResource(R.string.cuenta_reservas_tiempo_agotado)
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900
            )
            CuentaEtiquetaEstado(reserva.estado)
        }
        CuentaBoton("Ver QR de ingreso") { onVerCodigo(reserva) }
        if (onVerCronometro != null) {
            TextButton(onClick = { onVerCronometro(reserva) }, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Ver tiempo o cancelar", fontWeight = FontWeight.SemiBold, color = Acento)
            }
        }
    }
}

@Composable
private fun CuentaFilaAnterior(reserva: ReservaGuardada) {
    CuentaTarjetaBase {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reserva.parqueaderoNombre, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Neutro900)
                val detalle = listOfNotNull(fechaCorta(reserva.creadaEn), reserva.tipoVehiculo, reserva.placa)
                    .joinToString(" · ")
                Text(text = detalle, fontSize = 12.sp, color = Neutro600)
            }
            CuentaEtiquetaEstado(reserva.estado)
        }
    }
}

@Composable
private fun CuentaEtiquetaEstado(estado: EstadoReserva) {
    val (fondo, texto) = when (estado) {
        EstadoReserva.PENDIENTE -> PocaFondo to PocaTexto
        EstadoReserva.CONFIRMADA -> AcentoClaro to CuentaTextoAcento
        EstadoReserva.UTILIZADA -> DisponibleFondo to DisponibleTexto
        EstadoReserva.CANCELADA, EstadoReserva.VENCIDA -> LlenoFondo to LlenoTexto
    }
    val etiqueta = when (estado) {
        EstadoReserva.PENDIENTE -> R.string.cuenta_reservas_estado_pendiente
        EstadoReserva.CONFIRMADA -> R.string.cuenta_reservas_estado_confirmada
        EstadoReserva.UTILIZADA -> R.string.cuenta_reservas_estado_utilizada
        EstadoReserva.CANCELADA -> R.string.cuenta_reservas_estado_cancelada
        EstadoReserva.VENCIDA -> R.string.cuenta_reservas_estado_vencida
    }
    Surface(shape = RoundedCornerShape(999.dp), color = fondo) {
        Text(
            text = stringResource(etiqueta),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = texto,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun CuentaCargando() {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Primario)
    }
}

@Composable
private fun CuentaVacio() {
    CuentaTarjetaBase {
        Text(
            text = stringResource(R.string.cuenta_reservas_vacia_titulo),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Neutro900
        )
        Text(
            text = stringResource(R.string.cuenta_reservas_vacia_detalle),
            fontSize = 13.sp,
            color = Neutro600
        )
    }
}

@Composable
private fun CuentaError(onReintentar: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = LlenoFondo, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.cuenta_reservas_error),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LlenoTexto
            )
            TextButton(onClick = onReintentar) {
                Text(
                    text = stringResource(R.string.cuenta_reservas_reintentar),
                    fontWeight = FontWeight.SemiBold,
                    color = Acento
                )
            }
        }
    }
}

/** Minutos que faltan hasta [limite], redondeados hacia arriba; 0 si ya pasó. */
private fun minutosHasta(limite: Instant): Int {
    val segundos = Duration.between(Instant.now(), limite).seconds
    return if (segundos <= 0) 0 else ((segundos + 59) / 60).toInt()
}

/** Ej. «12 oct». */
private fun fechaCorta(instante: Instant): String =
    DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-CO"))
        .withZone(ZoneId.systemDefault())
        .format(instante)
        .replace(".", "")

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun CuentaConReservasPreview() {
    val ahora = Instant.now()
    CuentaReservasScreen(
        estado = CuentaReservasUiState(
            cargando = false,
            porLlegar = listOf(ReservaGuardada(
                id = "1", parqueaderoNombre = "Parqueadero Central",
                tipoVehiculo = "Automóvil", placa = "TUL482",
                estado = EstadoReserva.CONFIRMADA,
                venceEn = ahora.plusSeconds(720), creadaEn = ahora
            )),
            anteriores = listOf(
                ReservaGuardada(
                    id = "2", parqueaderoNombre = "Parqueadero Plaza",
                    tipoVehiculo = "Motocicleta", placa = "TUL21D",
                    estado = EstadoReserva.UTILIZADA,
                    venceEn = ahora.minusSeconds(86_400), creadaEn = ahora.minusSeconds(90_000)
                )
            )
        ),
        nombre = "Laura",
        onVolver = {}, onReintentar = {}, onVerCronometro = {}, onVerHistorial = {}
    )
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun CuentaVaciaPreview() {
    CuentaReservasScreen(
        estado = CuentaReservasUiState(cargando = false),
        nombre = null,
        onVolver = {}, onReintentar = {}, onVerCronometro = {}, onVerHistorial = {}
    )
}
