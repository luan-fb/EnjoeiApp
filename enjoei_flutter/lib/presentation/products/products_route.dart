import 'package:flutter/widgets.dart';
import 'package:go_router_modular/go_router_modular.dart';

/// Constantes de path/name da feature. Sem navegação, sem `context`.
///
/// Convenção do go_router_modular: sufixo `*Module` para o ponto de montagem
/// no módulo pai, `*Named` para o nome da rota, `param$x` para chave de
/// parâmetro. Centralizar as strings aqui é o que permite a Regra 1
/// (navegar só por nome) — o path vira detalhe de um arquivo só.
class ProductsRouteRelative {
  ProductsRouteRelative._();

  /// Onde este módulo é montado dentro do AppModule.
  static const String productsModule = '/';

  /// Path relativo dentro do módulo.
  static const String products = '/';
  static const String productsNamed = 'products';
}

/// Superfície de navegação da feature. Único lugar que chama
/// `goNamed`/`pushNamed` para chegar aqui.
///
/// Hoje o app tem uma tela só e ninguém navega para ela — a classe existe
/// porque é o contrato que a próxima rota vai seguir, e porque deixar o
/// primeiro `context.go('/raw')` entrar é como a convenção morre.
class ProductsRoute {
  ProductsRoute.of(this.context);

  final BuildContext context;

  void go() => context.goNamed(ProductsRouteRelative.productsNamed);
}
