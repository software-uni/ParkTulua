package com.univalle.parqueaderoapp.data.historial

import com.google.gson.JsonElement
import com.google.gson.JsonObject

internal fun JsonObject.texto(clave: String): String? =
    get(clave)?.takeIf { !it.isJsonNull }?.asString

internal fun JsonObject.entero(clave: String): Int? =
    get(clave)?.takeIf { !it.isJsonNull }?.asInt

internal fun JsonObject.numero(clave: String): Double? =
    get(clave)?.takeIf { !it.isJsonNull }?.asDouble

internal fun JsonObject.objeto(clave: String): JsonObject? {
    val elemento: JsonElement = get(clave) ?: return null
    return when {
        elemento.isJsonObject -> elemento.asJsonObject
        elemento.isJsonArray && elemento.asJsonArray.size() > 0 && elemento.asJsonArray[0].isJsonObject ->
            elemento.asJsonArray[0].asJsonObject
        else -> null
    }
}

internal fun JsonObject.lista(clave: String): List<JsonObject> {
    val elemento: JsonElement = get(clave) ?: return emptyList()
    return when {
        elemento.isJsonArray -> elemento.asJsonArray.filter { it.isJsonObject }.map { it.asJsonObject }
        elemento.isJsonObject -> listOf(elemento.asJsonObject)
        else -> emptyList()
    }
}