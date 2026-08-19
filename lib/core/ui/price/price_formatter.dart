import 'package:intl/intl.dart';

extension BrlCurrency on double {
  /// Porte de `Double.toBrlCurrency()`.
  ///
  /// Regra preservada do Kotlin: **0 casas decimais quando o valor é inteiro**,
  /// 2 quando não é. `R$ 80` em vez de `R$ 80,00`, mas `R$ 79,90` inteiro.
  ///
  /// Atenção ao resultado: o separador entre símbolo e número é um **espaço
  /// não-quebrável** (U+00A0), não um espaço comum — igual ao que o
  /// `NumberFormat` do Java produz. Comparação de string em teste precisa
  /// saber disso.
  String toBrlCurrency() {
    final isWhole = this % 1 == 0;

    return NumberFormat.currency(
      locale: 'pt_BR',
      symbol: r'R$',
      decimalDigits: isWhole ? 0 : 2,
    ).format(this);
  }
}
