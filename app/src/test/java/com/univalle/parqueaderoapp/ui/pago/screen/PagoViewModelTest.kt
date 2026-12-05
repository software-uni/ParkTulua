package com.univalle.parqueaderoapp.ui.pago.screen

import com.univalle.parqueaderoapp.data.pagos.ErrorServidorPagoException
import com.univalle.parqueaderoapp.data.pagos.FakePagoRepository
import com.univalle.parqueaderoapp.data.pagos.ReservaNoDisponibleException
import com.univalle.parqueaderoapp.data.pagos.ResultadoPago
import com.univalle.parqueaderoapp.data.pagos.SesionNoDisponibleException
import com.univalle.parqueaderoapp.data.pagos.SinConexionPagoException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PagoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repo: FakePagoRepository
    private lateinit var vm: PagoViewModel

    @Before
    fun preparar() {
        repo = FakePagoRepository()
        vm = PagoViewModel(repo)
    }

    // --- Preparar el pago ---

    @Test
    fun `iniciar con exito deja la intencion lista para cobrar`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        val estado = vm.estado.value
        assertTrue(estado is PagoUiState.ListoParaCobrar)
        assertEquals("pi_test", (estado as PagoUiState.ListoParaCobrar).intencion.referencia)
        assertEquals("reserva-1", repo.ultimaReservaId)
    }

    @Test
    fun `iniciar muestra estado preparando antes de responder`() = runTest {
        vm.iniciar("reserva-1")
        assertEquals(PagoUiState.Preparando, vm.estado.value)
    }

    @Test
    fun `iniciar dos veces seguidas solo crea una intencion`() = runTest {
        vm.iniciar("reserva-1")
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(1, repo.llamadasCrearIntencion)
    }

    @Test
    fun `iniciar se ignora mientras la hoja de pago esta abierta`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()

        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(1, repo.llamadasCrearIntencion)
        assertEquals(PagoUiState.HojaAbierta, vm.estado.value)
    }

    @Test
    fun `iniciar se ignora cuando la reserva ya esta confirmada`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        repo.estadosReserva.add(Result.success("confirmada"))
        vm.alResultado(ResultadoPago.Aprobado)
        advanceUntilIdle()
        assertEquals(PagoUiState.Confirmado, vm.estado.value)

        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(1, repo.llamadasCrearIntencion)
        assertEquals(PagoUiState.Confirmado, vm.estado.value)
    }

    @Test
    fun `reintentar sin haber iniciado no hace nada`() = runTest {
        vm.reintentar()
        advanceUntilIdle()

        assertEquals(0, repo.llamadasCrearIntencion)
        assertEquals(PagoUiState.Inactivo, vm.estado.value)
    }

    // --- Clasificacion de errores al preparar ---

    @Test
    fun `sin conexion se clasifica como SIN_CONEXION`() = runTest {
        repo.resultadoIntencion = Result.failure(SinConexionPagoException(java.io.IOException()))
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(PagoUiState.Error(ErrorPago.SIN_CONEXION), vm.estado.value)
    }

    @Test
    fun `sin sesion se clasifica como SESION`() = runTest {
        repo.resultadoIntencion = Result.failure(SesionNoDisponibleException())
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(PagoUiState.Error(ErrorPago.SESION), vm.estado.value)
    }

    @Test
    fun `reserva no disponible se clasifica como RESERVA_NO_DISPONIBLE`() = runTest {
        repo.resultadoIntencion = Result.failure(ReservaNoDisponibleException("vencida"))
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(PagoUiState.Error(ErrorPago.RESERVA_NO_DISPONIBLE), vm.estado.value)
    }

    @Test
    fun `error del servidor se clasifica como GENERICO y no como sin conexion`() = runTest {
        repo.resultadoIntencion = Result.failure(ErrorServidorPagoException(500, "fallo"))
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        assertEquals(PagoUiState.Error(ErrorPago.GENERICO), vm.estado.value)
    }

    @Test
    fun `reintentar tras un error vuelve a pedir la intencion`() = runTest {
        repo.resultadoIntencion = Result.failure(ErrorServidorPagoException(500, "fallo"))
        vm.iniciar("reserva-1")
        advanceUntilIdle()

        repo.resultadoIntencion = Result.success(FakePagoRepository.intencionDePrueba())
        vm.reintentar()
        advanceUntilIdle()

        assertEquals(2, repo.llamadasCrearIntencion)
        assertTrue(vm.estado.value is PagoUiState.ListoParaCobrar)
    }

    // --- Resultado de la hoja de pago ---

    @Test
    fun `cancelar la hoja deja el estado Cancelado sin consultar la reserva`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()

        vm.alResultado(ResultadoPago.Cancelado)
        advanceUntilIdle()

        assertEquals(PagoUiState.Cancelado, vm.estado.value)
        assertEquals(0, repo.llamadasEstadoReserva)
    }

    @Test
    fun `reintentar tras cancelar vuelve a pedir la intencion de la misma reserva`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        vm.alResultado(ResultadoPago.Cancelado)

        vm.reintentar()
        advanceUntilIdle()

        assertEquals(2, repo.llamadasCrearIntencion)
        assertEquals("reserva-1", repo.ultimaReservaId)
    }

    @Test
    fun `pago fallido deja el estado Rechazado`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()

        vm.alResultado(ResultadoPago.Fallido())
        advanceUntilIdle()

        assertEquals(PagoUiState.Rechazado, vm.estado.value)
        assertEquals(0, repo.llamadasEstadoReserva)
    }

    // --- Confirmacion por el webhook ---

    @Test
    fun `pago aprobado espera hasta que la reserva este confirmada`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        repo.estadosReserva.addAll(
            listOf(Result.success("pendiente"), Result.success("pendiente"), Result.success("confirmada"))
        )

        vm.alResultado(ResultadoPago.Aprobado)
        assertEquals(PagoUiState.Confirmando, vm.estado.value)
        advanceUntilIdle()

        assertEquals(PagoUiState.Confirmado, vm.estado.value)
        assertEquals(3, repo.llamadasEstadoReserva)
    }

    @Test
    fun `un fallo transitorio al consultar no corta la espera`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        repo.estadosReserva.addAll(
            listOf(
                Result.failure(SinConexionPagoException(java.io.IOException())),
                Result.success("confirmada"),
            )
        )

        vm.alResultado(ResultadoPago.Aprobado)
        advanceUntilIdle()

        assertEquals(PagoUiState.Confirmado, vm.estado.value)
    }

    @Test
    fun `si la confirmacion nunca llega termina en ConfirmacionDemorada y no en error`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        // El repositorio falso devuelve "pendiente" indefinidamente.

        vm.alResultado(ResultadoPago.Aprobado)
        advanceUntilIdle()

        assertEquals(PagoUiState.ConfirmacionDemorada, vm.estado.value)
        assertEquals(12, repo.llamadasEstadoReserva) // debe coincidir con INTENTOS_CONFIRMACION
    }

    @Test
    fun `se puede volver a verificar desde ConfirmacionDemorada`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        vm.alResultado(ResultadoPago.Aprobado)
        advanceUntilIdle()
        assertEquals(PagoUiState.ConfirmacionDemorada, vm.estado.value)

        repo.estadosReserva.add(Result.success("confirmada"))
        vm.verificarConfirmacion()
        advanceUntilIdle()

        assertEquals(PagoUiState.Confirmado, vm.estado.value)
    }

    @Test
    fun `pago aprobado sobre una reserva vencida termina en RESERVA_NO_DISPONIBLE`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        repo.estadosReserva.add(Result.success("vencida"))

        vm.alResultado(ResultadoPago.Aprobado)
        advanceUntilIdle()

        assertEquals(PagoUiState.Error(ErrorPago.RESERVA_NO_DISPONIBLE), vm.estado.value)
    }

    @Test
    fun `verificarConfirmacion no se duplica si ya esta confirmando`() = runTest {
        vm.iniciar("reserva-1")
        advanceUntilIdle()
        vm.hojaAbierta()
        vm.alResultado(ResultadoPago.Aprobado)

        vm.verificarConfirmacion()
        advanceUntilIdle()

        assertEquals(12, repo.llamadasEstadoReserva)
    }
}