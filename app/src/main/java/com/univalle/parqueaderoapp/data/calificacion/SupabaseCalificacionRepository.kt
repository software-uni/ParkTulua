package com.univalle.parqueaderoapp.data.calificacion

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class SupabaseCalificacionRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient
) : CalificacionRepository {

    override suspend fun enviarCalificacion(
        estanciaId: String,
        valoracion: Int,
        comentario: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val usuario = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))

        try {
            val cuerpoJson = JSONObject()
                .put("p_estancia_id", estanciaId)
                .put("p_valoracion", valoracion)
                .put("p_comentario", comentario ?: JSONObject.NULL)
                .toString()

            var respuesta = ejecutar(usuario, cuerpoJson, forzarRefresco = false)
            if (respuesta.code == 401) {
                // Token vencido: Supabase rechazó la petición antes de ejecutarla,
                // así que repetirla una vez es seguro.
                respuesta.close()
                respuesta = ejecutar(usuario, cuerpoJson, forzarRefresco = true)
            }

            respuesta.use {
                if (it.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(traducirError(it.body?.string().orEmpty()))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseNetworkException) {
            Result.failure(IOException(e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun ejecutar(
        usuario: FirebaseUser,
        cuerpoJson: String,
        forzarRefresco: Boolean
    ): Response {
        val token = usuario.getIdToken(forzarRefresco).await().token
            ?: throw IllegalStateException("Sin token")
        val peticion = Request.Builder()
            .url(SupabaseConfig.URL_REGISTRAR_CALIFICACION)
            .header("apikey", SupabaseConfig.ANON_KEY)
            .header("Authorization", "Bearer $token")
            .post(cuerpoJson.toRequestBody("application/json".toMediaType()))
            .build()
        return cliente.newCall(peticion).execute()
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