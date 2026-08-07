import 'package:dio/dio.dart';
import 'package:enjoei_flutter/data/remote/dto/products_response_dto.dart';


/// Trade-off: perde a declaratividade do Retrofit, ganha zero build_runner.
/// Para uma API de um endpoint, o codegen não se paga.
class ProductApi {
  const ProductApi(this._dio);

  final Dio _dio;

  Future<ProductsResponseDto> getLikedProducts(int page) async {
    final response = await _dio.get<Map<String, dynamic>>(
      'users/enjoei-pro/products/liked',
      queryParameters: <String, dynamic>{'page': page},
    );

    final data = response.data;

    if (data == null) {
      throw DioException(
        requestOptions: response.requestOptions,
        message: 'Resposta sem corpo',
      );
    }

    return ProductsResponseDto.fromJson(data);
  }
}
