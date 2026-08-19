import 'package:bloc_test/bloc_test.dart';
import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:enjoei_flutter/domain/usecase/get_liked_products_use_case.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_cubit.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:mocktail/mocktail.dart';

class _MockGetLikedProducts extends Mock implements GetLikedProductsUseCase {}

Product _product(int id, [String title = 'produto']) => Product(
  id: id,
  title: '$title $id',
  imageUrl: 'https://img/$id',
  listedPrice: 100,
  salePrice: 80,
  discountPercent: 20,
);

PagedProducts _page(List<Product> items, {int? nextPage}) =>
    PagedProducts(items: items, nextPage: nextPage);

/// Espera passar o debounce da busca.
///
/// O Kotlin usava tempo virtual (`advanceTimeBy`) do dispatcher de teste. Em
/// Dart o `Timer` do Cubit roda no relógio real, então o equivalente prático
/// é o `wait:` do bloc_test — 300ms de debounce + folga.
const _pastDebounce = Duration(milliseconds: 400);

void main() {
  late _MockGetLikedProducts getLikedProducts;

  setUp(() => getLikedProducts = _MockGetLikedProducts());

  ProductListCubit build() => ProductListCubit(getLikedProducts);

  group('carga inicial', () {
    blocTest<ProductListCubit, ProductListState>(
      'sucesso preenche a lista e guarda o cursor',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async => Success(_page([_product(1), _product(2)], nextPage: 2)),
      ),
      build: build,
      act: (cubit) => cubit.loadInitial(),
      expect: () => [
        const ProductListState(isInitialLoading: true),
        ProductListState(items: [_product(1), _product(2)]),
      ],
    );

    blocTest<ProductListCubit, ProductListState>(
      'next_page null marca endReached',
      setUp: () => when(
        () => getLikedProducts(1),
      ).thenAnswer((_) async => Success(_page([_product(1)]))),
      build: build,
      act: (cubit) => cubit.loadInitial(),
      verify: (cubit) => expect(cubit.state.endReached, isTrue),
    );

    blocTest<ProductListCubit, ProductListState>(
      'erro liga isError e desliga o loading',
      setUp: () => when(
        () => getLikedProducts(1),
      ).thenAnswer((_) async => Failure(Exception('sem rede'))),
      build: build,
      act: (cubit) => cubit.loadInitial(),
      expect: () => [
        const ProductListState(isInitialLoading: true),
        const ProductListState(isError: true),
      ],
    );
  });

  group('retry', () {
    blocTest<ProductListCubit, ProductListState>(
      'não faz nada quando não houve erro',
      build: build,
      act: (cubit) => cubit.retry(),
      expect: () => <ProductListState>[],
      verify: (_) => verifyNever(() => getLikedProducts(any())),
    );

    blocTest<ProductListCubit, ProductListState>(
      'recarrega quando houve erro',
      setUp: () => when(
        () => getLikedProducts(1),
      ).thenAnswer((_) async => Failure(Exception('sem rede'))),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        when(
          () => getLikedProducts(1),
        ).thenAnswer((_) async => Success(_page([_product(1)], nextPage: 2)));
        await cubit.retry();
      },
      verify: (cubit) {
        expect(cubit.state.isError, isFalse);
        expect(cubit.state.items, hasLength(1));
      },
    );
  });

  group('paginação', () {
    blocTest<ProductListCubit, ProductListState>(
      'anexa a página seguinte e avança o cursor',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1)], nextPage: 2)),
        );
        when(() => getLikedProducts(2)).thenAnswer(
          (_) async => Success(_page([_product(2)], nextPage: 3)),
        );
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        await cubit.loadNextPage();
      },
      verify: (cubit) {
        expect(cubit.state.items.map((p) => p.id), [1, 2]);
        expect(cubit.state.endReached, isFalse);
      },
    );

    blocTest<ProductListCubit, ProductListState>(
      'deduplica por id ao anexar',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1), _product(2)], nextPage: 2)),
        );
        // A lista "liked" muda no servidor: o id 2 volta na página seguinte.
        when(() => getLikedProducts(2)).thenAnswer(
          (_) async => Success(_page([_product(2), _product(3)], nextPage: 3)),
        );
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        await cubit.loadNextPage();
      },
      verify: (cubit) => expect(cubit.state.items.map((p) => p.id), [1, 2, 3]),
    );

    blocTest<ProductListCubit, ProductListState>(
      'não pagina depois de endReached',
      setUp: () => when(
        () => getLikedProducts(1),
      ).thenAnswer((_) async => Success(_page([_product(1)]))),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        await cubit.loadNextPage();
      },
      verify: (_) => verifyNever(() => getLikedProducts(2)),
    );

    blocTest<ProductListCubit, ProductListState>(
      'erro de página não vira erro de tela e mantém a lista',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1)], nextPage: 2)),
        );
        when(
          () => getLikedProducts(2),
        ).thenAnswer((_) async => Failure(Exception('timeout')));
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        await cubit.loadNextPage();
      },
      verify: (cubit) {
        expect(cubit.state.pageError, isTrue);
        expect(cubit.state.isError, isFalse, reason: 'Regra 9');
        expect(cubit.state.items, hasLength(1));
      },
    );

    blocTest<ProductListCubit, ProductListState>(
      'retry de página re-pede a mesma página, sem pular o cursor',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1)], nextPage: 2)),
        );
        when(
          () => getLikedProducts(2),
        ).thenAnswer((_) async => Failure(Exception('timeout')));
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        await cubit.loadNextPage();
        await cubit.loadNextPage();
      },
      // Regra 2: o cursor não avançou no erro, então a página 2 é pedida duas
      // vezes e a 3 nunca.
      verify: (_) {
        verify(() => getLikedProducts(2)).called(2);
        verifyNever(() => getLikedProducts(3));
      },
    );

    blocTest<ProductListCubit, ProductListState>(
      'ignora chamada concorrente enquanto uma página está em voo',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1)], nextPage: 2)),
        );
        when(() => getLikedProducts(2)).thenAnswer((_) async {
          await Future<void>.delayed(const Duration(milliseconds: 50));
          return Success(_page([_product(2)], nextPage: 3));
        });
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        // Duas chamadas sem await entre elas: a segunda deve cair na guarda.
        final first = cubit.loadNextPage();
        final second = cubit.loadNextPage();
        await Future.wait([first, second]);
      },
      verify: (_) => verify(() => getLikedProducts(2)).called(1),
    );
  });

  group('busca', () {
    blocTest<ProductListCubit, ProductListState>(
      'query entra no state na hora, antes do debounce',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async => Success(_page([_product(1, 'vestido')])),
      ),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('bolsa');
      },
      verify: (cubit) => expect(cubit.state.query, 'bolsa'),
    );

    blocTest<ProductListCubit, ProductListState>(
      'filtra a lista depois do debounce',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async => Success(
          _page([_product(1, 'vestido'), _product(2, 'bolsa')]),
        ),
      ),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('bolsa');
      },
      wait: _pastDebounce,
      verify: (cubit) => expect(cubit.state.items.map((p) => p.id), [2]),
    );

    blocTest<ProductListCubit, ProductListState>(
      'busca sem acento encontra título com acento',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async =>
            Success(_page([_product(1, 'Café'), _product(2, 'bolsa')])),
      ),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('cafe');
      },
      wait: _pastDebounce,
      verify: (cubit) => expect(cubit.state.items.map((p) => p.id), [1]),
    );

    blocTest<ProductListCubit, ProductListState>(
      'digitação rápida só filtra uma vez, com o último termo',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async => Success(
          _page([_product(1, 'vestido'), _product(2, 'bolsa')]),
        ),
      ),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit
          ..onQueryChanged('b')
          ..onQueryChanged('bo')
          ..onQueryChanged('bolsa');
      },
      wait: _pastDebounce,
      verify: (cubit) => expect(cubit.state.items.map((p) => p.id), [2]),
    );

    blocTest<ProductListCubit, ProductListState>(
      'busca sem resultado liga isSearchEmpty',
      setUp: () => when(() => getLikedProducts(1)).thenAnswer(
        (_) async => Success(_page([_product(1, 'vestido')])),
      ),
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('guitarra');
      },
      wait: _pastDebounce,
      verify: (cubit) {
        expect(cubit.state.items, isEmpty);
        expect(cubit.state.isSearchEmpty, isTrue);
      },
    );

    blocTest<ProductListCubit, ProductListState>(
      'paginação pausa enquanto há busca ativa',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(_page([_product(1, 'bolsa')], nextPage: 2)),
        );
        when(() => getLikedProducts(2)).thenAnswer(
          (_) async => Success(_page([_product(2)], nextPage: 3)),
        );
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('bolsa');
        await cubit.loadNextPage();
      },
      wait: _pastDebounce,
      verify: (_) => verifyNever(() => getLikedProducts(2)),
    );

    blocTest<ProductListCubit, ProductListState>(
      'limpar a busca devolve a lista cheia e libera a paginação',
      setUp: () {
        when(() => getLikedProducts(1)).thenAnswer(
          (_) async => Success(
            _page([_product(1, 'vestido'), _product(2, 'bolsa')], nextPage: 2),
          ),
        );
        when(() => getLikedProducts(2)).thenAnswer(
          (_) async => Success(_page([_product(3)], nextPage: null)),
        );
      },
      build: build,
      act: (cubit) async {
        await cubit.loadInitial();
        cubit.onQueryChanged('bolsa');
        await Future<void>.delayed(_pastDebounce);
        cubit.onQueryChanged('');
        await Future<void>.delayed(_pastDebounce);
        await cubit.loadNextPage();
      },
      verify: (cubit) {
        expect(cubit.state.items.map((p) => p.id), [1, 2, 3]);
        verify(() => getLikedProducts(2)).called(1);
      },
    );
  });

  group('ciclo de vida', () {
    test('não emite depois de fechado', () async {
      when(() => getLikedProducts(1)).thenAnswer((_) async {
        await Future<void>.delayed(const Duration(milliseconds: 50));
        return Success(_page([_product(1)]));
      });

      final cubit = build();
      final pending = cubit.loadInitial();
      await cubit.close();

      // Sem a guarda de isClosed, o emit pós-await lançaria aqui.
      await expectLater(pending, completes);
    });

    test('debounce pendente não dispara depois do close', () async {
      when(
        () => getLikedProducts(1),
      ).thenAnswer((_) async => Success(_page([_product(1)])));

      final cubit = build();
      await cubit.loadInitial();
      cubit.onQueryChanged('bolsa');
      await cubit.close();

      await expectLater(
        Future<void>.delayed(_pastDebounce),
        completes,
      );
    });
  });
}
