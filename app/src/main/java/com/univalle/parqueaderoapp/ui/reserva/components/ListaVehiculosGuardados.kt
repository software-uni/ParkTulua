package com.univalle.parqueaderoapp.ui.reserva.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Acento
import co.parktulua.core.designsystem.BordeSuave
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.PrimarioClaro
import com.univalle.parqueaderoapp.data.vehiculos.VehiculoEntity

@Composable
fun ListaVehiculosGuardados(
    vehiculos: List<VehiculoEntity>,
    vehiculoSeleccionadoId: String?,
    admite: (VehiculoEntity) -> Boolean,
    onSeleccionar: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        vehiculos.forEach { vehiculo ->
            val habilitado = admite(vehiculo)
            val seleccionado = vehiculo.id == vehiculoSeleccionadoId
            val forma = RoundedCornerShape(14.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (habilitado) 1f else 0.5f)
                    .clip(forma)
                    .background(if (seleccionado) PrimarioClaro else Color.White)
                    .border(
                        width = if (seleccionado) 1.5.dp else 1.dp,
                        color = if (seleccionado) Acento else BordeSuave,
                        shape = forma
                    )
                    .clickable(enabled = habilitado) { onSeleccionar(vehiculo.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = vehiculo.placa ?: "Sin placa",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (seleccionado) Acento else Neutro900
                    )
                    Text(
                        text = if (habilitado) vehiculo.tipo else "${vehiculo.tipo} · No admitido aquí",
                        fontSize = 12.sp,
                        color = Neutro600
                    )
                }
                if (seleccionado) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Seleccionado",
                        tint = Acento,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}