package com.univalle.parqueaderoapp.ui.calificacion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.ui.theme.BodyS

/** Caja de texto de varias líneas para el comentario opcional, con contador de caracteres. */
@Composable
fun CampoComentario(
    valor: String,
    onValorChange: (String) -> Unit,
    textoAyuda: String,
    maxCaracteres: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onValorChange,
            enabled = enabled,
            textStyle = BodyS.copy(color = Neutro900),
            cursorBrush = SolidColor(Primario),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp),
            decorationBox = { campoInterno ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp)
                        .background(Neutro0, forma)
                        .border(1.dp, BordeSuave, forma)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (valor.isEmpty()) {
                        Text(text = textoAyuda, style = BodyS, color = Neutro600)
                    }
                    campoInterno()
                }
            }
        )
        Text(
            text = "${valor.length}/$maxCaracteres",
            style = BodyS.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = Neutro600,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CampoComentarioPreview() {
    CampoComentario(
        valor = "",
        onValorChange = {},
        textoAyuda = "¿Quieres contarnos algo? (opcional)",
        maxCaracteres = 500
    )
}