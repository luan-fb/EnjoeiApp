class PriceDto {
  const PriceDto({required this.listed, required this.sale});

  /// Sem `kotlinx.serialization` e sem codegen: o parse é manual.
  ///
  /// `(json['listed'] as num).toDouble()` em vez de `as double` é
  /// obrigatório — se a API mandar `80` (sem casa decimal), o Dart parseia
  /// como `int` e o cast direto para `double` explode em runtime. `num` é o
  /// supertipo de `int` e `double`, então cobre os dois.
  ///
  /// `sale` é ausente ou `null` em parte dos produtos (confirmado na API:
  /// 5 em 40 na primeira página), daí o `as num?`.
  factory PriceDto.fromJson(Map<String, dynamic> json) => PriceDto(
    listed: (json['listed'] as num).toDouble(),
    sale: (json['sale'] as num?)?.toDouble(),
  );

  final double listed;
  final double? sale;
}
