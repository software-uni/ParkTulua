package com.univalle.parqueaderoapp.core.util

import java.text.NumberFormat
import java.util.Locale

object FormatoUtils {
    private val LOCALE_CO: Locale = Locale.forLanguageTag("es-CO")

    fun distancia(metros: Int): String =
        if (metros < 1000) "$metros m"
        else String.format(LOCALE_CO, "%.1f km", metros / 1000.0)

    fun tarifa(valor: Double): String =
    "\$" + NumberFormat.getIntegerInstance(LOCALE_CO).format(valor)

    fun calificacion(valor: Double): String = String.format(LOCALE_CO, "%.1f", valor)
}