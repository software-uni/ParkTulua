package com.univalle.parqueaderoapp.ui

import com.univalle.parqueaderoapp.ui.historial.screen.formatearDuracion
import com.univalle.parqueaderoapp.ui.historial.screen.formatearFechaOperacion
import com.univalle.parqueaderoapp.ui.historial.screen.formatearFechaRecibo
import com.univalle.parqueaderoapp.ui.historial.screen.formatearPesos
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class HistorialFormatoTest {
    private val bogota = ZoneId.of("America/Bogota")

    @Test
    fun `la duracion se escribe en horas y minutos`() {
        assertEquals("2 horas", formatearDuracion(120))
        assertEquals("1 hora", formatearDuracion(60))
        assertEquals("45 min", formatearDuracion(45))
        assertEquals("1 hora 30 min", formatearDuracion(90))
        assertEquals("0 min", formatearDuracion(-5))
    }

    @Test
    fun `los pesos llevan punto de miles`() {
        assertEquals("$5.950", formatearPesos(5950))
        assertEquals("$486.000", formatearPesos(486000))
        assertEquals("$0", formatearPesos(0))
        assertEquals("−$1.050", formatearPesos(-1050))
    }

    @Test
    fun `la fecha usa la hora de Colombia`() {
        assertEquals("13 oct · 3:42 p. m.", formatearFechaOperacion("2026-10-13T20:42:00+00:00", bogota))
        assertEquals("13 oct 2026 · 3:42 p. m.", formatearFechaRecibo("2026-10-13T20:42:00+00:00", bogota))
    }

    @Test
    fun `una fecha ilegible se devuelve tal cual`() {
        assertEquals("no-es-fecha", formatearFechaOperacion("no-es-fecha", bogota))
    }
}