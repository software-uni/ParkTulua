package com.univalle.parqueaderoapp.ui.calificacion.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Lleno
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.ui.calificacion.components.CampoComentario
import com.univalle.parqueaderoapp.ui.calificacion.components.CarasValoracion
import com.univalle.parqueaderoapp.ui.calificacion.components.ChipMotivo
import com.univalle.parqueaderoapp.ui.componet.botones.botones.BotonPrincipal
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText
import com.univalle.parqueaderoapp.ui.theme.Caption
import com.univalle.parqueaderoapp.ui.theme.TituloPantalla

/** Pantalla «¿Qué tal estuvo tu experiencia?». Solo dibuja: la lógica vive en el ViewModel. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalificacionScreen(
    estado: CalificacionUiState,
    onValoracionClick: (Valoracion) -> Unit,
    onMotivoClick: (MotivoCalificacion) -> Unit,
    onComentarioChange: (String) -> Unit,
    onEnviarClick: () -> Unit,
    onAhoraNoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        // Todo lo que se puede desplazar
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.calificacion_titulo),
                    style = TituloPantalla,
                    color = Neutro900
                )
                Text(
                    text = subtitulo(estado),
                    style = BodyS.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = Neutro600
                )
            }

            estado.valoracion?.let { valoracion ->
                Text(
                    text = stringResource(valoracion.mensaje),
                    style = ButtonText.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    color = Primario
                )
            }

            Text(
                text = stringResource(R.string.calificacion_motivos_titulo),
                style = Caption.copy(fontSize = 13.sp),
                color = Neutro600
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MotivoCalificacion.entries.forEach { motivo ->
                    ChipMotivo(
                        texto = stringResource(motivo.texto),
                        seleccionado = motivo in estado.motivos,
                        onClick = { onMotivoClick(motivo) },
                        enabled = !estado.isLoading
                    )
                }
            }

            CampoComentario(
                valor = estado.comentario,
                onValorChange = onComentarioChange,
                textoAyuda = stringResource(R.string.calificacion_comentario_hint),
                maxCaracteres = MAX_CARACTERES_COMENTARIO,
                enabled = !estado.isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))
            CarasValoracion(
                seleccionada = estado.valoracion,
                onSeleccion = onValoracionClick,
                enabled = !estado.isLoading
            )
        }

        estado.error?.let { error ->
            Text(
                text = stringResource(mensajeDeError(error)),
                style = BodyS,
                color = Lleno,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        BotonPrincipal(
            texto = stringResource(
                if (estado.isLoading) R.string.calificacion_enviando else R.string.calificacion_enviar
            ),
            onClick = onEnviarClick,
            enabled = estado.puedeEnviar,
            modifier = Modifier.alpha(if (estado.puedeEnviar || estado.isLoading) 1f else 0.45f)
        )
        TextButton(
            onClick = onAhoraNoClick,
            enabled = !estado.isLoading,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.calificacion_ahora_no),
                style = ButtonText.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = Neutro600
            )
        }
    }
}

@Composable
private fun subtitulo(estado: CalificacionUiState): String =
    if (estado.servicioNombre.isBlank()) {
        estado.parqueaderoNombre
    } else {
        stringResource(
            R.string.calificacion_subtitulo_con_servicio,
            estado.parqueaderoNombre,
            estado.servicioNombre
        )
    }

private fun mensajeDeError(error: ErrorCalificacion): Int = when (error) {
    ErrorCalificacion.SIN_CONEXION -> R.string.calificacion_error_sin_conexion
    ErrorCalificacion.YA_CALIFICADA -> R.string.calificacion_error_ya_calificada
    ErrorCalificacion.SIN_PERMISO -> R.string.calificacion_error_sin_permiso
    ErrorCalificacion.GENERICO -> R.string.calificacion_error_generico
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalificacionScreenPreview() {
    CalificacionScreen(
        estado = CalificacionUiState(
            parqueaderoNombre = "Parqueadero Central",
            servicioNombre = "Lavado básico",
            valoracion = Valoracion.EXCELENTE,
            motivos = setOf(MotivoCalificacion.RAPIDO, MotivoCalificacion.SEGURO)
        ),
        onValoracionClick = {},
        onMotivoClick = {},
        onComentarioChange = {},
        onEnviarClick = {},
        onAhoraNoClick = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalificacionScreenErrorPreview() {
    CalificacionScreen(
        estado = CalificacionUiState(
            parqueaderoNombre = "Parqueadero Central",
            valoracion = Valoracion.BIEN,
            error = ErrorCalificacion.SIN_CONEXION
        ),
        onValoracionClick = {},
        onMotivoClick = {},
        onComentarioChange = {},
        onEnviarClick = {},
        onAhoraNoClick = {}
    )
}