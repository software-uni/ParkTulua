package com.univalle.parqueaderoapp.ui.historial.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.historial.EstadoOperacion
import com.univalle.parqueaderoapp.data.historial.EstadoPagoHistorial
import com.univalle.parqueaderoapp.data.historial.OperacionHistorial
import com.univalle.parqueaderoapp.data.historial.PagoHistorial
import com.univalle.parqueaderoapp.ui.historial.components.TarjetaOperacion
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoCargando
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoError
import com.univalle.parqueaderoapp.ui.shared.estados.EstadoVacio
import com.univalle.parqueaderoapp.ui.theme.BodyS
import com.univalle.parqueaderoapp.ui.theme.ButtonText

@Composable
fun HistorialScreen(
    estado: HistorialUiState,
    onVolver: () -> Unit,
    onVerRecibo: (pagoId: String) -> Unit,
    onCargarMas: () -> Unit,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .systemBarsPadding()
    ) {
        Encabezado(onVolver = onVolver)
        when {
            estado.cargandoInicial -> EstadoCargando()
            estado.error != null && estado.operaciones.isEmpty() ->
                EstadoError(onReintentar = onReintentar, descripcion = estado.error.descripcion)
            estado.operaciones.isEmpty() ->
                EstadoVacio(
                    titulo = R.string.historial_vacio_titulo,
                    descripcion = R.string.historial_vacio_descripcion
                )
            else -> ListaOperaciones(estado, onVerRecibo, onCargarMas, onReintentar)
        }
    }
}

@Composable
private fun Encabezado(onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Neutro0, RoundedCornerShape(12.dp))
                .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
                .clickable(onClick = onVolver),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.historial_volver),
                tint = Neutro900
            )
        }
        Column {
            Text(text = stringResource(R.string.historial_titulo), style = ButtonText.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Neutro900)
            Text(text = stringResource(R.string.historial_subtitulo), style = BodyS.copy(fontSize = 13.sp), color = Neutro600)
        }
    }
}

@Composable
private fun ListaOperaciones(
    estado: HistorialUiState,
    onVerRecibo: (pagoId: String) -> Unit,
    onCargarMas: () -> Unit,
    onReintentar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = estado.operaciones, key = { it.id }) { operacion ->
            TarjetaOperacion(operacion = operacion, onVerRecibo = onVerRecibo)
        }
        item {
            when {
                estado.cargandoMas -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primario, modifier = Modifier.size(24.dp))
                }
                estado.errorAlCargarMas -> Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(R.string.historial_error_cargar_mas), style = BodyS, color = Neutro600, textAlign = TextAlign.Center)
                    Text(
                        text = stringResource(R.string.estado_reintentar),
                        style = ButtonText,
                        color = Primario,
                        modifier = Modifier.clickable(onClick = onReintentar).padding(12.dp)
                    )
                }
                estado.hayMas -> Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.historial_cargar_mas),
                        style = ButtonText,
                        color = Primario,
                        modifier = Modifier.clickable(onClick = onCargarMas).padding(12.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HistorialScreenPreview() {
    HistorialScreen(
        estado = HistorialUiState(
            cargandoInicial = false,
            hayMas = true,
            operaciones = listOf(
                OperacionHistorial("1", "Parqueadero Central", "2026-10-13T20:42:00+00:00", "Automóvil", "TUL482", 120,
                    EstadoOperacion.CONFIRMADA, PagoHistorial("p1", "PT-000412", EstadoPagoHistorial.APROBADO, 5950)),
                OperacionHistorial("2", "Parqueadero Plaza", "2026-10-10T15:10:00+00:00", "Moto", "ABC12D", null,
                    EstadoOperacion.CANCELADA, null)
            )
        ),
        onVolver = {}, onVerRecibo = {}, onCargarMas = {}, onReintentar = {}
    )
}