package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.PrimarioOscuro
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText
import com.univalle.parqueaderoapp.ui.theme.TextoEnlace
import com.univalle.parqueaderoapp.ui.theme.TextoSubtitulo
import com.univalle.parqueaderoapp.ui.theme.TituloHoja

@Composable
fun HojaEstado(
    @DrawableRes icono: Int,
    @StringRes titulo: Int,
    @StringRes descripcion: Int,
    modifier: Modifier = Modifier,
    pasos: List<Int> = emptyList(),
    deslizable: Boolean = false,
    acciones: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(topStart = Radios.R24.dp, topEnd = Radios.R24.dp)
    if (deslizable) {
        HojaDeslizable(modifier = modifier, forma = forma) {
            CuerpoHojaEstado(
                icono, titulo, descripcion, pasos, acciones,
                Modifier.padding(start = Espaciado.E20.dp, end = Espaciado.E20.dp, bottom = Espaciado.E20.dp)
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .shadow(16.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
                .background(Neutro0, forma)
                .navigationBarsPadding()
                .padding(top = 10.dp)
        ) {
            AsaHoja()
            CuerpoHojaEstado(
                icono, titulo, descripcion, pasos, acciones,
                Modifier.padding(start = Espaciado.E20.dp, end = Espaciado.E20.dp, bottom = Espaciado.E20.dp)
            )
        }
    }
}

@Composable
private fun CuerpoHojaEstado(
    @DrawableRes icono: Int,
    @StringRes titulo: Int,
    @StringRes descripcion: Int,
    pasos: List<Int>,
    acciones: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .padding(vertical = Espaciado.E8.dp)
                .size(56.dp)
                .background(PrimarioClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icono), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(31.dp)
            )
        }
        Text(stringResource(titulo), style = TituloHoja, color = Neutro900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Espaciado.E8.dp))
        Text(stringResource(descripcion), style = BodyS, color = Neutro600, textAlign = TextAlign.Center)
        if (pasos.isNotEmpty()) {
            Spacer(Modifier.height(Espaciado.E16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pasos.forEachIndexed { indice, paso ->
                    PasoHoja(numero = indice + 1, texto = stringResource(paso))
                }
            }
        }
        Spacer(Modifier.height(if (pasos.isEmpty()) Espaciado.E24.dp else Espaciado.E20.dp))
        acciones()
    }
}

@Composable
fun BotonHoja(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(Primario, forma)
            .clip(forma)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = ButtonText, color = Neutro0)
    }
}

@Composable
fun EnlaceHoja(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = TextoSubtitulo,
        color = Neutro600,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    )
}

@Composable
private fun PasoHoja(numero: Int, texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp).background(PrimarioClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(numero.toString(), style = TextoEnlace, color = PrimarioOscuro)
        }
        Text(texto, style = BodyS, color = Neutro900)
    }
}