package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
private fun AvisoMapa(
    @StringRes mensaje: Int,
    modifier: Modifier = Modifier,
    @StringRes textoAccion: Int? = null,
    onAccion: () -> Unit = {}
) {
    Surface(
        modifier = modifier.padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(mensaje), modifier = Modifier.weight(1f, fill = false))
            if (textoAccion != null) {
                TextButton(onClick = onAccion) { Text(stringResource(textoAccion)) }
            }
        }
    }
}