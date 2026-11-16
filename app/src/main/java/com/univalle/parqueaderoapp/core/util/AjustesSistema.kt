package com.univalle.parqueaderoapp.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

fun abrirAjustesApp(context: Context) = abrir(
    context,
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
)

fun abrirAjustesUbicacion(context: Context) =
    abrir(context, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))

private fun abrir(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}