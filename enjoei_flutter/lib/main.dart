import 'package:enjoei_flutter/app_module.dart';
import 'package:enjoei_flutter/app_widget.dart';
import 'package:enjoei_flutter/presentation/products/products_route.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:go_router_modular/go_router_modular.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  // Registra binds e rotas antes do primeiro frame. Os logs ficam ricos em
  // debug e completamente silenciosos em release.
  await Modular.configure(
    appModule: AppModule(),
    initialRoute: ProductsRouteRelative.productsModule,
    debugLogDiagnostics: kDebugMode,
    debugLogDiagnosticsGoRouter: kDebugMode,
    debugLogEventBus: kDebugMode,
  );

  runApp(const AppWidget());
}
