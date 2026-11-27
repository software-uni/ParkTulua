package com.univalle.parqueaderoapp.data

import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.recibo.MedioPagoRecibo
import com.univalle.parqueaderoapp.data.recibo.ReciboMapper
import com.univalle.parqueaderoapp.ui.recibo.EtiquetasRecibo
import com.univalle.parqueaderoapp.ui.recibo.armarTextoRecibo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReciboTest {
    private val etiquetas = EtiquetasRecibo("Recibo", "Parqueadero", "Vehículo", "Total pagado", "Medio de pago", "Referencia")
    private val pagoDeEstancia = """
        [{"id":"p1","estado":"aprobado","monto":5950,"referencia_externa":"PT-000412","created_at":"2026-10-13T20:42:10+00:00",
          "reserva":null,
          "estancia":{"hora_entrada":"2026-10-13T20:45:00+00:00","hora_salida":"2026-10-13T22:45:00+00:00",
            "parqueadero":{"nombre":"Parqueadero Central"},
            "vehiculo":{"placa":"TUL482","tipo_vehiculo":{"nombre":"Automóvil"}}}}]
    """

    @Test
    fun `el recibo de un pago de estancia trae lo que muestra el diseno`() {
        val r = ReciboMapper.aRecibo(pagoDeEstancia)!!
        assertEquals("PT-000412", r.referencia)
        assertEquals(EstadoPagoHistorial.APROBADO, r.estado)
        assertEquals(5950L, r.monto)
        assertEquals("Parqueadero Central", r.parqueaderoNombre)
        assertEquals("Automóvil", r.tipoVehiculo)
        assertEquals("TUL482", r.placa)
        assertEquals(120, r.duracionMin)
    }

    @Test
    fun `hoy no hay descuento ni medio de pago porque la base de datos no los guarda`() {
        val r = ReciboMapper.aRecibo(pagoDeEstancia)!!
        assertNull(r.descuento)
        assertNull(r.medioPago)
    }

    @Test
    fun `una respuesta vacia no es un recibo`() {
        assertNull(ReciboMapper.aRecibo("[]"))
    }

    @Test
    fun `el texto para compartir lleva los datos de la operacion`() {
        val texto = armarTextoRecibo(ReciboMapper.aRecibo(pagoDeEstancia)!!, etiquetas)
        assertTrue(texto.contains("Recibo PT-000412"))
        assertTrue(texto.contains("Parqueadero: Parqueadero Central"))
        assertTrue(texto.contains("Vehículo: Automóvil · TUL482"))
        assertTrue(texto.contains("Total pagado: $5.950"))
        assertFalse(texto.contains("Medio de pago"))
    }

    @Test
    fun `del medio de pago solo se comparte la marca y los ultimos 4 digitos`() {
        val r = ReciboMapper.aRecibo(pagoDeEstancia)!!.copy(medioPago = MedioPagoRecibo("Visa", "4417"))
        val texto = armarTextoRecibo(r, etiquetas)
        assertTrue(texto.contains("Medio de pago: Visa · 4417"))
    }
}