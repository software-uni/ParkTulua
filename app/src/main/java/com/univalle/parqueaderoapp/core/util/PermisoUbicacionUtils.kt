package com.univalle.parqueaderoapp.core.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

val PERMISOS_UBICACION = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

fun Context.permisoUbicacionConcedido(): Boolean =
    PERMISOS_UBICACION.any {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

/** Falso cuando Android ya no mostrará el diálogo: el permiso quedó bloqueado. */
fun Context.puedeVolverAPedirUbicacion(): Boolean {
    val actividad = buscarActividad() ?: return true
    return PERMISOS_UBICACION.any {
        ActivityCompat.shouldShowRequestPermissionRationale(actividad, it)
    }
}

private fun Context.buscarActividad(): Activity? {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is Activity) return actual
        actual = actual.baseContext
    }
    return null
}