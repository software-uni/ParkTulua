package com.univalle.parqueaderoapp.data.historial

import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

class SupabaseHistorialRepository(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient
) : HistorialRepository {

    private suspend fun obtenerToken(forzarRefresco: Boolean = false): String? {
        val usuario = auth.currentUser ?: return null
        return try {
            usuario.getIdToken(forzarRefresco).await().token
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun obtenerPagina(pagina: Int, tamano: Int): Result<PaginaHistorial> =
        withContext(Dispatchers.IO) {
            val usuario = auth.currentUser
                ?: return@withContext Result.failure(IllegalStateException("No hay sesion activa"))

            try {
                var token = obtenerToken(false)

                val url = "${SupabaseConfig.REST_URL}/reserva".toHttpUrl().newBuilder()
                    .addQueryParameter("select", SELECCION)
                    .addQueryParameter("order", "created_at.desc")
                    .addQueryParameter("limit", (tamano + 1).toString())
                    .addQueryParameter("offset", (pagina * tamano).toString())
                    .build()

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
                    if (!resp.isSuccessful) {
                        Result.failure(HistorialError())
                    } else {
                        val cuerpo = resp.body?.string().orEmpty()
                        val hayMas = HistorialMapper.contarFilas(cuerpo) > tamano
                        val operaciones = HistorialMapper.aOperaciones(cuerpo).take(tamano)
                        Result.success(PaginaHistorial(operaciones, hayMas))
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
            "id,estado,created_at,duracion_estimada_min," +
                    "parqueadero(nombre)," +
                    "vehiculo(placa,tipo_vehiculo(nombre))," +
                    "estancia(hora_entrada,hora_salida)," +
                    "pago!pago_reserva_coherente(id,estado,monto,referencia_externa,created_at)"
    }
}