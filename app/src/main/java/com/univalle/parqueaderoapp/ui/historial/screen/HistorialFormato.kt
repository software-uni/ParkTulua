package com.univalle.parqueaderoapp.ui.historial.screen

import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val LOCALE_CO = Locale.forLanguageTag("es-CO")

fun formatearFechaOperacion(iso: String, zona: ZoneId = ZoneId.systemDefault()): String =
    try {
        val fecha = OffsetDateTime.parse(iso).atZoneSameInstant(zona)
        val dia = DateTimeFormatter.ofPattern("d MMM", LOCALE_CO).format(fecha).trimEnd('.')
        val hora = DateTimeFormatter.ofPattern("h:mm a", LOCALE_CO).format(fecha)
        "$dia · $hora".replace('\u00A0', ' ').replace('\u202F', ' ')
    } catch (e: DateTimeParseException) {
        iso
    }

fun formatearFechaRecibo(iso: String, zona: ZoneId = ZoneId.systemDefault()): String =
    try {
        val fecha = OffsetDateTime.parse(iso).atZoneSameInstant(zona)
        val dia = DateTimeFormatter.ofPattern("d MMM yyyy", LOCALE_CO).format(fecha).replace(".", "")
        val hora = DateTimeFormatter.ofPattern("h:mm a", LOCALE_CO).format(fecha)
        "$dia · $hora".replace('\u00A0', ' ').replace('\u202F', ' ')
    } catch (e: DateTimeParseException) {
        iso
    }

fun formatearDuracion(minutos: Int): String {
    val total = minutos.coerceAtLeast(0)
    val horas = total / 60
    val resto = total % 60
    val textoHoras = if (horas == 1) "1 hora" else "$horas horas"
    return when {
        horas == 0 -> "$resto min"
        resto == 0 -> textoHoras
        else -> "$textoHoras $resto min"
    }
}

fun formatearPesos(valor: Long): String {
    val formato = NumberFormat.getIntegerInstance(LOCALE_CO).apply { isGroupingUsed = true }
    val signo = if (valor < 0) "−" else ""
    return "$signo$" + formato.format(kotlin.math.abs(valor))
}