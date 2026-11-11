package com.univalle.parqueaderoapp.ui.calificacion.screen

import androidx.annotation.StringRes
import com.univalle.parqueaderoapp.R

enum class Valoracion(
    val emoji: String,
    val valor: Int,
    @StringRes val mensaje: Int,
    @StringRes val descripcion: Int
) {
    MUY_MAL("😞", 1, R.string.calificacion_mensaje_muy_mal, R.string.calificacion_cara_muy_mal),
    REGULAR("😐", 2, R.string.calificacion_mensaje_regular, R.string.calificacion_cara_regular),
    BIEN("🙂", 3, R.string.calificacion_mensaje_bien, R.string.calificacion_cara_bien),
    EXCELENTE("😍", 4, R.string.calificacion_mensaje_excelente, R.string.calificacion_cara_excelente)
}