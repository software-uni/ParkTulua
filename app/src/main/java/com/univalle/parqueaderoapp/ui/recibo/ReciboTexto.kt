package com.univalle.parqueaderoapp.ui.recibo

import com.univalle.parqueaderoapp.data.recibo.Recibo
import com.univalle.parqueaderoapp.ui.historial.screen.formatearFechaRecibo
import com.univalle.parqueaderoapp.ui.historial.screen.formatearPesos

data class EtiquetasRecibo(
    val titulo: String,
    val parqueadero: String,
    val vehiculo: String,
    val total: String,
    val medioPago: String,
    val referencia: String
)

fun armarTextoRecibo(recibo: Recibo, etiquetas: EtiquetasRecibo): String = buildString {
    appendLine("${etiquetas.titulo} ${recibo.referencia}")
    appendLine(formatearFechaRecibo(recibo.fecha))
    appendLine("${etiquetas.parqueadero}: ${recibo.parqueaderoNombre}")
    val placa = recibo.placa?.let { " · $it" }.orEmpty()
    appendLine("${etiquetas.vehiculo}: ${recibo.tipoVehiculo}$placa")
    recibo.descuento?.let { appendLine("${it.etiqueta}: ${formatearPesos(-it.monto)}") }
    appendLine("${etiquetas.total}: ${formatearPesos(recibo.monto)}")
    recibo.medioPago?.let { appendLine("${etiquetas.medioPago}: ${it.marca} · ${it.ultimos4}") }
    append("${etiquetas.referencia}: ${recibo.referencia}")
}