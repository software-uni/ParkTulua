package com.univalle.parqueaderoapp.core.util

//import org.junit.jupiter.api.Assertions.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TextoBusquedaTest {

    private fun relevancia(consulta: String, nombre: String, direccion: String) =
        TextoBusqueda.relevancia(TextoBusqueda.tokens(consulta), nombre, direccion)

    @Test
    fun tokens_ignoranTildesMayusculasYSignos() {
        assertEquals(listOf("cra", "24", "26", "10"), TextoBusqueda.tokens("Cra. 24 # 26-10"))
        assertEquals(listOf("pena", "civica"), TextoBusqueda.tokens("PEÑA Cívica"))
    }

    @Test
    fun consultaVacia_coincideConTodo() {
        assertEquals(0, relevancia("", "Parqueadero Central", "Cra. 24"))
    }

    @Test
    fun coincidenciaPorNombre_tieneRelevanciaCero() {
        assertEquals(0, relevancia("central", "Parqueadero Central", "Cra. 24 # 26-10"))
    }

    @Test
    fun coincidenciaSoloPorDireccion_tieneRelevanciaUno() {
        assertEquals(1, relevancia("carrera 24", "Parqueadero Central", "Cra. 24 # 26-10"))
    }

    @Test
    fun palabrasParciales_coincidenPorPrefijo() {
        assertEquals(0, relevancia("par cen", "Parqueadero Central", "Cra. 24"))
    }

    @Test
    fun ignoraTildes() {
        assertEquals(0, relevancia("civica", "Parqueadero Plaza Cívica", "Calle 25"))
    }

    @Test
    fun formaLargaParcial_coincideConAbreviatura() {
        assertEquals(1, relevancia("carre 24", "Parqueadero Central", "Cra. 24 # 26-10"))
    }

    @Test
    fun abreviaturaCorta_noCoincideConOtraVia() {
        assertNull(relevancia("ca 24", "Parqueadero Central", "Cra. 24 # 26-10"))
    }

    @Test
    fun sinCoincidencia_devuelveNulo() {
        assertNull(relevancia("xyz", "Parqueadero Central", "Cra. 24 # 26-10"))
    }
}