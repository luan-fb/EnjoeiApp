import 'dart:convert';

import 'package:enjoei_flutter/data/remote/dto/products_response_dto.dart';
import 'package:flutter_test/flutter_test.dart';

/// Amostra reduzida da resposta real de
/// `GET /api/v5/users/enjoei-pro/products/liked?page=1`.
///
/// Mantida como JSON cru de propósito: o que está sendo testado é o parse,
/// então construir DTOs à mão no teste não provaria nada.
const _json = '''
{
  "products": [
    {
      "context": "meu_enjoei_yeyezados",
      "id": 113156030,
      "title": "vestido off white zebra agatha",
      "slug": "vestido-off-white-zebra-agatha",
      "image_public_id": "czM6Ly9waG90b3M",
      "product_url": "https://www.enjoei.com.br/p/vestido-113156030",
      "price": { "listed": 80.0, "sale": 56.0 }
    },
    {
      "id": 115913106,
      "title": "shorts jeans estampa girassol",
      "image_public_id": "abc123",
      "price": { "listed": 120.0, "sale": null }
    },
    {
      "id": 999,
      "title": "item sem a chave sale",
      "image_public_id": "def456",
      "price": { "listed": 45 }
    }
  ],
  "pagination": {
    "total_entries": 1262,
    "page_size": 40,
    "current_page": 1,
    "prev_page": null,
    "next_page": 2
  }
}
''';

void main() {
  late ProductsResponseDto response;

  setUp(() {
    response = ProductsResponseDto.fromJson(
      jsonDecode(_json) as Map<String, dynamic>,
    );
  });

  test('parseia a lista de produtos', () {
    expect(response.products, hasLength(3));
    expect(response.products.first.id, 113156030);
    expect(response.products.first.title, 'vestido off white zebra agatha');
    expect(response.products.first.imagePublicId, 'czM6Ly9waG90b3M');
  });

  test('parseia a paginação', () {
    expect(response.pagination.totalEntries, 1262);
    expect(response.pagination.pageSize, 40);
    expect(response.pagination.currentPage, 1);
    expect(response.pagination.prevPage, isNull);
    expect(response.pagination.nextPage, 2);
  });

  test('aceita sale explicitamente null', () {
    expect(response.products[1].price.sale, isNull);
    expect(response.products[1].price.listed, 120.0);
  });

  test('aceita a chave sale ausente', () {
    // Caso real: parte dos produtos vem sem a chave `sale` no JSON.
    expect(response.products[2].price.sale, isNull);
  });

  test('aceita listed como inteiro no JSON', () {
    // `"listed": 45` chega como int. Com `as double` isso lançaria
    // TypeError em runtime — por isso o parse usa `(x as num).toDouble()`.
    expect(response.products[2].price.listed, 45.0);
    expect(response.products[2].price.listed, isA<double>());
  });

  test('ignora campos que a tela não usa', () {
    // `context`, `slug` e `product_url` existem na resposta e não no DTO.
    // O parse não pode quebrar por causa deles.
    expect(response.products.first.id, isNotNull);
  });
}
