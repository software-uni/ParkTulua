package com.univalle.parqueaderoapp.data.reserva

import com.google.gson.annotations.SerializedName

data class ReservaResponse(
    @SerializedName("reserva_id") val reservaId: String,
    @SerializedName("vence_en") val venceEn: String,
    @SerializedName("qr") val qr: String,
    @SerializedName("codigo_manual") val codigoManual: String?,
    @SerializedName("estado") val estado: String? = null
)