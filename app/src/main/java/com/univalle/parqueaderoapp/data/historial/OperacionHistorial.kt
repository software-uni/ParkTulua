package com.univalle.parqueaderoapp.data.historial

enum class EstadoOperacion { PENDIENTE, CONFIRMADA, UTILIZADA, CANCELADA, VENCIDA }

enum class EstadoPagoHistorial { PENDIENTE, APROBADO, RECHAZADO }

data class PagoHistorial(
    val id: String,
    val referencia: String,
    val estado: EstadoPagoHistorial,
    val monto: Long
)

data class OperacionHistorial(
    val id: String,
    val parqueaderoNombre: String,
    val fecha: String,
    val tipoVehiculo: String,
    val placa: String?,
    val duracionMin: Int?,
    val estado: EstadoOperacion,
    val pago: PagoHistorial?
) {
    val total: Long? get() = pago?.monto
}

data class PaginaHistorial(
    val operaciones: List<OperacionHistorial>,
    val hayMas: Boolean
)