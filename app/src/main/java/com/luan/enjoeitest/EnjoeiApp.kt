package com.luan.enjoeitest

import android.app.Application
import com.luan.enjoeitest.di.appModule
import com.luan.enjoeitest.di.dataModule
import com.luan.enjoeitest.di.productsModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class EnjoeiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.DEBUG else Level.ERROR)
            androidContext(this@EnjoeiApp)
            modules(appModule, dataModule, productsModule)
        }
    }
}
