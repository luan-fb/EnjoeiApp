import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:equatable/equatable.dart';

/// Estado único da tela, imutável — o par do `ProductListUiState` do Kotlin.
///
/// Sem `ImmutableList` como no Compose: lá a lista imutável era o que fazia o
/// runtime pular a recomposição. Em Flutter, o `==` do Equatable já decide se
/// o `BlocBuilder` reconstrói, e a lista entra nesse `==` por identidade.
class ProductListState extends Equatable {
  const ProductListState({
    this.isInitialLoading = false,
    this.isLoadingNextPage = false,
    this.isError = false,
    this.pageError = false,
    this.endReached = false,
    this.query = '',
    this.items = const [],
  });

  final bool isInitialLoading;
  final bool isLoadingNextPage;
  final bool isError;
  final bool pageError;
  final bool endReached;
  final String query;
  final List<Product> items;

  bool get isSearchEmpty =>
      query.trim().isNotEmpty && items.isEmpty && !isInitialLoading;

  ProductListState copyWith({
    bool? isInitialLoading,
    bool? isLoadingNextPage,
    bool? isError,
    bool? pageError,
    bool? endReached,
    String? query,
    List<Product>? items,
  }) => ProductListState(
    isInitialLoading: isInitialLoading ?? this.isInitialLoading,
    isLoadingNextPage: isLoadingNextPage ?? this.isLoadingNextPage,
    isError: isError ?? this.isError,
    pageError: pageError ?? this.pageError,
    endReached: endReached ?? this.endReached,
    query: query ?? this.query,
    items: items ?? this.items,
  );

  @override
  List<Object?> get props => [
    isInitialLoading,
    isLoadingNextPage,
    isError,
    pageError,
    endReached,
    query,
    items,
  ];
}
