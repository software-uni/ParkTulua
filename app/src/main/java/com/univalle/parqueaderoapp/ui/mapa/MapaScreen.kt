package com.univalle.parqueaderoapp.ui.mapa

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.abrirNavegacion
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion
import com.univalle.parqueaderoapp.ui.mapa.components.ChipsFiltroMapa
import com.univalle.parqueaderoapp.ui.mapa.components.BarraBusquedaMapa
import com.univalle.parqueaderoapp.ui.mapa.components.HojaDetalleParqueadero
import com.univalle.parqueaderoapp.ui.mapa.components.HojaResultados
import com.univalle.parqueaderoapp.ui.mapa.components.MapaParqueaderos
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.TextoBoton

@Composable
fun MapaScreen(viewModel: MapaViewModel, onVerDetalle: ()  -> Unit) {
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

    var solicitudRecentrar by remember { mutableStateOf(0) }
    val destacado = estado.seleccionado ?: estado.parqueaderos.firstOrNull()

    BackHandler(enabled = estado.seleccionado != null) { viewModel.limpiarSeleccion() }

    Box(modifier = Modifier.fillMaxSize()) {
        MapaParqueaderos(
            ubicacionUsuario = estado.ubicacion,
            parqueaderos = estado.parqueaderos,
            destacadoId = destacado?.parqueadero?.id,
            seleccionadoId = estado.seleccionado?.parqueadero?.id,
            onParqueaderoClick = viewModel::seleccionar,
            solicitudRecentrar = solicitudRecentrar
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = Espaciado.E16.dp)
                .padding(top = Espaciado.E12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BarraBusquedaMapa()
            if (estado.tiposFiltro.isNotEmpty()) {
                ChipsFiltroMapa(estado.tiposFiltro, estado.tipoSeleccionado, viewModel::alternarTipo)
            }
            val aviso = when {
                estado.errorParqueaderos -> R.string.mapa_error_parqueaderos
                estado.permiso == PermisoUbicacion.DENEGADO || !estado.gpsActivo -> R.string.mapa_sin_ubicacion
                estado.ubicacion != null && !estado.cargandoParqueaderos &&
                    estado.parqueaderos.isEmpty() -> R.string.mapa_sin_parqueaderos_cerca
                else -> null
            }
            if (aviso != null) {
                AvisoMapa(
                    mensaje = aviso,
                    textoAccion = if (estado.errorParqueaderos) R.string.mapa_reintentar else null,
                    onAccion = viewModel::cargarParqueaderos
                )
            }
        }

        Column(modifier = Modifier.align(Alignment.BottomCenter)) {
            val seleccionado = estado.seleccionado
            if (seleccionado == null && estado.ubicacion != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = Espaciado.E16.dp, bottom = Espaciado.E12.dp),
                    horizontalArrangement = Arrangement.End
                ) { BotonMiUbicacion(onClick = { solicitudRecentrar++ }) }
            }
            when {
                seleccionado != null -> {
                    val p = seleccionado.parqueadero
                    HojaDetalleParqueadero(
                        cercano = seleccionado,
                        onNavegar = {
                            abrirNavegacion(context, Coordenada(latitud = p.latitud, longitud = p.longitud), p.nombre)
                        },
                        onVerTodos = onVerDetalle
                    )
                }
                estado.parqueaderos.isNotEmpty() -> HojaResultados(
                    parqueaderos = estado.parqueaderos,
                    destacadoId = destacado?.parqueadero?.id,
                    onParqueaderoClick = viewModel::seleccionar
                )
            }
        }
    }
}

@Composable
private fun AvisoMapa(@StringRes mensaje: Int, @StringRes textoAccion: Int? = null, onAccion: () -> Unit = {}) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Row(
        modifier = Modifier
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .padding(horizontal = Espaciado.E16.dp, vertical = Espaciado.E8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(mensaje), style = BodyS, color = Neutro900, modifier = Modifier.weight(1f, fill = false))
        if (textoAccion != null) {
            TextButton(onClick = onAccion) { Text(stringResource(textoAccion), style = TextoBoton, color = Primario) }
        }
    }
}

@Composable
private fun BotonMiUbicacion(onClick: () -> Unit) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .clip(forma)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(R.drawable.ic_mi_ubicacion), stringResource(R.string.mapa_mi_ubicacion), tint = Primario, modifier = Modifier.size(20.dp))
    }
}