package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier.Companion.then
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.ui.theme.TextoChip

@Preview
@Composable
fun ChipsFiltroMapa(
    tipos: Map<String, String>,
    seleccionado: String?,
    onAlternar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E8.dp)
    ) {
        tipos.forEach { (codigo, nombre) ->
            val activo = codigo == seleccionado
            Text(
                text = nombre,
                style = TextoChip,
                color = if (activo) Neutro0 else Neutro900,
                modifier = then(
                    if (activo) Modifier
                    else Modifier.shadow(8.dp, CircleShape, ambientColor = SombraSuave, spotColor = SombraSuave)
                )
                    .background(if (activo) Primario else Neutro0, CircleShape)
                    .clip(CircleShape)
                    .clickable { onAlternar(codigo) }
                    .padding(horizontal = 14.dp, vertical = Espaciado.E8.dp)
            )
        }
    }
}