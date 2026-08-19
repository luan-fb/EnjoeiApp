package com.luan.enjoeitest.navigation

import android.app.Activity
import android.content.Intent
import com.luan.enjoeitest.MainActivity
import com.luan.enjoeitest.ProductListNativeActivity
import com.luan.enjoeitest.flutter.FlutterEngineProvider
import io.flutter.embedding.android.FlutterActivity

/**
 * Despacha cada [Destination] para a stack que sabe renderizá-la.
 *
 * O `when` sobre o selado é exaustivo: destino novo sem tratamento vira erro
 * de compilação, não crash em runtime. É o que impede o arranjo de apodrecer
 * conforme telas são adicionadas.
 */
class DefaultAppNavigator(
    private val flutterEngines: FlutterEngineProvider,
) : AppNavigator {

    override fun navigate(origin: Activity, destination: Destination) {
        when (destination) {
            is NativeDestination -> navigateNative(origin, destination)
            is FlutterDestination -> navigateFlutter(origin, destination)
        }
    }

    private fun navigateNative(origin: Activity, destination: NativeDestination) {
        val target = when (destination) {
            Home -> MainActivity::class.java
            ProductListNative -> ProductListNativeActivity::class.java
        }
        origin.startActivity(Intent(origin, target))
    }

    /**
     * Abre a tela Flutter reaproveitando o engine já aquecido.
     *
     * `withCachedEngine` é o que faz a diferença entre abrir instantâneo e
     * pagar a inicialização na frente do usuário: a `FlutterActivity` apenas
     * se anexa a um engine que já está rodando, em vez de criar um.
     *
     * `engineFor` é chamado antes para garantir que o engine exista — se o
     * warm-up não tiver rodado (ou o sistema tiver derrubado o processo), ele
     * cria na hora em vez de abrir uma tela vazia.
     */
    private fun navigateFlutter(origin: Activity, destination: FlutterDestination) {
        flutterEngines.engineFor(destination.route)

        val intent = FlutterActivity
            .withCachedEngine(flutterEngines.cacheIdFor(destination.route))
            .build(origin)

        origin.startActivity(intent)
    }
}
