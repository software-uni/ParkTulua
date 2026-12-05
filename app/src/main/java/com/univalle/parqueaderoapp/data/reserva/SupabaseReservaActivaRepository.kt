package com.univalle.parqueaderoapp.data.reserva

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseReservaActivaRepository(
    private val supabase: SupabaseClient
) : ReservaActivaRepository {

    override suspend fun obtenerReservaActiva(): Result<ReservaActiva?> {
        return try {
            val filas = supabase.postgrest.from("reserva")
                .select(
                    columns = Columns.raw(
                        "id, estado, vence_en, created_at, " +
                                "parqueadero(nombre, direccion, latitud, longitud), " +
                                "vehiculo(placa, tipo_vehiculo(nombre))"
                    )
                ) {
                    filter { isIn("estado", listOf("pendiente", "confirmada")) }
                    order(column = "created_at", order = Order.DESCENDING)
                    limit(1)
                }
                .decodeList<ReservaActivaDto>()
            val reserva = filas.firstOrNull()?.aModelo()
            Result.success(reserva?.copy(codigoIngreso = obtenerCodigo(reserva.id)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelarReserva(reservaId: String): Result<Unit> {
        return try {
            supabase.postgrest.from("reserva")
                .update({
                    set("estado", "cancelada")
                }) {
                    filter { eq("id", reservaId) }
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun obtenerCodigo(reservaId: String): String? {
        return try {
            supabase.postgrest.rpc(
                "obtener_codigo_manual_reserva",
                buildJsonObject { put("p_reserva_id", reservaId) }
            ).decodeAs<String>()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("ReservaActiva", "No se pudo obtener el código de ingreso: ${e.message}")
            null
        }
    }
}