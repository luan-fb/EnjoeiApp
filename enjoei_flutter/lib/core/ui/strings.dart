/// Equivalente ao `res/values/strings.xml`.
///
/// Sem `R.string` gerado e sem `stringResource(id)`: são constantes Dart. Se o
/// app precisasse de i18n de verdade, o caminho seria `flutter_localizations`
/// + arquivos ARB — mas isso gera código e o app original também não é
/// localizado, então constante resolve.
abstract final class Strings {
  static const String errorTitle = 'ops, algo deu errado';
  static const String errorMessage =
      'não conseguimos carregar os produtos agora';
  static const String tryAgain = 'tentar novamente';
  static const String loadMoreError = 'erro ao carregar mais';
  static const String clearSearch = 'limpar busca';
  static const String searchPlaceholder = 'buscar';
  static const String searchEmptyTitle = 'ué, não encontramos\nnadinha';
  static const String searchEmptyMessage = 'que tal recomeçar do começo?';

  /// No Android era `%1$d%% off` resolvido pelo `stringResource`. Aqui é
  /// interpolação direta.
  static String discount(int percent) => '$percent% off';
}
