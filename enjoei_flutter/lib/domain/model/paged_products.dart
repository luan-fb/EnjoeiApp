import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:equatable/equatable.dart';

/// Uma página de produtos + o cursor para a próxima.
/// `nextPage == null` é a fonte da verdade para "acabou a lista"
class PagedProducts extends Equatable {
  const PagedProducts({required this.items, required this.nextPage});
  final List<Product> items;
  final int? nextPage;

  @override
  List<Object?> get props => [items, nextPage];
}
