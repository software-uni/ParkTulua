package com.univalle.parqueaderoapp.ui.reserva.activa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.AcentoClaro
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.DisponibleTexto
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Lleno
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro300
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import com.univalle.parqueaderoapp.data.reserva.ReservaActiva
import com.univalle.parqueaderoapp.ui.reserva.components.CronometroReserva
import com.univalle.parqueaderoapp.ui.theme.TextoBoton
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReservaActivaScreen(
    estado: ReservaActivaUiState,
    onVolver: () -> Unit,
    onNavegarClick: (ReservaActiva) -> Unit,
    onAbrirCancelar: () -> Unit,
    onCerrarCancelar: () -> Unit,
    onConfirmarCancelar: () -> Unit,
    onReintentar: () -> Unit,
    onVerQrClick: (String) -> Unit = {},
) {
    if (estado.mostrarDialogoCancelar) {
        AlertDialog(
            onDismissRequest = onCerrarCancelar,
            title = {
                Text(
                    text = "¿Cancelar esta reserva?",
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )
            },
            text = {
                Text(
                    text = "Tu cupo quedará libre inmediatamente para otros conductores.",
                    color = Neutro600
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmarCancelar) {
                    Text("Sí, cancelar", color = Lleno, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = onCerrarCancelar) {
                    Text("Mantener cupo", color = Neutro600)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .statusBarsPadding()
    ) {
        when {
            estado.cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primario)
                }
            }

            estado.reserva == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = estado.errorMensaje ?: "No hay una reserva activa",
                            color = Neutro600,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onReintentar,
                            colors = ButtonDefaults.buttonColors(containerColor = Primario)
                        ) {
                            Text("Reintentar")
                        }
                        TextButton(onClick = onVolver) {
                            Text("Volver al mapa", color = Primario)
                        }
                    }
                }
            }

            else -> {
                val reserva = estado.reserva

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    // Encabezado
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onVolver,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Neutro900
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Tu cupo está guardado",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Neutro900
                            )
                            val subtitulo = listOfNotNull(
                                reserva.parqueaderoNombre.takeIf { it.isNotBlank() },
                                reserva.parqueaderoDireccion.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            Text(
                                text = subtitulo,
                                fontSize = 13.sp,
                                color = Neutro600
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Cronómetro circular
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CronometroReserva(
                            tiempoRestanteSegundos = estado.segundosRestantes,
                            tiempoTotalSegundos = estado.segundosTotales
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (estado.horaLimiteTexto.isNotBlank()) {
                        Text(
                            text = "Llega antes de las ${estado.horaLimiteTexto} o el cupo se libera",
                            fontSize = 13.sp,
                            color = Neutro600,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Línea de progreso de 4 pasos
                    StepperEstadoReserva(pasoActivo = 1)

                    Spacer(modifier = Modifier.height(22.dp))

                    // Tarjeta resumen del parqueadero y pago
                    TarjetaResumenReserva(reserva = reserva)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Banner informativo del código y QR
                    BannerAvisoLlegada(onClick = { onVerQrClick(reserva.id) })

                    estado.errorMensaje?.let { error ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = error,
                            color = Lleno,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Barra inferior fija: Navegar + Cancelar reserva
                Surface(
                    color = Neutro0,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Button(
                            onClick = { onNavegarClick(reserva) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primario,
                                contentColor = Neutro0
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NearMe,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Navegar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        TextButton(
                            onClick = onAbrirCancelar,
                            enabled = !estado.cancelando
                        ) {
                            Text(
                                text = if (estado.cancelando) "Cancelando..." else "Cancelar reserva",
                                color = Lleno,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperEstadoReserva(pasoActivo: Int) {
    val pasos = listOf("Reservado", "En camino", "En parqueadero", "Retiro")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
        ) {
            pasos.forEachIndexed { indice, _ ->
                when {
                    indice < pasoActivo -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Primario)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Neutro0,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    indice == pasoActivo -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Neutro0)
                                .border(2.dp, Primario, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Primario)
                            )
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Neutro300)
                        )
                    }
                }

                if (indice < pasos.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .padding(horizontal = 6.dp)
                            .background(if (indice < pasoActivo) Primario else Neutro300)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            pasos.forEachIndexed { indice, titulo ->
                val activo = indice <= pasoActivo
                Text(
                    text = titulo,
                    fontSize = 11.sp,
                    fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (activo) Neutro900 else Neutro600,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaResumenReserva(reserva: ReservaActiva) {
    val formatoPesos = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO")).apply {
        maximumFractionDigits = 0
    }

    Surface(
        color = Neutro0,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimarioClaro)
            ) {
                Text(
                    text = "P",
                    color = Primario,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reserva.parqueaderoNombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )

                val detalles = buildList {
                    reserva.tipoVehiculo?.takeIf { it.isNotBlank() }?.let { add(it) }
                    reserva.duracionHoras?.let { horas ->
                        add(if (horas == 1) "1 hora" else "$horas horas")
                    }
                    reserva.tarifaHora?.let { tarifa ->
                        add("$${formatoPesos.format(tarifa)} por hora")
                    }
                }.joinToString(" · ")

                if (detalles.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = detalles,
                        fontSize = 13.sp,
                        color = Neutro600
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reserva.placa?.takeIf { it.isNotBlank() }?.let { placa ->
                        Surface(
                            color = PrimarioClaro,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Placa $placa",
                                color = PrimarioOscuro,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    val textoPago = when {
                        reserva.pagadoOnline && reserva.montoPagado != null ->
                            "Pagado $${formatoPesos.format(reserva.montoPagado)}"
                        reserva.pagadoOnline -> "Pagado"
                        reserva.montoPagado != null ->
                            "A pagar $${formatoPesos.format(reserva.montoPagado)}"
                        else -> "Pago en parqueadero"
                    }

                    Surface(
                        color = DisponibleFondo,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = textoPago,
                            color = DisponibleTexto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerAvisoLlegada(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Primario,
            contentColor = Neutro0
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ya llegué al parqueadero",
                style = TextoBoton
            )
        }
    }
}