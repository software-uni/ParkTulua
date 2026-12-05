package com.univalle.parqueaderoapp.data.recibo

import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial

data class DescuentoRecibo(val etiqueta: String, val monto: Long)

/** Solo la marca y los últimos 4 dígitos: nunca el número completo (R-27). */
data class MedioPagoRecibo(val marca: String, val ultimos4: String)

data class Recibo(
    val pagoId: String,
    val referencia: String,
    val estado: EstadoPagoHistorial,
    val monto: Long,
    val fecha: String,
    val parqueaderoNombre: String,
    val tipoVehiculo: String,
    val placa: String?,
    val duracionMin: Int?,
    val tarifaHora: Long?,
    val descuento: DescuentoRecibo?,
    val medioPago: MedioPagoRecibo?
)