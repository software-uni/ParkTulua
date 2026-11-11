package com.univalle.parqueaderoapp.ui.calificacion.screen

import androidx.annotation.StringRes
import com.univalle.parqueaderoapp.R

enum class MotivoCalificacion(@StringRes val texto: Int) {
    RAPIDO(R.string.calificacion_motivo_rapido),
    BUEN_PRECIO(R.string.calificacion_motivo_buen_precio),
    LIMPIO(R.string.calificacion_motivo_limpio),
    SEGURO(R.string.calificacion_motivo_seguro)
}