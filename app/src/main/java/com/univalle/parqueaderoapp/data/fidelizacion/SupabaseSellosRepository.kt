package com.univalle.parqueaderoapp.data.fidelizacion

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException

/** Lee el avance de sellos con la función `mis_sellos()` de Supabase; no calcula nada en la app. */
class SupabaseSellosRepository(
    private val supabase: SupabaseClient,
) : SellosRepository {

    override suspend fun obtenerMisSellos(): Result<List<SellosParqueadero>> = try {
        val filas = supabase.postgrest.rpc("mis_sellos").decodeList<SellosDto>()
        Result.success(
            filas.mapNotNull { it.aModelo() }
                .sortedWith(compareByDescending<SellosParqueadero> { it.recompensaDisponible }
                    .thenByDescending { it.saldo })
                .take(MAX_PARQUEADEROS)
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private companion object {
        const val MAX_PARQUEADEROS = 3
    }
}
