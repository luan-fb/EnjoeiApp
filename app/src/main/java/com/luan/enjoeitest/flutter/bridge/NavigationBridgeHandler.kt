package com.luan.enjoeitest.flutter.bridge

import com.luan.enjoeitest.navigation.AppNavigator
import com.luan.enjoeitest.navigation.CurrentActivityHolder
import com.luan.enjoeitest.navigation.Destination
import com.luan.enjoeitest.navigation.Home
import com.luan.enjoeitest.navigation.ProductListNative
import io.flutter.plugin.common.MethodChannel

/**
 * Deixa o lado Dart pedir navegação para telas nativas.
 *
 * Fecha o círculo da ponte: o nativo já abre telas Flutter pelo
 * [AppNavigator], e agora o Flutter abre telas nativas pelo mesmo navegador.
 * Os dois sentidos passam pelo mesmo lugar, então a regra de como se navega
 * neste app continua tendo uma implementação só.
 *
 * [navigator] chega como função, não como instância, para quebrar um ciclo:
 * a ponte precisa dos handlers, este handler precisa do navegador, o navegador
 * precisa do provedor de engine, e o provedor precisa da ponte. Resolver o
 * navegador só na hora de usar corta o ciclo no ponto mais honesto — o handler
 * de fato não precisa dele para existir, só para tratar uma chamada.
 */
class NavigationBridgeHandler(
    private val navigator: () -> AppNavigator,
    private val activityHolder: CurrentActivityHolder,
) : BridgeHandler {

    override val channel: String = CHANNEL

    override fun handle(
        method: String,
        arguments: Any?,
        result: MethodChannel.Result,
    ) {
        when (method) {
            METHOD_NAVIGATE -> navigate(arguments, result)
            else -> result.notImplemented()
        }
    }

    private fun navigate(arguments: Any?, result: MethodChannel.Result) {
        val key = (arguments as? Map<*, *>)?.get(ARG_DESTINATION) as? String
        if (key == null) {
            result.error(ERROR_BAD_ARGS, "esperado '$ARG_DESTINATION' (String)", null)
            return
        }

        val destination = destinationFor(key)
        if (destination == null) {
            result.error(ERROR_UNKNOWN_DESTINATION, "destino desconhecido: $key", null)
            return
        }

        // Sem Activity em primeiro plano não há de onde iniciar a próxima.
        // Acontece se o Dart disparar navegação com o app em background.
        val origin = activityHolder.current()
        if (origin == null) {
            result.error(ERROR_NO_ACTIVITY, "nenhuma Activity em primeiro plano", null)
            return
        }

        navigator().navigate(origin, destination)
        result.success(null)
    }

    /**
     * Traduz a chave vinda do Dart para um destino tipado.
     *
     * Adicionar uma tela navegável a partir do Flutter é uma linha aqui — o
     * resto da ponte não muda.
     */
    private fun destinationFor(key: String): Destination? = when (key) {
        DESTINATION_HOME -> Home
        DESTINATION_PRODUCT_LIST_NATIVE -> ProductListNative
        else -> null
    }

    private companion object {
        const val CHANNEL = "enjoei/navigation"
        const val METHOD_NAVIGATE = "navigate"
        const val ARG_DESTINATION = "destination"

        const val DESTINATION_HOME = "home"
        const val DESTINATION_PRODUCT_LIST_NATIVE = "product-list-native"

        const val ERROR_BAD_ARGS = "BAD_ARGUMENTS"
        const val ERROR_UNKNOWN_DESTINATION = "UNKNOWN_DESTINATION"
        const val ERROR_NO_ACTIVITY = "NO_FOREGROUND_ACTIVITY"
    }
}
