package com.univalle.parqueaderoapp.ui.mapa

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.maps.MapaConfig
import com.univalle.parqueaderoapp.core.util.PERMISOS_UBICACION
import com.univalle.parqueaderoapp.core.util.abrirAjustesApp
import com.univalle.parqueaderoapp.core.util.abrirAjustesUbicacion
import com.univalle.parqueaderoapp.core.util.abrirNavegacion
import com.univalle.parqueaderoapp.core.util.permisoUbicacionConcedido
import com.univalle.parqueaderoapp.core.util.puedeVolverAPedirUbicacion
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.ui.mapa.DialogoUbicacion
import com.univalle.parqueaderoapp.ui.mapa.components.AvisoUbicacionDesactivada
import com.univalle.parqueaderoapp.ui.mapa.components.BarraBusquedaMapa
import com.univalle.parqueaderoapp.ui.mapa.components.ChipsFiltroMapa
import com.univalle.parqueaderoapp.ui.mapa.components.ContextoUbicacionScreen
import com.univalle.parqueaderoapp.ui.mapa.components.HojaDetalleParqueadero
import com.univalle.parqueaderoapp.ui.mapa.components.HojaGpsApagado
import com.univalle.parqueaderoapp.ui.mapa.components.HojaResultados
import com.univalle.parqueaderoapp.ui.mapa.components.HojaSinParqueaderos
import com.univalle.parqueaderoapp.ui.mapa.components.HojaUbicacionBloqueada
import com.univalle.parqueaderoapp.ui.mapa.components.MapaParqueaderos
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.TextoBoton

