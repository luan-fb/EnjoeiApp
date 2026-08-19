package com.luan.enjoeitest.flutter

/**
 * Rotas que o módulo Flutter sabe resolver.
 *
 * Estas strings existem dos dois lados da ponte: aqui, e em
 * `ProductsRouteRelative` no Dart. É o único ponto do arranjo com duas fontes
 * da verdade, e por isso está isolado num arquivo só — se divergirem, a
 * navegação falha em runtime sem erro de compilação em nenhum dos lados.
 *
 * Um esquema de codegen (Pigeon, por exemplo) eliminaria a duplicação gerando
 * as constantes para Kotlin e Dart a partir de um schema único. Ficou de fora
 * por ora porque o Enjoei usa MethodChannel direto, e alinhar com a stack do
 * time vale mais do que a segurança extra num app de duas telas.
 */
object FlutterRoutes {
    /** Listagem de produtos, a mesma tela que existe em Compose. */
    const val PRODUCTS = "/products"
}
