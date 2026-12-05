package com.univalle.parqueaderoapp.ui.ofertas.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.fidelizacion.SellosParqueadero

/** Tarjeta de sellos por parqueadero. No se dibuja si no hay nada que mostrar. */
@Composable
fun SellosSeccion(sellos: List<SellosParqueadero>, modifier: Modifier = Modifier) {
    if (sellos.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.cuenta_sellos_titulo),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Neutro900
        )
        sellos.forEach { TarjetaSellos(it) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaSellos(sello: SellosParqueadero) {
    val recursos = LocalContext.current.resources
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Neutro0,
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = sello.parqueaderoNombre,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(sello.requeridos) { indice ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (indice < sello.sellosVisibles) Primario else PrimarioClaro)
                    )
                }
            }
            Text(
                text = stringResource(R.string.cuenta_sellos_progreso, sello.sellosVisibles, sello.requeridos),
                fontSize = 12.sp,
                color = Neutro600
            )
            if (sello.recompensaDisponible) {
                Text(
                    text = stringResource(R.string.cuenta_sellos_listo),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Acento
                )
            } else if (sello.faltan > 0) {
                Text(
                    text = recursos.getQuantityString(R.plurals.cuenta_sellos_faltan, sello.faltan, sello.faltan),
                    fontSize = 14.sp,
                    color = Neutro900
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SellosSeccionPreview() {
    SellosSeccion(
        listOf(
            SellosParqueadero("1", "Parqueadero Centro", 5, 1, 3, false),
            SellosParqueadero("2", "Parqueadero Plaza", 5, 1, 5, true),
        ),
        modifier = Modifier.padding(16.dp)
    )
}
