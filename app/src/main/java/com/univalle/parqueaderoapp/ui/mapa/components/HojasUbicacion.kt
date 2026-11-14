package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import co.parktulua.core.designsystem.Scrim
import com.univalle.parqueaderoapp.R

@Composable
private fun ModalUbicacion(contenido: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        content = contenido
    )
}

@Composable
fun HojaGpsApagado(onActivarGps: () -> Unit, onBuscarManualmente: () -> Unit) {
    ModalUbicacion {
        HojaEstado(
            icono = R.drawable.ic_gps_apagado,
            titulo = R.string.gps_apagado_titulo,
            descripcion = R.string.gps_apagado_descripcion,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BotonHoja(stringResource(R.string.gps_activar), onActivarGps)
            EnlaceHoja(stringResource(R.string.gps_buscar_manualmente), onBuscarManualmente)
        }
    }
}

@Composable
fun HojaUbicacionBloqueada(onAbrirAjustes: () -> Unit, onSeguirSinUbicacion: () -> Unit) {
    ModalUbicacion {
        HojaEstado(
            icono = R.drawable.ic_ubicacion_bloqueada,
            titulo = R.string.ubicacion_bloqueada_titulo,
            descripcion = R.string.ubicacion_bloqueada_descripcion,
            modifier = Modifier.align(Alignment.BottomCenter),
            pasos = listOf(
                R.string.ubicacion_bloqueada_paso_1,
                R.string.ubicacion_bloqueada_paso_2,
                R.string.ubicacion_bloqueada_paso_3
            )
        ) {
            BotonHoja(stringResource(R.string.ubicacion_abrir_ajustes), onAbrirAjustes)
            EnlaceHoja(stringResource(R.string.ubicacion_seguir_sin), onSeguirSinUbicacion)
        }
    }
}

@Composable
fun HojaSinParqueaderos(onVerCentro: () -> Unit, modifier: Modifier = Modifier) {
    HojaEstado(
        icono = R.drawable.ic_sin_resultados,
        titulo = R.string.sin_parqueaderos_titulo,
        descripcion = R.string.sin_parqueaderos_descripcion,
        modifier = modifier,
        deslizable = true
    ) {
        BotonHoja(stringResource(R.string.sin_parqueaderos_ver_centro), onVerCentro)
    }
}