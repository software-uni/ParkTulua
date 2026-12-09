// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/reserva/llegada/LlegadaQrScreen.kt
package com.univalle.parqueaderoapp.ui.reserva.llegada

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.DisponibleTexto
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// "estado/disponible" del Figma (#2FA67C). Si ya existe en core.designsystem, usa ese y borra esta línea.
private val VerdeDisponible = Color(0xFF2FA67C)

private const val DIGITOS_POR_DEFECTO = 6

/** Conecta el ViewModel con la pantalla y consulta al servidor solo mientras la pantalla está visible. */
@Composable
fun LlegadaQrRoute(
    viewModel: LlegadaViewModel,
    onVerReserva: () -> Unit,
    onEstanciaFinalizada: (estanciaId: String, parqueadero: String) -> Unit,
) {
    val estado by viewModel.estado.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.sondear()
        }
    }
    // Cuando el personal registra la salida, se pide calificar la estancia.
    LaunchedEffect(estado.estanciaFinalizada, estado.estanciaId) {
        val id = estado.estanciaId
        if (estado.estanciaFinalizada && id != null) {
            onEstanciaFinalizada(id, estado.parqueaderoNombre)
        }
    }
    LlegadaQrScreen(
        estado = estado,
        onAlternarCodigo = viewModel::alternarCodigo,
        onVerReserva = onVerReserva,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LlegadaQrScreen(
    estado: LlegadaUiState,
    onAlternarCodigo: () -> Unit,
    onVerReserva: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            InsigniaExito()
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "¡Llegaste!",
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.39).sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Muestra este QR en la entrada del parqueadero",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Neutro600,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            when {
                estado.cargando -> {
                    Spacer(modifier = Modifier.height(80.dp))
                    CircularProgressIndicator(color = Primario)
                }

                estado.reservaNoVigente -> {
                    Spacer(modifier = Modifier.height(80.dp))
                    Text(
                        text = "Esta reserva ya no está activa.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Neutro600,
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    if (estado.horaEntrada == null) {
                        TarjetaQr(estado = estado)
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    TarjetaCodigoRetiro(
                        codigo = estado.codigoRetiro,
                        visible = estado.codigoVisible,
                        onAlternar = onAlternarCodigo
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        estado.horaEntrada?.let { hora ->
                            Etiqueta(
                                texto = "Entrada ${formatearHoraEntrada(hora)}",
                                fondo = PrimarioClaro,
                                color = PrimarioOscuro
                            )
                        }
                        Etiqueta(
                            texto = if (estado.pagado) "Pago confirmado" else "Pago en parqueadero",
                            fondo = DisponibleFondo,
                            color = DisponibleTexto
                        )
                        estado.placa?.takeIf { it.isNotBlank() }?.let { placa ->
                            Etiqueta(texto = placa, fondo = PrimarioClaro, color = PrimarioOscuro)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Barra inferior fija
        Surface(
            color = Neutro0,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 14.dp)
            ) {
                Button(
                    onClick = onVerReserva,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primario,
                        contentColor = Neutro0
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "Ver mi reserva",
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun InsigniaExito() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(DisponibleFondo),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(VerdeDisponible),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Neutro0,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TarjetaQr(estado: LlegadaUiState) {
    Surface(
        color = Neutro0,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, BordeSuave),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    estado.qr != null -> QrCode(
                        contenido = estado.qr,
                        modifier = Modifier.fillMaxSize()
                    )

                    estado.hayError -> Text(
                        text = "No se pudo cargar tu QR. Reintentando…",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Neutro600,
                        textAlign = TextAlign.Center
                    )

                    else -> CircularProgressIndicator(color = Primario)
                }
            }
            Text(
                text = if (estado.parqueaderoNombre.isBlank()) {
                    "QR de entrada"
                } else {
                    "QR de entrada · ${estado.parqueaderoNombre}"
                },
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Neutro600
            )
        }
    }
}

@Composable
private fun TarjetaCodigoRetiro(
    codigo: String?,
    visible: Boolean,
    onAlternar: () -> Unit,
) {
    Surface(
        color = Neutro0,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tu código de retiro",
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900,
                    modifier = Modifier.weight(1f)
                )
                // Solo tiene sentido ocultar un código que ya existe.
                if (codigo != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(PrimarioClaro)
                            .clickable(role = Role.Button, onClick = onAlternar)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            tint = PrimarioOscuro,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (visible) "Ocultar" else "Mostrar",
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimarioOscuro
                        )
                    }
                }
            }

            CasillasCodigo(codigo = codigo, visible = visible)

            Text(
                text = if (codigo != null) {
                    "Te lo pedirán al salir para entregarte tu vehículo. No lo compartas."
                } else {
                    "Se activa cuando el personal escanee tu QR de entrada."
                },
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Neutro600,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CasillasCodigo(codigo: String?, visible: Boolean) {
    val casillas: List<Char?> = codigo?.toList() ?: List(DIGITOS_POR_DEFECTO) { null }
    val descripcion = when {
        codigo == null -> "Código de retiro todavía no activo"
        visible -> "Código de retiro: ${codigo.toList().joinToString(" ")}"
        else -> "Código de retiro oculto"
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = descripcion }
    ) {
        casillas.forEach { digito ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimarioClaro)
            ) {
                if (digito != null) {
                    Text(
                        text = if (visible) digito.toString() else "•",
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Neutro900
                    )
                }
            }
        }
    }
}

@Composable
private fun Etiqueta(texto: String, fondo: Color, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

/** "3:42 p. m." */
internal fun formatearHoraEntrada(instante: Instant, zona: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofPattern("h:mm a", Locale.forLanguageTag("es-CO"))
        .format(instante.atZone(zona))