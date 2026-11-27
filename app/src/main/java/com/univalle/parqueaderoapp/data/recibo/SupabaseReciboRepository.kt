package com.univalle.parqueaderoapp.data.recibo

import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

class SupabaseReciboRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient
) : ReciboRepository {

    override suspend fun obtenerRecibo(pagoId: String): Result<Recibo> = withContext(Dispatchers.IO) {
        val usuario = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))

        try {
            val token = usuario.getIdToken(false).await().token
            val url = "${SupabaseConfig.REST_URL}/pago".toHttpUrl().newBuilder()
                .addQueryParameter("select", SELECCION)
                .addQueryParameter("id", "eq.$pagoId")
                .addQueryParameter("limit", "1")
                .build()

            val peticion = Request.Builder()
                .url(url)
                .header("apikey", SupabaseConfig.ANON_KEY)
                .header("Authorization", "Bearer $token")
                .get()
                .build()

            cliente.newCall(peticion).execute().use { respuesta ->
                if (!respuesta.isSuccessful) {
                    Result.failure(ReciboError.Servidor())
                } else {
                    val recibo = ReciboMapper.aRecibo(respuesta.body?.string().orEmpty())
                    if (recibo == null) Result.failure(ReciboError.NoEncontrado()) else Result.success(recibo)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val SELECCION =
            "id,estado,monto,created_at,referencia_externa," +
                    "reserva:reserva!pago_reserva_coherente(duracion_estimada_min,parqueadero(nombre)," +
                    "vehiculo(placa,tipo_vehiculo(nombre)))," +
                    "estancia:estancia!pago_estancia_coherente(hora_entrada,hora_salida,parqueadero(nombre)," +
                    "vehiculo(placa,tipo_vehiculo(nombre)))"
    }
}