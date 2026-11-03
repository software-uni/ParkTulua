package com.univalle.parqueaderoapp.ui.mapa

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.annotation.StringRes
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.abrirNavegacion
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion
import com.univalle.parqueaderoapp.ui.mapa.components.MapaParqueaderos
import com.univalle.parqueaderoapp.ui.mapa.components.TarjetaParqueadero

@Composable
fun MapaScreen(viewModel: MapaViewModel) {
    val context = LocalContext.current
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var permisoSolicitado by rememberSaveable { mutableStateOf(false) }

    val permisos = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado -> viewModel.onPermisoResultado(resultado.values.any { it }) }

    LaunchedEffect(Unit) {
        val yaConcedido = permisos.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        when {
            yaConcedido -> viewModel.onPermisoResultado(true)
            !permisoSolicitado -> {
                permisoSolicitado = true
                launcher.launch(permisos)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MapaParqueaderos(
            ubicacionUsuario = estado.ubicacion,
            parqueaderos = estado.parqueaderos,
            seleccionadoId = estado.seleccionado?.parqueadero?.id,
            onParqueaderoClick = viewModel::seleccionar
        )

        if (estado.cargandoParqueaderos) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }

        val aviso = when {
            estado.errorParqueaderos -> R.string.mapa_error_parqueaderos
            estado.permiso == PermisoUbicacion.DENEGADO || !estado.gpsActivo -> R.string.mapa_sin_ubicacion
            estado.ubicacion != null && !estado.cargandoParqueaderos && estado.parqueaderos.isEmpty() -> R.string.mapa_sin_parqueaderos_cerca
            else -> null
        }
        if (aviso != null && estado.seleccionado == null) {
            AvisoMapa(
                mensaje = aviso,
                textoAccion = if (estado.errorParqueaderos) R.string.mapa_reintentar else null,
                onAccion = viewModel::cargarParqueaderos,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        estado.seleccionado?.let { seleccionado ->
            val p = seleccionado.parqueadero
            TarjetaParqueadero(
                cercano = seleccionado,
                onNavegar = {
                    abrirNavegacion(
                        context,
                        Coordenada(latitud = p.latitud, longitud = p.longitud),
                        p.nombre
                    )
                },
                onCerrar = viewModel::limpiarSeleccion,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun AvisoMapa(
    @StringRes mensaje: Int,
    modifier: Modifier = Modifier,
    @StringRes textoAccion: Int? = null,
    onAccion: () -> Unit = {}
) {
    Surface(
        modifier = modifier.padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(mensaje), modifier = Modifier.weight(1f, fill = false))
            if (textoAccion != null) {
                TextButton(onClick = onAccion) { Text(stringResource(textoAccion)) }
            }
        }
    }
}