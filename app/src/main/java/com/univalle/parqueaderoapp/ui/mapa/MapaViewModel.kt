package com.univalle.parqueaderoapp.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.parqueaderoapp.data.parqueaderos.ParqueaderoRepository
import com.univalle.parqueaderoapp.domain.model.FiltroMapa
import com.univalle.parqueaderoapp.domain.model.ParqueaderoMapa
import com.univalle.parqueaderoapp.domain.model.PermisoUbicacion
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

    /** La pantalla lo llama al iniciar y en cada reanudación, con lo que dice el sistema. */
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

    /** La pantalla confirma que va a lanzar el diálogo del sistema. */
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

    /** Acción del banner "Activar" y del botón de mi ubicación sin coordenadas. */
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
                    _uiState.update { it.copy(cargandoParqueaderos = false, tiposFiltro = tipos) }
                    recalcularCercanos()
                }
                .onFailure {
                    _uiState.update {
                        it.copy(cargandoParqueaderos = false, errorParqueaderos = true)
                    }
                }
        }
    }

    fun alternarTipo(codigo: String) {
        _uiState.update {
            it.copy(tipoSeleccionado = if (it.tipoSeleccionado == codigo) null else codigo)
        }
        recalcularCercanos()
    }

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

    private fun recalcularCercanos() {
        val estado = _uiState.value
        val base = FiltroMapa(tipoCodigo = estado.tipoSeleccionado)
        val filtro = if (estado.verTodos) base.copy(radioMetros = Int.MAX_VALUE) else base
        val cercanos = calcularCercanos(todosLosParqueaderos, estado.ubicacion, filtro)
        val seleccionActual = estado.seleccionado?.let { sel ->
            cercanos.firstOrNull { it.parqueadero.id == sel.parqueadero.id }
        }
        _uiState.update { it.copy(parqueaderos = cercanos, seleccionado = seleccionActual) }
    }
}