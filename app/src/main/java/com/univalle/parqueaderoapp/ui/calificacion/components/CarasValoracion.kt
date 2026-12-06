package com.univalle.parqueaderoapp.ui.calificacion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.ui.calificacion.screen.Valoracion

/** Fila de las 4 caritas. Solo una puede estar elegida (como un grupo de botones de radio). */
@Composable
fun CarasValoracion(
    seleccion: Valoracion?,
    onClick: (Valoracion) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val forma = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Valoracion.entries.forEach { valoracion ->
            val elegida = valoracion == seleccion
            val descripcion = stringResource(valoracion.descripcion)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .clip(forma)
                    .background(if (elegida) PrimarioClaro else Neutro0)
                    .then(if (elegida) Modifier.border(2.dp, Primario, forma) else Modifier)
                    .selectable(
                        selected = elegida,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onClick(valoracion) }
                    )
                    .semantics { contentDescription = descripcion },
                contentAlignment = Alignment.Center
            ) {
                Text(text = valoracion.emoji, fontSize = 36.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CarasValoracionPreview() {
    CarasValoracion(seleccion = Valoracion.EXCELENTE, onClick = {})
}