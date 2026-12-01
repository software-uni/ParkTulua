package com.univalle.parqueaderoapp.data.pagos

import com.google.gson.annotations.SerializedName

data class IntencionPago(
    val proveedor: String,
    val referencia: String,
    val datosCliente: Map<String, String>,
    val monto: Double,
    val moneda: String,
)

sealed interface ResultadoPago {
    data object Aprobado : ResultadoPago
    data object Cancelado : ResultadoPago
    data class Fallido(val motivo: String? = null) : ResultadoPago
}

enum class EstadoConfirmacion { CONFIRMADA, DEMORADA, NO_ACTIVA }

// Excepciones propias. Los errores HTTP NO son IOException para no confundirlos con "sin conexión".
class SesionNoDisponibleException : Exception("No hay sesión activa")
class SinConexionPagoException(causa: Throwable) : Exception("Sin conexión", causa)
class ReservaNoDisponibleException(mensaje: String) : Exception(mensaje)
class ErrorServidorPagoException(val codigo: Int, mensaje: String) : Exception(mensaje)

data class IntencionPagoDto(
    @SerializedName("proveedor") val proveedor: String?,
    @SerializedName("referencia") val referencia: String?,
    @SerializedName("datosCliente") val datosCliente: Map<String, String>?,
    @SerializedName("monto") val monto: Double?,
    @SerializedName("moneda") val moneda: String?,
)