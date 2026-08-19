import 'package:enjoei_flutter/data/remote/dto/pagination_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/price_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/product_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/products_response_dto.dart';
import 'package:enjoei_flutter/data/remote/image_url_builder.dart';
import 'package:enjoei_flutter/data/remote/mapper/product_mapper.dart';
import 'package:flutter_test/flutter_test.dart';

ProductDto _dto({
  int id = 1,
  String title = 'vestido zebra',
  String imagePublicId = 'abc123',
  double listed = 100,
  double? sale,
}) => ProductDto(
  id: id,
  title: title,
  imagePublicId: imagePublicId,
  price: PriceDto(listed: listed, sale: sale),
);

PaginationDto _pagination({int? nextPage}) => PaginationDto(
  totalEntries: 1262,
  pageSize: 40,
  currentPage: 1,
  prevPage: null,
  nextPage: nextPage,
);

void main() {
  const mapper = ProductMapper(ImageUrlBuilder());

  group('desconto', () {
    test('é null quando não há sale', () {
      expect(mapper.toProduct(_dto(listed: 100)).discountPercent, isNull);
    });

    test('é null quando sale == listed', () {
      final product = mapper.toProduct(_dto(listed: 100, sale: 100));
      expect(product.discountPercent, isNull);
    });

    test('é null quando sale > listed', () {
      final product = mapper.toProduct(_dto(listed: 100, sale: 120));
      expect(product.discountPercent, isNull);
    });

    test('é calculado quando sale < listed', () {
      final product = mapper.toProduct(_dto(listed: 100, sale: 80));
      expect(product.discountPercent, 20);
    });

    test('arredonda para o inteiro mais próximo', () {
      // (80 - 56) / 80 = 30%  — caso real da API
      expect(mapper.toProduct(_dto(listed: 80, sale: 56)).discountPercent, 30);
      // (99.90 - 66.60) / 99.90 = 33.33...% → 33
      expect(
        mapper.toProduct(_dto(listed: 99.90, sale: 66.60)).discountPercent,
        33,
      );
    });

    test('é null quando listed é zero, em vez de estourar', () {
      // Divergência do Kotlin: lá, Infinity.roundToInt() devolve Int.MAX_VALUE
      // em silêncio. Em Dart, double.infinity.round() lança UnsupportedError.
      final product = mapper.toProduct(_dto(listed: 0, sale: -1));
      expect(product.discountPercent, isNull);
    });
  });

  group('campos', () {
    test('monta a URL da imagem a partir do image_public_id', () {
      final product = mapper.toProduct(_dto(imagePublicId: 'abc123'));
      expect(
        product.imageUrl,
        'https://photos.enjoei.com.br/public/500x500/abc123',
      );
    });

    test('preserva id, título e preços', () {
      final product = mapper.toProduct(
        _dto(id: 113156030, title: 'top zebra canoan', listed: 80, sale: 56),
      );

      expect(product.id, 113156030);
      expect(product.title, 'top zebra canoan');
      expect(product.listedPrice, 80);
      expect(product.salePrice, 56);
    });
  });

  group('paginação', () {
    test('propaga next_page', () {
      final paged = mapper.toPagedProducts(
        ProductsResponseDto(
          products: [_dto()],
          pagination: _pagination(nextPage: 2),
        ),
      );

      expect(paged.nextPage, 2);
      expect(paged.items, hasLength(1));
    });

    test('next_page null significa fim da lista', () {
      final paged = mapper.toPagedProducts(
        ProductsResponseDto(products: [_dto()], pagination: _pagination()),
      );

      expect(paged.nextPage, isNull);
    });

    test('mapeia todos os itens da página', () {
      final paged = mapper.toPagedProducts(
        ProductsResponseDto(
          products: [_dto(id: 1), _dto(id: 2), _dto(id: 3)],
          pagination: _pagination(nextPage: 2),
        ),
      );

      expect(paged.items.map((product) => product.id), [1, 2, 3]);
    });
  });
}
