package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.ui.theme.SubtituloLogin
import com.univalle.parqueaderoapp.ui.theme.TextoMedio
import com.univalle.parqueaderoapp.ui.theme.TituloContexto

@Composable
fun ContextoUbicacionScreen(
    onUsarUbicacion: () -> Unit,
    onBuscarManualmente: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(FondoApp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = Espaciado.E20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Espaciado.E24.dp)
        ) {
            IlustracionMapaUbicacion()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.ubicacion_contexto_titulo),
                    style = TituloContexto, color = Neutro900, textAlign = TextAlign.Center
                )
                Text(
                    stringResource(R.string.ubicacion_contexto_descripcion),
                    style = SubtituloLogin, color = Neutro600, textAlign = TextAlign.Center
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Beneficio(R.drawable.ic_reloj, R.string.ubicacion_beneficio_app_abierta)
                Beneficio(R.drawable.ic_usuario, R.string.ubicacion_beneficio_sin_cuenta)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, ambientColor = SombraSuave, spotColor = SombraSuave)
                .background(Neutro0)
                .navigationBarsPadding()
                .padding(
                    start = Espaciado.E20.dp,
                    end = Espaciado.E20.dp,
                    top = Espaciado.E16.dp,
                    bottom = Espaciado.E8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BotonHoja(stringResource(R.string.ubicacion_usar_mi_ubicacion), onUsarUbicacion)
            EnlaceHoja(stringResource(R.string.ubicacion_ahora_no), onBuscarManualmente)
        }
    }
}

@Composable
private fun Beneficio(@DrawableRes icono: Int, @StringRes texto: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espaciado.E12.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(PrimarioClaro, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icono), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(20.dp)
            )
        }
        Text(stringResource(texto), style = TextoMedio, color = Neutro900)
    }
}