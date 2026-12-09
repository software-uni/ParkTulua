package com.univalle.parqueaderoapp.ui.navigation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.parktulua.core.designsystem.FondoApp
import co.parktulua.core.designsystem.Primario
import com.google.firebase.auth.FirebaseAuth
import com.univalle.parqueaderoapp.R
import com.univalle.parqueaderoapp.core.util.abrirNavegacion
import com.univalle.parqueaderoapp.data.reserva.ReservaActiva
import com.univalle.parqueaderoapp.domain.model.Coordenada
import com.univalle.parqueaderoapp.ui.auth.screen.AuthViewModel
import com.univalle.parqueaderoapp.ui.auth.screen.EstadoSesionInicial
import com.univalle.parqueaderoapp.ui.auth.screen.LoginScreen
import com.univalle.parqueaderoapp.ui.auth.screen.RegistroScreen
import com.univalle.parqueaderoapp.ui.auth.screen.VerificacionScreen
import com.univalle.parqueaderoapp.ui.calificacion.screen.CalificacionScreen
import com.univalle.parqueaderoapp.ui.calificacion.screen.CalificacionViewModel
import com.univalle.parqueaderoapp.ui.historial.screen.HistorialScreen
import com.univalle.parqueaderoapp.ui.historial.screen.HistorialViewModel
import com.univalle.parqueaderoapp.ui.mapa.DetalleParqueaderoScreen
import com.univalle.parqueaderoapp.ui.mapa.MapaScreen
import com.univalle.parqueaderoapp.ui.mapa.MapaViewModel
import com.univalle.parqueaderoapp.ui.ofertas.screen.CuentaReservasScreen
import com.univalle.parqueaderoapp.ui.ofertas.screen.CuentaReservasViewModel
import com.univalle.parqueaderoapp.ui.ofertas.screen.InvitadoOfertasReservasScreen
import com.univalle.parqueaderoapp.ui.ofertas.screen.InvitadoOfertasReservasViewModel
import com.univalle.parqueaderoapp.ui.pagos.PagoRoute
import com.univalle.parqueaderoapp.ui.pagos.PagoViewModel
import com.univalle.parqueaderoapp.ui.perfil.screen.EditarPerfilScreen
import com.univalle.parqueaderoapp.ui.perfil.screen.PerfilAccion
import com.univalle.parqueaderoapp.ui.perfil.screen.PerfilScreen
import com.univalle.parqueaderoapp.ui.perfil.screen.PerfilViewModel
import com.univalle.parqueaderoapp.ui.recibo.ReciboScreen
import com.univalle.parqueaderoapp.ui.recibo.ReciboViewModel
import com.univalle.parqueaderoapp.ui.recibo.compartirRecibo
import com.univalle.parqueaderoapp.ui.reserva.activa.ReservaActivaScreen
import com.univalle.parqueaderoapp.ui.reserva.activa.ReservaActivaViewModel
import com.univalle.parqueaderoapp.ui.reserva.llegada.LlegadaQrRoute
import com.univalle.parqueaderoapp.ui.reserva.llegada.LlegadaViewModel
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaScreen
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaViewModel
import com.univalle.parqueaderoapp.ui.shared.navegacion.BarraNavegacion
import com.univalle.parqueaderoapp.ui.vehiculo.screen.AgregarVehiculoScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.Instant
import java.time.OffsetDateTime

object AppScreens {
    const val LOGIN_SCREEN = "login_screen"
    const val REGISTRO_SCREEN = "registro_screen"
    const val VERIFICACION_SCREEN = "verificacion_screen"
    const val MAPA_SCREEN = "mapa_screen"
    const val RESERVAS_SCREEN = "reservas_screen"
    const val PERFIL_SCREEN = "perfil_screen"
    const val EDITAR_PERFIL_SCREEN = "editar_perfil_screen"
    const val AGREGAR_VEHICULO_SCREEN = "agregar_vehiculo_screen"

