import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/data/remote/api/product_api.dart';
import 'package:enjoei_flutter/data/remote/mapper/product_mapper.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/repository/product_repository.dart';

/// Fronteira onde exceção vira `Result`. Nada acima desta camada precisa
/// saber que Dio existe, nem escrever try/catch.
class ProductRepositoryImpl implements ProductRepository {

  const ProductRepositoryImpl({
    required this.api,
    required this.mapper,
  });

  final ProductApi api;
  final ProductMapper mapper;

  @override
  Future<Result<PagedProducts>> getLikedProducts(int page) async {
    try {
      final response = await api.getLikedProducts(page);
      return Success(mapper.toPagedProducts(response));
    } catch (error, stackTrace) {
      return Failure(error, stackTrace);
    }
  }
}
