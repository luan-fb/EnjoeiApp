import 'package:enjoei_flutter/core/ui/theme/app_theme.dart';
import 'package:flutter/material.dart';
import 'package:go_router_modular/go_router_modular.dart';

/// `ModularApp.router` é um `MaterialApp.router` que já vem com o
/// `Modular.routerConfig` ligado — por isso `Modular.configure` precisa
/// rodar antes, no `main`.
///
/// O tema de verdade (paleta e tipografia do Enjoei) entra na Fase 6.
class AppWidget extends StatelessWidget {
  const AppWidget({super.key});

  @override
  Widget build(BuildContext context) => ModularApp.router(
    title: 'Enjoei',
    debugShowCheckedModeBanner: false,
    theme: AppTheme.light,
  );
}
