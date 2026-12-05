package com.univalle.parqueaderoapp.data.supabase

object SupabaseConfig {
    val URL: String = com.univalle.parqueaderoapp.BuildConfig.SUPABASE_URL
    val ANON_KEY: String = com.univalle.parqueaderoapp.BuildConfig.SUPABASE_ANON_KEY

    // URL base para las consultas REST
    val REST_URL: String = "$URL/rest/v1"
    // Rutas de las Edge Functions
    val URL_REGISTRAR_USUARIO: String = "$URL/functions/v1/registrar-usuario"
    val URL_ACTUALIZAR_FOTO: String = "$URL/functions/v1/actualizar-foto"

    // Funciones de base de datos (RPC)
    // 1. Usuario
    val URL_ELIMINAR_CUENTA: String = "$REST_URL/rpc/eliminar_cuenta"
    // 2. Vehiculo
    val URL_REGISTRAR_VEHICULO: String = "$REST_URL/rpc/registrar_vehiculo"
    val URL_QUITAR_VEHICULO: String = "$REST_URL/rpc/quitar_vehiculo"

    // 3. Calificacion
    val URL_REGISTRAR_CALIFICACION: String = "$REST_URL/rpc/registrar_calificacion"
    // Parqueaderos
    val URL_PARQUEADEROS_MAPA: String = "$REST_URL/rpc/parqueaderos_mapa"

    // 4. Reserva
    val URL_CREAR_RESERVA: String = "$REST_URL/rpc/crear_reserva"
    val URL_CREAR_RESERVA_INVITADA: String = "$REST_URL/rpc/crear_reserva_invitada"
    val URL_RESERVA: String = "$REST_URL/reserva"

    // 5. Pagos
    val URL_CREAR_INTENCION_PAGO: String = "$URL/functions/v1/pagos-crear-intencion"
}