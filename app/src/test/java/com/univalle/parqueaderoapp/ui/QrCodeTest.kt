// Ruta: app/src/test/java/com/univalle/parqueaderoapp/ui/reserva/llegada/QrCodeTest.kt
package com.univalle.parqueaderoapp.ui.reserva.llegada

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeTest {

    // Misma forma que devuelve `obtener_qr_reserva`: uuid + "." + 64 caracteres hexadecimales.
    private val qrDeEjemplo = "c10e5027-0000-4000-8000-000000000000." + "ab".repeat(32)

    @Test
    fun `la matriz del QR es cuadrada y tiene los marcadores de esquina`() {
        val matriz = matrizQr(qrDeEjemplo)
        val n = matriz.width
        assertEquals(n, matriz.height)
        assertTrue(n >= 21)
        // Esquinas exteriores de los tres marcadores (la cuarta esquina no lleva marcador)
        assertTrue(matriz.get(0, 0))
        assertTrue(matriz.get(n - 1, 0))
        assertTrue(matriz.get(0, n - 1))
    }

    @Test
    fun `solo el centro de los tres marcadores va en color de marca`() {
        val n = 41
        assertTrue(esCentroDeMarcador(3, 3, n))
        assertTrue(esCentroDeMarcador(n - 4, 3, n))
        assertTrue(esCentroDeMarcador(3, n - 4, n))
        assertFalse(esCentroDeMarcador(n - 4, n - 4, n)) // sin marcador abajo a la derecha
        assertFalse(esCentroDeMarcador(0, 0, n))          // anillo exterior del marcador
        assertFalse(esCentroDeMarcador(20, 20, n))        // datos
    }
}