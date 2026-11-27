package com.univalle.parqueaderoapp.ui.shared.estados

import androidx.annotation.StringRes
import com.univalle.parqueaderoapp.R
import java.io.IOException

enum class TipoErrorCarga(@StringRes val descripcion: Int) {
    SIN_CONEXION(R.string.estado_error_sin_conexion),
    GENERICO(R.string.estado_error_descripcion)
}

fun Throwable.aTipoErrorCarga(): TipoErrorCarga =
    if (this is IOException) TipoErrorCarga.SIN_CONEXION else TipoErrorCarga.GENERICO