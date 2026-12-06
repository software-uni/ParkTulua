package com.univalle.parqueaderoapp.data.fidelizacion

interface SellosRepository {
    /** Sellos del usuario con cuenta, por parqueadero. Vacío si no hay programa o avance. */
    suspend fun obtenerMisSellos(): Result<List<SellosParqueadero>>

    /** Saldo en un parqueadero; null si no hay programa activo o avance. */
    suspend fun obtenerSellosDe(parqueaderoId: String): Result<SellosParqueadero?>
}
