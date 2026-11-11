package com.univalle.parqueaderoapp.ui.mapa.components

import com.univalle.parqueaderoapp.R
import androidx.annotation.DrawableRes
import java.text.Normalizer

@DrawableRes
fun iconoServicio(nombre: String): Int {
    val normalizado = Normalizer.normalize(nombre, Normalizer.Form.NFD)
        .replace("\\p{M}".toRegex(), "")
        .lowercase()
    return when {
        "lav" in normalizado -> R.drawable.ic_lavado
        "aspir" in normalizado -> R.drawable.ic_aspirado
        else -> R.drawable.ic_polichado
    }
}