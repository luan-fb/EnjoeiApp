import 'dart:async';

import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/core/common/string_extensions.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:enjoei_flutter/domain/usecase/get_liked_products_use_case.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

/// Porte da `ProductListViewModel`. O `emit` faz o papel do `_uiState.update`,
/// e `state` o do `StateFlow`.
///
/// Duas divergências deliberadas do Kotlin, ambas por causa de como Dart
/// funciona:
///
/// - **A carga inicial não roda no construtor.** No Kotlin ela ficava no
///   `init { }`. Aqui é `loadInitial()` explícito, chamado por quem cria o
///   Cubit: com `bloc_test`, estado emitido dentro do construtor acontece
///   antes do teste começar a escutar e some.
/// - **`debounce` com `Timer`, não com `Flow.debounce`.** Não existe operador
///   equivalente sobre Cubit. `Timer` cancelável é o mínimo que resolve, sem
///   trocar Cubit por Bloc só para ganhar `EventTransformer`.
class ProductListCubit extends Cubit<ProductListState> {
  ProductListCubit(this._getLikedProducts)
    : super(const ProductListState(isInitialLoading: true));

  static const int _initialPage = 1;
  static const Duration _debounceDuration = Duration(milliseconds: 300);

  final GetLikedProductsUseCase _getLikedProducts;

  /// Lista completa carregada da API — a fonte da busca local (Regra 6).
  /// Fica fora do state porque a tela nunca desenha ela, só o recorte filtrado.
  List<Product> _allItems = const [];

  /// Cursor da paginação. `null` = acabou (Regra 1).
  int? _nextPage;

  Timer? _debounce;

  Future<void> loadInitial() async {
    emit(state.copyWith(isInitialLoading: true, isError: false));

    final result = await _getLikedProducts(_initialPage);
    // Sem cancelamento estruturado em Dart: se o Cubit fechou durante o await,
    // emitir aqui lança. É o substituto do CancellationException do Kotlin.
    if (isClosed) return;

    switch (result) {
      case Success(:final data):
        _applyInitialSuccess(data);
      case Failure():
        emit(state.copyWith(isInitialLoading: false, isError: true));
    }
  }

  /// Regra 10: só age se a carga inicial falhou.
  Future<void> retry() async {
    if (!state.isError) return;
    await loadInitial();
  }

  Future<void> loadNextPage() async {
    final cursor = _nextPage;
    if (cursor == null) return;

    // Regra 5 (concorrência) + Regra 4 (paginação pausa durante busca).
    if (state.isLoadingNextPage ||
        state.endReached ||
        state.query.trim().isNotEmpty) {
      return;
    }

    emit(state.copyWith(isLoadingNextPage: true, pageError: false));

    final result = await _getLikedProducts(cursor);
    if (isClosed) return;

    switch (result) {
      case Success(:final data):
        _applyPageSuccess(data);
      case Failure():
        // Regra 2: o cursor NÃO avança. Chamar loadNextPage de novo re-pede
        // a mesma página em vez de pular.
        emit(state.copyWith(isLoadingNextPage: false, pageError: true));
    }
  }

  void onQueryChanged(String query) {
    // A query entra no state na hora, para o campo de texto responder ao
    // toque; só a filtragem é que espera o debounce (Regra 7).
    emit(state.copyWith(query: query));

    _debounce?.cancel();
    _debounce = Timer(_debounceDuration, () {
      if (isClosed) return;
      emit(state.copyWith(items: _filter(_allItems, query)));
    });
  }

  void _applyInitialSuccess(PagedProducts page) {
    _allItems = page.items;
    _nextPage = page.nextPage;

    emit(
      state.copyWith(
        isInitialLoading: false,
        isError: false,
        endReached: page.nextPage == null,
        items: _filter(_allItems, state.query),
      ),
    );
  }

  void _applyPageSuccess(PagedProducts page) {
    _allItems = _dedupById([..._allItems, ...page.items]);
    _nextPage = page.nextPage;

    emit(
      state.copyWith(
        isLoadingNextPage: false,
        pageError: false,
        endReached: page.nextPage == null,
        items: _filter(_allItems, state.query),
      ),
    );
  }

  /// Regra 3. A lista "liked" é mutável no servidor, então o mesmo produto
  /// pode voltar em duas páginas — sem isso ele apareceria duplicado.
  ///
  /// `seen.add` devolve `false` quando o id já estava no Set, o que faz o
  /// `where` descartar a repetição mantendo a primeira ocorrência. É o
  /// `distinctBy { it.id }` do Kotlin.
  List<Product> _dedupById(List<Product> items) {
    final seen = <int>{};
    return items.where((product) => seen.add(product.id)).toList();
  }

  /// Regra 6 + 8: busca local, sem acento e sem case.
  List<Product> _filter(List<Product> items, String query) {
    if (query.trim().isEmpty) return items;

    final needle = query.normalizeForSearch();
    return items
        .where((product) => product.title.normalizeForSearch().contains(needle))
        .toList();
  }

  @override
  Future<void> close() {
    _debounce?.cancel();
    return super.close();
  }
}
