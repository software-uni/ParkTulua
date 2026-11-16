package com.univalle.parqueaderoapp.ui.mapa.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.parktulua.core.designsystem.Espaciado
import co.parktulua.core.designsystem.Neutro0
import co.parktulua.core.designsystem.Neutro600
import co.parktulua.core.designsystem.Neutro900
import co.parktulua.core.designsystem.Primario
import co.parktulua.core.designsystem.PrimarioClaro
import co.parktulua.core.designsystem.Radios
import co.parktulua.core.designsystem.SombraSuave
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.ui.theme.ParqueaderoAppTheme
import com.univalle.parqueaderoapp.ui.theme.TextoCampo
import com.univalle.parqueaderoapp.ui.theme.TextoEtiqueta

@Composable
fun BarraBusquedaMapa(
    consulta: String,
    filtrosActivos: Int,
    onConsultaChange: (String) -> Unit,
    onBuscar: () -> Unit,
    onLimpiar: () -> Unit,
    onFiltrosClick: () -> Unit,
    onFocoChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(Radios.R18.dp)
    val enfoque = remember { FocusRequester() }
    val teclado = LocalSoftwareKeyboardController.current
    val recursos = LocalContext.current.resources
    val descripcionFiltros = if (filtrosActivos > 0) {
        recursos.getQuantityString(R.plurals.busqueda_filtros_activos, filtrosActivos, filtrosActivos)
    } else {
        stringResource(R.string.busqueda_filtros)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(8.dp, forma, ambientColor = SombraSuave, spotColor = SombraSuave)
            .background(Neutro0, forma)
            .clip(forma)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                enfoque.requestFocus()
                teclado?.show()
            }
            .padding(start = Espaciado.E16.dp, end = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painterResource(R.drawable.ic_buscar), contentDescription = null,
            tint = Neutro600, modifier = Modifier.size(20.dp)
        )
        Box(Modifier.weight(1f)) {
            BasicTextField(
                value = consulta,
                onValueChange = onConsultaChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(enfoque)
                    .onFocusChanged { onFocoChange(it.isFocused) },
                singleLine = true,
                textStyle = TextoCampo.copy(color = Neutro900),
                cursorBrush = SolidColor(Primario),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
                decorationBox = { campo ->
                    if (consulta.isEmpty()) {
                        Text(
                            stringResource(R.string.mapa_buscar),
                            style = TextoCampo, color = Neutro600,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    campo()
                }
            )
        }
        if (consulta.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onLimpiar),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(R.string.busqueda_limpiar),
                    tint = Neutro600, modifier = Modifier.size(18.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onFiltrosClick)
                .semantics { contentDescription = descripcionFiltros },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(34.dp).background(PrimarioClaro, RoundedCornerShape(Radios.R12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_filtros), contentDescription = null,
                    tint = Color.Unspecified, modifier = Modifier.size(18.dp)
                )
            }
            if (filtrosActivos > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                        .size(16.dp)
                        .background(Primario, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        filtrosActivos.toString(),
                        style = TextoEtiqueta.copy(fontSize = 10.sp), color = Neutro0
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BarraBusquedaMapaPreview() {
    ParqueaderoAppTheme {
        BarraBusquedaMapa(
            consulta = "cra 24",
            filtrosActivos = 2,
            onConsultaChange = {},
            onBuscar = {},
            onLimpiar = {},
            onFiltrosClick = {},
            onFocoChange = {}
        )
    }
}