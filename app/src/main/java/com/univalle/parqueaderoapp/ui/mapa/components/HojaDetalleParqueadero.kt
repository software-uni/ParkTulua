package com.univalle.parqueaderoapp.ui.mapa.components

import com.univalle.parqueaderoapp.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Espaciado.E20
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Poca
import co.parktulua.core.designsystem.PocaFondo
import co.parktulua.core.designsystem.PocaTexto
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.Radios.R28
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.ui.shared.botones.BotonMapa
import com.univalle.parqueaderoapp.ui.theme.PrecioHoja
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoMedio
import com.univalle.parqueaderoapp.ui.theme.TextoPin
import com.univalle.parqueaderoapp.ui.theme.TituloHoja

@Composable
fun HojaDetalleParqueadero(
    cercano: ParqueaderoCercano,
    onNavegar: () -> Unit,
    modifier: Modifier = Modifier,
    onReservar: (() -> Unit)? = null
) {
    val p = cercano.parqueadero
    val forma = RoundedCornerShape(topStart = R28.dp, topEnd = R28.dp)
    val recursos = LocalContext.current.resources
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .padding(start = E20.dp, end = E20.dp, top = 10.dp, bottom = Espaciado.E24.dp),
        verticalArrangement = spacedBy(14.dp)
    ) {
        AsaHoja()
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = spacedBy(Espaciado.E12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = spacedBy(2.dp)) {
                Text(p.nombre, style = TituloHoja, color = Neutro900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(R.string.mapa_direccion_distancia, p.direccion, FormatoUtils.distancia(cercano.distanciaMetros)),
                    style = TextoDetalle, color = Neutro600, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            p.calificacionPromedio?.let { CalificacionChip(it) }
        }
        EtiquetaMapa(recursos.getQuantityString(R.plurals.mapa_cupos_libres, cercano.cuposLibres, cercano.cuposLibres))
        cercano.tiposVisibles.forEach { tipo ->
            tipo.tarifaHora?.let { TarifaFila(tipo.tipoNombre, it) }
        }
        Row(horizontalArrangement = spacedBy(10.dp)) {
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
}

@Composable
private fun CalificacionChip(valor: Double) {
    Row(
        modifier = Modifier.background(PocaFondo, RoundedCornerShape(Radios.R12.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(Espaciado.E4.dp)
    ) {
        Icon(painterResource(R.drawable.ic_estrella), null, tint = Poca, modifier = Modifier.size(14.dp))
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
        horizontalArrangement = spacedBy(Espaciado.E4.dp)
    ) {
        Text(
            stringResource(R.string.mapa_tarifa_para, tipoNombre.lowercase()),
            style = TextoMedio, color = Neutro600, modifier = Modifier.weight(1f)
        )
        Text(FormatoUtils.tarifa(tarifa), style = PrecioHoja, color = Neutro900)
        Text(stringResource(R.string.mapa_por_hora_barra), style = TextoDetalle, color = Neutro600)
    }
}