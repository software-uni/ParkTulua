package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Primario
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import co.parktulua.core.designsystem.Disponible
import co.parktulua.core.designsystem.Lleno
import co.parktulua.core.designsystem.Neutro
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.ui.theme.TextoPin
import com.univalle.parqueaderoapp.ui.theme.TextoPinActivo

@Composable
fun PinParqueadero(
    precio: String?,
    activo: Boolean,
    sinCupo: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo = if (activo) Primario else Neutro
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .shadow(8.dp, CircleShape, ambientColor = SombraSuave, spotColor = SombraSuave)
                .background(fondo, CircleShape)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .padding(
                    horizontal = if (activo) 14.dp else 11.dp,
                    vertical = if (activo) 9.dp else 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                Modifier
                    .size(if (activo) 9.dp else 8.dp)
                    .background(if (activo) Neutro0 else Disponible, CircleShape)
            )
            Text(
                text = precio ?: "-",
                style = if (activo) TextoPinActivo else TextoPin,
                color = if (activo) Neutro0 else Neutro900
            )
        }
        Box(Modifier.offset(y = (-3).dp).size(10.dp).background(fondo, CircleShape))
    }

    val colorPunto = when {
        activo -> Neutro0
        sinCupo -> Lleno
        else -> Disponible
    }
}