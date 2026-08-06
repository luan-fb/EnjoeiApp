import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/repository/product_repository.dart';

/// Equivalente ao `operator fun invoke` do Kotlin: em Dart, um método chamado
/// `call` deixa a instância ser invocada como função.
///
/// ```dart
/// final result = await getLikedProducts(1); // em vez de .call(1)
/// ```
class GetLikedProductsUseCase {
  const GetLikedProductsUseCase(this._repository);

  final ProductRepository _repository;

  Future<Result<PagedProducts>> call(int page) =>
      _repository.getLikedProducts(page);
}
