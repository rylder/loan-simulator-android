package br.com.techtalk.loansimulator.app

import android.app.Application
import br.com.techtalk.loansimulator.app.di.dataModule
import br.com.techtalk.loansimulator.app.di.domainModule
import br.com.techtalk.loansimulator.app.di.networkModule
import br.com.techtalk.loansimulator.app.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class LoanSimulatorApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@LoanSimulatorApplication)
            modules(networkModule, dataModule, domainModule, presentationModule)
        }
    }
}
