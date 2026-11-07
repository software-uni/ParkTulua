package com.univalle.parqueaderoapp.ui.calificacion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.ui.theme.BodyS

/** Caja de texto de varias líneas para el comentario opcional. */
@Composable
fun CampoComentario(
    valor: String,
    onValorChange: (String) -> Unit,
    textoAyuda: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val forma = RoundedCornerShape(14.dp)
    BasicTextField(
        value = valor,
        onValueChange = onValorChange,
        enabled = enabled,
        textStyle = BodyS.copy(color = Neutro900),
        cursorBrush = SolidColor(Primario),
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
        decorationBox = { campoInterno ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
}

@Preview(showBackground = true)
@Composable
private fun CampoComentarioPreview() {
    CampoComentario(valor = "", onValorChange = {}, textoAyuda = "¿Quieres contarnos algo? (opcional)")
}