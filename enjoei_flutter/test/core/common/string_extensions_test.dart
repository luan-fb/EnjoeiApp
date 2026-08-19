import 'package:enjoei_flutter/core/common/string_extensions.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('normalizeForSearch', () {
    test('deixa em minúscula', () {
      expect('VESTIDO'.normalizeForSearch(), 'vestido');
    });

    test('remove acentos', () {
      expect('Café'.normalizeForSearch(), 'cafe');
      expect('Coração'.normalizeForSearch(), 'coracao');
      expect('Ótimo'.normalizeForSearch(), 'otimo');
    });

    test('remove espaço nas pontas', () {
      expect('  bolsa  '.normalizeForSearch(), 'bolsa');
    });

    test('preserva caracteres sem diacrítico', () {
      expect('Nike Air Max 90'.normalizeForSearch(), 'nike air max 90');
    });

    test('permite que a busca sem acento encontre o título com acento', () {
      final title = 'Bolsa de Couro Marrom Café'.normalizeForSearch();
      expect(title.contains('cafe'.normalizeForSearch()), isTrue);
    });

    test('é idempotente', () {
      final once = 'Açúcar'.normalizeForSearch();
      expect(once.normalizeForSearch(), once);
    });
  });
}
