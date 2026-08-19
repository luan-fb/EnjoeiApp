import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_theme.dart';
import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:enjoei_flutter/presentation/products/components/error_state.dart';
import 'package:enjoei_flutter/presentation/products/components/loading_grid.dart';
import 'package:enjoei_flutter/presentation/products/components/product_card.dart';
import 'package:enjoei_flutter/presentation/products/components/search_empty_state.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:enjoei_flutter/presentation/products/screen/product_list_screen.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:google_fonts/google_fonts.dart';

/// Porte do `ProductListScreenTest.kt` (androidTest). No Android esses cinco
/// testes exigiam device ou emulador; aqui rodam na JVM do Dart junto com o
/// resto da suíte, em milissegundos.
///
/// Testam só o roteamento estado → visual. A árvore de decisão já está coberta
/// nos 20 testes do Cubit — repetir aqui seria testar duas vezes a mesma coisa.
Product _product(int id) => Product(
  id: id,
  title: 'produto $id',
  imageUrl: 'https://example.invalid/$id.jpg',
  listedPrice: 80,
  salePrice: 56,
  discountPercent: 30,
);

void main() {
  setUpAll(() {
    // Sem isso o google_fonts tenta baixar Montserrat pela rede durante o
    // teste. Desligado, ele cai na fonte padrão — o layout muda um pouco, e
    // é por isso que estes testes checam presença de widget, nunca pixels.
    GoogleFonts.config.allowRuntimeFetching = false;
  });

  Future<void> pumpContent(
    WidgetTester tester,
    ProductListState state, {
    ValueChanged<String>? onQueryChanged,
  }) async {
    await tester.pumpWidget(
      MaterialApp(
        theme: AppTheme.light,
        home: ProductListContent(
          state: state,
          onQueryChanged: onQueryChanged ?? (_) {},
          onLoadMore: () {},
          onRetryInitial: () {},
          onRetryNextPage: () {},
        ),
      ),
    );
  }

  testWidgets('loading inicial mostra o grid de skeleton e nenhum erro', (
    tester,
  ) async {
    await pumpContent(tester, const ProductListState(isInitialLoading: true));

    expect(find.byType(LoadingGrid), findsOneWidget);
    expect(find.byType(ErrorState), findsNothing);
    expect(find.byType(ProductCard), findsNothing);
  });

  testWidgets('sucesso mostra os produtos e esconde o loading', (tester) async {
    await pumpContent(
      tester,
      ProductListState(items: [_product(1), _product(2), _product(3)]),
    );

    expect(find.byType(ProductCard), findsNWidgets(3));
    expect(find.byType(LoadingGrid), findsNothing);
  });

  testWidgets('busca vazia mostra o estado vazio com botão de limpar', (
    tester,
  ) async {
    await pumpContent(
      tester,
      const ProductListState(query: 'guitarra'),
    );

    expect(find.byType(SearchEmptyState), findsOneWidget);
    expect(find.text(Strings.searchEmptyMessage), findsOneWidget);
    // "limpar busca" aparece duas vezes: no botão do estado vazio e ao lado
    // do campo de busca, que fica visível porque a query não está vazia.
    expect(find.text(Strings.clearSearch), findsNWidgets(2));
  });

  testWidgets('erro inicial mostra o estado de erro com botão de retry', (
    tester,
  ) async {
    await pumpContent(tester, const ProductListState(isError: true));

    expect(find.byType(ErrorState), findsOneWidget);
    expect(find.text(Strings.errorTitle), findsOneWidget);
    expect(find.text(Strings.tryAgain), findsOneWidget);
    expect(find.byType(ProductCard), findsNothing);
  });

  testWidgets('digitar na busca dispara onQueryChanged', (tester) async {
    final typed = <String>[];

    await pumpContent(
      tester,
      const ProductListState(),
      onQueryChanged: typed.add,
    );

    await tester.enterText(find.byKey(const Key('search_field')), 'vestido');

    expect(typed, ['vestido']);
  });

  testWidgets('erro de página aparece no rodapé sem derrubar a lista', (
    tester,
  ) async {
    await pumpContent(
      tester,
      ProductListState(items: [_product(1)], pageError: true),
    );

    expect(find.byType(ProductCard), findsOneWidget);
    expect(find.text(Strings.loadMoreError), findsOneWidget);
    expect(find.byType(ErrorState), findsNothing, reason: 'Regra 9');
  });
}
