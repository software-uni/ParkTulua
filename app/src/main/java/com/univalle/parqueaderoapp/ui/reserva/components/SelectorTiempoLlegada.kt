package com.univalle.parqueaderoapp.ui.reserva.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PrimarioClaro

@Composable
fun SelectorTiempoLlegada(
    minutosSeleccionados: Int,
    onSeleccionar: (Int) -> Unit,
    opciones: List<Int> = listOf(10, 15, 20, 30)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { minutos ->
            val seleccionado = minutos == minutosSeleccionados
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (seleccionado) PrimarioClaro else Color.White)
                    .border(
                        width = if (seleccionado) 1.5.dp else 1.dp,
                        color = if (seleccionado) Acento else BordeSuave,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSeleccionar(minutos) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$minutos min",
                    fontSize = 14.sp,
                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                    color = if (seleccionado) Acento else Neutro900
                )
            }
        }
    }
}