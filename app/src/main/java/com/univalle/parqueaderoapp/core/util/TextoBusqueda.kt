package com.univalle.parqueaderoapp.core.util

import java.text.Normalizer
import java.util.Locale

object TextoBusqueda {
    private val MARCAS_DIACRITICAS = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val SEPARADORES = Regex("[^a-z0-9]+")
    private const val MIN_LONGITUD_EXPANSION = 3

    // Abreviaturas y formas largas de la nomenclatura vial colombiana: todas apuntan a una forma canónica.
    private val CANONICAS = mapOf(
        "carrera" to "cra", "cra" to "cra", "cr" to "cra", "kr" to "cra",
        "calle" to "cl", "cl" to "cl", "cll" to "cl",
        "avenida" to "av", "av" to "av", "avda" to "av",
        "diagonal" to "dg", "dg" to "dg", "diag" to "dg",
        "transversal" to "tv", "tv" to "tv", "trans" to "tv"
    )
    private val FORMAS_LARGAS = mapOf(
        "carrera" to "cra", "calle" to "cl", "avenida" to "av",
        "diagonal" to "dg", "transversal" to "tv"
    )

    fun tokens(texto: String): List<String> =
        Normalizer.normalize(texto.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(MARCAS_DIACRITICAS, "")
            .split(SEPARADORES)
            .filter { it.isNotEmpty() }

    /**
     * 0: todas las palabras de [consulta] coinciden con el nombre.
     * 1: coinciden entre nombre y dirección.
     * null: no coincide. Una consulta vacía coincide con todo (0).
     */
    fun relevancia(consulta: List<String>, nombre: String, direccion: String): Int? {
        val enNombre = tokens(nombre)
        return when {
            coincide(consulta, enNombre) -> 0
            coincide(consulta, enNombre + tokens(direccion)) -> 1
            else -> null
        }
    }

    private fun coincide(consulta: List<String>, texto: List<String>): Boolean =
        consulta.all { palabra -> texto.any { token -> coincideToken(palabra, token) } }

    private fun coincideToken(palabra: String, token: String): Boolean {
        if (token.startsWith(palabra)) return true
        val canonicoToken = CANONICAS[token] ?: return false
        return CANONICAS[palabra] == canonicoToken ||
            (palabra.length >= MIN_LONGITUD_EXPANSION &&
                FORMAS_LARGAS.any { (larga, canonica) ->
                    canonica == canonicoToken && larga.startsWith(palabra)
                })
    }
}