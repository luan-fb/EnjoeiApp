package com.luan.enjoeitest.di

import com.luan.enjoeitest.flutter.EngineGroupFlutterEngineProvider
import com.luan.enjoeitest.flutter.FlutterEngineProvider
import com.luan.enjoeitest.flutter.bridge.BridgeHandler
import com.luan.enjoeitest.flutter.bridge.FlutterBridge
import com.luan.enjoeitest.flutter.bridge.NavigationBridgeHandler
import com.luan.enjoeitest.navigation.AppNavigator
import com.luan.enjoeitest.navigation.CurrentActivityHolder
import com.luan.enjoeitest.navigation.DefaultAppNavigator
import io.flutter.embedding.engine.FlutterEngineGroup
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Dependências da ponte com o Flutter e da navegação.
 *
 * Separado do [appModule] de propósito: dá para ver num arquivo só o que o app
 * pagaria para deixar de ser híbrido.
 */
val flutterModule = module {

    single { CurrentActivityHolder() }

    single<AppNavigator> { DefaultAppNavigator(flutterEngines = get()) }

    // ------------------------------------------------------------------
    // Ponte
    //
    // Cada handler é registrado com `bind BridgeHandler::class`, e o
    // FlutterBridge os recebe por `getAll()`. É isso que faz uma capacidade
    // nova — sessão, analytics, deep link — custar uma linha aqui e nenhum
    // arquivo existente modificado.
    // ------------------------------------------------------------------
    single {
        // `navigator` como lambda: resolver na construcao fecharia o ciclo
        // ponte -> handler -> navegador -> engine provider -> ponte.
        val scope = this
        NavigationBridgeHandler(
            navigator = { scope.get<AppNavigator>() },
            activityHolder = get(),
        )
    } bind BridgeHandler::class

    single { FlutterBridge(handlers = getAll()) }

    // ------------------------------------------------------------------
    // Engine
    // ------------------------------------------------------------------

    // O grupo em si é barato — não inicializa engine nenhum. O custo aparece
    // no primeiro `createAndRunEngine`, que é o que o warm-up antecipa.
    single { FlutterEngineGroup(androidContext()) }

    single<FlutterEngineProvider> {
        EngineGroupFlutterEngineProvider(
            context = androidContext(),
            engineGroup = get(),
            bridge = get(),
        )
    }
}
