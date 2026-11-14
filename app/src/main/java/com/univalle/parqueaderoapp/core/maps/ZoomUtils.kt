package com.univalle.parqueaderoapp.core.maps

import kotlin.math.cos
import kotlin.math.ln

object ZoomUtils {
    private const val METROS_POR_PIXEL_ZOOM_0 = 78_271.517
    private const val ZOOM_MINIMO = 10.0
    private const val ZOOM_MAXIMO = 18.0

    fun zoomParaRadio(latitud: Double, radioMetros: Int, diametroDp: Double = 260.0): Double {
        val metrosPorPixel = (2.0 * radioMetros) / diametroDp
        val zoom = ln(METROS_POR_PIXEL_ZOOM_0 * cos(Math.toRadians(latitud)) / metrosPorPixel) / ln(2.0)
        return zoom.coerceIn(ZOOM_MINIMO, ZOOM_MAXIMO)
    }
}