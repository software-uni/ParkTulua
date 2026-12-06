package com.univalle.parqueaderoapp.data.fidelizacion

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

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

    override suspend fun obtenerSellosDe(parqueaderoId: String): Result<SellosParqueadero?> = try {
        val parametros = buildJsonObject { put("p_parqueadero_id", parqueaderoId) }
        val dto = supabase.postgrest.rpc("saldo_sellos", parametros).decodeAs<SellosDto>()
        Result.success(dto.aModelo())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private companion object {
        const val MAX_PARQUEADEROS = 3
    }
}
