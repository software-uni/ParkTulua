package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.DisponibleTexto
import co.parktulua.core.designsystem.Neutro300
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Radios
import com.univalle.parqueaderoapp.ui.theme.TextoEtiqueta
import androidx.compose.ui.graphics.Color

@Composable
fun AsaHoja() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(width = 40.dp, height = 4.dp).background(Neutro300, RoundedCornerShape(2.dp)))
    }
}

@Composable
fun EtiquetaMapa(
    texto: String,
    modifier: Modifier = Modifier,
    fondo: Color = DisponibleFondo,
    colorTexto: Color = DisponibleTexto
) {
    Text(
        text = texto,
        style = TextoEtiqueta,
        color = colorTexto,
        modifier = modifier
            .background(fondo, RoundedCornerShape(Radios.R8.dp))
            .padding(horizontal = Espaciado.E8.dp, vertical = Espaciado.E4.dp)
    )
}