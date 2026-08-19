/// Equivalente aos `buildConfigField` do `build.gradle.kts`.
///
/// `String.fromEnvironment` é `const` e lê valores passados no build:
///
/// ```bash
/// flutter run --dart-define=API_BASE_URL=https://staging.enjoei.com.br/api/v5/
/// ```
///
/// Sem `--dart-define`, cai no `defaultValue`. É o mecanismo de config por
/// ambiente do Flutter — não existe `BuildConfig` gerado.
class ApiConfig {
  ApiConfig._();

  static const String baseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'https://www.enjoei.com.br/api/v5/',
  );

  /// Sem barra no fim: o `ImageUrlBuilder` concatena `/$size/$id`.
  static const String photoBaseUrl = String.fromEnvironment(
    'PHOTO_BASE_URL',
    defaultValue: 'https://photos.enjoei.com.br/public',
  );

  static const Duration connectTimeout = Duration(seconds: 15);
  static const Duration receiveTimeout = Duration(seconds: 15);
}