    const val CALIFICACION_SCREEN = "calificacion_screen"
    const val ARG_ESTANCIA_ID = "estanciaId"
    const val ARG_PARQUEADERO = "parqueadero"
    const val ARG_SERVICIO = "servicio"
    const val RESERVAR_SCREEN = "reservar_screen"
    const val CALIFICACION_RUTA =
        "$CALIFICACION_SCREEN/{$ARG_ESTANCIA_ID}?$ARG_PARQUEADERO={$ARG_PARQUEADERO}&$ARG_SERVICIO={$ARG_SERVICIO}"

    fun rutaCalificacion(estanciaId: String, parqueadero: String, servicio: String = ""): String =
        "$CALIFICACION_SCREEN/${Uri.encode(estanciaId)}" +
                "?$ARG_PARQUEADERO=${Uri.encode(parqueadero)}&$ARG_SERVICIO=${Uri.encode(servicio)}"

    const val DETALLE_PARQUEADERO_SCREEN = "detalle_parqueadero_screen"
    const val RESERVA_ACTIVA_SCREEN = "reserva_activa_screen"
    const val LLEGADA_QR_SCREEN = "llegada_qr_screen"
    const val ARG_RESERVA_ID = LlegadaViewModel.ARG_RESERVA_ID
    const val LLEGADA_QR_RUTA = "$LLEGADA_QR_SCREEN/{$ARG_RESERVA_ID}"

    fun rutaLlegadaQr(reservaId: String): String = "$LLEGADA_QR_SCREEN/${Uri.encode(reservaId)}"

    const val HISTORIAL_SCREEN = "historial_screen"
    const val ARG_PAGO_ID = "pagoId"
    const val RECIBO_RUTA = "recibo_screen/{$ARG_PAGO_ID}"

    fun rutaRecibo(pagoId: String): String = "recibo_screen/${Uri.encode(pagoId)}"
}


