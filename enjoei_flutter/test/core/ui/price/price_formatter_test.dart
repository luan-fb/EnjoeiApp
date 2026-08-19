import 'package:enjoei_flutter/core/ui/price/price_formatter.dart';
import 'package:flutter_test/flutter_test.dart';

/// O `NumberFormat` separa o símbolo do número com espaço **não-quebrável**
/// (U+00A0), não com espaço comum — mesmo comportamento do `NumberFormat` do
/// Java. Escrever `'R$ 80'` com espaço normal no teste faria ele falhar por
/// um caractere invisível.
const String _nbsp = ' ';

void main() {
  group('toBrlCurrency', () {
    test('sem casas decimais quando o valor é inteiro', () {
      expect(80.0.toBrlCurrency(), 'R\$${_nbsp}80');
      expect(56.0.toBrlCurrency(), 'R\$${_nbsp}56');
    });

    test('duas casas decimais quando não é inteiro', () {
      expect(79.9.toBrlCurrency(), 'R\$${_nbsp}79,90');
      expect(66.6.toBrlCurrency(), 'R\$${_nbsp}66,60');
    });

    test('usa vírgula decimal e ponto de milhar, como pt-BR', () {
      expect(1234.5.toBrlCurrency(), 'R\$${_nbsp}1.234,50');
    });

    test('zero é tratado como inteiro', () {
      expect(0.0.toBrlCurrency(), 'R\$${_nbsp}0');
    });

    test('separa símbolo e número com espaço não-quebrável', () {
      expect(80.0.toBrlCurrency().codeUnits, contains(0x00A0));
    });
  });
}
