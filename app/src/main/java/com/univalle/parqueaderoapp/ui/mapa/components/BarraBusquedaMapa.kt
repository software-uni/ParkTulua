package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import co.parktulua.core.designsystem.PrimarioOscuro
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.ui.theme.TextoCampo
import com.univalle.parqueaderoapp.R

@Preview
@Composable
fun BarraBusquedaMapa(modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(Radios.R18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .padding(horizontal = Espaciado.E16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(painterResource(R.drawable.ic_buscar), null, tint = Neutro600, modifier = Modifier.size(20.dp))
        Text(stringResource(R.string.mapa_buscar), style = TextoCampo, color = Neutro600, modifier = Modifier.weight(1f))
        Box(
            Modifier.size(34.dp).background(PrimarioClaro, RoundedCornerShape(Radios.R12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_filtros), null, tint = PrimarioOscuro, modifier = Modifier.size(18.dp))
        }
    }
}