@Composable
fun MapaScreen(
    viewModel: MapaViewModel,
    onVerDetalle: () -> Unit,
    onBarraNavegacionVisible: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var solicitudRecentrar by remember { mutableStateOf(0) }
    var solicitudCentro by remember { mutableStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        viewModel.onPermisoResultado(
            concedido = resultado.values.any { it },
            puedeVolverAPedir = context.puedeVolverAPedirUbicacion()
        )
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onPermisoEvaluado(
            concedido = context.permisoUbicacionConcedido(),
            puedeVolverAPedir = context.puedeVolverAPedirUbicacion()
        )
    }

    LaunchedEffect(estado.solicitarPermiso) {
        if (estado.solicitarPermiso) {
            viewModel.onSolicitudConsumida()
            launcher.launch(PERMISOS_UBICACION)
        }
    }

    val ocultarBarra = estado.mostrarContexto || estado.dialogo != null
    LaunchedEffect(ocultarBarra) { onBarraNavegacionVisible(!ocultarBarra) }
    DisposableEffect(Unit) { onDispose { onBarraNavegacionVisible(true) } }

    BackHandler(enabled = estado.dialogo != null) { viewModel.onCerrarDialogo() }
    BackHandler(enabled = estado.dialogo == null && estado.seleccionado != null) {
        viewModel.limpiarSeleccion()
    }

    if (estado.mostrarContexto) {
        ContextoUbicacionScreen(
            onUsarUbicacion = viewModel::onUsarUbicacionClick,
            onBuscarManualmente = viewModel::onOmitirClick
        )
        return
    }

    val destacado = estado.seleccionado ?: estado.parqueaderos.firstOrNull()
    val recursos = context.resources

    Box(modifier = Modifier.fillMaxSize()) {
        MapaParqueaderos(
            ubicacionUsuario = estado.ubicacion,
            parqueaderos = estado.parqueaderos,
            destacadoId = destacado?.parqueadero?.id,
            seleccionadoId = estado.seleccionado?.parqueadero?.id,
            onParqueaderoClick = viewModel::seleccionar,
            solicitudRecentrar = solicitudRecentrar,
            solicitudCentro = solicitudCentro,
            radioMetros = if (estado.sinParqueaderosCerca) MapaConfig.RADIO_BUSQUEDA_M else null
        )

        if (estado.cargandoParqueaderos) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
            )
        }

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
            when {
                estado.modoLista -> AvisoUbicacionDesactivada(onActivar = viewModel::onActivarClick)
                estado.errorParqueaderos -> AvisoMapa(
                    mensaje = R.string.mapa_error_parqueaderos,
                    textoAccion = R.string.mapa_reintentar,
                    onAccion = viewModel::cargarParqueaderos
                )
                estado.sinResultadosPorFiltro -> AvisoMapa(mensaje = R.string.mapa_sin_resultados_filtro)
            }
        }

        Column(modifier = Modifier.align(Alignment.BottomCenter)) {
            val seleccionado = estado.seleccionado
            val mostrarBotonUbicacion = seleccionado == null && !estado.sinParqueaderosCerca &&
                (estado.ubicacion != null || estado.modoLista)
            if (mostrarBotonUbicacion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = Espaciado.E16.dp, bottom = Espaciado.E12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    BotonMiUbicacion(
                        activo = estado.ubicacion != null,
                        onClick = {
                            if (estado.ubicacion != null) solicitudRecentrar++
                            else viewModel.onActivarClick()
                        }
                    )
                }
            }
            when {
                seleccionado != null -> {
                    val p = seleccionado.parqueadero
                    HojaDetalleParqueadero(
                        cercano = seleccionado,
                        onNavegar = {
                            abrirNavegacion(
                                context,
                                Coordenada(latitud = p.latitud, longitud = p.longitud),
                                p.nombre
                            )
                        },
                        onVerTodos = onVerDetalle
                    )
                }
                estado.sinParqueaderosCerca -> HojaSinParqueaderos(
                    onVerCentro = {
                        viewModel.onVerTodosClick()
                        solicitudCentro++
                    }
                )
                estado.parqueaderos.isNotEmpty() -> {
                    val cantidad = estado.parqueaderos.size
                    val titulo = when {
                        estado.modoLista -> stringResource(R.string.mapa_lista_titulo_centro)
                        estado.verTodos -> recursos.getQuantityString(
                            R.plurals.mapa_parqueaderos_con_cupo, cantidad, cantidad
                        )
                        else -> recursos.getQuantityString(
                            R.plurals.mapa_parqueaderos_cerca, cantidad, cantidad
                        )
                    }
                    HojaResultados(
                        parqueaderos = estado.parqueaderos,
                        destacadoId = destacado?.parqueadero?.id,
                        titulo = titulo,
                        onParqueaderoClick = viewModel::seleccionar,
                        etiquetaOrden = if (estado.modoLista) stringResource(R.string.mapa_orden_az) else null
                    )
                }
            }
        }

        when (estado.dialogo) {
            DialogoUbicacion.GPS_APAGADO -> HojaGpsApagado(
                onActivarGps = { abrirAjustesUbicacion(context) },
                onBuscarManualmente = viewModel::onCerrarDialogo
            )
            DialogoUbicacion.PERMISO_BLOQUEADO -> HojaUbicacionBloqueada(
                onAbrirAjustes = { abrirAjustesApp(context) },
                onSeguirSinUbicacion = viewModel::onCerrarDialogo
            )
            null -> Unit
        }
    }
}

@Composable
private fun AvisoMapa(
    @StringRes mensaje: Int,
    @StringRes textoAccion: Int? = null,
    onAccion: () -> Unit = {}
) {
    val forma = RoundedCornerShape(Radios.R16.dp)
    Row(
        modifier = Modifier
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .padding(horizontal = Espaciado.E16.dp, vertical = Espaciado.E8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(mensaje), style = BodyS, modifier = Modifier.weight(1f, fill = false))
        if (textoAccion != null) {
            TextButton(onClick = onAccion) {
                Text(stringResource(textoAccion), style = TextoBoton)
            }
        }
    }
}

@Composable
private fun BotonMiUbicacion(activo: Boolean, onClick: () -> Unit) {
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
        Icon(
            painterResource(if (activo) R.drawable.ic_mi_ubicacion else R.drawable.ic_mi_ubicacion_inactiva),
            contentDescription = stringResource(R.string.mapa_mi_ubicacion),
            tint = Color.Unspecified,
            modifier = Modifier.size(20.dp)
        )
    }
}