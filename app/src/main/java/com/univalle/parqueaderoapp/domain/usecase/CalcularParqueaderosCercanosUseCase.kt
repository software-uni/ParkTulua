package com.univalle.parqueaderoapp.domain.usecase

import com.univalle.parqueaderoapp.core.util.GeoUtils
import com.univalle.parqueaderoapp.core.util.TextoBusqueda
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.domain.model.FiltroMapa
import com.univalle.parqueaderoapp.domain.model.OrdenParqueaderos
import com.univalle.parqueaderoapp.domain.model.ParqueaderoCercano
import com.univalle.parqueaderoapp.domain.model.ParqueaderoMapa
import java.text.Collator
import java.util.Locale
import kotlin.math.roundToInt

class CalcularParqueaderosCercanosUseCase {

    private val alfabetico: Collator = Collator.getInstance(Locale.forLanguageTag("es-CO"))

    private class Candidato(val cercano: ParqueaderoCercano, val relevancia: Int)

    operator fun invoke(
        parqueaderos: List<ParqueaderoMapa>,
        origen: Coordenada?,
        filtro: FiltroMapa
    ): List<ParqueaderoCercano> {
        val consulta = TextoBusqueda.tokens(filtro.consulta)
        val buscando = consulta.isNotEmpty()

        return parqueaderos.asSequence()
            .mapNotNull { parqueadero ->
                val relevancia = TextoBusqueda.relevancia(consulta, parqueadero.nombre, parqueadero.direccion)
                    ?: return@mapNotNull null
                val distancia = origen?.let {
                    GeoUtils.calcularDistanciaMetros(
                        origen = it,
                        latitudDestino = parqueadero.latitud,
                        longitudDestino = parqueadero.longitud
                    )
                }
                // Al buscar por texto no se limita por radio: el parqueadero se encuentra aunque esté lejos.
                if (!buscando && distancia != null && distancia > filtro.radioMetros) return@mapNotNull null
                val tipos = parqueadero.tipos.filter {
                    filtro.tipoCodigo == null || it.tipoCodigo == filtro.tipoCodigo
                }
                Candidato(ParqueaderoCercano(parqueadero, distancia?.roundToInt(), tipos), relevancia)
            }
            .filter { cumpleFiltros(it.cercano, filtro, buscando) }
            .sortedWith(comparador(filtro.orden, origen != null))
            .take(filtro.maxResultados)
            .map { it.cercano }
            .toList()
    }

    private fun cumpleFiltros(cercano: ParqueaderoCercano, filtro: FiltroMapa, buscando: Boolean): Boolean {
        if (cercano.tiposVisibles.isEmpty()) return false
        // Al buscar por texto también se muestran los parqueaderos llenos (marcados "Sin cupos").
        if (filtro.soloDisponibles && !buscando && cercano.cuposLibres <= 0) return false
        if (filtro.soloConServicios && cercano.parqueadero.servicios.isEmpty()) return false
        val precioMaximo = filtro.precioMaximo
        if (precioMaximo != null) {
            val tarifa = cercano.tarifaDesde ?: return false
            if (tarifa > precioMaximo) return false
        }
        return true
    }

    private fun comparador(orden: OrdenParqueaderos, hayUbicacion: Boolean): Comparator<Candidato> {
        val efectivo =
            if (orden == OrdenParqueaderos.CERCANIA && !hayUbicacion) OrdenParqueaderos.ALFABETICO else orden
        val porDistancia: Comparator<Candidato> = compareBy(nullsLast<Int>()) { it.cercano.distanciaMetros }
        val porNombre: Comparator<Candidato> = Comparator { a, b ->
            alfabetico.compare(a.cercano.parqueadero.nombre, b.cercano.parqueadero.nombre)
        }
        val porCriterio: Comparator<Candidato> = when (efectivo) {
            OrdenParqueaderos.CERCANIA -> porDistancia
            OrdenParqueaderos.PRECIO -> compareBy<Candidato, Double?>(nullsLast()) { it.cercano.tarifaDesde }
            OrdenParqueaderos.CALIFICACION ->
                compareByDescending { it.cercano.parqueadero.calificacionPromedio ?: -1.0 }
            OrdenParqueaderos.ALFABETICO -> porNombre
        }
        return compareBy<Candidato> { it.relevancia }
            .then(porCriterio)
            .then(porDistancia)
            .then(porNombre)
    }
}