package com.univalle.parqueaderoapp.domain.usecase

import com.univalle.parqueaderoapp.core.util.GeoUtils
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.FiltroMapa
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.ParqueaderoMapa
import java.text.Collator
import java.util.Locale
import kotlin.math.roundToInt

class CalcularParqueaderosCercanosUseCase  {

    private val ordenAlfabetico: Collator = Collator.getInstance(Locale.forLanguageTag("es-CO"))

    operator fun invoke(
        parqueaderos: List<ParqueaderoMapa>,
        origen: Coordenada?,
        filtro: FiltroMapa
    ): List<ParqueaderoCercano> {
        val orden: Comparator<ParqueaderoCercano> =
            if (origen == null) Comparator { a, b ->
                ordenAlfabetico.compare(a.parqueadero.nombre, b.parqueadero.nombre)
            } else compareBy { it.distanciaMetros }

        return parqueaderos.asSequence()
            .map { parqueadero ->
                val distancia = origen?.let {
                    GeoUtils.calcularDistanciaMetros(
                        origen = it,
                        latitudDestino = parqueadero.latitud,
                        longitudDestino = parqueadero.longitud
                    )
                }
                parqueadero to distancia
            }
            .filter { (_, distancia) -> distancia == null || distancia <= filtro.radioMetros }
            .map { (parqueadero, distancia) ->
                val tiposVisibles = parqueadero.tipos.filter { tipo ->
                    filtro.tipoCodigo == null || tipo.tipoCodigo == filtro.tipoCodigo
                }
                ParqueaderoCercano(parqueadero, distancia?.roundToInt(), tiposVisibles)
            }
            .filter { cercano ->
                cercano.tiposVisibles.isNotEmpty() &&
                    (!filtro.soloDisponibles || cercano.tiposVisibles.any { it.libres > 0 })
            }
            .sortedWith(orden)
            .take(filtro.maxResultados)
            .toList()
    }
}