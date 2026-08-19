package com.luan.enjoeitest.flutter

import android.content.Context
import com.luan.enjoeitest.flutter.bridge.FlutterBridge
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.FlutterEngineGroup
import io.flutter.embedding.engine.dart.DartExecutor
import timber.log.Timber
import kotlin.system.measureTimeMillis

/**
 * Implementação baseada em [FlutterEngineGroup].
 *
 * A escolha do grupo em vez de um [FlutterEngine] avulso é o ponto que decide
 * se o app escala para muitas telas Flutter. Um engine solto carrega o próprio
 * snapshot do Dart e o próprio contexto de GPU; engines derivados de um grupo
 * compartilham os dois, então o segundo em diante custa uma fração do primeiro
 * em memória e em tempo de partida.
 *
 * O trade-off que vem junto: engines do grupo têm **isolates Dart separados**.
 * Nada de estado compartilhado entre telas Flutter — o que é isolamento bom,
 * mas significa que dado comum precisa atravessar a ponte ou ser rebuscado.
 */
class EngineGroupFlutterEngineProvider(
    private val context: Context,
    private val engineGroup: FlutterEngineGroup,
    private val bridge: FlutterBridge,
) : FlutterEngineProvider {

    override fun cacheIdFor(route: String): String = "$CACHE_PREFIX$route"

    override fun engineFor(route: String): FlutterEngine {
        val cacheId = cacheIdFor(route)

        FlutterEngineCache.getInstance().get(cacheId)?.let { cached ->
            Timber.d("engine reaproveitado para %s", route)
            return cached
        }

        lateinit var engine: FlutterEngine
        val elapsed = measureTimeMillis {
            engine = engineGroup.createAndRunEngine(
                context,
                DartExecutor.DartEntrypoint.createDefault(),
                route,
            )
        }

        // O tempo aqui é o que o usuário pagaria em tela branca se a criação
        // acontecesse no momento da navegação. É por isso que existe warmUp.
        Timber.d("engine criado para %s em %d ms", route, elapsed)

        // A ponte precisa ser instalada em cada engine: cada um tem seu
        // proprio isolate Dart, entao canal registrado num nao vale nos outros.
        bridge.attachTo(engine)

        FlutterEngineCache.getInstance().put(cacheId, engine)
        return engine
    }

    override fun warmUp(route: String) {
        engineFor(route)
    }

    private companion object {
        const val CACHE_PREFIX = "enjoei_flutter_engine:"
    }
}
