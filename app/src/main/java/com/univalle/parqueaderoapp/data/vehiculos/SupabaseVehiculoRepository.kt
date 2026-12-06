package com.univalle.parqueaderoapp.data.vehiculos

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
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

class SupabaseVehiculoRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient,
    private val gson: Gson
) : VehiculoRepository {

    override suspend fun registraVehiculos(tipoCodigo: String, placa: String?): Result<Unit> {
        val cuerpo = JSONObject()
            .put("p_tipo_codigo", tipoCodigo)
            .put("p_placa", placa)
            .toString()
        return llamarRpc(SupabaseConfig.URL_REGISTRAR_VEHICULO, cuerpo).map { }
    }

    private suspend fun obtenerToken(forzarRefresco: Boolean = false): String? {
        val usuario = auth.currentUser ?: return null
        return try {
            usuario.getIdToken(forzarRefresco).await().token
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun obtenerVehiculosUsuario(): Result<List<VehiculoEntity>> = withContext(Dispatchers.IO) {
        val usuario = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))

        try {
            var token = obtenerToken(false)
            val url = "${SupabaseConfig.REST_URL}/usuario_vehiculo" +
                    "?select=vehiculo(id,placa,tipo_vehiculo(nombre)),usuario!inner(firebase_uid)" +
                    "&activo=eq.true" +
                    "&usuario.firebase_uid=eq.${usuario.uid}"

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
                val cuerpo = resp.body?.string() ?: "[]"
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException("Error ${resp.code}: $cuerpo"))
                }
                val tipoLista = object : TypeToken<List<UsuarioVehiculoDto>>() {}.type
                val filas: List<UsuarioVehiculoDto> = gson.fromJson(cuerpo, tipoLista)

                val vehiculos = filas.mapNotNull { fila ->
                    val v = fila.vehiculo ?: return@mapNotNull null
                    val id = v.id ?: return@mapNotNull null
                    VehiculoEntity(
                        id = id,
                        placa = v.placa?.takeIf { it.isNotBlank() },
                        tipo = v.tipoVehiculo?.nombre ?: "Sin tipo"
                    )
                }
                Result.success(vehiculos)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun suspenderVehiculo(vehiculoId: String): Result<Unit> {
        val cuerpo = JSONObject().put("p_vehiculo_id", vehiculoId).toString()
        return llamarRpc(SupabaseConfig.URL_QUITAR_VEHICULO, cuerpo).map { }
    }

    private suspend fun llamarRpc(url: String, cuerpoJson: String): Result<String> = withContext(Dispatchers.IO) {
        val usuario = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))
        try {
            var token = obtenerToken(false)
            val cuerpo = cuerpoJson.toRequestBody("application/json".toMediaType())

            var peticion = Request.Builder()
                .url(url)
                .header("apikey", SupabaseConfig.ANON_KEY)
                .header("Authorization", "Bearer $token")
                .post(cuerpo)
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
                    val mensaje = if (texto.isNotBlank()) {
                        try {
                            JSONObject(texto).optString("message", "Error ${resp.code}")
                        } catch (e: Exception) {
                            "Error ${resp.code}: $texto"
                        }
                    } else {
                        "Error ${resp.code}: El servidor no devolvió detalles."
                    }
                    return@withContext Result.failure(IOException(mensaje))
                }
                Result.success(texto)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
