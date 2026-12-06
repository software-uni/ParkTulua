package com.univalle.parqueaderoapp.di

import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.univalle.parqueaderoapp.BuildConfig
import com.univalle.parqueaderoapp.data.auth.ActivadorSesionInvitado
import com.univalle.parqueaderoapp.data.auth.AuthRepository
import com.univalle.parqueaderoapp.data.auth.FirebaseAuthRepository
import com.univalle.parqueaderoapp.data.calificacion.CalificacionRepository
import com.univalle.parqueaderoapp.data.calificacion.SupabaseCalificacionRepository
import com.univalle.parqueaderoapp.data.fidelizacion.SellosRepository
import com.univalle.parqueaderoapp.data.fidelizacion.SupabaseSellosRepository
import com.univalle.parqueaderoapp.data.historial.HistorialRepository
import com.univalle.parqueaderoapp.data.historial.SupabaseHistorialRepository
import com.univalle.parqueaderoapp.data.pago.PagoRepositoryImpl
import com.univalle.parqueaderoapp.data.parqueaderos.ParqueaderoRepository
import com.univalle.parqueaderoapp.data.parqueaderos.SupabaseParqueaderoRepository
import com.univalle.parqueaderoapp.data.recibo.ReciboRepository
import com.univalle.parqueaderoapp.data.recibo.SupabaseReciboRepository
import com.univalle.parqueaderoapp.data.repository.PlayServicesUbicacionRepository
import com.univalle.parqueaderoapp.data.repository.SharedPreferencesUbicacionRepository
import com.univalle.parqueaderoapp.data.reserva.LlegadaRepository
import com.univalle.parqueaderoapp.data.reserva.ReservaActivaRepository
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.data.reserva.ReservasCuentaRepository
import com.univalle.parqueaderoapp.data.reserva.SupabaseLlegadaRepository
import com.univalle.parqueaderoapp.data.reserva.SupabaseReservaActivaRepository
import com.univalle.parqueaderoapp.data.reserva.SupabaseReservaRepository
import com.univalle.parqueaderoapp.data.reserva.SupabaseReservasCuentaRepository
import com.univalle.parqueaderoapp.data.usuario.FotoPerfilLocal
import com.univalle.parqueaderoapp.data.usuario.SupabaseUsuarioRepository
import com.univalle.parqueaderoapp.data.usuario.UsuarioRepository
import com.univalle.parqueaderoapp.data.vehiculos.SupabaseVehiculoRepository
import com.univalle.parqueaderoapp.data.vehiculos.VehiculoRepository
import com.univalle.parqueaderoapp.domain.pago.CrearIntencionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.EsperarConfirmacionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.PagoRepository
import com.univalle.parqueaderoapp.domain.repository.PreferenciasUbicacionRepository
import com.univalle.parqueaderoapp.domain.repository.UbicacionRepository
import com.univalle.parqueaderoapp.domain.usecase.CalcularParqueaderosCercanosUseCase
import com.univalle.parqueaderoapp.ui.auth.screen.AuthViewModel
import com.univalle.parqueaderoapp.ui.calificacion.screen.CalificacionViewModel
import com.univalle.parqueaderoapp.ui.historial.screen.HistorialViewModel
import com.univalle.parqueaderoapp.ui.mapa.MapaViewModel
import com.univalle.parqueaderoapp.ui.ofertas.screen.CuentaReservasViewModel
import com.univalle.parqueaderoapp.ui.ofertas.screen.InvitadoOfertasReservasViewModel
import com.univalle.parqueaderoapp.ui.pagos.PagoViewModel
import com.univalle.parqueaderoapp.ui.perfil.screen.PerfilViewModel
import com.univalle.parqueaderoapp.ui.recibo.ReciboViewModel
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaViewModel
import com.univalle.parqueaderoapp.ui.vehiculo.screen.AgregarVehiculoViewModel
import com.univalle.parqueaderoapp.ui.reserva.activa.ReservaActivaViewModel
import com.univalle.parqueaderoapp.ui.reserva.llegada.LlegadaViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

val appModule = module {

    // --- Instancias de Red / Servicios ---
    single { FirebaseAuth.getInstance() }
    single {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
    single { FotoPerfilLocal(androidContext()) }
    single { Gson() }
    single { ActivadorSesionInvitado(get(), get()) }

    // Cliente de supabase-kt: cada consulta lleva el token de Firebase del usuario actual
    // (invitado o cuenta), y las políticas RLS leen de ahí la identidad.
    single<SupabaseClient> {
        val auth: FirebaseAuth = get()
        val activador: ActivadorSesionInvitado = get()
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
            accessToken = {
                activador.activarSiHaceFalta()
                auth.currentUser?.getIdToken(false)?.await()?.token
            }
        }
    }

    // --- Repositorios ---
    single<AuthRepository> { FirebaseAuthRepository(get()) }
    single<VehiculoRepository> { SupabaseVehiculoRepository(get(), get(), get()) }
    single<ReservaRepository> { SupabaseReservaRepository(get(), get(), get()) }
    single<CalificacionRepository> { SupabaseCalificacionRepository(get(), get()) }
    single<PagoRepository> { PagoRepositoryImpl(cliente = get(), auth = get(), reservaRepository = get()) }
    single<UsuarioRepository> {
        SupabaseUsuarioRepository(
            auth = get(),
            cliente = get(),
            gson = get()
        )
    }
    single<LlegadaRepository> { SupabaseLlegadaRepository(get()) }
    single<UbicacionRepository> { PlayServicesUbicacionRepository(androidContext()) }
    single<ParqueaderoRepository> { SupabaseParqueaderoRepository(get(), get(), get()) }
    single<ReservaActivaRepository> { SupabaseReservaActivaRepository(get()) }
    single<ReservasCuentaRepository> { SupabaseReservasCuentaRepository(get(), get()) }
    single<SellosRepository> { SupabaseSellosRepository(get()) }
    single<PreferenciasUbicacionRepository> { SharedPreferencesUbicacionRepository(androidContext()) }
    single<HistorialRepository> { SupabaseHistorialRepository(get(), get()) }
    single<ReciboRepository> { SupabaseReciboRepository(get(), get()) }
    factory { CalcularParqueaderosCercanosUseCase() }
    factory { CrearIntencionPagoUseCase(get()) }
    factory { EsperarConfirmacionPagoUseCase(get()) }

    // --- ViewModels ---
    viewModel { AuthViewModel(get(), get(), get(), get()) }
    viewModel { PerfilViewModel(get(), get(), get()) }
    viewModel { AgregarVehiculoViewModel(get()) }
    viewModel { ReservaViewModel(get(), get(), get()) }
    viewModel { (estanciaId: String, parqueadero: String, servicio: String) ->
        CalificacionViewModel(get(), estanciaId, parqueadero, servicio)
    }
    viewModel { MapaViewModel(get(), get(), get(), get()) }
    viewModel { InvitadoOfertasReservasViewModel(get()) }
    viewModel { CuentaReservasViewModel(get(), get()) }
    viewModel { PagoViewModel(get(), get(), get()) }
    viewModel { ReservaActivaViewModel(get()) }
    viewModel { HistorialViewModel(get()) }
    viewModel { (pagoId: String) -> ReciboViewModel(get(), pagoId) }
    viewModel { LlegadaViewModel(get(), get()) }
}