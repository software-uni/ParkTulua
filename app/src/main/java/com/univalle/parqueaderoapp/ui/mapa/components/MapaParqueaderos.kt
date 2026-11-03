package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.univalle.parqueaderoapp.core.maps.MapaConfig
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.condition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.gt
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.geojson.toJson
import kotlin.time.Duration.Companion.seconds

private const val ID_CAPA_USUARIO = "ubicacion-usuario"
private const val ID_CAPA_PARQUEADEROS = "parqueaderos-pines"

@Composable
fun MapaParqueaderos(
    ubicacionUsuario: Coordenada?,
    parqueaderos: List<ParqueaderoCercano>,
    seleccionadoId: String?,
    onParqueaderoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorPin = MaterialTheme.colorScheme.primary
    val colorUsuario = MaterialTheme.colorScheme.tertiary

    val jsonParqueaderos = remember(parqueaderos, seleccionadoId) {
        MapaGeoJson.parqueaderos(parqueaderos, seleccionadoId)
    }
    val jsonUsuario = remember(ubicacionUsuario) { MapaGeoJson.usuario(ubicacionUsuario) }

    // Se leen dentro del bloque del mapa: al cambiar, el bloque se recompone y actualiza las fuentes
    val datosParqueaderos by rememberUpdatedState(jsonParqueaderos)
    val datosUsuario by rememberUpdatedState(jsonUsuario)
    val alTocarParqueadero by rememberUpdatedState(onParqueaderoClick)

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
        val fuenteParqueaderos = rememberGeoJsonSource(GeoJsonData.JsonString(datosParqueaderos))

        CircleLayer(
            id = ID_CAPA_USUARIO,
            source = fuenteUsuario,
            radius = const(8.dp),
            color = const(colorUsuario),
            strokeColor = const(Color.White),
            strokeWidth = const(3.dp)
        )
        CircleLayer(
            id = ID_CAPA_PARQUEADEROS,
            source = fuenteParqueaderos,
            radius = switch(
                condition(
                    test = feature[MapaGeoJson.PROPIEDAD_SELECCIONADO].asNumber() gt const(0),
                    output = const(14.dp)
                ),
                fallback = const(10.dp)
            ),
            color = const(colorPin),
            strokeColor = const(Color.White),
            strokeWidth = const(3.dp),
            hitPadding = 12.dp,
            onClick = { features ->
                features.firstOrNull()
                    ?.let { MapaGeoJson.idDeFeature(it.toJson()) }
                    ?.let(alTocarParqueadero)
                ClickResult.Consume
            }
        )
    }

    LaunchedEffect(ubicacionUsuario) {
        ubicacionUsuario?.let {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(latitude = it.latitud, longitude = it.longitud),
                    zoom = MapaConfig.ZOOM_UBICACION_USUARIO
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

    MaplibreMap(
        state = mapState,
        modifier = modifier.fillMaxSize()
    )
}