package com.univalle.parqueaderoapp.ui.calificacion.screen

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SentimentNeutral
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.univalle.parqueaderoapp.R

enum class Valoracion(
    val icono: ImageVector,
    val color: Color,
    val valor: Int,
    @StringRes val mensaje: Int,
    @StringRes val descripcion: Int
) {
    MUY_MAL(
        Icons.Outlined.SentimentDissatisfied, Color(0xFFE5484D), 1,
        R.string.calificacion_mensaje_muy_mal, R.string.calificacion_cara_muy_mal
    ),
    REGULAR(
        Icons.Outlined.SentimentNeutral, Color(0xFFF5A524), 2,
        R.string.calificacion_mensaje_regular, R.string.calificacion_cara_regular
    ),
    BIEN(
        Icons.Outlined.SentimentSatisfied, Color(0xFF7BC043), 3,
        R.string.calificacion_mensaje_bien, R.string.calificacion_cara_bien
    ),
    EXCELENTE(
        Icons.Outlined.SentimentVerySatisfied, Color(0xFF2EB67D), 4,
        R.string.calificacion_mensaje_excelente, R.string.calificacion_cara_excelente
    );

    companion object {
        fun desdeValor(valor: Int): Valoracion? = entries.firstOrNull { it.valor == valor }
    }
}