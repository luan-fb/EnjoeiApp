# Atalhos de verificação. O equivalente ao `./gradlew check` do lado Kotlin.
#
# Existe porque as checagens estão em ferramentas separadas: `dart format`,
# `flutter analyze` e `dart run import_lint` são três comandos, e regra que
# depende de alguém lembrar de rodar não é regra.
#
# Uso: make check

.PHONY: check format format-check analyze arch test clean deps

## check: roda tudo — é isto que o CI deve chamar
check: format-check analyze arch test

## format: aplica a formatação padrão (80 colunas)
format:
	dart format lib test

## format-check: falha se algo não está formatado, sem reescrever
format-check:
	dart format --set-exit-if-changed lib test

## analyze: lints do very_good_analysis + regras deste projeto
analyze:
	flutter analyze

## arch: regra de dependência entre camadas (substituto do Konsist)
arch:
	dart run import_lint

## test: suíte completa
test:
	flutter test

deps:
	flutter pub get

clean:
	flutter clean
