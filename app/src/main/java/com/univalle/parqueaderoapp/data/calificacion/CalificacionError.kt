package com.univalle.parqueaderoapp.data.calificacion

/**
 * Errores de la calificación que la pantalla sabe explicar con un texto claro.
 * Cualquier otro fallo (sin internet, servidor caído) llega como una excepción común.
 */
sealed class CalificacionError : Exception() {
    /** La estancia ya tiene una calificación (solo se permite una por estancia). */
    class YaCalificada : CalificacionError()

    /** La estancia no es de quien intenta calificarla. */
    class SinPermiso : CalificacionError()

    /** El servidor respondió con un error que no es ninguno de los anteriores. */
    class Servidor : CalificacionError()
}