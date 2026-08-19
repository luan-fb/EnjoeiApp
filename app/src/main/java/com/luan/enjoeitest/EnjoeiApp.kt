package com.luan.enjoeitest

import android.app.Application
import com.luan.enjoeitest.di.appModule
import com.luan.enjoeitest.di.dataModule
import com.luan.enjoeitest.di.flutterModule
import com.luan.enjoeitest.di.productsModule
import com.luan.enjoeitest.flutter.FlutterEngineProvider
import com.luan.enjoeitest.flutter.FlutterRoutes
import com.luan.enjoeitest.navigation.CurrentActivityHolder
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class EnjoeiApp : Application() {

    private val flutterEngines: FlutterEngineProvider by inject()
    private val activityHolder: CurrentActivityHolder by inject()

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.DEBUG else Level.ERROR)
            androidContext(this@EnjoeiApp)
            modules(appModule, dataModule, productsModule, flutterModule)
        }

        // A ponte precisa saber qual Activity esta em primeiro plano para
        // conseguir iniciar a proxima quando o Dart pede navegacao.
        registerActivityLifecycleCallbacks(activityHolder)

        warmUpFlutter()
    }

    /**
     * Aquece o engine da tela Flutter antes que alguém navegue para ela.
     *
     * Sem isso, a primeira abertura paga a inicialização do engine na frente
     * do usuário — meio segundo de tela branca entre o toque e o primeiro
     * frame. Com o engine pronto no cache, a `FlutterActivity` só se anexa a
     * algo que já está rodando.
     *
     * O custo é assumido de propósito: memória ocupada desde a partida do app,
     * mesmo se o usuário nunca abrir a tela. Num app com uma tela Flutter isso
     * se paga; num com dez, o critério passaria a ser aquecer só as prováveis,
     * e é para isso que [FlutterEngineProvider.warmUp] recebe a rota em vez de
     * aquecer tudo.
     */
    private fun warmUpFlutter() {
        flutterEngines.warmUp(FlutterRoutes.PRODUCTS)
    }
}