@Composable
fun AppNavGraph(authViewModel: AuthViewModel = koinViewModel()) {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val firebaseAuth = FirebaseAuth.getInstance()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val pestanaActiva = PestanaNavegacion.entries.firstOrNull { it.ruta == rutaActual }
    var barraNavegacionVisible by remember { mutableStateOf(true) }

    val estadoSesionInicial = authViewModel.estadoSesionInicial

    LaunchedEffect(Unit) {
        authViewModel.verificarSesionInicial()
    }

    // Efectos para la navegación automática de autenticación
    LaunchedEffect(authViewModel.requiereVerificacion) {
        if (authViewModel.requiereVerificacion) {
            authViewModel.limpiarRequiereVerificacion()
            navController.navigate(AppScreens.VERIFICACION_SCREEN) {
                popUpTo(AppScreens.REGISTRO_SCREEN) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(authViewModel.sesionIniciada) {
        if (authViewModel.sesionIniciada) {
            authViewModel.limpiarSesionIniciada()
            navController.navigate(AppScreens.MAPA_SCREEN) {
                popUpTo(AppScreens.LOGIN_SCREEN) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    if (estadoSesionInicial == EstadoSesionInicial.Verificando) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoApp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Primario)
        }
        return
    }

    val destinoInicial = when (estadoSesionInicial) {
        EstadoSesionInicial.Autenticado -> AppScreens.MAPA_SCREEN
        EstadoSesionInicial.RequiereVerificacion -> AppScreens.VERIFICACION_SCREEN
        else -> AppScreens.LOGIN_SCREEN
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (pestanaActiva != null && barraNavegacionVisible) {
                BarraNavegacion(
                    pestanaActiva = pestanaActiva,
                    onPestanaClick = { pestana ->
                        navController.navigate(pestana.ruta) {
                            popUpTo(AppScreens.MAPA_SCREEN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = destinoInicial,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Ruta de Login
            composable(AppScreens.LOGIN_SCREEN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onIniciarSesionClick = { authViewModel.login() },
                    onCrearCuenta = { navController.navigate(AppScreens.REGISTRO_SCREEN) { launchSingleTop = true } },
                    onIniciarInvitado = { authViewModel.loginInivitado() }
                )
            }

            // 2. Ruta de Registro
            composable(AppScreens.REGISTRO_SCREEN) {
                RegistroScreen(
                    viewModel = authViewModel,
                    onVolverLoginClick = { navController.popBackStack() }
                )
            }

            // 3. Ruta de Verificación
            composable(AppScreens.VERIFICACION_SCREEN) {
                VerificacionScreen(
                    viewModel = authViewModel,
                    onVolverLoginClick = {
                        navController.popBackStack(AppScreens.LOGIN_SCREEN, inclusive = false)
                    },
                    onContinuarClick = {
                        navController.navigate(AppScreens.MAPA_SCREEN) {
                            popUpTo(AppScreens.LOGIN_SCREEN) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 4. Pestañas principales y navegación inferior
            composable(
                route = AppScreens.MAPA_SCREEN,
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(300)) },
                popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                popExitTransition = { fadeOut(animationSpec = tween(300)) }
            ) {
                val mapaViewModel: MapaViewModel = koinViewModel()
                MapaScreen(
                    viewModel = mapaViewModel,
                    onVerDetalle = {
                        navController.navigate(AppScreens.DETALLE_PARQUEADERO_SCREEN) { launchSingleTop = true }
                    },
                    onBarraNavegacionVisible = { barraNavegacionVisible = it },
                    onReservar = {
                        navController.navigate(AppScreens.RESERVAR_SCREEN) { launchSingleTop = true }
                    }
                )
            }

            composable(
                route = AppScreens.DETALLE_PARQUEADERO_SCREEN,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
            ) { entradaActual ->
                val entradaMapa = remember(entradaActual) {
                    runCatching { navController.getBackStackEntry(AppScreens.MAPA_SCREEN) }.getOrNull()
                }
                if (entradaMapa == null) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                    return@composable
                }
                val mapaViewModel: MapaViewModel = koinViewModel(viewModelStoreOwner = entradaMapa)
                val estado by mapaViewModel.uiState.collectAsState()
                val seleccionado = estado.seleccionado

                LaunchedEffect(seleccionado == null) {
                    if (seleccionado == null) navController.popBackStack()
                }

                seleccionado?.let { cercano ->
                    val p = cercano.parqueadero
                    DetalleParqueaderoScreen(
                        cercano = cercano,
                        onVolver = { navController.popBackStack() },
                        onNavegar = {
                            abrirNavegacion(contexto, Coordenada(latitud = p.latitud, longitud = p.longitud), p.nombre)
                        },
                        onReservar = {
                            navController.navigate(AppScreens.RESERVAR_SCREEN) { launchSingleTop = true }
                        }
                    )
                }
            }

            composable(AppScreens.RESERVAS_SCREEN) {
                if (firebaseAuth.currentUser?.isAnonymous == true) {
                    val invitadoViewModel: InvitadoOfertasReservasViewModel = koinViewModel()
                    val estadoInvitado by invitadoViewModel.uiState.collectAsState()
                    val irAlMapa: () -> Unit = {
                        navController.navigate(AppScreens.MAPA_SCREEN) {
                            popUpTo(AppScreens.MAPA_SCREEN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    InvitadoOfertasReservasScreen(
                        estado = estadoInvitado,
                        onVolver = irAlMapa,
                        onReintentar = invitadoViewModel::cargar,
                        onCrearCuenta = { navController.navigate(AppScreens.REGISTRO_SCREEN) { launchSingleTop = true } },
                        onSeguirComoInvitado = irAlMapa
                    )
                } else {
                    val cuentaViewModel: CuentaReservasViewModel = koinViewModel()
                    val estadoCuenta by cuentaViewModel.uiState.collectAsState()
                    LaunchedEffect(Unit) { cuentaViewModel.cargar() }
                    CuentaReservasScreen(
                        estado = estadoCuenta,
                        nombre = firebaseAuth.currentUser?.displayName
                            ?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() },
                        onVolver = {
                            navController.navigate(AppScreens.MAPA_SCREEN) {
                                popUpTo(AppScreens.MAPA_SCREEN) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onReintentar = cuentaViewModel::cargar,
                        onVerCodigo = { reserva ->
                            navController.navigate(AppScreens.rutaLlegadaQr(reserva.id)) { launchSingleTop = true }
                        },
                        onVerCronometro = {
                            navController.navigate(AppScreens.RESERVA_ACTIVA_SCREEN) { launchSingleTop = true }
                        },
                        onVerHistorial = { navController.navigate(AppScreens.HISTORIAL_SCREEN) { launchSingleTop = true } }
                    )
                }
            }

            composable(
                route = AppScreens.RESERVAR_SCREEN,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
            ) { entradaActual ->
                // Mismo patrón del detalle: el parqueadero elegido vive en el ViewModel del mapa
                val entradaMapa = remember(entradaActual) {
                    runCatching { navController.getBackStackEntry(AppScreens.MAPA_SCREEN) }.getOrNull()
                }
                if (entradaMapa == null) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                    return@composable
                }
                val mapaViewModel: MapaViewModel = koinViewModel(viewModelStoreOwner = entradaMapa)
                val estadoMapa by mapaViewModel.uiState.collectAsState()
                val cercano = estadoMapa.seleccionado

                val reservaViewModel: ReservaViewModel = koinViewModel()
                val estadoReserva by reservaViewModel.uiState.collectAsState()

                LaunchedEffect(cercano == null) {
                    if (cercano == null) navController.popBackStack()
                }
                LaunchedEffect(cercano?.parqueadero?.id) {
                    cercano?.let {
                        reservaViewModel.iniciar(
                            parqueadero = it.parqueadero,
                            esInvitado = firebaseAuth.currentUser?.isAnonymous ?: true
                        )
                    }
                }

                // Atrás desde el paso 2 vuelve al paso 1, no sale de la reserva
                BackHandler(enabled = estadoReserva.paso == 2) {
                    reservaViewModel.volverAlPaso1()
                }

                val irAReservaActiva: (String, Boolean) -> Unit = { idReserva, pagadoOnline ->
                    val p = cercano?.parqueadero
                    val placaActual = if (estadoReserva.esInvitado) {
                        estadoReserva.placa.takeIf { it.isNotBlank() }
                    } else {
                        estadoReserva.vehiculoSeleccionado?.placa
                    }
                    val tipoActual = if (estadoReserva.esInvitado) {
                        estadoReserva.tipo?.nombre?.replaceFirstChar { it.uppercase() }
                    } else {
                        estadoReserva.vehiculoSeleccionado?.tipo
                    }
                    val vence = estadoReserva.venceEn
                        ?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
                        ?: Instant.now().plusSeconds(estadoReserva.minutosParaLlegar * 60L)

                    entradaMapa.savedStateHandle["reserva_activa_obj"] = arrayListOf(
                        idReserva,
                        p?.nombre ?: estadoReserva.nombreParqueadero,
                        p?.direccion ?: estadoReserva.direccionParqueadero,
                        p?.latitud?.toString().orEmpty(),
                        p?.longitud?.toString().orEmpty(),
                        tipoActual.orEmpty(),
                        placaActual.orEmpty(),
                        vence.toString(),
                        estadoReserva.duracionEstimadaHoras.toString(),
                        estadoReserva.tarifaPorHora?.toString().orEmpty(),
                        estadoReserva.totalEstimado?.toString().orEmpty(),
                        pagadoOnline.toString()
                    )
                    navController.navigate(AppScreens.RESERVA_ACTIVA_SCREEN) {
                        popUpTo(AppScreens.MAPA_SCREEN) { inclusive = false }
                        launchSingleTop = true
                    }
                }

                if (estadoReserva.paso == 2) {
                    val pagoViewModel: PagoViewModel = koinViewModel(viewModelStoreOwner = entradaActual)
                    PagoRoute(
                        estadoReserva = estadoReserva,
                        pagoViewModel = pagoViewModel,
                        onVolver = { reservaViewModel.volverAlPaso1() },
                        onPagarConTarjeta = {
                            reservaViewModel.confirmarReserva(
                                alConfirmarSinPago = {
                                    navController.navigate(AppScreens.RESERVAS_SCREEN) {
                                        popUpTo(AppScreens.MAPA_SCREEN) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            ) { id -> pagoViewModel.iniciarPago(id) }
                        },
                        onPagarEnParqueadero = {
                            reservaViewModel.confirmarReserva { id -> irAReservaActiva(id, false) }
                        },
                        onPagoExitoso = {
                            estadoReserva.reservaId?.let { id -> irAReservaActiva(id, true) }
                        }
                    )
                } else {
                    ReservaScreen(
                        estado = estadoReserva,
                        onVolver = { navController.popBackStack() },
                        onTipoSeleccionado = reservaViewModel::onTipoSeleccionado,
                        onPlacaChange = reservaViewModel::onPlacaChange,
                        onVehiculoSeleccionado = reservaViewModel::onVehiculoSeleccionado,
                        onTiempoLlegadaSeleccionado = reservaViewModel::seleccionarTiempoLlegada,
                        onAumentarDuracion = reservaViewModel::aumentarDuracion,
                        onDisminuirDuracion = reservaViewModel::disminuirDuracion,
                        onUsarHoraGratisChange = reservaViewModel::onUsarHoraGratis,
                        onContinuar = reservaViewModel::continuarAlPago
                    )
                }
            }

            // Ruta de Reserva Activa / Cronómetro de llegada (F-11)
            composable(
                route = AppScreens.RESERVA_ACTIVA_SCREEN,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
            ) {
                val activaViewModel: ReservaActivaViewModel = koinViewModel()
                val estadoActiva by activaViewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    val entradaMapa = runCatching {
                        navController.getBackStackEntry(AppScreens.MAPA_SCREEN)
                    }.getOrNull()
                    val datos = entradaMapa?.savedStateHandle?.remove<ArrayList<String>>("reserva_activa_obj")
                    if (datos != null && datos.size >= 12) {
                        activaViewModel.iniciarConDatos(
                            ReservaActiva(
                                id = datos[0],
                                parqueaderoNombre = datos[1],
                                parqueaderoDireccion = datos[2],
                                latitud = datos[3].toDoubleOrNull(),
                                longitud = datos[4].toDoubleOrNull(),
                                tipoVehiculo = datos[5].ifBlank { null },
                                placa = datos[6].ifBlank { null },
                                confirmada = datos[11].toBoolean(),
                                venceEn = runCatching { Instant.parse(datos[7]) }.getOrNull(),
                                creadaEn = Instant.now(),
                                duracionHoras = datos[8].toIntOrNull(),
                                tarifaHora = datos[9].toDoubleOrNull(),
                                montoPagado = datos[10].toDoubleOrNull(),
                                pagadoOnline = datos[11].toBoolean(),
                            )
                        )
                    } else {
                        activaViewModel.cargarDesdeServidor()
                    }
                }

                LaunchedEffect(estadoActiva.reservaCancelada) {
                    if (estadoActiva.reservaCancelada) {
                        Toast.makeText(contexto, "Reserva cancelada", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                }

                ReservaActivaScreen(
                    estado = estadoActiva,
                    onVolver = { navController.popBackStack() },
                    onNavegarClick = { reserva ->
                        val lat = reserva.latitud
                        val lng = reserva.longitud
                        if (lat != null && lng != null) {
                            abrirNavegacion(contexto, Coordenada(lat, lng), reserva.parqueaderoNombre)
                        } else {
                            Toast.makeText(contexto, "Ubicación del parqueadero no disponible", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onAbrirCancelar = activaViewModel::abrirDialogoCancelar,
                    onCerrarCancelar = activaViewModel::cerrarDialogoCancelar,
                    onConfirmarCancelar = activaViewModel::confirmarCancelacion,
                    onReintentar = { activaViewModel.cargarDesdeServidor() },
                    onVerQrClick = { reservaId ->
                        navController.navigate(AppScreens.rutaLlegadaQr(reservaId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Ruta "¡Llegaste! - QR de ingreso y código de retiro" (F-11)
            composable(
                route = AppScreens.LLEGADA_QR_RUTA,
                arguments = listOf(
                    navArgument(AppScreens.ARG_RESERVA_ID) { type = NavType.StringType }
                ),
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
            ) {
                val llegadaViewModel: LlegadaViewModel = koinViewModel()
                LlegadaQrRoute(
                    viewModel = llegadaViewModel,
                    onVerReserva = { navController.popBackStack() },
                    onEstanciaFinalizada = { estanciaId, parqueadero ->
                        navController.navigate(
                            AppScreens.rutaCalificacion(
                                estanciaId,
                                parqueadero
                            )
                        ) {
                            // Saca "¡Llegaste!" y la reserva activa: la reserva ya se usó
                            // y al terminar de calificar el usuario vuelve al mapa.
                            popUpTo(AppScreens.MAPA_SCREEN) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Ruta de Calificación (aparece al terminar el pago de una estancia finalizada)
            composable(
                route = AppScreens.CALIFICACION_RUTA,
                arguments = listOf(
                    navArgument(AppScreens.ARG_ESTANCIA_ID) { type = NavType.StringType },
                    navArgument(AppScreens.ARG_PARQUEADERO) {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument(AppScreens.ARG_SERVICIO) {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                ),
                enterTransition = { slideInVertically(initialOffsetY = { it }) },
                exitTransition = { slideOutVertically(targetOffsetY = { it }) },
                popEnterTransition = { slideInVertically(initialOffsetY = { -it }) },
                popExitTransition = { slideOutVertically(targetOffsetY = { it }) }
            ) { entrada ->
                val estanciaId = entrada.arguments?.getString(AppScreens.ARG_ESTANCIA_ID).orEmpty()
                val parqueadero = entrada.arguments?.getString(AppScreens.ARG_PARQUEADERO).orEmpty()
                val servicio = entrada.arguments?.getString(AppScreens.ARG_SERVICIO).orEmpty()

                val calificacionViewModel: CalificacionViewModel = koinViewModel(
                    parameters = { parametersOf(estanciaId, parqueadero, servicio) }
                )
                val estado by calificacionViewModel.uiState.collectAsState()

                // Al enviarse bien: agradece y vuelve a donde estaba el usuario.
                LaunchedEffect(estado.enviado) {
                    if (estado.enviado) {
                        Toast.makeText(contexto, R.string.calificacion_gracias, Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                }

                CalificacionScreen(
                    estado = estado,
                    onValoracionClick = calificacionViewModel::onValoracionSeleccionada,
                    onMotivoClick = calificacionViewModel::onMotivoClick,
                    onComentarioChange = calificacionViewModel::onComentarioChange,
                    onEnviarClick = calificacionViewModel::onEnviar,
                    onAhoraNoClick = { navController.popBackStack() }
                )
            }

            // 5. Ruta de Perfil (Con Koin y transiciones animadas)
            composable(
                route = AppScreens.PERFIL_SCREEN,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
            ) { backStackEntry ->
                val perfilViewModel: PerfilViewModel =
                    koinViewModel(viewModelStoreOwner = backStackEntry)
                val estado by perfilViewModel.uiState.collectAsState()

                PerfilScreen(
                    estado = estado,
                    onAccion = { accion ->
                        perfilViewModel.onAccion(accion)
                        when (accion) {
                            is PerfilAccion.CerrarSesionClick -> {
                                authViewModel.cerrarSesion()
                                navController.navigate(AppScreens.LOGIN_SCREEN) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }

                            is PerfilAccion.EditarPerfilClick -> {
                                navController.navigate(AppScreens.EDITAR_PERFIL_SCREEN) { launchSingleTop = true }
                            }

                            is PerfilAccion.AgregarVehiculoClick -> {
                                navController.navigate(AppScreens.AGREGAR_VEHICULO_SCREEN) { launchSingleTop = true }
                            }

                            else -> {}
                        }
                    }
                )
            }

            // 6. Ruta de Editar Perfil (Comparte el ViewModel con el padre usando Koin)
            composable(AppScreens.EDITAR_PERFIL_SCREEN) { backStackEntryEditar ->
                val parentEntry = remember(backStackEntryEditar) {
                    runCatching { navController.getBackStackEntry(AppScreens.PERFIL_SCREEN) }.getOrNull()
                }
                if (parentEntry == null) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                    return@composable
                }

                val perfilViewModel: PerfilViewModel =
                    koinViewModel(viewModelStoreOwner = parentEntry)
                val estado by perfilViewModel.uiState.collectAsState()

                EditarPerfilScreen(
                    nombreActual = estado.nombre,
                    correoActual = estado.correo,
                    fotoUrlActual = estado.fotoUrl,
                    onGuardarClick = { nuevoNombre, nuevaFotoUri ->
                        val fotoBytes = nuevaFotoUri?.let { uri ->
                            contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        }
                        perfilViewModel.onAccion(
                            PerfilAccion.GuardarCambiosPerfil(
                                nuevoNombre,
                                fotoBytes
                            )
                        )
                        navController.popBackStack()
                    },
                    mensajeAccion = estado.mensajeAccion,
                    onMensajeMostrado = {
                        perfilViewModel.onAccion(PerfilAccion.MensajeMostrado)
                    },
                    onEliminarCuentaConfirmado = {
                        perfilViewModel.onAccion(PerfilAccion.EliminarCuentaConfirmado)
                    },
                    onVolverClick = { navController.popBackStack() }
                )
            }

            // 7. Ruta de Agregar Vehículo
            composable(
                route = AppScreens.AGREGAR_VEHICULO_SCREEN,
                enterTransition = { slideInVertically(initialOffsetY = { it }) },
                exitTransition = { slideOutVertically(targetOffsetY = { it }) },
                popEnterTransition = { slideInVertically(initialOffsetY = { -it }) },
                popExitTransition = { slideOutVertically(targetOffsetY = { it }) }
            ) {
                AgregarVehiculoScreen(
                    onRegistroExitoso = { navController.popBackStack() },
                    onVolverClick = { navController.popBackStack() }
                )
            }

            // Historial de pago
            composable(AppScreens.HISTORIAL_SCREEN) {
                val historialViewModel: HistorialViewModel = koinViewModel()
                val estado by historialViewModel.uiState.collectAsState()
                HistorialScreen(
                    estado = estado,
                    onVolver = { navController.popBackStack() },
                    onVerRecibo = { pagoId -> navController.navigate(AppScreens.rutaRecibo(pagoId)) { launchSingleTop = true } },
                    onCargarMas = historialViewModel::cargarMas,
                    onReintentar = historialViewModel::reintentar
                )
            }

            // Recibo de pago
            composable(
                route = AppScreens.RECIBO_RUTA,
                arguments = listOf(navArgument(AppScreens.ARG_PAGO_ID) { type = NavType.StringType })
            ) { entrada ->
                val pagoId = entrada.arguments?.getString(AppScreens.ARG_PAGO_ID).orEmpty()
                val reciboViewModel: ReciboViewModel = koinViewModel(parameters = { parametersOf(pagoId) })
                val estado by reciboViewModel.uiState.collectAsState()
                ReciboScreen(
                    estado = estado,
                    onVolver = { navController.popBackStack() },
                    onCompartir = { recibo -> compartirRecibo(contexto, recibo) },
                    onReintentar = reciboViewModel::cargar
                )
            }
        }
    }
}