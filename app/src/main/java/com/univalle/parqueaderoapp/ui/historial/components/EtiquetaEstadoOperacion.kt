package com.univalle.parqueaderoapp.ui.historial.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.historial.EstadoOperacion
import com.univalle.parqueaderoapp.ui.theme.Caption

private data class EstiloEtiqueta(@StringRes val texto: Int, val fondo: Color, val letra: Color)

private fun estiloDe(estado: EstadoOperacion): EstiloEtiqueta = when (estado) {
    EstadoOperacion.CONFIRMADA -> EstiloEtiqueta(R.string.historial_estado_confirmada, Color(0xFFE0F3F6), Color(0xFF176F80))
    EstadoOperacion.UTILIZADA -> EstiloEtiqueta(R.string.historial_estado_utilizada, Color(0xFFE4F6EE), Color(0xFF17674A))
    EstadoOperacion.PENDIENTE -> EstiloEtiqueta(R.string.historial_estado_pendiente, Color(0xFFFEF3C7), Color(0xFF8A4B08))
    EstadoOperacion.VENCIDA -> EstiloEtiqueta(R.string.historial_estado_vencida, Color(0xFFFDECEC), Color(0xFFA61E1E))
    EstadoOperacion.CANCELADA -> EstiloEtiqueta(R.string.historial_estado_cancelada, Color(0xFFEEEBFB), Color(0xFF6B7088))
}

@Composable
fun EtiquetaEstadoOperacion(estado: EstadoOperacion, modifier: Modifier = Modifier) {
    val estilo = estiloDe(estado)
    Text(
        text = stringResource(estilo.texto),
        style = Caption.copy(fontSize = 12.sp),
        color = estilo.letra,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(estilo.fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}