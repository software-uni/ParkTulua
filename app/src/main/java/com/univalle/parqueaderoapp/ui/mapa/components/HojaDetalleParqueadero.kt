package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PocaFondo
import co.parktulua.core.designsystem.PocaTexto
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import co.parktulua.core.designsystem.Radios
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.Servicio
import com.univalle.parqueaderoapp.ui.theme.PrecioHoja
import com.univalle.parqueaderoapp.ui.theme.TextoChip
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoEnlace
import com.univalle.parqueaderoapp.ui.theme.TextoMedio
import com.univalle.parqueaderoapp.ui.theme.TextoPin
import com.univalle.parqueaderoapp.ui.theme.TextoSubtitulo
import com.univalle.parqueaderoapp.ui.theme.TituloHoja

private const val MAX_SERVICIOS_EN_HOJA = 3

@Composable
fun HojaDetalleParqueadero(
    cercano: ParqueaderoCercano,
    onNavegar: () -> Unit,
    onVerTodos: () -> Unit,
    modifier: Modifier = Modifier,
    onReservar: (() -> Unit)? = null
) {
    val parqueadero = cercano.parqueadero
    val recursos = LocalContext.current.resources

    HojaDeslizable(modifier = modifier) {
        Column(
            modifier = Modifier.padding(
                start = Espaciado.E20.dp,
                end = Espaciado.E20.dp,
                bottom = Espaciado.E24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Row del encabezado, etiquetas, tarifas, servicios y botones: igual que antes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EtiquetaMapa(
                    recursos.getQuantityString(
                        R.plurals.mapa_cupos_libres,
                        cercano.cuposLibres,
                        cercano.cuposLibres
                    )
                )
                if (parqueadero.servicios.isNotEmpty()) {
                    EtiquetaMapa(
                        texto = recursos.getQuantityString(
                            R.plurals.mapa_servicios,
                            parqueadero.servicios.size,
                            parqueadero.servicios.size
                        ),
                        fondo = PrimarioClaro,
                        colorTexto = PrimarioOscuro
                    )
                }
            }

            cercano.tiposVisibles.forEach { tipo ->
                tipo.tarifaHora?.let { TarifaFila(tipo.tipoNombre, it) }
            }

            if (parqueadero.servicios.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.mapa_servicios_parqueadero),
                        style = TextoSubtitulo, color = Neutro900,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(R.string.mapa_ver_todos),
                        style = TextoEnlace, color = Acento,
                        modifier = Modifier.clickable(onClick = onVerTodos)
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Espaciado.E8.dp)
                ) {
                    parqueadero.servicios.take(MAX_SERVICIOS_EN_HOJA).forEach { ServicioChip(it) }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonMapa(
                    texto = stringResource(R.string.mapa_navegar),
                    onClick = onNavegar,
                    primario = false,
                    icono = R.drawable.ic_navegar,
                    modifier = if (onReservar != null) Modifier.width(146.dp) else Modifier.weight(
                        1f
                    )
                )
                onReservar?.let {
                    BotonMapa(stringResource(R.string.mapa_reservar_cupo), it, Modifier.weight(1f))
                }
            }
        }
    }

}

@Composable
fun CalificacionChip(valor: Double) {
    Row(
        modifier = Modifier
            .background(PocaFondo, RoundedCornerShape(Radios.R12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E4.dp)
    ) {
        Icon(
            painterResource(R.drawable.ic_estrella), contentDescription = null,
            tint = Color.Unspecified, modifier = Modifier.size(14.dp)
        )
        Text(FormatoUtils.calificacion(valor), style = TextoPin, color = PocaTexto)
    }
}

@Composable
private fun TarifaFila(tipoNombre: String, tarifa: Double) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FondoApp, forma)
            .border(1.dp, BordeSuave, forma)
            .padding(horizontal = Espaciado.E16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E4.dp)
    ) {
        Text(
            stringResource(R.string.mapa_tarifa_para, tipoNombre.lowercase()),
            style = TextoMedio, color = Neutro600, modifier = Modifier.weight(1f)
        )
        Text(FormatoUtils.tarifa(tarifa), style = PrecioHoja, color = Neutro900)
        Text(stringResource(R.string.mapa_por_hora_barra), style = TextoDetalle, color = Neutro600)
    }
}

@Composable
private fun ServicioChip(servicio: Servicio) {
    Row(
        modifier = Modifier
            .background(FondoApp, CircleShape)
            .border(1.dp, BordeSuave, CircleShape)
            .padding(horizontal = Espaciado.E12.dp, vertical = Espaciado.E8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            painterResource(iconoServicio(servicio.nombre)), contentDescription = null,
            tint = Color.Unspecified, modifier = Modifier.size(16.dp)
        )
        Text(servicio.nombre, style = TextoChip, color = Neutro900)
    }
}