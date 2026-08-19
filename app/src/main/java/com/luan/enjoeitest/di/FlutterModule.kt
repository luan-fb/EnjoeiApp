package com.luan.enjoeitest.di

import com.luan.enjoeitest.flutter.EngineGroupFlutterEngineProvider
import com.luan.enjoeitest.flutter.FlutterEngineProvider
import io.flutter.embedding.engine.FlutterEngineGroup
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Dependências da ponte com o Flutter.
 *
 * Separado do [appModule] de propósito: tudo que é específico de híbrido mora
 * aqui, então dá para ver num arquivo só o que o app pagaria para deixar de
 * ser híbrido.
 */
val flutterModule = module {

    // O grupo em si é barato — ele não inicializa engine nenhum. O custo
    // aparece no primeiro `createAndRunEngine`, que é justamente o que o
    // warm-up antecipa.
    single { FlutterEngineGroup(androidContext()) }

    single<FlutterEngineProvider> {
        EngineGroupFlutterEngineProvider(
            context = androidContext(),
            engineGroup = get(),
        )
    }
}
