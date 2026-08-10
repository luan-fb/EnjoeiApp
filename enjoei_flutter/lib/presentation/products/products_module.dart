import 'package:dio/dio.dart';
import 'package:enjoei_flutter/core/config/api_config.dart';
import 'package:enjoei_flutter/data/remote/api/product_api.dart';
import 'package:enjoei_flutter/data/remote/image_url_builder.dart';
import 'package:enjoei_flutter/data/remote/mapper/product_mapper.dart';
import 'package:enjoei_flutter/data/repository/product_repository_impl.dart';
import 'package:enjoei_flutter/domain/repository/product_repository.dart';
import 'package:enjoei_flutter/domain/usecase/get_liked_products_use_case.dart';
import 'package:enjoei_flutter/presentation/products/products_route.dart';
import 'package:enjoei_flutter/presentation/products/screen/product_list_screen.dart';
import 'package:go_router_modular/go_router_modular.dart';

/// Módulo da feature: registra as dependências dela e declara suas rotas.
///
/// É o `ProductsModule` do Koin e a entrada de navegação, no mesmo arquivo —
/// a diferença conceitual mais forte em relação ao Android, onde DI e
/// navegação são sistemas separados. Aqui os binds vivem e morrem com o
/// módulo: sair da rota dispara o dispose automático.
class ProductsModule extends Module {
  @override
  void binds(Injector i) {
    i
      // Services
      ..addSingleton<ImageUrlBuilder>(
        (i) => const ImageUrlBuilder(baseUrl: ApiConfig.photoBaseUrl),
      )
      // DataSources
      ..addSingleton<ProductApi>((i) => ProductApi(i.get<Dio>()))
      ..addSingleton<ProductMapper>(
        (i) => ProductMapper(i.get<ImageUrlBuilder>()),
      )
      // Repositories
      ..addSingleton<ProductRepository>(
        (i) => ProductRepositoryImpl(
          api: i.get<ProductApi>(),
          mapper: i.get<ProductMapper>(),
        ),
      )
      // UseCases
      ..addSingleton<GetLikedProductsUseCase>(
        (i) => GetLikedProductsUseCase(i.get<ProductRepository>()),
      );
  }

  @override
  List<ModularRoute> get routes => [
    ChildRoute(
      ProductsRouteRelative.products,
      name: ProductsRouteRelative.productsNamed,
      child: (context, state) => ProductListScreen(
        getLikedProducts: Modular.get<GetLikedProductsUseCase>(),
      ),
    ),
  ];
}
