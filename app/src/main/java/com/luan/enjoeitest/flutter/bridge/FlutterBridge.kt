package com.luan.enjoeitest.flutter.bridge

import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import timber.log.Timber

/**
 * Instala os [BridgeHandler] registrados em um engine Flutter.
 *
 * Esta classe é fechada para modificação de propósito: ela não sabe o que os
 * handlers fazem, só que existem. Toda a variação do sistema mora na lista que
 * ela recebe — que o Koin monta com `getAll()`.
 *
 * Precisa ser chamada para **cada** engine. Como cada engine do
 * `FlutterEngineGroup` tem seu próprio isolate Dart, os canais são por engine:
 * registrar num não vale para os outros.
 */
class FlutterBridge(private val handlers: List<BridgeHandler>) {

    fun attachTo(engine: FlutterEngine) {
        handlers.forEach { handler ->
            MethodChannel(engine.dartExecutor.binaryMessenger, handler.channel)
                .setMethodCallHandler { call, result ->
                    handler.handle(call.method, call.arguments, result)
                }
        }

        Timber.d(
            "ponte instalada com %d handler(s): %s",
            handlers.size,
            handlers.joinToString { it.channel },
        )
    }
}
