import 'dart:async';

import 'package:enjoei_flutter/core/bridge/native_navigator.dart';
import 'package:enjoei_flutter/core/ui/components/enjoei_header.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:enjoei_flutter/presentation/products/components/error_state.dart';
import 'package:enjoei_flutter/presentation/products/components/loading_grid.dart';
import 'package:enjoei_flutter/presentation/products/components/product_grid.dart';
import 'package:enjoei_flutter/presentation/products/components/search_bar.dart';
import 'package:enjoei_flutter/presentation/products/components/search_empty_state.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_cubit.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

class ProductListScreen extends StatefulWidget {
  const ProductListScreen({required this.cubit, super.key});

  final ProductListCubit cubit;

  @override
  State<ProductListScreen> createState() => _ProductListScreenState();
}

class _ProductListScreenState extends State<ProductListScreen> {
  @override
  void initState() {
    super.initState();
    // `unawaited` explicita que o Future é fire-and-forget de propósito:
    // initState não pode ser async, e o resultado chega pelo state.
    unawaited(widget.cubit.loadInitial());
  }

  @override
  void dispose() {
    unawaited(widget.cubit.close());
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return BlocProvider<ProductListCubit>.value(
      value: widget.cubit,
      child: BlocBuilder<ProductListCubit, ProductListState>(
        builder: (context, state) => ProductListContent(
          state: state,
          onQueryChanged: widget.cubit.onQueryChanged,
          onLoadMore: widget.cubit.loadNextPage,
          onRetryInitial: widget.cubit.retry,
          onRetryNextPage: widget.cubit.loadNextPage,
          // Nesta branch o módulo roda sempre embarcado no app nativo, então
          // o atalho é incondicional. Na branch `flutter`, onde o app roda
          // sozinho, esta linha não existe — o canal não teria host do outro
          // lado e a chamada falharia com MissingPluginException.
          onOpenNative: () => unawaited(
            const NativeNavigator().navigateTo(
              NativeDestination.productListNative,
            ),
          ),
        ),
      ),
    );
  }
}

@visibleForTesting
class ProductListContent extends StatelessWidget {
  const ProductListContent({
    required this.state,
    required this.onQueryChanged,
    required this.onLoadMore,
    required this.onRetryInitial,
    required this.onRetryNextPage,
    this.onOpenNative,
    super.key,
  });

  final ProductListState state;
  final ValueChanged<String> onQueryChanged;
  final VoidCallback onLoadMore;
  final VoidCallback onRetryInitial;
  final VoidCallback onRetryNextPage;

  /// Atalho para a versão Compose da mesma tela.
  ///
  /// Nulo quando o app Flutter roda sozinho — só o arranjo híbrido preenche.
  final VoidCallback? onOpenNative;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: EnjoeiHeader(
        action: onOpenNative == null
            ? null
            : GestureDetector(
                onTap: onOpenNative,
                child: Text('ver em compose', style: AppTypography.clearSearch),
              ),
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 12),
            child: ProductSearchBar(
              query: state.query,
              onQueryChanged: onQueryChanged,
            ),
          ),
          Expanded(child: _body()),
        ],
      ),
    );
  }

  Widget _body() {
    if (state.isInitialLoading) return const LoadingGrid();
    if (state.isError) return ErrorState(onRetry: onRetryInitial);
    if (state.isSearchEmpty) {
      return SearchEmptyState(onClearSearch: () => onQueryChanged(''));
    }

    return ProductGrid(
      items: state.items,
      isLoadingNextPage: state.isLoadingNextPage,
      pageError: state.pageError,
      onLoadMore: onLoadMore,
      onRetryNextPage: onRetryNextPage,
    );
  }
}
