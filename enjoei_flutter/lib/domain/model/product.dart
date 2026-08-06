import 'package:equatable/equatable.dart';

/// Equivalente à `data class Product` do Kotlin.
///
/// Dart não tem `data class`: `==`, `hashCode` e `toString` teriam que ser
/// escritos na mão. `Equatable` resolve isso — basta listar em `props` os
/// campos que definem igualdade.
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
