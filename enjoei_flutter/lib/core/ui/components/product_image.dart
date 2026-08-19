import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:flutter/material.dart';

/// Única porta de entrada para imagem remota no app.
///
/// Existe para isolar uma decisão que foi imposta de fora: este módulo Flutter
/// roda embarcado num app Android que usa AGP 9, e o tooling de add-to-app do
/// Flutter quebra quando o módulo tem plugins com código nativo. Isso obrigou
/// a remover o `cached_network_image`, que puxava `path_provider` e `sqflite`
/// por baixo.
///
/// O custo é concreto: o `ImageCache` do Flutter é **em memória**, não em
/// disco. As fotos são rebaixadas a cada sessão nova — perceptível num grid
/// de produtos.
///
/// Concentrar isso aqui é o que torna a decisão reversível: no dia em que o
/// Flutter suportar AGP 9, voltar a ter cache em disco é mexer neste arquivo,
/// não nos componentes que desenham produto.
class ProductImage extends StatelessWidget {
  const ProductImage({required this.url, super.key});

  final String url;

  @override
  Widget build(BuildContext context) {
    return Image.network(
      url,
      fit: BoxFit.cover,
      // Enquanto carrega e quando falha, cai na cor do shimmer — o card nunca
      // pisca branco nem mostra ícone de erro em cima da grade.
      loadingBuilder: (context, child, progress) =>
          progress == null ? child : const ColoredBox(color: AppColors.shimmer),
      errorBuilder: (context, error, stackTrace) =>
          const ColoredBox(color: AppColors.shimmer),
    );
  }
}
