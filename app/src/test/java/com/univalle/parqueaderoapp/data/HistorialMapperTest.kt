package com.univalle.parqueaderoapp.data

import com.univalle.parqueaderoapp.data.historial.EstadoOperacion
import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.historial.HistorialMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistorialMapperTest {

    private val reservaUtilizada = """
        {"id":"r1","estado":"utilizada","created_at":"2026-10-13T20:42:00+00:00","duracion_estimada_min":120,
         "parqueadero":{"nombre":"Parqueadero Central"},
         "vehiculo":{"placa":"TUL482","tipo_vehiculo":{"nombre":"Automóvil"}},
         "estancia":{"hora_entrada":"2026-10-13T20:45:00+00:00","hora_salida":"2026-10-13T23:15:00+00:00"},
         "pago":[{"id":"p1","estado":"aprobado","monto":5950.00,"referencia_externa":"PT-000412","created_at":"2026-10-13T20:42:10+00:00"}]}
    """

    @Test
    fun `una reserva utilizada trae parqueadero, vehiculo, duracion real y pago`() {
        val op = HistorialMapper.aOperaciones("[$reservaUtilizada]").single()
        assertEquals("Parqueadero Central", op.parqueaderoNombre)
        assertEquals("Automóvil", op.tipoVehiculo)
        assertEquals("TUL482", op.placa)
        assertEquals(EstadoOperacion.UTILIZADA, op.estado)
        assertEquals(150, op.duracionMin)
        assertEquals(EstadoPagoHistorial.APROBADO, op.pago?.estado)
        assertEquals(5950L, op.total)
        assertEquals("PT-000412", op.pago?.referencia)
    }

    @Test
    fun `sin estancia se usa la duracion estimada de la reserva`() {
        val json = """[{"id":"r2","estado":"confirmada","created_at":"2026-10-14T10:00:00+00:00","duracion_estimada_min":90,
            "vehiculo":{"placa":"ABC12D","tipo_vehiculo":{"nombre":"Moto"}},"estancia":null,"pago":[]}]"""
        val op = HistorialMapper.aOperaciones(json).single()
        assertEquals(90, op.duracionMin)
        assertEquals(EstadoOperacion.CONFIRMADA, op.estado)
    }

    @Test
    fun `una operacion sin pago no tiene total (la pantalla dice Sin cobro)`() {
        val json = """[{"id":"r3","estado":"cancelada","created_at":"2026-10-14T10:00:00+00:00","pago":[]}]"""
        val op = HistorialMapper.aOperaciones(json).single()
        assertNull(op.pago)
        assertNull(op.total)
        assertEquals("Parqueadero", op.parqueaderoNombre)
    }

    @Test
    fun `con varios pagos se elige el aprobado`() {
        val json = """[{"id":"r4","estado":"utilizada","created_at":"2026-10-14T10:00:00+00:00","pago":[
            {"id":"a","estado":"rechazado","monto":3000,"referencia_externa":"X1","created_at":"2026-10-14T10:05:00+00:00"},
            {"id":"b","estado":"aprobado","monto":4000,"referencia_externa":"X2","created_at":"2026-10-14T10:01:00+00:00"}]}]"""
        assertEquals("b", HistorialMapper.aOperaciones(json).single().pago?.id)
    }

    @Test
    fun `sin pago aprobado se elige el mas reciente`() {
        val json = """[{"id":"r5","estado":"pendiente","created_at":"2026-10-14T10:00:00+00:00","pago":[
            {"id":"a","estado":"pendiente","monto":3000,"referencia_externa":"X1","created_at":"2026-10-14T10:01:00+00:00"},
            {"id":"b","estado":"rechazado","monto":3000,"referencia_externa":"X2","created_at":"2026-10-14T10:09:00+00:00"}]}]"""
        assertEquals("b", HistorialMapper.aOperaciones(json).single().pago?.id)
    }

    @Test
    fun `la estancia puede llegar como objeto o como lista de un elemento`() {
        val comoLista = """[{"id":"r6","estado":"utilizada","created_at":"2026-10-14T10:00:00+00:00",
            "estancia":[{"hora_entrada":"2026-10-14T10:00:00+00:00","hora_salida":"2026-10-14T10:45:00+00:00"}]}]"""
        assertEquals(45, HistorialMapper.aOperaciones(comoLista).single().duracionMin)
    }

    @Test
    fun `un estado desconocido se descarta en vez de mostrar una etiqueta equivocada`() {
        val json = """[{"id":"r7","estado":"inventado","created_at":"2026-10-14T10:00:00+00:00"},
                       {"id":"r8","estado":"vencida","created_at":"2026-10-14T10:00:00+00:00"}]"""
        val ops = HistorialMapper.aOperaciones(json)
        assertEquals(1, ops.size)
        assertEquals(EstadoOperacion.VENCIDA, ops.single().estado)
    }

    @Test
    fun `una respuesta vacia o que no es una lista da una lista vacia`() {
        assertTrue(HistorialMapper.aOperaciones("[]").isEmpty())
        assertTrue(HistorialMapper.aOperaciones("{}").isEmpty())
    }

    @Test
    fun `se cuentan las filas crudas, incluso las que no se pueden mostrar`() {
        val json = """[{"id":"a","estado":"inventado","created_at":"x"},{"id":"b","estado":"vencida","created_at":"2026-10-14T10:00:00+00:00"}]"""
        assertEquals(2, HistorialMapper.contarFilas(json))
        assertEquals(1, HistorialMapper.aOperaciones(json).size)
        assertEquals(0, HistorialMapper.contarFilas("{}"))
    }
}