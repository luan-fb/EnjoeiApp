/// Equivalente ao `sealed interface Result<out T>` do Kotlin.
///
/// `sealed` (Dart 3) significa: só pode ser estendida neste arquivo. Isso dá
/// exaustividade ao `switch` — se você tratar só um dos casos, é erro de
/// compilação, não warning.
sealed class Result<T> {
  const Result();
}

final class Success<T> extends Result<T> {
  const Success(this.data);

  final T data;
}

final class Failure<T> extends Result<T> {
  const Failure(this.error, [this.stackTrace]);

  final Object error;
  final StackTrace? stackTrace;
}
