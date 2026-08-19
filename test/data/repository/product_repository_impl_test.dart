import 'package:dio/dio.dart';
import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/data/remote/api/product_api.dart';
import 'package:enjoei_flutter/data/remote/dto/pagination_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/price_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/product_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/products_response_dto.dart';
import 'package:enjoei_flutter/data/remote/image_url_builder.dart';
import 'package:enjoei_flutter/data/remote/mapper/product_mapper.dart';
import 'package:enjoei_flutter/data/repository/product_repository_impl.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:mocktail/mocktail.dart';

class _MockProductApi extends Mock implements ProductApi {}

ProductsResponseDto _response({int? nextPage = 2, int itemCount = 1}) =>
    ProductsResponseDto(
      products: List.generate(
        itemCount,
        (index) => ProductDto(
          id: index,
          title: 'produto $index',
          imagePublicId: 'img$index',
          price: const PriceDto(listed: 100, sale: 80),
        ),
      ),
      pagination: PaginationDto(
        totalEntries: 1262,
        pageSize: 40,
        currentPage: 1,
        prevPage: null,
        nextPage: nextPage,
      ),
    );

void main() {
  late _MockProductApi api;
  late ProductRepositoryImpl repository;

  setUp(() {
    api = _MockProductApi();
    repository = ProductRepositoryImpl(
      api: api,
      mapper: const ProductMapper(ImageUrlBuilder()),
    );
  });

  test('devolve Success com o domínio mapeado', () async {
    when(
      () => api.getLikedProducts(1),
    ).thenAnswer((_) async => _response(itemCount: 3));

    final result = await repository.getLikedProducts(1);

    expect(result, isA<Success<PagedProducts>>());
    final data = (result as Success<PagedProducts>).data;
    expect(data.items, hasLength(3));
    expect(data.nextPage, 2);
    // Confirma que passou pelo mapper: desconto derivado, não vindo da API.
    expect(data.items.first.discountPercent, 20);
  });

  test('propaga next_page null como fim da lista', () async {
    when(
      () => api.getLikedProducts(9),
    ).thenAnswer((_) async => _response(nextPage: null));

    final result = await repository.getLikedProducts(9);

    expect((result as Success<PagedProducts>).data.nextPage, isNull);
  });

  test('converte exceção de rede em Failure, sem vazar para cima', () async {
    final exception = DioException(
      requestOptions: RequestOptions(path: '/liked'),
      type: DioExceptionType.connectionTimeout,
    );
    when(() => api.getLikedProducts(1)).thenThrow(exception);

    final result = await repository.getLikedProducts(1);

    expect(result, isA<Failure<PagedProducts>>());
    expect((result as Failure<PagedProducts>).error, same(exception));
  });

  test('captura erro de parse também, não só de rede', () async {
    when(() => api.getLikedProducts(1)).thenThrow(TypeError());

    final result = await repository.getLikedProducts(1);

    expect(result, isA<Failure<PagedProducts>>());
  });

  test('encaminha a página pedida para a api', () async {
    when(
      () => api.getLikedProducts(any()),
    ).thenAnswer((_) async => _response());

    await repository.getLikedProducts(7);

    verify(() => api.getLikedProducts(7)).called(1);
  });
}
