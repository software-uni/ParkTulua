package com.univalle.parqueaderoapp.data.recibo

interface ReciboRepository {
    suspend fun obtenerRecibo(pagoId: String): Result<Recibo>
}