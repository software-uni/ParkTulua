package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraBoton
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioOscuro
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.ui.theme.TextoBoton

@Composable
fun BotonMapa(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primario: Boolean = true,
    @DrawableRes icono: Int? = null
) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    val colorContenido = if (primario) Neutro0 else PrimarioOscuro
    Row(
        modifier = modifier
            .height(52.dp)
            .then(
                if (primario) Modifier.shadow(10.dp, forma, ambientColor = SombraBoton, spotColor = SombraBoton)
                else Modifier
            )
            .background(if (primario) Primario else PrimarioClaro, forma)
            .clip(forma)
            .clickable(onClick = onClick)
            .padding(horizontal = Espaciado.E20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        icono?.let {
            Icon(painterResource(it), contentDescription = null, tint = colorContenido, modifier = Modifier.size(18.dp))
        }
        Text(texto, style = TextoBoton, color = colorContenido)
    }
}