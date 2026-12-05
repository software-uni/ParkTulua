package com.univalle.parqueaderoapp.data.fidelizacion

interface SellosRepository {
    /** Sellos del usuario con cuenta, por parqueadero. Vacío si no hay programa o avance. */
    suspend fun obtenerMisSellos(): Result<List<SellosParqueadero>>
}
