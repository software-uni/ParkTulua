package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.AcentoHalo
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.MapaFondo
import co.parktulua.core.designsystem.MapaManzana
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Radios
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.ui.theme.Caption

private fun Modifier.bloque(x: Int, y: Int, ancho: Int, alto: Int, color: Color, radio: Int = 0) =
    offset(x.dp, y.dp).size(ancho.dp, alto.dp).background(color, RoundedCornerShape(radio.dp))

@Composable
fun IlustracionMapaUbicacion(modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(Radios.R24.dp)
    val estiloCalle = Caption.copy(fontSize = 9.sp, color = Neutro600.copy(alpha = 0.8f))
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(forma)
            .background(MapaFondo)
            .border(1.dp, BordeSuave, forma),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.requiredSize(350.dp, 270.dp)) {
            Box(Modifier.bloque(69, 69, 100, 130, DisponibleFondo, 10))
            Box(Modifier.bloque(209, 69, 90, 120, DisponibleFondo, 10))
            Box(Modifier.bloque(-11, 249, 40, 130, DisponibleFondo, 10))
            Box(Modifier.bloque(209, 249, 90, 130, MapaManzana, 10))

            Box(Modifier.bloque(-21, 39, 390, 22, Neutro0))
            Box(Modifier.bloque(-21, 209, 390, 22, Neutro0))
            Box(Modifier.bloque(39, 0, 22, 270, Neutro0))
            Box(Modifier.bloque(179, 0, 22, 270, Neutro0))
            Box(Modifier.bloque(309, 0, 22, 270, Neutro0))

            // Rótulos decorativos de la ilustración
            Text("Cra. 24", style = estiloCalle, modifier = Modifier.offset(8.dp, 44.dp))
            Text("Calle 26", style = estiloCalle, modifier = Modifier.offset(194.dp, 214.dp))

            Box(Modifier.offset(107.dp, 199.dp).size(44.dp).background(AcentoHalo, CircleShape))
            Box(
                Modifier
                    .offset(121.dp, 213.dp)
                    .size(16.dp)
                    .background(Acento, CircleShape)
                    .border(2.dp, Neutro0, CircleShape)
            )

            PinParqueadero(
                precio = FormatoUtils.tarifa(3000.0), activo = false, onClick = {},
                modifier = Modifier.offset(237.dp, 100.dp)
            )
            PinParqueadero(
                precio = FormatoUtils.tarifa(2500.0), activo = false, onClick = {},
                modifier = Modifier.offset(0.dp, 150.dp)
            )
        }
    }
}