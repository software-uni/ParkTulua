// Ruta: app/src/main/java/com/univalle/parqueaderoapp/ui/reserva/llegada/QrCode.kt
package com.univalle.parqueaderoapp.ui.reserva.llegada

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.roundToInt

/** Matriz del QR sin margen (el margen blanco lo da la tarjeta). Se genera en el teléfono. */
internal fun matrizQr(contenido: String): BitMatrix {
    val pistas = mapOf<EncodeHintType, Any>(
        EncodeHintType.MARGIN to 0,
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.CHARACTER_SET to "UTF-8",
    )
    return QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 0, 0, pistas)
}

/**
 * Los marcadores de esquina (arriba-izquierda, arriba-derecha, abajo-izquierda) miden 7x7 módulos;
 * el cuadro central de 3x3 va en color de marca, como en el diseño.
 */
internal fun esCentroDeMarcador(x: Int, y: Int, n: Int): Boolean {
    fun centro(v: Int, inicio: Int) = v in (inicio + 2)..(inicio + 4)
    return (centro(x, 0) && centro(y, 0)) ||
            (centro(x, n - 7) && centro(y, 0)) ||
            (centro(x, 0) && centro(y, n - 7))
}

@Composable
fun QrCode(
    contenido: String,
    modifier: Modifier = Modifier,
    colorModulos: Color = Neutro900,
    colorMarcadores: Color = Primario,
) {
    val matriz = remember(contenido) { matrizQr(contenido) }
    Canvas(modifier = modifier.semantics { contentDescription = "Código QR de entrada" }) {
        val n = matriz.width
        val celda = size.minDimension / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                if (!matriz.get(x, y)) continue
                // Bordes redondeados a píxel entero: módulos vecinos se tocan sin huecos ni solapes.
                val izquierda = (x * celda).roundToInt().toFloat()
                val arriba = (y * celda).roundToInt().toFloat()
                val derecha = ((x + 1) * celda).roundToInt().toFloat()
                val abajo = ((y + 1) * celda).roundToInt().toFloat()
                drawRect(
                    color = if (esCentroDeMarcador(x, y, n)) colorMarcadores else colorModulos,
                    topLeft = Offset(izquierda, arriba),
                    size = Size(derecha - izquierda, abajo - arriba),
                )
            }
        }
    }
}