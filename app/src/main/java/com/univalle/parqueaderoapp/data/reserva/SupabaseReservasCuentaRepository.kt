package com.univalle.parqueaderoapp.data.reserva

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException

class SupabaseReservasCuentaRepository(
    private val supabase: SupabaseClient,
    private val auth: FirebaseAuth,
) : ReservasCuentaRepository {

    override suspend fun obtenerReservas(): Result<List<ReservaGuardada>> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(IllegalStateException("Sin sesión"))

            // La política de la base también deja ver las reservas del parqueadero al personal;
            // el filtro por el dueño deja solo las de esta cuenta (RF-06.2).
            val filas = supabase.postgrest.from("reserva")
                .select(
                    columns = Columns.raw(
                        "id, estado, vence_en, created_at, " +
                            "parqueadero(nombre), vehiculo(placa, tipo_vehiculo(nombre)), " +
                            "usuario!reserva_usuario_id_fkey!inner(firebase_uid)"
                    )
                ) {
                    filter { eq("usuario.firebase_uid", uid) }
                    order(column = "created_at", order = Order.DESCENDING)
                    limit(LIMITE)
                }
                .decodeList<ReservaGuardadaDto>()

            val adentro = reservasEnParqueadero(filas.map { it.id })

            Result.success(
                filas.mapNotNull { fila ->
                    try {
                        fila.aModelo()?.copy(enParqueadero = fila.id in adentro)
                    } catch (e: Exception) {
                        Log.w("ReservasCuenta", "Reserva con datos no válidos: ${e.message}")
                        null
                    }
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun reservasEnParqueadero(ids: List<String>): Set<String> {
        if (ids.isEmpty()) return emptySet()
        return supabase.postgrest.from("estancia")
            .select(columns = Columns.raw("reserva_id")) {
                filter {
                    isIn("reserva_id", ids)
                    eq("estado", "en_curso")
                }
            }
            .decodeList<EstanciaReservaDto>()
            .map { it.reservaId }
            .toSet()
    }

    private companion object {
        const val LIMITE = 20L
    }
}
