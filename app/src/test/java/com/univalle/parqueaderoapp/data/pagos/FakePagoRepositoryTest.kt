package com.univalle.parqueaderoapp.data.pagos

class FakePagoRepository : PagoRepository {

    var resultadoIntencion: Result<IntencionPago> = Result.success(intencionDePrueba())

    // Se consumen en orden; al agotarse, se repite el último valor entregado.
    val estadosReserva = ArrayDeque<Result<String>>()
    private var ultimoEstado: Result<String> = Result.success("pendiente")

    var llamadasCrearIntencion = 0
        private set
    var llamadasEstadoReserva = 0
        private set
    var ultimaReservaId: String? = null
        private set

    override suspend fun crearIntencion(reservaId: String): Result<IntencionPago> {
        llamadasCrearIntencion++
        ultimaReservaId = reservaId
        return resultadoIntencion
    }

    override suspend fun estadoReserva(reservaId: String): Result<String> {
        llamadasEstadoReserva++
        if (estadosReserva.isNotEmpty()) ultimoEstado = estadosReserva.removeFirst()
        return ultimoEstado
    }

    companion object {
        fun intencionDePrueba() = IntencionPago(
            proveedor = "stripe",
            referencia = "pi_test",
            datosCliente = mapOf("clientSecret" to "secreto_de_prueba"),
            monto = 7000.0,
            moneda = "COP",
        )
    }
}