package com.univalle.parqueaderoapp.ui.recibo

import android.content.Context
import android.content.Intent
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.recibo.Recibo

fun compartirRecibo(contexto: Context, recibo: Recibo) {
    val etiquetas = EtiquetasRecibo(
        titulo = contexto.getString(R.string.recibo_titulo),
        parqueadero = contexto.getString(R.string.recibo_parqueadero),
        vehiculo = contexto.getString(R.string.recibo_vehiculo),
        total = contexto.getString(R.string.recibo_total_pagado),
        medioPago = contexto.getString(R.string.recibo_medio_pago),
        referencia = contexto.getString(R.string.recibo_referencia)
    )
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, armarTextoRecibo(recibo, etiquetas))
    }
    contexto.startActivity(Intent.createChooser(envio, contexto.getString(R.string.recibo_compartir)))
}