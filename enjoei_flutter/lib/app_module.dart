import 'package:dio/dio.dart';
import 'package:enjoei_flutter/core/config/api_config.dart';
import 'package:enjoei_flutter/presentation/products/products_module.dart';
import 'package:enjoei_flutter/presentation/products/products_route.dart';
import 'package:go_router_modular/go_router_modular.dart';

/// Raiz da composição: binds que valem para o app inteiro e a montagem de
/// cada feature.
///
/// Só o `Dio` mora aqui — é o único objeto realmente app-wide. Tudo que é
/// específico de produtos fica no `ProductsModule`, para ser criado e
/// descartado junto com a rota.
class AppModule extends Module {
  @override
  void binds(Injector i) {
    // Services
    // Bind único, então `.` direto — o cascade (`..`) da convenção do pacote
    // só se paga com dois ou mais, e com um o lint
    // avoid_single_cascade_in_expression_statements reclama com razão.
    i.addSingleton<Dio>(
      (i) => Dio(
        BaseOptions(
          baseUrl: ApiConfig.baseUrl,
          connectTimeout: ApiConfig.connectTimeout,
          receiveTimeout: ApiConfig.receiveTimeout,
        ),
      ),
    );
  }

  @override
  List<ModularRoute> get routes => [
    ModuleRoute(ProductsRouteRelative.productsModule, module: ProductsModule()),
  ];
}
