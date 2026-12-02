package com.univalle.parqueaderoapp.ui.ofertas.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.AcentoClaro
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.DisponibleFondo
import co.parktulua.core.designsystem.DisponibleTexto
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.LlenoFondo
import co.parktulua.core.designsystem.LlenoTexto
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PocaFondo
import co.parktulua.core.designsystem.PocaTexto
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.data.reserva.ReservaActiva
import com.univalle.parqueaderoapp.ui.componet.botones.botones.BotonPrincipal

// Texto sobre AcentoClaro del Figma; pendiente de oficializar en Color.kt.
private val TextoAcentoOscuro = Color(0xFF0E5F6E)

/**
 * Ofertas y reservas en modo invitado (F-21 · UNI-119).
 * Ninguna oferta se puede aplicar sin cuenta (RN-02): se explica el motivo y se invita a registrarse.
 * La reserva activa sigue visible: nada del flujo básico exige cuenta (RN-01).
 * Las ofertas reales se integran en UNI-121, cuando exista la definición de OFERTA.
 */
@Composable
fun InvitadoOfertasReservasScreen(
    estado: InvitadoOfertasReservasUiState,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    onCrearCuenta: () -> Unit,
    onSeguirComoInvitado: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoApp)
            .statusBarsPadding()
    ) {
        Encabezado(onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NotaOfertas()
            Text(
                text = stringResource(R.string.invitado_tu_reserva),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900,
                modifier = Modifier.padding(top = 8.dp)
            )
            when {
                estado.cargando -> CargandoReserva()
                estado.error -> ErrorReserva(onReintentar = onReintentar)
                estado.reserva == null -> SinReserva()
                else -> TarjetaReserva(reserva = estado.reserva)
            }
        }

        BarraInferior(onCrearCuenta = onCrearCuenta, onSeguirComoInvitado = onSeguirComoInvitado)
    }
}

@Composable
private fun Encabezado(onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onVolver,
            shape = RoundedCornerShape(14.dp),
            color = Neutro0,
            border = BorderStroke(1.dp, BordeSuave),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.invitado_volver),
                    tint = Neutro900,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column {
            Text(
                text = stringResource(R.string.invitado_titulo),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Neutro900
            )
            Text(
                text = stringResource(R.string.invitado_modo),
                fontSize = 12.sp,
                color = Neutro600
            )
        }
    }
}

@Composable
private fun NotaOfertas() {
    Surface(shape = RoundedCornerShape(16.dp), color = PocaFondo, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.invitado_nota_ofertas),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = PocaTexto,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun TarjetaBase(contenido: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Neutro0,
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            contenido()
        }
    }
}

@Composable
private fun TarjetaReserva(reserva: ReservaActiva) {
    TarjetaBase {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(14.dp), color = PrimarioClaro, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "P", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Primario)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reserva.parqueaderoNombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutro900
                )
                val vehiculo = listOfNotNull(reserva.tipoVehiculo, reserva.placa).joinToString(" · ")
                if (vehiculo.isNotEmpty()) {
                    Text(text = vehiculo, fontSize = 12.sp, color = Neutro600)
                }
            }
            EtiquetaEstado(confirmada = reserva.confirmada)
        }
        if (reserva.codigoIngreso != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.invitado_codigo_ingreso),
                    fontSize = 12.sp,
                    color = Neutro600
                )
                Text(
                    text = reserva.codigoIngreso,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                    color = Neutro900
                )
            }
        }
        Surface(shape = RoundedCornerShape(14.dp), color = AcentoClaro, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.invitado_reserva_nota),
                fontSize = 13.sp,
                color = TextoAcentoOscuro,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun EtiquetaEstado(confirmada: Boolean) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (confirmada) DisponibleFondo else PocaFondo
    ) {
        Text(
            text = stringResource(
                if (confirmada) R.string.invitado_reserva_confirmada else R.string.invitado_reserva_pendiente
            ),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (confirmada) DisponibleTexto else PocaTexto,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun CargandoReserva() {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Primario)
    }
}

@Composable
private fun SinReserva() {
    TarjetaBase {
        Text(
            text = stringResource(R.string.invitado_reserva_vacia_titulo),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Neutro900
        )
        Text(
            text = stringResource(R.string.invitado_reserva_vacia_detalle),
            fontSize = 13.sp,
            color = Neutro600
        )
    }
}

@Composable
private fun ErrorReserva(onReintentar: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = LlenoFondo, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.invitado_reserva_error),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LlenoTexto
            )
            TextButton(onClick = onReintentar) {
                Text(
                    text = stringResource(R.string.invitado_reintentar),
                    fontWeight = FontWeight.SemiBold,
                    color = Acento
                )
            }
        }
    }
}

@Composable
private fun BarraInferior(onCrearCuenta: () -> Unit, onSeguirComoInvitado: () -> Unit) {
    Surface(color = Neutro0, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BotonPrincipal(
                texto = stringResource(R.string.invitado_crear_cuenta_gratis),
                onClick = onCrearCuenta
            )
            TextButton(onClick = onSeguirComoInvitado) {
                Text(
                    text = stringResource(R.string.invitado_seguir),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Neutro600
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun InvitadoConReservaPreview() {
    InvitadoOfertasReservasScreen(
        estado = InvitadoOfertasReservasUiState(
            cargando = false,
            reserva = ReservaActiva(
                id = "1",
                parqueaderoNombre = "Parqueadero Central",
                tipoVehiculo = "Automóvil",
                placa = "TUL 482",
                confirmada = true
            )
        ),
        onVolver = {}, onReintentar = {}, onCrearCuenta = {}, onSeguirComoInvitado = {}
    )
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun InvitadoSinReservaPreview() {
    InvitadoOfertasReservasScreen(
        estado = InvitadoOfertasReservasUiState(cargando = false),
        onVolver = {}, onReintentar = {}, onCrearCuenta = {}, onSeguirComoInvitado = {}
    )
}
