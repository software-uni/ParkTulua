package com.univalle.parqueaderoapp.data.recibo

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.historial.entero
import com.univalle.parqueaderoapp.data.historial.numero
import com.univalle.parqueaderoapp.data.historial.objeto
import com.univalle.parqueaderoapp.data.historial.texto
import java.time.Duration
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import kotlin.math.roundToLong

object ReciboMapper {

    fun aRecibo(cuerpo: String): Recibo? {
        val raiz = JsonParser.parseString(cuerpo)
        val fila: JsonObject = when {
            raiz.isJsonArray && raiz.asJsonArray.size() > 0 && raiz.asJsonArray[0].isJsonObject ->
                raiz.asJsonArray[0].asJsonObject
            raiz.isJsonObject -> raiz.asJsonObject
            else -> return null
        }

        val id = fila.texto("id") ?: return null
        val estado = when (fila.texto("estado")) {
            "aprobado" -> EstadoPagoHistorial.APROBADO
            "pendiente" -> EstadoPagoHistorial.PENDIENTE
            "rechazado" -> EstadoPagoHistorial.RECHAZADO
            else -> return null
        }
        val estancia = fila.objeto("estancia")
        val origen = estancia ?: fila.objeto("reserva")
        val vehiculo = origen?.objeto("vehiculo")

        return Recibo(
            pagoId = id,
            referencia = fila.texto("referencia_externa").orEmpty(),
            estado = estado,
            monto = (fila.numero("monto") ?: 0.0).roundToLong(),
            fecha = fila.texto("created_at") ?: return null,
            parqueaderoNombre = origen?.objeto("parqueadero")?.texto("nombre") ?: "Parqueadero",
            tipoVehiculo = vehiculo?.objeto("tipo_vehiculo")?.texto("nombre") ?: "Vehículo",
            placa = vehiculo?.texto("placa"),
            duracionMin = duracion(estancia) ?: fila.objeto("reserva")?.entero("duracion_estimada_min"),
            tarifaHora = null,
            descuento = null,
            medioPago = null
        )
    }

    private fun duracion(estancia: JsonObject?): Int? {
        val entrada = estancia?.texto("hora_entrada") ?: return null
        val salida = estancia.texto("hora_salida") ?: return null
        return try {
            Duration.between(OffsetDateTime.parse(entrada), OffsetDateTime.parse(salida)).toMinutes().toInt()
        } catch (e: DateTimeParseException) {
            null
        }
    }
}