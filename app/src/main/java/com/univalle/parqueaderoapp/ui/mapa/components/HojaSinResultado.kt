package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.univalle.parqueaderoapp.R

@Composable
fun HojaSinResultados(
    hayFiltros: Boolean,
    hayConsulta: Boolean,
    onQuitarFiltros: () -> Unit,
    onBorrarBusqueda: () -> Unit,
    modifier: Modifier = Modifier
) {
    HojaEstado(
        icono = R.drawable.ic_sin_resultados,
        titulo = R.string.hoja_sin_resultados_titulo,
        descripcion = R.string.hoja_sin_resultados_descripcion,
        modifier = modifier,
        deslizable = true
    ) {
        when {
            hayFiltros -> {
                BotonHoja(stringResource(R.string.busqueda_quitar_filtros), onQuitarFiltros)
                if (hayConsulta) EnlaceHoja(stringResource(R.string.busqueda_limpiar), onBorrarBusqueda)
            }
            hayConsulta -> BotonHoja(stringResource(R.string.busqueda_limpiar), onBorrarBusqueda)
        }
    }
}