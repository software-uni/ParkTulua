package com.univalle.parqueaderoapp.data.reserva

import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.IOException
import org.json.JSONObject

class SupabaseReservaRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient,
    private val gson: Gson
) : ReservaRepository {

    override suspend fun crearReserva(
        parqueaderoId: String,
        vehiculoId: String,
        duracionEstimadaMin: Int,
        minutosParaLlegar: Int,
        usarHoraGratis: Boolean
    ): Result<ReservaResponse> {
        val json = JSONObject()
            .put("p_parqueadero_id", parqueaderoId)
            .put("p_vehiculo_id", vehiculoId)
            .put("p_duracion_estimada_min", duracionEstimadaMin)
            .put("p_minutos_para_llegar", minutosParaLlegar)
        if (usarHoraGratis) json.put("p_usar_hora_gratis", true)
        return llamarRpc(SupabaseConfig.URL_CREAR_RESERVA, json.toString())
    }

    override suspend fun crearReservaInvitada(
        parqueaderoId: String,
        tipoCodigo: String,
        placa: String?,
        duracionEstimadaMin: Int,
        minutosParaLlegar: Int
    ): Result<ReservaResponse> {
        val cuerpo = JSONObject()
            .put("p_parqueadero_id", parqueaderoId)
            .put("p_tipo_codigo", tipoCodigo)
            // Importante: la bicicleta no lleva placa, pero la función exige el parámetro.
            // JSONObject.NULL envía "null" en vez de omitir la clave.
            .put("p_placa", placa ?: JSONObject.NULL)
            .put("p_duracion_estimada_min", duracionEstimadaMin)
            .put("p_minutos_para_llegar", minutosParaLlegar)
            .toString()
        return llamarRpc(SupabaseConfig.URL_CREAR_RESERVA_INVITADA, cuerpo)
    }

    private suspend fun obtenerToken(forzarRefresco: Boolean = false): String? {
        val usuario = auth.currentUser ?: return null
        return try {
            usuario.getIdToken(forzarRefresco).await().token
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun obtenerEstado(reservaId: String): Result<String> =
        withContext(Dispatchers.IO) {
            val usuario = auth.currentUser
                ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))
            try {
                var token = obtenerToken(false)
                val url = "${SupabaseConfig.REST_URL}/reserva?id=eq.$reservaId&select=estado"
                var peticion = Request.Builder()
                    .url(url)
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .get()
                    .build()

                var respuesta = cliente.newCall(peticion).execute()
                if (respuesta.code == 401) {
                    respuesta.close()
                    token = obtenerToken(true)
                    peticion = Request.Builder()
                        .url(url)
                        .header("apikey", SupabaseConfig.ANON_KEY)
                        .header("Authorization", "Bearer $token")
                        .get()
                        .build()
                    respuesta = cliente.newCall(peticion).execute()
                }

                respuesta.use { resp ->
                    val texto = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IOException("Error ${resp.code}"))
                    }
                    val jsonArray = org.json.JSONArray(texto)
                    if (jsonArray.length() == 0) return@withContext Result.failure(IOException("Reserva no encontrada"))
                    val estado = jsonArray.getJSONObject(0).optString("estado", "")
                    Result.success(estado)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private suspend fun llamarRpc(url: String, cuerpoJson: String): Result<ReservaResponse> =
        withContext(Dispatchers.IO) {
            val usuario = auth.currentUser
                ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))
            try {
                var token = obtenerToken(false)
                var peticion = Request.Builder()
                    .url(url)
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .post(cuerpoJson.toRequestBody("application/json".toMediaType()))
                    .build()

                var respuesta = cliente.newCall(peticion).execute()
                if (respuesta.code == 401) {
                    respuesta.close()
                    token = obtenerToken(true)
                    peticion = Request.Builder()
                        .url(url)
                        .header("apikey", SupabaseConfig.ANON_KEY)
                        .header("Authorization", "Bearer $token")
                        .post(cuerpoJson.toRequestBody("application/json".toMediaType()))
                        .build()
                    respuesta = cliente.newCall(peticion).execute()
                }

                respuesta.use { resp ->
                    val texto = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        val mensaje = try {
                            JSONObject(texto).optString("message", "Error ${resp.code}")
                        } catch (e: Exception) {
                            "Error ${resp.code}"
                        }
                        return@withContext Result.failure(IOException(mensaje))
                    }
                    Result.success(gson.fromJson(texto, ReservaResponse::class.java))
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}