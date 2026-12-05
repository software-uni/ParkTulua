package com.univalle.parqueaderoapp.ui.shared.estados

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.ui.theme.BodyS

@Composable
fun EstadoCargando(
    modifier: Modifier = Modifier,
    @StringRes mensaje: Int = R.string.estado_cargando
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Primario)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(mensaje),
            style = BodyS,
            color = Neutro600,
            textAlign = TextAlign.Center
        )
    }
}