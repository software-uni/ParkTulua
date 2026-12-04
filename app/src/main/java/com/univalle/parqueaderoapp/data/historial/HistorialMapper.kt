package com.univalle.parqueaderoapp.data.historial

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.time.Duration
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import kotlin.math.roundToLong

object HistorialMapper {

    fun aOperaciones(cuerpo: String): List<OperacionHistorial> {
        val raiz = JsonParser.parseString(cuerpo)
        if (!raiz.isJsonArray) return emptyList()
        return raiz.asJsonArray
            .filter { it.isJsonObject }
            .mapNotNull { aOperacion(it.asJsonObject) }
    }

    fun contarFilas(cuerpo: String): Int {
        val raiz = JsonParser.parseString(cuerpo)
        return if (raiz.isJsonArray) raiz.asJsonArray.size() else 0
    }

    private fun aOperacion(fila: JsonObject): OperacionHistorial? {
        val id = fila.texto("id") ?: return null
        val fecha = fila.texto("created_at") ?: return null
        val estado = aEstadoOperacion(fila.texto("estado")) ?: return null
        val vehiculo = fila.objeto("vehiculo")
        val estancia = fila.objeto("estancia")

        return OperacionHistorial(
            id = id,
            parqueaderoNombre = fila.objeto("parqueadero")?.texto("nombre") ?: "Parqueadero",
            fecha = fecha,
            tipoVehiculo = vehiculo?.objeto("tipo_vehiculo")?.texto("nombre") ?: "Vehículo",
            placa = vehiculo?.texto("placa"),
            duracionMin = duracionDeEstancia(estancia) ?: fila.entero("duracion_estimada_min"),
            estado = estado,
            pago = elegirPago(fila.lista("pago"))
        )
    }

    private fun aEstadoOperacion(valor: String?): EstadoOperacion? = when (valor) {
        "pendiente" -> EstadoOperacion.PENDIENTE
        "confirmada" -> EstadoOperacion.CONFIRMADA
        "utilizada" -> EstadoOperacion.UTILIZADA
        "cancelada" -> EstadoOperacion.CANCELADA
        "vencida" -> EstadoOperacion.VENCIDA
        else -> null
    }

    private fun aEstadoPago(valor: String?): EstadoPagoHistorial? = when (valor) {
        "pendiente" -> EstadoPagoHistorial.PENDIENTE
        "aprobado" -> EstadoPagoHistorial.APROBADO
        "rechazado" -> EstadoPagoHistorial.RECHAZADO
        else -> null
    }

    private fun elegirPago(pagos: List<JsonObject>): PagoHistorial? {
        val validos = pagos.mapNotNull { fila ->
            val id = fila.texto("id") ?: return@mapNotNull null
            val estado = aEstadoPago(fila.texto("estado")) ?: return@mapNotNull null
            Triple(fila, id, estado)
        }
        val elegido = validos.firstOrNull { it.third == EstadoPagoHistorial.APROBADO }
            ?: validos.maxByOrNull { it.first.texto("created_at").orEmpty() }
            ?: return null
        return PagoHistorial(
            id = elegido.second,
            referencia = elegido.first.texto("referencia_externa").orEmpty(),
            estado = elegido.third,
            monto = (elegido.first.numero("monto") ?: 0.0).roundToLong()
        )
    }

    private fun duracionDeEstancia(estancia: JsonObject?): Int? {
        val entrada = estancia?.texto("hora_entrada") ?: return null
        val salida = estancia.texto("hora_salida") ?: return null
        return try {
            Duration.between(OffsetDateTime.parse(entrada), OffsetDateTime.parse(salida)).toMinutes().toInt()
        } catch (e: DateTimeParseException) {
            null
        }
    }
}