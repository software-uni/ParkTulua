package com.univalle.parqueaderoapp.data.calificacion

import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class SupabaseCalificacionRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient
) : CalificacionRepository {

    override suspend fun enviarCalificacion(
        estanciaId: String,
        valoracion: Int,
        comentario: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        // 1. ¿Hay sesión?
        val usuario = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))

        try {
            // 2. Token de Firebase, que Supabase usa para saber quién llama
            val token = usuario.getIdToken(false).await().token

            // 3. Cuerpo de la función de base de datos (RPC)
            val cuerpo = JSONObject()
                .put("p_estancia_id", estanciaId)
                .put("p_valoracion", valoracion)
                .put("p_comentario", comentario ?: JSONObject.NULL)
                .toString()
                .toRequestBody("application/json".toMediaType())

            // 4. Petición
            val peticion = Request.Builder()
                .url(SupabaseConfig.URL_REGISTRAR_CALIFICACION)
                .header("apikey", SupabaseConfig.ANON_KEY)
                .header("Authorization", "Bearer $token")
                .post(cuerpo)
                .build()

            cliente.newCall(peticion).execute().use { respuesta ->
                if (respuesta.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(traducirError(respuesta.body?.string().orEmpty()))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Convierte el código de error de Postgres en un error que la pantalla entiende. */
    private fun traducirError(texto: String): Throwable {
        val codigoSql = try {
            JSONObject(texto).optString("code")
        } catch (e: Exception) {
            ""
        }
        return when (codigoSql) {
            "23505" -> CalificacionError.YaCalificada()
            "42501" -> CalificacionError.SinPermiso()
            else -> CalificacionError.Servidor()
        }
    }
}