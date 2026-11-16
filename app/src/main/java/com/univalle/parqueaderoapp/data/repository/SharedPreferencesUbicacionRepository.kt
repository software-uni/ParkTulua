package com.univalle.parqueaderoapp.data.repository

import android.content.Context
import com.univalle.parqueaderoapp.domain.repository.PreferenciasUbicacionRepository

class SharedPreferencesUbicacionRepository(context: Context) : PreferenciasUbicacionRepository {

    private val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    override fun contextoMostrado(): Boolean = preferencias.getBoolean(CLAVE_CONTEXTO, false)

    override fun marcarContextoMostrado() {
        preferencias.edit().putBoolean(CLAVE_CONTEXTO, true).apply()
    }

    override fun permisoSolicitado(): Boolean = preferencias.getBoolean(CLAVE_SOLICITADO, false)

    override fun marcarPermisoSolicitado() {
        preferencias.edit().putBoolean(CLAVE_SOLICITADO, true).apply()
    }

    private companion object {
        const val ARCHIVO = "ubicacion_preferencias"
        const val CLAVE_CONTEXTO = "contexto_mostrado"
        const val CLAVE_SOLICITADO = "permiso_solicitado"
    }
}