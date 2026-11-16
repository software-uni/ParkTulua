package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.annotation.StringRes
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro300
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.Radios
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.FiltroMapa
import com.univalle.parqueaderoapp.domain.model.OrdenParqueaderos
import com.univalle.parqueaderoapp.ui.theme.TextoBoton
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoMedio
import com.univalle.parqueaderoapp.ui.theme.TextoSubtitulo
import com.univalle.parqueaderoapp.ui.theme.TituloHoja
import com.univalle.parqueaderoapp.ui.theme.TituloSeccion
import kotlin.math.roundToInt

private val ALTO_MAXIMO_HOJA = 640.dp

@Composable
fun HojaFiltros(
    filtro: FiltroMapa,
    hayUbicacion: Boolean,
    rangoTarifas: ClosedFloatingPointRange<Double>?,
    cantidadResultados: Int,
    onOrdenChange: (OrdenParqueaderos) -> Unit,
    onPrecioMaximoChange: (Double?) -> Unit,
    onSoloDisponiblesChange: (Boolean) -> Unit,
    onSoloConServiciosChange: (Boolean) -> Unit,
    onRestablecer: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(topStart = Radios.R24.dp, topEnd = Radios.R24.dp)
    val recursos = LocalContext.current.resources

    ModalSobreMapa(onDismiss = onCerrar) {
        HojaDeslizable(
            modifier = modifier
                .align(Alignment.BottomCenter)
                .heightIn(max = ALTO_MAXIMO_HOJA)
                .pointerInput(Unit) { detectTapGestures { } }, // evita que un toque en la hoja cierre el modal
            forma = forma,
            onCerrar = onCerrar
        ) {
            Column(
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Espaciado.E20.dp, vertical = Espaciado.E8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.filtros_titulo),
                        style = TituloHoja, color = Neutro900, modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRestablecer,
                        enabled = filtro.filtrosAvanzadosActivos > 0,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Primario,
                            disabledContentColor = Neutro300
                        )
                    ) {
                        Text(stringResource(R.string.filtros_restablecer), style = TextoBoton)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Espaciado.E20.dp),
                    verticalArrangement = Arrangement.spacedBy(Espaciado.E20.dp)
                ) {
                    SeccionOrden(filtro, hayUbicacion, onOrdenChange)
                    if (rangoTarifas != null && rangoTarifas.endInclusive > rangoTarifas.start) {
                        SeccionPrecio(filtro.precioMaximo, rangoTarifas, onPrecioMaximoChange)
                    }
                    Column {
                        TituloSeccion(R.string.filtros_disponibilidad)
                        FilaInterruptor(
                            titulo = R.string.filtros_solo_con_cupo,
                            detalle = R.string.filtros_solo_con_cupo_detalle,
                            marcado = filtro.soloDisponibles,
                            onCambio = onSoloDisponiblesChange
                        )
                        FilaInterruptor(
                            titulo = R.string.filtros_con_servicios,
                            detalle = R.string.filtros_con_servicios_detalle,
                            marcado = filtro.soloConServicios,
                            onCambio = onSoloConServiciosChange
                        )
                    }
                }

                Box(Modifier.padding(horizontal = Espaciado.E20.dp, vertical = Espaciado.E16.dp)) {
                    BotonHoja(
                        texto = recursos.getQuantityString(
                            R.plurals.filtros_ver_resultados, cantidadResultados, cantidadResultados
                        ),
                        onClick = onCerrar
                    )
                }
            }
        }
    }
}

@Composable
private fun TituloSeccion(@StringRes titulo: Int) {
    Text(
        stringResource(titulo),
        style = TituloSeccion, color = Neutro900,
        modifier = Modifier.padding(bottom = Espaciado.E4.dp)
    )
}

