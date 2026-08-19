import 'package:enjoei_flutter/data/remote/dto/product_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/products_response_dto.dart';
import 'package:enjoei_flutter/data/remote/image_url_builder.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/model/product.dart';

/// Converte DTO em modelo de domínio. É aqui que a regra de desconto vive —
/// o domínio recebe o percentual já calculado e não sabe nada de API.
///
/// Dart não tem sobrecarga de método, então o `toDomain` sobrecarregado do
/// Kotlin virou dois nomes: `toProduct` e `toPagedProducts`.
class ProductMapper {
  const ProductMapper(this._imageUrlBuilder);

  final ImageUrlBuilder _imageUrlBuilder;

  Product toProduct(ProductDto dto) => Product(
    id: dto.id,
    title: dto.title,
    imageUrl: _imageUrlBuilder.build(dto.imagePublicId),
    listedPrice: dto.price.listed,
    salePrice: dto.price.sale,
    discountPercent: _discountPercent(dto.price.listed, dto.price.sale),
  );

  PagedProducts toPagedProducts(ProductsResponseDto response) => PagedProducts(
    items: response.products.map(toProduct).toList(),
    nextPage: response.pagination.nextPage,
  );

  /// Desconto derivado do preço, nunca lido da API.
  ///
  /// `null` (= sem selo de desconto) quando não há `sale`, quando `sale` não
  /// é menor que `listed`, ou quando `listed` é zero/negativo.
  ///
  /// A guarda do `listed <= 0` é uma divergência deliberada do Kotlin: lá,
  /// dividir por zero dá `Infinity` e `roundToInt()` devolve `Int.MAX_VALUE`
  /// silenciosamente. Em Dart, `double.infinity.round()` **lança**
  /// `UnsupportedError`. Preço zerado é dado degenerado, mas um crash na
  /// listagem inteira por causa de um item é caro demais.
  int? _discountPercent(double listed, double? sale) {
    if (sale == null || listed <= 0 || sale >= listed) return null;
    return (((listed - sale) / listed) * 100).round();
  }
}
