package com.univalle.parqueaderoapp.ui.reserva.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro

@Composable
fun SelectorDuracion(
    horas: Int,
    onDisminuir: () -> Unit,
    onAumentar: () -> Unit,
    horasMaximas: Int = 24
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BordeSuave, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Tiempo estimado",
            fontSize = 14.sp,
            color = Neutro900
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotonRedondo(
                icono = Icons.Default.Remove,
                descripcion = "Disminuir una hora",
                habilitado = horas > 1,
                destacado = false,
                onClick = onDisminuir
            )
            Text(
                text = if (horas == 1) "1 hora" else "$horas horas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900
            )
            BotonRedondo(
                icono = Icons.Default.Add,
                descripcion = "Aumentar una hora",
                habilitado = horas < horasMaximas,
                destacado = true,
                onClick = onAumentar
            )
        }
    }
}

@Composable
private fun BotonRedondo(
    icono: ImageVector,
    descripcion: String,
    habilitado: Boolean,
    destacado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    !habilitado -> PrimarioClaro.copy(alpha = 0.5f)
                    destacado -> Primario
                    else -> PrimarioClaro
                }
            )
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = descripcion,
            tint = when {
                !habilitado -> Neutro600
                destacado -> Color.White
                else -> Acento
            },
            modifier = Modifier.size(20.dp)
        )
    }
}