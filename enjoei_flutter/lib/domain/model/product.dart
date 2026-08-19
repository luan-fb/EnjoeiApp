import 'package:equatable/equatable.dart';

class Product extends Equatable {
  const Product({
    required this.id,
    required this.title,
    required this.imageUrl,
    required this.listedPrice,
    required this.salePrice,
    required this.discountPercent,
  });

  final int id;
  final String title;
  final String imageUrl;
  final double listedPrice;
  final double? salePrice;
  final int? discountPercent;

  @override
  List<Object?> get props => [
    id,
    title,
    imageUrl,
    listedPrice,
    salePrice,
    discountPercent,
  ];
}
