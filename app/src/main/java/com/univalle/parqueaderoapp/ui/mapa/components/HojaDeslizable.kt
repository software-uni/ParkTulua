package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro300
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val ALTO_ASA = 32.dp
private const val VELOCIDAD_MINIMA = 800f   // px/s para interpretar el gesto como "lanzar"

@Stable
private class EstadoHoja(private val scope: CoroutineScope) {
    /** 1 = expandida, 0 = colapsada (solo asa) o cerrada si existe onCerrar. */
    var fraccion by mutableFloatStateOf(1f)
        private set

    var altoCompleto: Int = 0
    var altoBase: Float = 0f
    var onCerrar: (() -> Unit)? = null
    private var trabajo: Job? = null

    private val rango: Float get() = (altoCompleto - altoBase).coerceAtLeast(1f)

    fun arrastrar(delta: Float) {
        trabajo?.cancel()
        fraccion = (fraccion - delta / rango).coerceIn(0f, 1f)
    }

    fun soltar(velocidad: Float) {
        val destino = when {
            velocidad > VELOCIDAD_MINIMA -> 0f
            velocidad < -VELOCIDAD_MINIMA -> 1f
            fraccion < 0.5f -> 0f
            else -> 1f
        }
        animarA(destino) {
            if (destino == 0f) onCerrar?.invoke()
        }
    }

    fun alternar() {
        if (onCerrar != null) {
            animarA(0f) { onCerrar?.invoke() }
        } else {
            animarA(if (fraccion > 0.5f) 0f else 1f)
        }
    }

    private fun animarA(destino: Float, alTerminar: (() -> Unit)? = null) {
        trabajo?.cancel()
        trabajo = scope.launch {
            animate(initialValue = fraccion, targetValue = destino) { valor, _ -> fraccion = valor }
            alTerminar?.invoke()
        }
    }
}

@Composable
fun HojaDeslizable(
    modifier: Modifier = Modifier,
    forma: Shape = RoundedCornerShape(topStart = Radios.R28.dp, topEnd = Radios.R28.dp),
    onCerrar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val estado = remember { EstadoHoja(scope) }
    val onCerrarActualizado by rememberUpdatedState(onCerrar)
    val altoAsaPx = with(LocalDensity.current) { ALTO_ASA.toPx() }

    estado.onCerrar = onCerrarActualizado

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .clipToBounds()
            .layout { medible, restricciones ->
                val colocable = medible.measure(restricciones.copy(minHeight = 0))
                estado.altoCompleto = colocable.height
                val base = if (onCerrarActualizado != null) {
                    0f
                } else {
                    altoAsaPx.coerceAtMost(colocable.height.toFloat())
                }
                estado.altoBase = base
                val alto = (base + (colocable.height - base) * estado.fraccion).roundToInt()
                layout(colocable.width, alto) { colocable.placeRelative(0, 0) }
            }
    ) {
        Column {
            AsaDeslizable(estado)
            contenido()
        }
    }
}

@Composable
private fun AsaDeslizable(estado: EstadoHoja) {
    val etiqueta = stringResource(R.string.hoja_alternar)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ALTO_ASA)
            .draggable(
                state = rememberDraggableState { estado.arrastrar(it) },
                orientation = Orientation.Vertical,
                onDragStopped = { estado.soltar(it) }
            )
            .clickable(onClickLabel = etiqueta, onClick = estado::alternar),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(width = 40.dp, height = 4.dp)
                .background(Neutro300, RoundedCornerShape(2.dp))
        )
    }
}