package com.univalle.parqueaderoapp.ui.reserva.screen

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.ui.reserva.components.ListaVehiculosGuardados
import com.univalle.parqueaderoapp.ui.reserva.components.SelectorDuracion
import com.univalle.parqueaderoapp.ui.reserva.components.SelectorTiempoLlegada
import com.univalle.parqueaderoapp.ui.vehiculo.components.PlacaInputBoxes
import com.univalle.parqueaderoapp.ui.vehiculo.components.SelectorTipoVehiculo
import com.univalle.parqueaderoapp.ui.vehiculo.screen.TipoVehiculo

@Composable
fun ReservaScreen(
    estado: ReservaUiState,
    onVolver: () -> Unit,
    onTipoSeleccionado: (TipoVehiculo) -> Unit,
    onPlacaChange: (String) -> Unit,
    onVehiculoSeleccionado: (String) -> Unit,
    onTiempoLlegadaSeleccionado: (Int) -> Unit,
    onAumentarDuracion: () -> Unit,
    onDisminuirDuracion: () -> Unit,
    onUsarHoraGratisChange: (Boolean) -> Unit,
    onContinuar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .imePadding()
    ) {
        EncabezadoReserva(onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            TarjetaParqueadero(estado)

            SeccionVehiculo(
                estado = estado,
                onTipoSeleccionado = onTipoSeleccionado,
                onPlacaChange = onPlacaChange,
                onVehiculoSeleccionado = onVehiculoSeleccionado
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EtiquetaCampo("¿En cuánto llegas?")
                SelectorTiempoLlegada(
                    minutosSeleccionados = estado.minutosParaLlegar,
                    onSeleccionar = onTiempoLlegadaSeleccionado
                )
                Text(
                    text = "Tu cupo queda guardado hasta que llegues. Si no llegas a tiempo, se libera para otro conductor.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Neutro600
                )
            }

            SelectorDuracion(
                horas = estado.duracionEstimadaHoras,
                onDisminuir = onDisminuirDuracion,
                onAumentar = onAumentarDuracion
            )

            ResumenCosto(estado, onUsarHoraGratisChange)

            if (estado.errorMensaje != null) {
                Text(
                    text = estado.errorMensaje,
                    color = LlenoTexto,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        BarraContinuar(
            habilitado = estado.puedeContinuar,
            cargando = estado.estaCargando,
            onContinuar = onContinuar
        )
    }
}

@Composable
internal fun EncabezadoReserva(
    onVolver: () -> Unit,
    titulo: String = "Reservar cupo",
    subtitulo: String = "Paso 1 de 2 · Tus datos",
    pasoActual: Int = 1
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(forma)
                    .background(Neutro0)
                    .border(1.dp, BordeSuave, forma)
                    .clickable(onClick = onVolver),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = PrimarioOscuro
                )
            }
            Column {
                Text(
                    text = titulo,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimarioOscuro
                )
                Text(
                    text = subtitulo,
                    fontSize = 13.sp,
                    color = Neutro600
                )
            }
        }
        // Barra de progreso: paso 1 o 2
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Primario)
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (pasoActual >= 2) Primario else PrimarioClaro)
            )
        }
    }
}

@Composable
internal fun TarjetaParqueadero(estado: ReservaUiState) {
    val forma = RoundedCornerShape(16.dp)
    // Con tipo elegido mostramos su tarifa; si no, la tarifa "desde".
    val tarifa = estado.tarifaPorHora ?: estado.tarifaDesde
    val etiquetaTarifa = if (estado.tarifaPorHora != null) "por hora" else "desde / hora"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Neutro0)
            .border(1.dp, BordeSuave, forma)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PrimarioClaro),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "P", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Primario)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = estado.nombreParqueadero,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = estado.direccionParqueadero,
                fontSize = 12.sp,
                color = Neutro600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (tarifa != null) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FormatoUtils.tarifa(tarifa),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )
                Text(text = etiquetaTarifa, fontSize = 11.sp, color = Neutro600)
            }
        }
    }
}

