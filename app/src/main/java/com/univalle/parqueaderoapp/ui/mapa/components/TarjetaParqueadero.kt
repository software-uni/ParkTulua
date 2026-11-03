package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano

@Composable
fun TarjetaParqueadero(
    cercano: ParqueaderoCercano,
    onNavegar: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parqueadero = cercano.parqueadero
    Card(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(parqueadero.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(parqueadero.direccion, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = onCerrar) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.mapa_cerrar))
                }
            }
            Text(
                text = stringResource(
                    R.string.mapa_distancia_linea_recta,
                    FormatoUtils.distancia(cercano.distanciaMetros)
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            cercano.tiposVisibles.forEach { tipo ->
                val cupos = stringResource(R.string.mapa_tipo_cupos, tipo.tipoNombre, tipo.libres)
                val tarifa = tipo.tarifaHora?.let {
                    stringResource(R.string.mapa_tarifa_hora, FormatoUtils.tarifa(it))
                }
                Text(
                    text = listOfNotNull(cupos, tarifa).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(onClick = onNavegar, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.mapa_navegar))
            }
        }
    }
}