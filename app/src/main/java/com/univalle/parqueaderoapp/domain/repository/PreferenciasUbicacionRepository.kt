package com.univalle.parqueaderoapp.domain.repository

interface PreferenciasUbicacionRepository {
   fun contextoMostrado(): Boolean
   fun marcarContextoMostrado()
   fun permisoSolicitado(): Boolean
   fun marcarPermisoSolicitado()
}