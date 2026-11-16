package com.univalle.parqueaderoapp.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.parqueaderos.ParqueaderoRepository
import com.univalle.parqueaderoapp.domain.model.FiltroMapa
import com.univalle.parqueaderoapp.domain.model.OrdenParqueaderos
import com.univalle.parqueaderoapp.domain.model.ParqueaderoMapa
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion
//import com.univalle.parqueaderoapp.domain.repository.ParqueaderoRepository
import com.univalle.parqueaderoapp.domain.repository.PreferenciasUbicacionRepository
import com.univalle.parqueaderoapp.domain.repository.UbicacionRepository
import com.univalle.parqueaderoapp.domain.usecase.CalcularParqueaderosCercanosUseCase
import com.univalle.parqueaderoapp.ui.mapa.DialogoUbicacion
import com.univalle.parqueaderoapp.ui.mapa.MapaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor

private const val LONGITUD_MAXIMA_CONSULTA = 60

class MapaViewModel(
    private val ubicacionRepository: UbicacionRepository,
    private val parqueaderoRepository: ParqueaderoRepository,
    private val calcularCercanos: CalcularParqueaderosCercanosUseCase,
    private val preferencias: PreferenciasUbicacionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MapaUiState(contextoMostrado = preferencias.contextoMostrado())
    )
    val uiState: StateFlow<MapaUiState> = _uiState.asStateFlow()

    private var todosLosParqueaderos: List<ParqueaderoMapa> = emptyList()

    init {
        cargarParqueaderos()
    }

    // ---------- Permiso y ubicación ----------

    fun onPermisoEvaluado(concedido: Boolean, puedeVolverAPedir: Boolean) {
        clasificarPermiso(concedido, puedeVolverAPedir)
    }

    fun onPermisoResultado(concedido: Boolean, puedeVolverAPedir: Boolean) {
        when (clasificarPermiso(concedido, puedeVolverAPedir)) {
            PermisoUbicacion.BLOQUEADO -> _uiState.update {
                it.copy(dialogo = DialogoUbicacion.PERMISO_BLOQUEADO, ubicacionOmitida = true)
            }
            PermisoUbicacion.DENEGADO -> _uiState.update { it.copy(ubicacionOmitida = true) }
            else -> Unit
        }
    }

    private fun clasificarPermiso(concedido: Boolean, puedeVolverAPedir: Boolean): PermisoUbicacion {
        val permiso = when {
            concedido -> PermisoUbicacion.CONCEDIDO
            !preferencias.permisoSolicitado() -> PermisoUbicacion.PENDIENTE
            puedeVolverAPedir -> PermisoUbicacion.DENEGADO
            else -> PermisoUbicacion.BLOQUEADO
        }
        _uiState.update { it.copy(permiso = permiso, permisoEvaluado = true) }
        if (permiso == PermisoUbicacion.CONCEDIDO) refrescarUbicacion()
        return permiso
    }

    fun onUsarUbicacionClick() {
        preferencias.marcarContextoMostrado()
        _uiState.update { it.copy(contextoMostrado = true, solicitarPermiso = true) }
    }

    fun onSolicitudConsumida() {
        preferencias.marcarPermisoSolicitado()
        _uiState.update { it.copy(solicitarPermiso = false) }
    }

    fun onOmitirClick() {
        preferencias.marcarContextoMostrado()
        _uiState.update {
            it.copy(contextoMostrado = true, ubicacionOmitida = true, dialogo = null)
        }
    }

    fun onCerrarDialogo() {
        _uiState.update { it.copy(dialogo = null, ubicacionOmitida = true) }
    }

    fun onActivarClick() {
        when (_uiState.value.permiso) {
            PermisoUbicacion.BLOQUEADO ->
                _uiState.update { it.copy(dialogo = DialogoUbicacion.PERMISO_BLOQUEADO) }
            PermisoUbicacion.CONCEDIDO -> refrescarUbicacion(forzarDialogo = true)
            else -> _uiState.update { it.copy(solicitarPermiso = true) }
        }
    }

    fun refrescarUbicacion(forzarDialogo: Boolean = false) {
        val gps = ubicacionRepository.gpsActivo()
        _uiState.update { it.copy(gpsActivo = gps) }
        if (_uiState.value.permiso != PermisoUbicacion.CONCEDIDO) return

        if (!gps) {
            _uiState.update { estado ->
                if (forzarDialogo || !estado.ubicacionOmitida) {
                    estado.copy(dialogo = DialogoUbicacion.GPS_APAGADO)
                } else estado
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargandoUbicacion = true, dialogo = null) }
            val coordenada = ubicacionRepository.obtenerUbicacionActual().getOrNull()
            _uiState.update {
                it.copy(
                    cargandoUbicacion = false,
                    ubicacion = coordenada ?: it.ubicacion,
                    ubicacionOmitida = if (coordenada != null) false else it.ubicacionOmitida
                )
            }
            recalcularCercanos()
        }
    }

    // ---------- Parqueaderos ----------

    fun cargarParqueaderos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoParqueaderos = true, errorParqueaderos = false) }
            parqueaderoRepository.obtenerParqueaderos()
                .onSuccess { lista ->
                    todosLosParqueaderos = lista
                    val tipos = lista.flatMap { it.tipos }
                        .associate { it.tipoCodigo to it.tipoNombre }
                        .entries.sortedBy { it.value }
                        .associate { it.key to it.value }
                    _uiState.update {
                        it.copy(
                            cargandoParqueaderos = false,
                            tiposFiltro = tipos,
                            rangoTarifas = calcularRangoTarifas(lista)
                        )
                    }
                    recalcularCercanos()
                }
                .onFailure {
                    _uiState.update {
                        it.copy(cargandoParqueaderos = false, errorParqueaderos = true)
                    }
                }
        }
    }

    // ---------- Búsqueda y filtros ----------

    fun onConsultaChange(texto: String) =
        actualizarFiltro { it.copy(consulta = texto.take(LONGITUD_MAXIMA_CONSULTA)) }

    fun limpiarBusqueda() = actualizarFiltro { it.copy(consulta = "") }

    fun alternarTipo(codigo: String) = actualizarFiltro {
        it.copy(tipoCodigo = if (it.tipoCodigo == codigo) null else codigo)
    }

    fun onOrdenChange(orden: OrdenParqueaderos) = actualizarFiltro { it.copy(orden = orden) }

    fun onPrecioMaximoChange(precio: Double?) = actualizarFiltro { it.copy(precioMaximo = precio) }

    fun onSoloDisponiblesChange(valor: Boolean) = actualizarFiltro { it.copy(soloDisponibles = valor) }

    fun onSoloConServiciosChange(valor: Boolean) = actualizarFiltro { it.copy(soloConServicios = valor) }

    /** Restablece solo los filtros del panel (orden, precio, cupo y servicios). */
    fun restablecerFiltrosAvanzados() = actualizarFiltro {
        it.copy(
            soloDisponibles = true,
            precioMaximo = null,
            soloConServicios = false,
            orden = OrdenParqueaderos.CERCANIA
        )
    }

    /** Quita el tipo de vehículo y los filtros del panel; conserva el texto buscado. */
    fun limpiarFiltros() = actualizarFiltro { FiltroMapa(consulta = it.consulta) }

    fun onVerTodosClick() {
        _uiState.update { it.copy(verTodos = true) }
        recalcularCercanos()
    }

    fun seleccionar(parqueaderoId: String) {
        _uiState.update { estado ->
            estado.copy(
                seleccionado = estado.parqueaderos.firstOrNull { it.parqueadero.id == parqueaderoId }
            )
        }
    }

    fun limpiarSeleccion() {
        _uiState.update { it.copy(seleccionado = null) }
    }

    private fun actualizarFiltro(transformar: (FiltroMapa) -> FiltroMapa) {
        _uiState.update { it.copy(filtro = transformar(it.filtro)) }
        recalcularCercanos()
    }

    private fun recalcularCercanos() {
        val estado = _uiState.value
        val filtro = if (estado.verTodos) estado.filtro.copy(radioMetros = Int.MAX_VALUE) else estado.filtro
        val cercanos = calcularCercanos(todosLosParqueaderos, estado.ubicacion, filtro)
        val seleccionActual = estado.seleccionado?.let { sel ->
            cercanos.firstOrNull { it.parqueadero.id == sel.parqueadero.id }
        }
        _uiState.update { it.copy(parqueaderos = cercanos, seleccionado = seleccionActual) }
    }

    private fun calcularRangoTarifas(lista: List<ParqueaderoMapa>): ClosedFloatingPointRange<Double>? {
        val tarifas = lista.flatMap { it.tipos }.mapNotNull { it.tarifaHora }
        val minimo = tarifas.minOrNull() ?: return null
        val maximo = tarifas.maxOrNull() ?: return null
        val paso = FiltroMapa.PASO_TARIFA
        return (floor(minimo / paso) * paso)..(ceil(maximo / paso) * paso)
    }
}