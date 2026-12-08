// Ruta: app/src/main/java/com/univalle/parqueaderoapp/data/reserva/SupabaseLlegadaRepository.kt
package com.univalle.parqueaderoapp.data.reserva

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.OffsetDateTime

@Serializable
internal data class ReservaLlegadaDto(
    val id: String,
    val estado: String,
    val parqueadero: ParqueaderoNombreDto,
    val vehiculo: VehiculoReservaDto? = null,
)

@Serializable
internal data class EstanciaLlegadaDto(
    val id: String,
    val estado: String,
    @SerialName("hora_entrada") val horaEntrada: String? = null,
)

@Serializable
internal data class IdDto(val id: String)

private inline fun <T> intentar(bloque: () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

class SupabaseLlegadaRepository(
    private val supabase: SupabaseClient
) : LlegadaRepository {

    override suspend fun obtenerLlegada(reservaId: String): Result<DatosLlegada> = intentar {
        val reserva = supabase.postgrest.from("reserva")
            .select(columns = Columns.raw("id, estado, parqueadero(nombre), vehiculo(placa)")) {
                filter { eq("id", reservaId) }
                limit(1)
            }
            .decodeList<ReservaLlegadaDto>()
            .firstOrNull()
            ?: throw NoSuchElementException("Reserva no encontrada")

        // La estancia solo existe después de que el personal escanea el QR de entrada.
        val estancia = supabase.postgrest.from("estancia")
            .select(columns = Columns.raw("id, estado, hora_entrada")) {
                filter { eq("reserva_id", reservaId) }
                limit(1)
            }
            .decodeList<EstanciaLlegadaDto>()
            .firstOrNull()

        val pagado = supabase.postgrest.from("pago")
            .select(columns = Columns.raw("id")) {
                filter {
                    eq("reserva_id", reservaId)
                    eq("estado", "aprobado")
                }
                limit(1)
            }
            .decodeList<IdDto>()
            .isNotEmpty()

        DatosLlegada(
            reservaId = reserva.id,
            estadoReserva = reserva.estado,
            parqueaderoNombre = reserva.parqueadero.nombre,
            placa = reserva.vehiculo?.placa,
            pagado = pagado,
            estanciaId = estancia?.id,
            estanciaFinalizada = estancia?.estado == "finalizada",
            horaEntrada = estancia?.horaEntrada?.let {
                runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull()
            },
        )
    }

    override suspend fun obtenerQr(reservaId: String): Result<String> = intentar {
        supabase.postgrest.rpc(
            "obtener_qr_reserva",
            buildJsonObject { put("p_reserva_id", reservaId) }
        ).decodeAs<String>()
    }

    override suspend fun obtenerCodigoRetiro(estanciaId: String): Result<String> = intentar {
        supabase.postgrest.rpc(
            "obtener_codigo_retiro",
            buildJsonObject { put("p_estancia_id", estanciaId) }
        ).decodeAs<String>()
    }
}