package com.univalle.parqueaderoapp.ui.shared.estados

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText

@Composable
fun EstadoError(
    onReintentar: (() -> Unit)?,
    modifier: Modifier = Modifier,
    @StringRes titulo: Int = R.string.estado_error_titulo,
    @StringRes descripcion: Int = R.string.estado_error_descripcion
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(titulo),
            style = ButtonText,
            color = Neutro900,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(descripcion),
            style = BodyS,
            color = Neutro600,
            textAlign = TextAlign.Center
        )
        if (onReintentar != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onReintentar,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimarioClaro, contentColor = Primario)
            ) {
                Text(text = stringResource(R.string.estado_reintentar), style = ButtonText)
            }
        }
    }
}