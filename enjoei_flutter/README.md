# enjoei_flutter — migração do desafio Android para Flutter

Port do desafio técnico feito em Kotlin + Jetpack Compose (pasta `app/` deste mesmo repo)
para Flutter, usando a stack do Enjoei: **Cubit** para controle de estado e
**go_router_modular** para injeção de dependências e rotas.

**Stack:** Flutter 3.44 · Dart 3.12 · flutter_bloc · go_router_modular · Dio · Equatable ·
flutter_svg · google_fonts · intl · cached_network_image · mocktail · bloc_test ·
very_good_analysis · import_lint

**Status:** todas as camadas portadas — domínio, dados, DI/rotas, estado e UI.
59 testes verdes, `flutter analyze` limpo, regra de arquitetura verificada.

---

## Como rodar

```bash
flutter pub get
flutter run         # precisa de emulador ou device conectado
make check          # formatação + lints + regras de camada + 59 testes
```

Sem `local.properties`, sem chave de API — a API do Enjoei usada é pública.

Config por ambiente usa `--dart-define` (o equivalente ao `buildConfigField` do Gradle):

```bash
flutter run --dart-define=API_BASE_URL=https://www.enjoei.com.br/api/v5/
```

---

## O que já está feito

**59 testes verdes · `flutter analyze` limpo · regras de camada verdes**

| Camada | O que tem | Testes |
|---|---|---|
| **Domain** | `Result` sealed, `Product`, `PagedProducts`, contrato do repositório, use case — Dart puro, sem Flutter | 6 |
| **Data** | Dio, DTOs com parse manual, mapper com a regra de desconto, repository convertendo exceção em `Result` | 22 |
| **DI + rotas** | `AppModule` / `ProductsModule` com binds tipados, rota nomeada seguindo a convenção do pacote | — |
| **Estado** | `ProductListCubit` com as 10 regras da ViewModel original | 20 |
| **UI** | tema da marca, header, busca, grid de cards, shimmer, estados de erro e busca vazia | 11 |

As regras de negócio do app Kotlin sobreviveram ao port e cada uma tem teste nomeando ela:
paginação por cursor, cursor que só avança no sucesso (retry re-pede a mesma página),
dedup por id ao anexar, busca local com debounce de 300ms e sem acento, paginação pausada
durante a busca, guarda de concorrência, e erro inicial separado do erro de página.

### Divergências deliberadas do Kotlin

- **`if (isClosed) return;` depois de todo `await`** — Cubit não tem `viewModelScope`. Um
  `await` pendente sobrevive ao `close()` e o `emit` seguinte lança. É o substituto do
  `CancellationException` re-lançado.
- **Debounce com `Timer` cancelável**, não `Flow.debounce` — não existe operador equivalente
  sobre Cubit.
- **Guarda de `listed <= 0` na regra de desconto** — no Kotlin, dividir por zero dá
  `Infinity` e `roundToInt()` devolve `Int.MAX_VALUE` em silêncio; em Dart,
  `double.infinity.round()` lança e derrubaria a listagem inteira.
- **Sem `DispatcherProvider`** — Dart roda em event loop de thread única, I/O já não bloqueia.
- **Sem `ImmutableList` / `stability_config.conf`** — o `==` do Equatable já decide o rebuild;
  o problema de estabilidade do Compose não existe aqui.

---

## O que falta

- **Screenshots** — o README do app Kotlin tem três; aqui ainda não há nenhuma.
- **Diagrama de arquitetura** no nível do que existe para o app Kotlin.

Nada de funcionalidade: o app está completo e roda.

---

## Qualidade de código

`make check` roda tudo. É o `./gradlew check` deste projeto, e existe porque as checagens
moram em ferramentas separadas — regra que depende de alguém lembrar de rodar não é regra.

| Alvo | O que faz |
|---|---|
| `make format-check` | falha se algo não está formatado em 80 colunas |
| `make analyze` | `very_good_analysis` + regras deste projeto |
| `make arch` | regra de dependência entre camadas |
| `make test` | 59 testes |

### Lint

Base é o **`very_good_analysis`**, bem mais estrito que o `flutter_lints` do template.
Duas regras dele estão desligadas, cada uma com o motivo no `analysis_options.yaml`:
`public_member_api_docs` (exigiria dartdoc em todo membro público — faz sentido em pacote
publicado, não em app) e `one_member_abstracts` (`ProductRepository` é contrato de camada,
não callback).

Onde o lint está errado para um caso específico, a supressão é **pontual e justificada**,
nunca global — há três `ignore_for_file` no projeto, cada um com o parágrafo explicando por
quê. Em `test/` há um `analysis_options.yaml` próprio que relaxa
`avoid_redundant_argument_values`, porque em teste repetir o default é documentação.

### Regra de arquitetura — o substituto do Konsist

O app Kotlin tem 5 testes de Konsist que quebram o build se o domínio importar Android ou
se a presentation falar direto com data. Não existe Konsist em Flutter; o equivalente aqui
é **`import_lint`**, que declara pares `(target, from)` proibidos:

| Regra | Konsist equivalente |
|---|---|
| `domain_nao_importa_data` | domain does not depend on data |
| `domain_nao_importa_presentation` | domain does not depend on presentation |
| `domain_nao_importa_flutter` | domain does not depend on android/androidx |
| `domain_nao_importa_infra` | domain does not depend on external frameworks |
| `cubit/screen/components_nao_importam_data` | presentation does not depend on data |

A última foi **adaptada de propósito**, e vale saber por quê. No app Android o DI vivia em
`di/`, fora da presentation, então bastava proibir a pasta inteira. Em Flutter o `SKILL.md`
do `go_router_modular` prescreve o `*_module.dart` junto da feature — o módulo é DI e rota
no mesmo arquivo, e conhecer as implementações concretas é literalmente a função dele.
A regra passou a mirar o que ela de fato protege (tela, componentes e cubit) em vez de
distorcer a estrutura para caber numa regra herdada do Kotlin.

---

## Nota sobre estrutura

O pacote `go_router_modular` prescreve `lib/src/modules/<feature>/`. Aqui foi mantida a
estrutura em camadas (`core/`, `domain/`, `data/`, `presentation/`) espelhando o app Kotlin,
porque a premissa do exercício era portar aquela arquitetura. Todas as convenções do pacote
que **não** são de pasta foram seguidas: navegação só por nome, `*RouteRelative` / `*Route`,
binds tipados, módulo síncrono e logs em `kDebugMode`.
