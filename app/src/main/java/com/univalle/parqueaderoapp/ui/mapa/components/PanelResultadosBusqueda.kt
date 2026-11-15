package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.LlenoFondo
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.ui.theme.TextoBoton
import com.univalle.parqueaderoapp.ui.theme.TextoDetalle
import com.univalle.parqueaderoapp.ui.theme.TextoDetalleS
import com.univalle.parqueaderoapp.ui.theme.TituloHoja
import com.univalle.parqueaderoapp.ui.theme.TituloSeccion
import com.univalle.parqueaderoapp.ui.theme.TituloTarjeta
import com.univalle.parqueaderoapp.ui.theme.BodyS

@Composable
fun PanelResultadosBusqueda(
    parqueaderos: List<ParqueaderoCercano>,
    consulta: String,
    cargando: Boolean,
    error: Boolean,
    hayFiltros: Boolean,
    onSeleccionar: (String) -> Unit,
    onReintentar: () -> Unit,
    onQuitarFiltros: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(Radios.R20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .clip(forma)
    ) {
        when {
            error -> EstadoErrorPanel(onReintentar)
            cargando && parqueaderos.isEmpty() -> LinearProgressIndicator(Modifier.fillMaxWidth())
            parqueaderos.isEmpty() -> SinResultadosPanel(consulta, hayFiltros, onQuitarFiltros)
            else -> LazyColumn(Modifier.fillMaxWidth()) {
                itemsIndexed(parqueaderos, key = { _, item -> item.parqueadero.id }) { indice, cercano ->
                    if (indice > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(BordeSuave))
                    FilaResultadoBusqueda(cercano) { onSeleccionar(cercano.parqueadero.id) }
                }
            }
        }
    }
}

@Composable
private fun FilaResultadoBusqueda(cercano: ParqueaderoCercano, onClick: () -> Unit) {
    val parqueadero = cercano.parqueadero
    val detalle = cercano.distanciaMetros?.let {
        stringResource(
            R.string.mapa_direccion_distancia, parqueadero.direccion, FormatoUtils.distancia(it)
        )
    } ?: parqueadero.direccion

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Espaciado.E16.dp, vertical = Espaciado.E12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier.size(44.dp).background(PrimarioClaro, RoundedCornerShape(Radios.R12.dp)),
            contentAlignment = Alignment.Center
        ) { Text("P", style = TituloHoja, color = Primario) }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                parqueadero.nombre, style = TituloTarjeta, color = Neutro900,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                detalle, style = TextoDetalle, color = Neutro600,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        if (cercano.cuposLibres > 0) {
            cercano.tarifaDesde?.let { tarifa ->
                Column(horizontalAlignment = Alignment.End) {
                    Text(FormatoUtils.tarifa(tarifa), style = TituloSeccion, color = Neutro900)
                    Text(stringResource(R.string.mapa_por_hora), style = TextoDetalleS, color = Neutro600)
                }
            }
        } else {
            EtiquetaMapa(
                texto = stringResource(R.string.mapa_sin_cupos),
                fondo = LlenoFondo,
                colorTexto = LlenoTexto
            )
        }
    }
}

@Composable
private fun SinResultadosPanel(consulta: String, hayFiltros: Boolean, onQuitarFiltros: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(Espaciado.E24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp).background(PrimarioClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_sin_resultados), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(31.dp)
            )
        }
        Text(
            text = if (consulta.isNotBlank()) {
                stringResource(R.string.busqueda_sin_resultados, consulta.trim())
            } else {
                stringResource(R.string.busqueda_sin_resultados_titulo)
            },
            style = TituloTarjeta, color = Neutro900, textAlign = TextAlign.Center
        )
        Text(
            text = if (consulta.isNotBlank()) {
                stringResource(R.string.busqueda_sin_resultados_detalle)
            } else {
                stringResource(R.string.busqueda_sin_resultados_filtros)
            },
            style = BodyS, color = Neutro600, textAlign = TextAlign.Center
        )
        if (hayFiltros) {
            TextButton(onClick = onQuitarFiltros) {
                Text(stringResource(R.string.busqueda_quitar_filtros), style = TextoBoton, color = Primario)
            }
        }
    }
}

@Composable
private fun EstadoErrorPanel(onReintentar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Espaciado.E16.dp, vertical = Espaciado.E8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.mapa_error_parqueaderos),
            style = BodyS, color = Neutro900, modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onReintentar) {
            Text(stringResource(R.string.mapa_reintentar), style = TextoBoton, color = Primario)
        }
    }
}