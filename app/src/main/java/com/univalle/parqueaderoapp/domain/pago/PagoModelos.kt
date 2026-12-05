package com.univalle.parqueaderoapp.domain.pago

/** Error de negocio con un mensaje que SÍ se puede mostrar al usuario. */
class PagoException(mensaje: String) : Exception(mensaje)

/** Lo que devuelve el servidor al preparar un cobro. */
data class IntencionPago(
    val clientSecret: String,
    val monto: Double,
    val moneda: String
)
