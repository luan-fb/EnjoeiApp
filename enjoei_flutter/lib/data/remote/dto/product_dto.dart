import 'package:enjoei_flutter/data/remote/dto/price_dto.dart';

class ProductDto {
  const ProductDto({
    required this.id,
    required this.title,
    required this.imagePublicId,
    required this.price,
  });

  /// O DTO ignora de propósito os campos que a API manda e a tela não usa
  /// (`context`, `slug`, `product_url`). O DTO é o contrato do que
  /// consumimos, não o espelho da resposta.
  factory ProductDto.fromJson(Map<String, dynamic> json) => ProductDto(
    id: json['id'] as int,
    title: json['title'] as String,
    imagePublicId: json['image_public_id'] as String,
    price: PriceDto.fromJson(json['price'] as Map<String, dynamic>),
  );

  final int id;
  final String title;
  final String imagePublicId;
  final PriceDto price;
}