@Composable
private fun SeccionOrden(
    filtro: FiltroMapa,
    hayUbicacion: Boolean,
    onOrdenChange: (OrdenParqueaderos) -> Unit
) {
    // Sin ubicación, "más cercano" no aplica: el orden efectivo es alfabético.
    val seleccionada =
        if (!hayUbicacion && filtro.orden == OrdenParqueaderos.CERCANIA) OrdenParqueaderos.ALFABETICO
        else filtro.orden

    Column {
        TituloSeccion(R.string.filtros_ordenar_por)
        Column(Modifier.selectableGroup()) {
            OpcionOrden(
                etiqueta = R.string.orden_cercania,
                seleccionada = seleccionada == OrdenParqueaderos.CERCANIA,
                habilitada = hayUbicacion,
                detalle = if (hayUbicacion) null else R.string.orden_cercania_sin_ubicacion,
                onClick = { onOrdenChange(OrdenParqueaderos.CERCANIA) }
            )
            OpcionOrden(
                etiqueta = R.string.orden_menor_precio,
                seleccionada = seleccionada == OrdenParqueaderos.PRECIO,
                onClick = { onOrdenChange(OrdenParqueaderos.PRECIO) }
            )
            OpcionOrden(
                etiqueta = R.string.orden_mejor_calificacion,
                seleccionada = seleccionada == OrdenParqueaderos.CALIFICACION,
                onClick = { onOrdenChange(OrdenParqueaderos.CALIFICACION) }
            )
            OpcionOrden(
                etiqueta = R.string.mapa_orden_az,
                seleccionada = seleccionada == OrdenParqueaderos.ALFABETICO,
                onClick = {
                    // Sin ubicación A–Z ya es el orden por defecto: no cuenta como filtro activo.
                    onOrdenChange(if (hayUbicacion) OrdenParqueaderos.ALFABETICO else OrdenParqueaderos.CERCANIA)
                }
            )
        }
    }
}

@Composable
private fun OpcionOrden(
    @StringRes etiqueta: Int,
    seleccionada: Boolean,
    onClick: () -> Unit,
    habilitada: Boolean = true,
    @StringRes detalle: Int? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = seleccionada,
                enabled = habilitada,
                role = Role.RadioButton,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        RadioButton(
            selected = seleccionada,
            onClick = null,
            enabled = habilitada,
            colors = RadioButtonDefaults.colors(
                selectedColor = Primario,
                unselectedColor = Neutro600,
                disabledSelectedColor = Neutro300,
                disabledUnselectedColor = Neutro300
            )
        )
        Column {
            Text(
                stringResource(etiqueta), style = TextoMedio,
                color = if (habilitada) Neutro900 else Neutro600
            )
            detalle?.let { Text(stringResource(it), style = TextoDetalle, color = Neutro600) }
        }
    }
}

@Composable
private fun SeccionPrecio(
    precioMaximo: Double?,
    rango: ClosedFloatingPointRange<Double>,
    onPrecioMaximoChange: (Double?) -> Unit
) {
    val inicio = rango.start.toFloat()
    val fin = rango.endInclusive.toFloat()
    val valor = (precioMaximo?.toFloat() ?: fin).coerceIn(inicio, fin)
    val pasos = (((fin - inicio) / FiltroMapa.PASO_TARIFA).roundToInt() - 1).coerceAtLeast(0)
    val textoValor = if (precioMaximo == null) {
        stringResource(R.string.filtros_precio_cualquiera)
    } else {
        stringResource(R.string.filtros_precio_hasta, FormatoUtils.tarifa(valor.toDouble()))
    }

    Column {
        TituloSeccion(R.string.filtros_precio_maximo)
        Text(textoValor, style = TextoSubtitulo, color = Primario)
        Slider(
            value = valor,
            onValueChange = { nuevo -> onPrecioMaximoChange(if (nuevo >= fin) null else nuevo.toDouble()) },
            valueRange = inicio..fin,
            steps = pasos,
            colors = SliderDefaults.colors(
                thumbColor = Primario,
                activeTrackColor = Primario,
                inactiveTrackColor = Neutro300,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier.semantics { stateDescription = textoValor }
        )
    }
}

@Composable
private fun FilaInterruptor(
    @StringRes titulo: Int,
    @StringRes detalle: Int,
    marcado: Boolean,
    onCambio: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = marcado, role = Role.Switch, onValueChange = onCambio),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(titulo), style = TextoMedio, color = Neutro900)
            Text(stringResource(detalle), style = TextoDetalle, color = Neutro600)
        }
        Switch(
            checked = marcado,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Neutro0,
                checkedTrackColor = Primario,
                uncheckedThumbColor = Neutro0,
                uncheckedTrackColor = Neutro300,
                uncheckedBorderColor = Neutro300
            )
        )
    }
}