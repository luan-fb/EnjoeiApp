package com.luan.enjoeitest.navigation

import com.luan.enjoeitest.flutter.FlutterRoutes

/**
 * Um destino navegável do app, independente de quem o renderiza.
 *
 * Esta é a peça central do arranjo híbrido. Sem ela, cada call-site precisaria
 * saber se a tela é Compose ou Flutter — e essa informação vazaria para
 * dezenas de lugares, tornando "migrar a tela X para Flutter" uma mudança
 * espalhada em vez de local.
 *
 * Com o selado, trocar a stack de uma tela é mudar de qual sub-interface o
 * destino herda. Quem chama `navigate(ProductListFlutter)` continua igual.
 */
sealed interface Destination

/** Renderizado por Compose, dentro de uma Activity do próprio app. */
sealed interface NativeDestination : Destination

/**
 * Renderizado pelo módulo Flutter.
 *
 * [route] é o caminho que o `go_router_modular` resolve do outro lado — e a
 * mesma string usada como chave do engine no cache, para que cada rota tenha
 * seu engine aquecido.
 */
sealed interface FlutterDestination : Destination {
    val route: String
}

// --------------------------------------------------------------------------
// Destinos do app
// --------------------------------------------------------------------------

/** Vitrine: a tela inicial nativa, com acesso às duas implementações. */
data object Home : NativeDestination

/** Listagem de produtos em Compose. */
data object ProductListNative : NativeDestination

/** A mesma listagem, em Flutter. */
data object ProductListFlutter : FlutterDestination {
    override val route: String = FlutterRoutes.PRODUCTS
}
