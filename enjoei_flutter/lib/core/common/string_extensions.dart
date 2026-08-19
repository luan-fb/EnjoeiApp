/// Tabela de dobra de diacríticos.
///
/// Dart não tem `java.text.Normalizer` / `Form.NFD`, então a decomposição
/// Unicode que o Kotlin fazia de graça precisa ser explícita. Cobrir pt-BR
/// (mais o punhado de marcas que aparece em título de produto importado) é
/// suficiente aqui — a alternativa seria o pacote `diacritic`.
const Map<String, String> _diacritics = {
  'á': 'a',
  'à': 'a',
  'â': 'a',
  'ã': 'a',
  'ä': 'a',
  'å': 'a',
  'é': 'e',
  'è': 'e',
  'ê': 'e',
  'ë': 'e',
  'í': 'i',
  'ì': 'i',
  'î': 'i',
  'ï': 'i',
  'ó': 'o',
  'ò': 'o',
  'ô': 'o',
  'õ': 'o',
  'ö': 'o',
  'ú': 'u',
  'ù': 'u',
  'û': 'u',
  'ü': 'u',
  'ç': 'c',
  'ñ': 'n',
  'ý': 'y',
  'ÿ': 'y',
};

extension SearchNormalization on String {
  /// Deixa a string comparável para busca: minúscula, sem acento, sem espaço
  /// sobrando nas pontas.
  /// `'Café'.normalizeForSearch()` → `'cafe'`, então "cafe" encontra "Café".
  String normalizeForSearch() {
    final lowered = toLowerCase().trim();
    final buffer = StringBuffer();

    for (final char in lowered.split('')) {
      buffer.write(_diacritics[char] ?? char);
    }

    return buffer.toString();
  }
}