@Composable
private fun SeccionVehiculo(
    estado: ReservaUiState,
    onTipoSeleccionado: (TipoVehiculo) -> Unit,
    onPlacaChange: (String) -> Unit,
    onVehiculoSeleccionado: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (estado.esInvitado) {
            EtiquetaCampo("Tipo de vehículo")
            SelectorTipoVehiculo(
                tipoSeleccionado = estado.tipo,
                onSeleccionar = onTipoSeleccionado,
                tiposDisponibles = estado.tiposPermitidos
            )

            val tipo = estado.tipo
            if (estado.mostrarPlaca) {
                Spacer(modifier = Modifier.height(8.dp))
                EtiquetaCampo("Placa del vehículo")
                PlacaInputBoxes(
                    value = estado.placa,
                    onValueChange = onPlacaChange,
                    length = 6,
                    esValida = estado.placaValida
                )
                if (estado.errorFormatoPlaca != null && estado.placa.isNotEmpty()) {
                    Text(
                        text = estado.errorFormatoPlaca,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            } else if (tipo != null) {
                Text(
                    text = "Este tipo de vehículo no necesita placa.",
                    fontSize = 13.sp,
                    color = Neutro600
                )
            }
        } else {
            EtiquetaCampo("Tu vehículo")
            when {
                estado.cargandoVehiculos -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
                estado.vehiculosGuardados.isEmpty() -> {
                    Text(
                        text = "Aún no tienes vehículos guardados. Agrégalos desde tu perfil.",
                        fontSize = 13.sp,
                        color = Neutro600
                    )
                }
                else -> {
                    ListaVehiculosGuardados(
                        vehiculos = estado.vehiculosGuardados,
                        vehiculoSeleccionadoId = estado.vehiculoId,
                        admite = estado::admite,
                        onSeleccionar = onVehiculoSeleccionado
                    )
                }
            }
        }
    }
}

@Composable
internal fun ResumenCosto(
    estado: ReservaUiState,
    onUsarHoraGratisChange: ((Boolean) -> Unit)? = null
) {
    val forma = RoundedCornerShape(16.dp)
    val horas = estado.duracionEstimadaHoras
    val textoHoras = if (horas == 1) "1 hora" else "$horas horas"
    val tarifa = estado.tarifaPorHora
    val total = estado.totalEstimado

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Neutro0)
            .border(1.dp, BordeSuave, forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (tarifa != null && total != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total estimado",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )
                Text(
                    text = FormatoUtils.tarifa(total),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )
            }
            Text(
                text = "$textoHoras · ${FormatoUtils.tarifa(tarifa)}",
                fontSize = 12.sp,
                color = Neutro600
            )
            if (estado.horasGratisAplicadas > 0) {
                Text(
                    text = androidx.compose.ui.res.stringResource(
                        com.univalle.parqueaderoapp.R.string.reserva_hora_gratis_descuento
                    ) + ": -" + FormatoUtils.tarifa(tarifa * estado.horasGratisAplicadas),
                    fontSize = 12.sp,
                    color = Neutro600
                )
            }
        } else {
            Text(
                text = if (estado.esInvitado) {
                    "Elige un tipo de vehículo para ver el valor estimado."
                } else {
                    "Elige uno de tus vehículos para ver el valor estimado."
                },
                fontSize = 13.sp,
                color = Neutro600
            )
        }
        if (onUsarHoraGratisChange != null && estado.horaGratisDisponible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(
                            com.univalle.parqueaderoapp.R.string.reserva_hora_gratis_titulo
                        ),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Neutro900
                    )
                    Text(
                        text = androidx.compose.ui.res.stringResource(
                            com.univalle.parqueaderoapp.R.string.reserva_hora_gratis_detalle
                        ),
                        fontSize = 12.sp,
                        color = Neutro600
                    )
                }
                androidx.compose.material3.Switch(
                    checked = estado.usarHoraGratis,
                    onCheckedChange = onUsarHoraGratisChange
                )
            }
        }
    }
}

@Composable
private fun BarraContinuar(
    habilitado: Boolean,
    cargando: Boolean,
    onContinuar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Neutro0)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Button(
            onClick = onContinuar,
            enabled = habilitado,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primario)
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = "Continuar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 14.sp,
        color = Neutro600,
        modifier = Modifier.padding(start = 4.dp)
    )
}