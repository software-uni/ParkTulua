// Ruta: app/src/main/java/com/univalle/parqueaderoapp/data/pago/PagoRepositoryImpl.kt
package com.univalle.parqueaderoapp.data.pago

import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.BuildConfig
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.domain.pago.IntencionPago
import com.univalle.parqueaderoapp.domain.pago.PagoException
import com.univalle.parqueaderoapp.domain.pago.PagoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Implementación real del pago: habla con la Edge Function de Supabase.
 * Las dependencias llegan por constructor (se crean en la carpeta `di`), así se pueden reemplazar en pruebas.
 */
class PagoRepositoryImpl(
    private val cliente: OkHttpClient,
    private val auth: FirebaseAuth,
    private val reservaRepository: ReservaRepository,
    private val supabaseUrl: String = BuildConfig.SUPABASE_URL,
    private val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
) : PagoRepository {

    override suspend fun crearIntencion(reservaId: String): Result<IntencionPago> =
        try {
            Result.success(solicitarIntencion(reservaId))
        } catch (e: CancellationException) {
            throw e // nunca tragarse la cancelación de una corrutina
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun obtenerEstadoReserva(reservaId: String): Result<String?> =
        reservaRepository.obtenerEstado(reservaId)

    private suspend fun solicitarIntencion(reservaId: String): IntencionPago {
        val token = obtenerToken()
        return withContext(Dispatchers.IO) {
            val cuerpo = JSONObject().put("reservaId", reservaId).toString()
                .toRequestBody("application/json".toMediaType())
            val peticion = Request.Builder()
                .url("${supabaseUrl.trimEnd('/')}/functions/v1/pagos-crear-intencion")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("apikey", supabaseAnonKey)
                .post(cuerpo)
                .build()

            cliente.newCall(peticion).execute().use { respuesta ->
                val json = runCatching { JSONObject(respuesta.body?.string().orEmpty()) }.getOrNull()
                if (!respuesta.isSuccessful) {
                    throw PagoException(
                        json?.optString("error")?.takeIf { it.isNotBlank() }
                            ?: "No se pudo preparar el pago"
                    )
                }
                val secreto = json?.optJSONObject("datosCliente")?.optString("clientSecret").orEmpty()
                if (secreto.isBlank()) throw PagoException("No se pudo preparar el pago")
                IntencionPago(
                    clientSecret = secreto,
                    monto = json?.optDouble("monto") ?: 0.0,
                    moneda = json?.optString("moneda").orEmpty()
                )
            }
        }
    }

    // Token de Firebase (sirve para cuenta registrada y para invitado anónimo)
    private suspend fun obtenerToken(): String = suspendCancellableCoroutine { cont ->
        val usuario = auth.currentUser
        if (usuario == null) {
            cont.resumeWithException(PagoException("Ingresa como invitado o inicia sesión para pagar"))
            return@suspendCancellableCoroutine
        }
        usuario.getIdToken(false)
            .addOnSuccessListener { resultado ->
                val token = resultado.token
                if (token.isNullOrBlank()) {
                    cont.resumeWithException(PagoException("No se pudo verificar tu sesión"))
                } else {
                    cont.resume(token)
                }
            }
            .addOnFailureListener { cont.resumeWithException(it) }
    }
}