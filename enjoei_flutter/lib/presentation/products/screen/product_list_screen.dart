import 'package:enjoei_flutter/core/ui/components/enjoei_header.dart';
import 'package:enjoei_flutter/presentation/products/components/error_state.dart';
import 'package:enjoei_flutter/presentation/products/components/loading_grid.dart';
import 'package:enjoei_flutter/presentation/products/components/product_grid.dart';
import 'package:enjoei_flutter/presentation/products/components/search_bar.dart';
import 'package:enjoei_flutter/presentation/products/components/search_empty_state.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_cubit.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

/// Porte do `ProductListScreen`.
///
/// A separação do Kotlin se mantém: este widget só liga o Cubit, e
/// [ProductListContent] recebe estado e callbacks. É o que permite testar os
/// quatro estados sem subir DI nenhuma.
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
    widget.cubit.loadInitial();
  }

  @override
  void dispose() {
    widget.cubit.close();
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
    super.key,
  });

  final ProductListState state;
  final ValueChanged<String> onQueryChanged;
  final VoidCallback onLoadMore;
  final VoidCallback onRetryInitial;
  final VoidCallback onRetryNextPage;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: const EnjoeiHeader(),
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
