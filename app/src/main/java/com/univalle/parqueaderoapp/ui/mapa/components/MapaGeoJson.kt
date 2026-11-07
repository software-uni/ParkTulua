package com.univalle.parqueaderoapp.ui.mapa.components

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano

object MapaGeoJson {
    const val PROPIEDAD_ID = "id"
    const val PROPIEDAD_SELECCIONADO = "seleccionado"

    fun parqueaderos(cercanos: List<ParqueaderoCercano>, seleccionadoId: String?): String =
        coleccion(
            cercanos.map { c ->
                val propiedades = JsonObject().apply {
                    addProperty(PROPIEDAD_ID, c.parqueadero.id)
                    addProperty(PROPIEDAD_SELECCIONADO, if (c.parqueadero.id == seleccionadoId) 1 else 0)
                }
                punto(c.parqueadero.latitud, c.parqueadero.longitud, propiedades)
            }
        )

    fun usuario(ubicacion: Coordenada?): String =
        JsonObject().apply {
            addProperty("type", "FeatureCollection")
            add("features", JsonArray().apply {
                ubicacion?.let {
                    add(JsonObject().apply {
                        addProperty("type", "Feature")
                        add("properties", JsonObject())
                        add("geometry", JsonObject().apply {
                            addProperty("type", "Point")
                            add("coordinates", JsonArray().apply { add(it.longitud); add(it.latitud) })
                        })
                    })
                }
            })
        }.toString()

    fun idDeFeature(featureJson: String): String? = runCatching {
        JsonParser.parseString(featureJson).asJsonObject
            .getAsJsonObject("properties").get(PROPIEDAD_ID).asString
    }.getOrNull()

    private fun punto(latitud: Double, longitud: Double, propiedades: JsonObject = JsonObject()) =
        JsonObject().apply {
            addProperty("type", "Feature")
            add("properties", propiedades)
            add("geometry", JsonObject().apply {
                addProperty("type", "Point")
                // GeoJSON usa el orden longitud, latitud
                add("coordinates", JsonArray().apply { add(longitud); add(latitud) })
            })
        }

    private fun coleccion(features: List<JsonObject>): String =
        JsonObject().apply {
            addProperty("type", "FeatureCollection")
            add("features", JsonArray().apply { features.forEach { add(it) } })
        }.toString()
}