package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.LlenoFondo
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import co.parktulua.core.designsystem.Radios
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.ui.theme.PrecioTarjeta
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoDetalleS
import com.univalle.parqueaderoapp.ui.theme.TextoMiniatura
import com.univalle.parqueaderoapp.ui.theme.TituloLista
import com.univalle.parqueaderoapp.ui.theme.TituloTarjeta

@Composable
fun HojaResultados(
    parqueaderos: List<ParqueaderoCercano>,
    destacadoId: String?,
    titulo: String,
    onParqueaderoClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    etiquetaOrden: String? = null
) {
    HojaDeslizable(modifier = modifier) {
        Column(
            modifier = Modifier.padding(
                start = Espaciado.E16.dp,
                end = Espaciado.E16.dp,
                bottom = Espaciado.E24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, style = TituloLista, color = Neutro900, modifier = Modifier.weight(1f))
                etiquetaOrden?.let {
                    EtiquetaMapa(texto = it, fondo = PrimarioClaro, colorTexto = PrimarioOscuro)
                }
            }
            LazyColumn(
                modifier = Modifier.heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
            ) {
                items(parqueaderos, key = { it.parqueadero.id }) { cercano ->
                    TarjetaResultado(
                        cercano = cercano,
                        destacado = cercano.parqueadero.id == destacadoId,
                        onClick = { onParqueaderoClick(cercano.parqueadero.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaResultado(cercano: ParqueaderoCercano, destacado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(Radios.R20.dp)
    val recursos = LocalContext.current.resources
    val detalle = cercano.distanciaMetros?.let {
        stringResource(R.string.mapa_a_distancia, FormatoUtils.distancia(it))
    } ?: cercano.parqueadero.direccion

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FondoApp, forma)
            .border(if (destacado) 1.5.dp else 1.dp, if (destacado) Primario else BordeSuave, forma)
            .clip(forma)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier.size(60.dp).background(PrimarioClaro, RoundedCornerShape(Radios.R14.dp)),
            contentAlignment = Alignment.Center
        ) { Text("P", style = TextoMiniatura, color = Primario) }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Espaciado.E4.dp)) {
            Text(
                cercano.parqueadero.nombre,
                style = TituloTarjeta, color = Neutro900,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                detalle, style = TextoDetalle, color = Neutro600,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )

            if (cercano.cuposLibres > 0) {
                EtiquetaMapa(
                    recursos.getQuantityString(R.plurals.mapa_cupos, cercano.cuposLibres, cercano.cuposLibres)
                )
            } else {
                EtiquetaMapa(
                    texto = stringResource(R.string.mapa_sin_cupos),
                    fondo = LlenoFondo,
                    colorTexto = LlenoTexto
                )
            }
        }
        cercano.tarifaDesde?.let { tarifa ->
            Column(horizontalAlignment = Alignment.End) {
                Text(FormatoUtils.tarifa(tarifa), style = PrecioTarjeta, color = Neutro900)
                Text(stringResource(R.string.mapa_por_hora), style = TextoDetalleS, color = Neutro600)
            }
        }
    }
}