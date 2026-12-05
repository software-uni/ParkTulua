package com.univalle.parqueaderoapp.di

import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.univalle.parqueaderoapp.data.auth.AuthRepository
import com.univalle.parqueaderoapp.data.auth.FirebaseAuthRepository
import com.univalle.parqueaderoapp.data.parqueaderos.ParqueaderoRepository
import com.univalle.parqueaderoapp.data.repository.PlayServicesUbicacionRepository
import com.univalle.parqueaderoapp.data.parqueaderos.SupabaseParqueaderoRepository
import com.univalle.parqueaderoapp.data.usuario.FotoPerfilLocal
import com.univalle.parqueaderoapp.data.usuario.SupabaseUsuarioRepository
import com.univalle.parqueaderoapp.data.usuario.UsuarioRepository
import com.univalle.parqueaderoapp.data.vehiculos.SupabaseVehiculoRepository
import com.univalle.parqueaderoapp.data.vehiculos.VehiculoRepository
import com.univalle.parqueaderoapp.domain.repository.UbicacionRepository
import com.univalle.parqueaderoapp.domain.usecase.CalcularParqueaderosCercanosUseCase
import com.univalle.parqueaderoapp.ui.auth.screen.AuthViewModel
import com.univalle.parqueaderoapp.ui.mapa.MapaViewModel
import com.univalle.parqueaderoapp.ui.perfil.screen.PerfilViewModel
import com.univalle.parqueaderoapp.ui.vehiculo.screen.AgregarVehiculoViewModel
import com.univalle.parqueaderoapp.data.calificacion.CalificacionRepository
import com.univalle.parqueaderoapp.data.calificacion.SupabaseCalificacionRepository
import com.univalle.parqueaderoapp.data.repository.SharedPreferencesUbicacionRepository
import com.univalle.parqueaderoapp.domain.repository.PreferenciasUbicacionRepository
import com.univalle.parqueaderoapp.ui.calificacion.screen.CalificacionViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import java.util.concurrent.TimeUnit
import com.univalle.parqueaderoapp.data.reserva.ReservaRepository
import com.univalle.parqueaderoapp.data.reserva.SupabaseReservaRepository
import com.univalle.parqueaderoapp.ui.reserva.screen.ReservaViewModel

import com.univalle.parqueaderoapp.data.pago.PagoRepositoryImpl
import com.univalle.parqueaderoapp.domain.pago.CrearIntencionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.EsperarConfirmacionPagoUseCase
import com.univalle.parqueaderoapp.domain.pago.PagoRepository
import com.univalle.parqueaderoapp.ui.pagos.PagoViewModel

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
    single<UbicacionRepository> { PlayServicesUbicacionRepository(androidContext()) }
    single<ParqueaderoRepository> { SupabaseParqueaderoRepository(get(), get(), get()) }
    single<PreferenciasUbicacionRepository> { SharedPreferencesUbicacionRepository(androidContext()) }
    factory { CalcularParqueaderosCercanosUseCase() }
    factory { CrearIntencionPagoUseCase(get()) }
    factory { EsperarConfirmacionPagoUseCase(get()) }

    // --- ViewModels ---
    viewModel { AuthViewModel(get(), get(), get()) }
    viewModel { PerfilViewModel(get(), get(), get()) }
    viewModel { AgregarVehiculoViewModel(get()) }
    viewModel { ReservaViewModel(get(), get()) }
    viewModel { PagoViewModel(get(), get(), get()) }
    viewModel { (estanciaId: String, parqueadero: String, servicio: String) ->
        CalificacionViewModel(get(), estanciaId, parqueadero, servicio) }
    viewModel { MapaViewModel(get(), get(), get(), get()) }
}
