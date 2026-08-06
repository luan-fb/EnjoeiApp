import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';

/// Contrato que a camada de dados implementa e a de apresentação consome.
///
/// `abstract interface class` (Dart 3) é o mais próximo do `interface` do
/// Kotlin: só pode ser implementada (`implements`), nunca estendida. Isso
/// impede que alguém herde comportamento de um contrato por acidente.
abstract interface class ProductRepository {
  Future<Result<PagedProducts>> getLikedProducts(int page);
}
