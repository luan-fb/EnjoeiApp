import 'package:enjoei_flutter/data/remote/dto/pagination_dto.dart';
import 'package:enjoei_flutter/data/remote/dto/product_dto.dart';

class ProductsResponseDto {
  const ProductsResponseDto({required this.products, required this.pagination});

  factory ProductsResponseDto.fromJson(Map<String, dynamic> json) =>
      ProductsResponseDto(
        products: (json['products'] as List<dynamic>)
            .map((item) => ProductDto.fromJson(item as Map<String, dynamic>))
            .toList(),
        pagination: PaginationDto.fromJson(
          json['pagination'] as Map<String, dynamic>,
        ),
      );

  final List<ProductDto> products;
  final PaginationDto pagination;
}
