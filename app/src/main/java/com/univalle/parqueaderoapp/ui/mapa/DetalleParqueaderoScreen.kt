package com.univalle.parqueaderoapp.ui.mapa

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Disponible
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Lleno
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Poca
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.Servicio
import com.univalle.parqueaderoapp.domain.model.TipoDisponibilidad
import com.univalle.parqueaderoapp.ui.mapa.components.BotonMapa
import com.univalle.parqueaderoapp.ui.mapa.components.CalificacionChip
import com.univalle.parqueaderoapp.ui.mapa.components.iconoServicio
import com.univalle.parqueaderoapp.ui.theme.Caption
import com.univalle.parqueaderoapp.ui.theme.TextoBoton
import com.univalle.parqueaderoapp.ui.theme.TextoCifra
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoDetalleFuerte
import com.univalle.parqueaderoapp.ui.theme.TituloHoja
import com.univalle.parqueaderoapp.ui.theme.TituloSeccion

private const val MAX_TIPOS_SIN_DESPLAZAR = 3
private const val UMBRAL_POCA_DISPONIBILIDAD = 0.25

@Composable
fun DetalleParqueaderoScreen(
    cercano: ParqueaderoCercano,
    onVolver: () -> Unit,
    onNavegar: () -> Unit,
    modifier: Modifier = Modifier,
    onReservar: (() -> Unit)? = null
) {
    val parqueadero = cercano.parqueadero
    Column(modifier = modifier.fillMaxSize().background(FondoApp)) {
        EncabezadoDetalle(cercano = cercano, onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espaciado.E20.dp, vertical = Espaciado.E12.dp),
            verticalArrangement = Arrangement.spacedBy(Espaciado.E20.dp)
        ) {
            if (parqueadero.tipos.isNotEmpty()) SeccionCupos(parqueadero.tipos)
            if (parqueadero.servicios.isNotEmpty()) SeccionServicios(parqueadero.servicios)
        }

        BarraAcciones(onNavegar = onNavegar, onReservar = onReservar)
    }
}

@Composable
private fun EncabezadoDetalle(cercano: ParqueaderoCercano, onVolver: () -> Unit) {
    val parqueadero = cercano.parqueadero
    val formaBoton = RoundedCornerShape(Radios.R14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = Espaciado.E20.dp, end = Espaciado.E20.dp, top = Espaciado.E12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Neutro0, formaBoton)
                .border(1.dp, BordeSuave, formaBoton)
                .clip(formaBoton)
                .clickable(onClick = onVolver),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_atras),
                contentDescription = stringResource(R.string.mapa_volver),
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                parqueadero.nombre,
                style = TituloHoja, color = Neutro900,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(
                    R.string.mapa_direccion_distancia,
                    parqueadero.direccion,
                    cercano.distanciaMetros?.let { FormatoUtils.distancia(it) } ?: ""
                ),
                style = TextoDetalle, color = Neutro600,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        parqueadero.calificacionPromedio?.let { CalificacionChip(it) }
    }
}

@Composable
private fun SeccionCupos(tipos: List<TipoDisponibilidad>) {
    val caben = tipos.size <= MAX_TIPOS_SIN_DESPLAZAR
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.mapa_cupos_libres_ahora), style = TituloSeccion, color = Neutro900)
        Row(
            modifier = if (caben) Modifier.fillMaxWidth() else Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tipos.forEach { tipo ->
                CupoTipoTarjeta(
                    tipo = tipo,
                    modifier = if (caben) Modifier.weight(1f) else Modifier.width(110.dp)
                )
            }
        }
    }
}

@Composable
private fun CupoTipoTarjeta(tipo: TipoDisponibilidad, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Column(
        modifier = modifier
            .background(Neutro0, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(Espaciado.E12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(8.dp).background(colorDisponibilidad(tipo), CircleShape))
            Text(
                tipo.tipoNombre,
                style = Caption, color = Neutro600,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Espaciado.E4.dp)
        ) {
            Text(tipo.libres.toString(), style = TextoCifra, color = Neutro900)
            Text(stringResource(R.string.mapa_libres), style = TextoDetalle, color = Neutro600)
        }
        tipo.tarifaHora?.let {
            Text(
                stringResource(R.string.mapa_tarifa_por_hora, FormatoUtils.tarifa(it)),
                style = TextoDetalleFuerte, color = Neutro900
            )
        }
    }
}

private fun colorDisponibilidad(tipo: TipoDisponibilidad): Color = when {
    tipo.libres <= 0 -> Lleno
    tipo.capacidad > 0 && tipo.libres.toDouble() / tipo.capacidad <= UMBRAL_POCA_DISPONIBILIDAD -> Poca
    else -> Disponible
}

@Composable
private fun SeccionServicios(servicios: List<Servicio>) {
    val recursos = LocalContext.current.resources
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.mapa_servicios_parqueadero),
                style = TituloSeccion, color = Neutro900,
                modifier = Modifier.weight(1f)
            )
            Text(
                recursos.getQuantityString(R.plurals.mapa_servicios_disponibles, servicios.size, servicios.size),
                style = Caption, color = Neutro600
            )
        }
        servicios.forEach { ServicioFila(it) }
    }
}

@Composable
private fun ServicioFila(servicio: Servicio) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Neutro0, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(PrimarioClaro, RoundedCornerShape(Radios.R12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(iconoServicio(servicio.nombre)), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(20.dp)
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                servicio.nombre,
                style = TextoBoton, color = Neutro900,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            servicio.duracionEstimadaMin?.let {
                Text(stringResource(R.string.mapa_duracion_min, it), style = TextoDetalle, color = Neutro600)
            }
        }
        Text(FormatoUtils.tarifa(servicio.precio), style = TituloSeccion, color = Neutro900)
    }
}

@Composable
private fun BarraAcciones(onNavegar: () -> Unit, onReservar: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0)
            .navigationBarsPadding()
            .padding(
                start = Espaciado.E20.dp,
                end = Espaciado.E20.dp,
                top = 14.dp,
                bottom = Espaciado.E16.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BotonMapa(
            texto = stringResource(R.string.mapa_navegar),
            onClick = onNavegar,
            primario = false,
            icono = R.drawable.ic_navegar,
            modifier = if (onReservar != null) Modifier.width(146.dp) else Modifier.weight(1f)
        )
        onReservar?.let {
            BotonMapa(stringResource(R.string.mapa_reservar_cupo), it, Modifier.weight(1f))
        }
    }
}