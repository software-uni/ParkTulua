package com.univalle.parqueaderoapp.ui.calificacion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.ui.theme.BodyS

/** Etiqueta de «¿Qué fue lo mejor?». Se enciende y se apaga al tocarla. */
@Composable
fun ChipMotivo(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Text(
        text = texto,
        style = BodyS.copy(fontSize = 13.sp, lineHeight = 16.sp),
        color = if (seleccionado) Neutro0 else Neutro600,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (seleccionado) Primario else Neutro0)
            .toggleable(
                value = seleccionado,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun ChipMotivoPreview() {
    ChipMotivo(texto = "Rápido", seleccionado = true, onClick = {})
}