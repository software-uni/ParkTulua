package com.univalle.parqueaderoapp

import android.app.Application
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.stripe.android.PaymentConfiguration
import com.univalle.parqueaderoapp.core.network.crearCargadorImagenes
import com.univalle.parqueaderoapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            modules(appModule)
        }

        coil.Coil.setImageLoader(crearCargadorImagenes(applicationContext, FirebaseAuth.getInstance()))

        iniciarStripe()
    }

    private fun iniciarStripe() {
        val clave = BuildConfig.STRIPE_PUBLISHABLE_KEY
        if (clave.startsWith("pk_")) {
            PaymentConfiguration.init(applicationContext, clave)
        } else {
            Log.e("Stripe", "STRIPE_PUBLISHABLE_KEY falta o no es una clave pública (pk_...) en local.properties")
        }
    }
}