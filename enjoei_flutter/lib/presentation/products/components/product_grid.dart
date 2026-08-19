import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:enjoei_flutter/presentation/products/components/product_card.dart';
import 'package:flutter/material.dart';

/// Porte do `ProductGrid`.
///
/// Dois pontos onde Flutter obriga a mudar de ferramenta:
///
/// - **Rodapé de largura cheia.** No Compose bastava
///   `item(span = { GridItemSpan(maxLineSpan) })` dentro do `LazyVerticalGrid`.
///   `GridView` não mistura spans, então a solução é descer um nível: um
///   `CustomScrollView` com `SliverGrid` para os cards e `SliverToBoxAdapter`
///   para o rodapé. Slivers são o modelo que o `GridView` esconde.
/// - **Detecção de fim de lista.** `snapshotFlow` sobre `layoutInfo` não tem
///   par. O gatilho aqui é o `itemBuilder` alcançar o índice de prefetch —
///   mesma semântica de "faltam N itens para o fim", agendado para depois do
///   frame porque disparar carga durante o build é proibido.
class ProductGrid extends StatelessWidget {
  const ProductGrid({
    required this.items,
    required this.isLoadingNextPage,
    required this.pageError,
    required this.onLoadMore,
    required this.onRetryNextPage,
    super.key,
  });

  static const int _prefetchDistance = 4;

  final List<Product> items;
  final bool isLoadingNextPage;
  final bool pageError;
  final VoidCallback onLoadMore;
  final VoidCallback onRetryNextPage;

  @override
  Widget build(BuildContext context) {
    return CustomScrollView(
      slivers: [
        SliverPadding(
          padding: const EdgeInsets.all(20),
          sliver: SliverGrid.builder(
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 2,
              crossAxisSpacing: 8,
              mainAxisSpacing: 10,
            ),
            itemCount: items.length,
            itemBuilder: (context, index) {
              if (index >= items.length - 1 - _prefetchDistance) {
                WidgetsBinding.instance.addPostFrameCallback(
                  (_) => onLoadMore(),
                );
              }

              // A key por id é o par do `key = { items[index].id }` do
              // LazyVerticalGrid: preserva o estado do item quando a lista
              // muda de ordem ou recebe itens novos.
              final product = items[index];
              return ProductCard(
                key: ValueKey(product.id),
                product: product,
              );
            },
          ),
        ),
        if (pageError)
          SliverToBoxAdapter(child: _PageErrorFooter(onRetry: onRetryNextPage))
        else if (isLoadingNextPage)
          const SliverToBoxAdapter(child: _PageLoadingFooter()),
      ],
    );
  }
}

class _PageLoadingFooter extends StatelessWidget {
  const _PageLoadingFooter();

  @override
  Widget build(BuildContext context) {
    return const Padding(
      padding: EdgeInsets.symmetric(vertical: 16),
      child: Center(
        child: CircularProgressIndicator(color: AppColors.brandPurple),
      ),
    );
  }
}

class _PageErrorFooter extends StatelessWidget {
  const _PageErrorFooter({required this.onRetry});

  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(
            Strings.loadMoreError,
            style: AppTypography.bodyMedium.copyWith(color: AppColors.muted),
          ),
          Padding(
            padding: const EdgeInsets.only(left: 8),
            child: GestureDetector(
              onTap: onRetry,
              child: Text(Strings.tryAgain, style: AppTypography.clearSearch),
            ),
          ),
        ],
      ),
    );
  }
}
