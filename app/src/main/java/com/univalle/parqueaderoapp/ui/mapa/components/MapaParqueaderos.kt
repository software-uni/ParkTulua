package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.AcentoHalo
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.core.maps.MapaConfig
import com.univalle.parqueaderoapp.core.maps.ZoomUtils
import com.univalle.parqueaderoapp.core.util.FormatoUtils
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.ExpandingAttributionButton
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.seconds

private const val ID_CAPA_HALO = "ubicacion-halo"
private const val ID_CAPA_USUARIO = "ubicacion-usuario"
private const val ID_CAPA_RADIO = "radio-busqueda"

@Composable
fun MapaParqueaderos(
    ubicacionUsuario: Coordenada?,
    parqueaderos: List<ParqueaderoCercano>,
    destacadoId: String?,
    seleccionadoId: String?,
    onParqueaderoClick: (String) -> Unit,
    solicitudRecentrar: Int,
    solicitudCentro: Int,
    radioMetros: Int?,
    modifier: Modifier = Modifier
) {
    val jsonUsuario = remember(ubicacionUsuario) { MapaGeoJson.usuario(ubicacionUsuario) }
    val jsonRadio = remember(ubicacionUsuario, radioMetros) { MapaGeoJson.radio(ubicacionUsuario, radioMetros) }
    val datosUsuario by rememberUpdatedState(jsonUsuario)
    val datosRadio by rememberUpdatedState(jsonRadio)

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(MapaConfig.ESTILO_OPEN_FREE_MAP),
        initialCameraPosition = CameraPosition(
            center = Position(
                latitude = MapaConfig.TULUA_LATITUD,
                longitude = MapaConfig.TULUA_LONGITUD
            ),
            zoom = MapaConfig.ZOOM_INICIAL
        )
    ) {
        val fuenteUsuario = rememberGeoJsonSource(GeoJsonData.JsonString(datosUsuario))
        val fuenteRadio = rememberGeoJsonSource(GeoJsonData.JsonString(datosRadio))

        LineLayer(
            id = ID_CAPA_RADIO,
            source = fuenteRadio,
            color = const(Primario),
            width = const(1.5.dp)
        )
        CircleLayer(
            id = ID_CAPA_HALO,
            source = fuenteUsuario,
            radius = const(22.dp),
            color = const(AcentoHalo)
        )
        CircleLayer(
            id = ID_CAPA_USUARIO,
            source = fuenteUsuario,
            radius = const(8.dp),
            color = const(Acento),
            strokeColor = const(Neutro0),
            strokeWidth = const(2.dp)
        )
    }

    LaunchedEffect(ubicacionUsuario, solicitudRecentrar, radioMetros) {
        ubicacionUsuario?.let {
            val zoom = if (radioMetros != null) {
                ZoomUtils.zoomParaRadio(it.latitud, radioMetros)
            } else {
                MapaConfig.ZOOM_UBICACION_USUARIO.toDouble()
            }
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(latitude = it.latitud, longitude = it.longitud),
                    zoom = zoom
                ),
                animation = CameraAnimation.Fly { duration = 1.seconds },
            )
        }
    }

    LaunchedEffect(solicitudCentro) {
        if (solicitudCentro > 0) {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(
                        latitude = MapaConfig.TULUA_LATITUD,
                        longitude = MapaConfig.TULUA_LONGITUD
                    ),
                    zoom = MapaConfig.ZOOM_INICIAL.toDouble()
                ),
                animation = CameraAnimation.Fly { duration = 1.seconds },
            )
        }
    }

    LaunchedEffect(seleccionadoId) {
        parqueaderos.firstOrNull { it.parqueadero.id == seleccionadoId }?.parqueadero?.let { p ->
            mapState.animateCamera(
                CameraUpdate(center = Position(latitude = p.latitud, longitude = p.longitud))
            )
        }
    }

    MaplibreMap(state = mapState, modifier = modifier.fillMaxSize()) {
        // Atribución obligatoria de OpenStreetMap (RI-13), a la derecha de los chips
        ExpandingAttributionButton(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = Espaciado.E16.dp),
            contentAlignment = Alignment.TopEnd
        )
        parqueaderos.sortedBy { it.parqueadero.id == destacadoId }.forEach { cercano ->
            val p = cercano.parqueadero
            key(p.id) {
                PinParqueadero(
                    precio = cercano.tarifaDesde?.let(FormatoUtils::tarifa),
                    activo = p.id == destacadoId,
                    sinCupo = cercano.cuposLibres == 0,
                    onClick = { onParqueaderoClick(p.id) },
                    modifier = Modifier.placedAt(
                        Position(latitude = p.latitud, longitude = p.longitud),
                        Alignment.BottomCenter
                    )
                )
            }
        }
    }
}