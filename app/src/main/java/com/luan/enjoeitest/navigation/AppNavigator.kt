package com.luan.enjoeitest.navigation

import android.app.Activity

/**
 * Ponto único de navegação do app.
 *
 * Todo destino passa por aqui, nativo ou Flutter. O call-site escreve
 * `navigator.navigate(activity, ProductListFlutter)` e não sabe — nem precisa
 * saber — que aquilo abre uma `FlutterActivity` anexada a um engine aquecido.
 */
interface AppNavigator {

    /**
     * Abre [destination] a partir de [origin].
     *
     * A Activity vem por parâmetro em vez de ficar guardada no navegador:
     * segurar Activity em singleton é vazamento de memória esperando
     * acontecer, e o chamador sempre tem uma à mão.
     */
    fun navigate(origin: Activity, destination: Destination)
}
