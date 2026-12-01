package com.univalle.parqueaderoapp.data.pagos

import com.google.gson.Gson
import com.univalle.parqueaderoapp.data.auth.AuthRepository
import com.univalle.parqueaderoapp.data.supabase.SupabaseConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class SupabasePagoRepository(
    private val auth: AuthRepository,
    private val cliente: OkHttpClient,
    private val gson: Gson,
) : PagoRepository {

    override suspend fun crearIntencion(reservaId: String): Result<IntencionPago> =
        withContext(Dispatchers.IO) {
            val token = auth.obtenerToken()
                ?: return@withContext Result.failure(SesionNoDisponibleException())
            try {
                val cuerpo = JSONObject().put("reservaId", reservaId).toString()
                    .toRequestBody("application/json".toMediaType())
                val peticion = Request.Builder()
                    .url(SupabaseConfig.URL_CREAR_INTENCION_PAGO)
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .post(cuerpo)
                    .build()

                cliente.newCall(peticion).execute().use { respuesta ->
                    val texto = respuesta.body?.string().orEmpty()
                    // No registrar 'texto': contiene el secreto de cliente del pago
                    if (!respuesta.isSuccessful) {
                        return@withContext Result.failure(errorDe(respuesta.code, texto))
                    }
                    val dto = gson.fromJson(texto, IntencionPagoDto::class.java)
                    Result.success(
                        IntencionPago(
                            proveedor = dto?.proveedor ?: return@withContext incompleta(),
                            referencia = dto.referencia ?: return@withContext incompleta(),
                            datosCliente = dto.datosCliente ?: return@withContext incompleta(),
                            monto = dto.monto ?: return@withContext incompleta(),
                            moneda = dto.moneda ?: return@withContext incompleta(),
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Result.failure(SinConexionPagoException(e))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun estadoReserva(reservaId: String): Result<String> =
        withContext(Dispatchers.IO) {
            val token = auth.obtenerToken()
                ?: return@withContext Result.failure(SesionNoDisponibleException())
            try {
                UUID.fromString(reservaId) // evita inyectar texto en el filtro de la URL
                val url = "${SupabaseConfig.URL_RESERVA}?id=eq.$reservaId&select=estado"
                val peticion = Request.Builder()
                    .url(url)
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .get()
                    .build()

                cliente.newCall(peticion).execute().use { respuesta ->
                    val texto = respuesta.body?.string().orEmpty()
                    if (!respuesta.isSuccessful) {
                        return@withContext Result.failure(errorDe(respuesta.code, texto))
                    }
                    val filas = JSONArray(texto)
                    if (filas.length() == 0) {
                        return@withContext Result.failure(ReservaNoDisponibleException("Reserva no encontrada"))
                    }
                    Result.success(filas.getJSONObject(0).getString("estado"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Result.failure(SinConexionPagoException(e))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun incompleta(): Result<IntencionPago> =
        Result.failure(ErrorServidorPagoException(0, "Respuesta de pago incompleta"))

    private fun errorDe(codigo: Int, texto: String): Exception {
        val mensaje = try {
            JSONObject(texto).optString("error", "Error $codigo")
        } catch (e: Exception) {
            "Error $codigo"
        }
        return when (codigo) {
            401 -> SesionNoDisponibleException()
            404, 409 -> ReservaNoDisponibleException(mensaje)
            else -> ErrorServidorPagoException(codigo, mensaje)
        }
    }
}
