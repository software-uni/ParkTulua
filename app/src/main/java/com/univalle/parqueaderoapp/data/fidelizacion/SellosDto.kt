package com.univalle.parqueaderoapp.data.fidelizacion

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Elemento de la respuesta de `mis_sellos()`. */
@Serializable
data class SellosDto(
    @SerialName("parqueadero_id") val parqueaderoId: String,
    @SerialName("parqueadero_nombre") val parqueaderoNombre: String = "",
    @SerialName("programa_activo") val programaActivo: Boolean = false,
    @SerialName("sellos_requeridos") val sellosRequeridos: Int = 0,
    @SerialName("horas_recompensa") val horasRecompensa: Int = 0,
    val saldo: Int = 0,
    @SerialName("recompensa_disponible") val recompensaDisponible: Boolean = false,
) {
    /** null si el programa no está activo o no hay nada que mostrar. */
    fun aModelo(): SellosParqueadero? {
        if (!programaActivo || sellosRequeridos <= 0) return null
        if (saldo <= 0 && !recompensaDisponible) return null
        return SellosParqueadero(
            parqueaderoId = parqueaderoId,
            parqueaderoNombre = parqueaderoNombre,
            requeridos = sellosRequeridos,
            horasRecompensa = horasRecompensa,
            saldo = saldo,
            recompensaDisponible = recompensaDisponible,
        )
    }
}
