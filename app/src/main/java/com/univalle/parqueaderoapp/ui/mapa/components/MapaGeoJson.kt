package com.univalle.parqueaderoapp.ui.mapa.components

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.univalle.parqueaderoapp.domain.model.Coordenada
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object MapaGeoJson {
    private const val PASOS_CIRCULO = 64
    private const val METROS_POR_GRADO = 111_320.0

    fun usuario(ubicacion: Coordenada?): String =
        coleccion(listOfNotNull(ubicacion?.let { punto(it.latitud, it.longitud) }))

    /** Anillo de [metros] alrededor de [centro], como polígono GeoJSON. */
    fun radio(centro: Coordenada?, metros: Int?): String {
        if (centro == null || metros == null) return coleccion(emptyList())
        val dLat = metros / METROS_POR_GRADO
        val dLng = metros / (METROS_POR_GRADO * cos(Math.toRadians(centro.latitud)))
        val anillo = JsonArray().apply {
            for (i in 0..PASOS_CIRCULO) {
                val angulo = 2 * PI * i / PASOS_CIRCULO
                add(JsonArray().apply {
                    add(centro.longitud + dLng * cos(angulo))
                    add(centro.latitud + dLat * sin(angulo))
                })
            }
        }
        val feature = JsonObject().apply {
            addProperty("type", "Feature")
            add("properties", JsonObject())
            add("geometry", JsonObject().apply {
                addProperty("type", "Polygon")
                add("coordinates", JsonArray().apply { add(anillo) })
            })
        }
        return coleccion(listOf(feature))
    }

    private fun punto(latitud: Double, longitud: Double) = JsonObject().apply {
        addProperty("type", "Feature")
        add("properties", JsonObject())
        add("geometry", JsonObject().apply {
            addProperty("type", "Point")
            add("coordinates", JsonArray().apply { add(longitud); add(latitud) })
        })
    }

    private fun coleccion(features: List<JsonObject>): String =
        JsonObject().apply {
            addProperty("type", "FeatureCollection")
            add("features", JsonArray().apply { features.forEach { add(it) } })
        }.toString()
}