package com.univalle.parqueaderoapp.ui.calificacion.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.univalle.parqueaderoapp.ui.calificacion.screen.Valoracion

@Composable
fun CarasValoracion(
    seleccionada: Valoracion?,
    onSeleccion: (Valoracion) -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Valoracion.entries.forEach { valoracion ->
            val activa = valoracion == seleccionada
            val tinte by animateColorAsState(
                targetValue = if (activa || seleccionada == null) valoracion.color
                else valoracion.color.copy(alpha = 0.35f),
                label = "tinteCara"
            )
            val fondo by animateColorAsState(
                targetValue = if (activa) valoracion.color.copy(alpha = 0.15f) else Color.White,
                label = "fondoCara"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .selectable(
                        selected = activa,
                        enabled = habilitado,
                        role = Role.RadioButton,
                        onClick = { onSeleccion(valoracion) }
                    ),
                shape = RoundedCornerShape(24.dp),
                color = fondo,
                border = if (activa) BorderStroke(2.dp, valoracion.color) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = valoracion.icono,
                        contentDescription = stringResource(valoracion.descripcion),
                        tint = tinte,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}