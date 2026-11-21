package com.univalle.parqueaderoapp.data.auth

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Las sesiones anónimas de Firebase llegan a Supabase sin el claim `role: authenticated`
 * y PostgREST las rechaza con 401. Esta clase llama a `registrar-usuario`, que se lo
 * asigna, y luego renueva el token para que ya lo lleve.
 */
class ActivadorSesionInvitado(
    private val auth: FirebaseAuth,
    private val cliente: OkHttpClient,
) {
    private val candado = Mutex()

    suspend fun activarSiHaceFalta() {
        try {
            candado.withLock { activar() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("ActivadorInvitado", "No se pudo activar la sesión de invitado: ${e.message}")
        }
    }

    private suspend fun activar() {
        val usuario = auth.currentUser ?: return
        if (!usuario.isAnonymous) return

        val resultado = usuario.getIdToken(false).await()
        if (resultado.claims["role"] == "authenticated") return

        val peticion = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/functions/v1/registrar-usuario")
            .header("Authorization", "Bearer ${resultado.token}")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post("".toRequestBody())
            .build()

        withContext(Dispatchers.IO) {
            cliente.newCall(peticion).execute().use { respuesta ->
                check(respuesta.isSuccessful) { "registrar-usuario respondió ${respuesta.code}" }
            }
        }

        // El claim solo aparece en tokens nuevos.
        usuario.getIdToken(true).await()
    }
}
