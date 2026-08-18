# enjoei_flutter — migração do desafio Android para Flutter

Port do desafio técnico feito em Kotlin + Jetpack Compose (pasta `app/` deste mesmo repo)
para Flutter, usando a stack do Enjoei: **Cubit** para controle de estado e
**go_router_modular** para injeção de dependências e rotas.

**Stack:** Flutter 3.44 · Dart 3.12 · flutter_bloc · go_router_modular · Dio · Equatable ·
mocktail · bloc_test

> ⚠️ **Migração em andamento — a camada de UI ainda não foi feita.**
> A regra de negócio está portada e testada; a tela é provisória. Detalhes abaixo.

---

## Como rodar

```bash
flutter pub get
flutter test        # 48 testes
flutter run         # precisa de emulador ou device conectado
```

Sem `local.properties`, sem chave de API — a API do Enjoei usada é pública.

Config por ambiente usa `--dart-define` (o equivalente ao `buildConfigField` do Gradle):

```bash
flutter run --dart-define=API_BASE_URL=https://www.enjoei.com.br/api/v5/
```

---

## O que já está feito

**48 testes verdes · `flutter analyze` limpo**

| Camada | O que tem | Testes |
|---|---|---|
| **Domain** | `Result` sealed, `Product`, `PagedProducts`, contrato do repositório, use case — Dart puro, sem Flutter | 6 |
| **Data** | Dio, DTOs com parse manual, mapper com a regra de desconto, repository convertendo exceção em `Result` | 22 |
| **DI + rotas** | `AppModule` / `ProductsModule` com binds tipados, rota nomeada seguindo a convenção do pacote | — |
| **Estado** | `ProductListCubit` com as 10 regras da ViewModel original | 20 |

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

### 1. UI

**É o que falta de mais substancial.** A tela atual
(`lib/presentation/products/screen/product_list_screen.dart`) é **provisória e está marcada
como tal no código**. Ela já roda sobre o Cubit de verdade — busca com debounce, scroll
infinito e os estados de erro funcionam — mas com `ListTile` cru, sem tema e sem imagem.

Faltam ~1000 linhas equivalentes ao que existe em Compose: tema (paleta e Montserrat),
`ProductCard`, `ProductGrid`, `SearchBar`, shimmer de loading, estados de erro e de busca
vazia, e formatação de moeda em pt-BR.

### 2. Testes de UI

Os 5 testes de widget equivalentes ao `ProductListScreenTest.kt` (loading, sucesso, busca
vazia, erro com retry, digitar na busca) ainda não existem — dependem da UI real.

### 3. README final

Este arquivo é um status de migração. O README definitivo — no nível do que existe na raiz
do repo para o app Kotlin, com diagrama de arquitetura, screenshots e as decisões
justificadas — ainda está por fazer.

### 4. Verificação de arquitetura — sem equivalente

O app Kotlin tem 5 testes de Konsist que quebram o build se o domínio importar Android ou
se a presentation falar direto com data. **Não há equivalente direto em Flutter.** Hoje a
regra de dependência existe como convenção de pasta, não como teste. Opções em aberto:
`import_lint`, um custom lint, ou aceitar e documentar.

---

## Nota sobre estrutura

O pacote `go_router_modular` prescreve `lib/src/modules/<feature>/`. Aqui foi mantida a
estrutura em camadas (`core/`, `domain/`, `data/`, `presentation/`) espelhando o app Kotlin,
porque a premissa do exercício era portar aquela arquitetura. Todas as convenções do pacote
que **não** são de pasta foram seguidas: navegação só por nome, `*RouteRelative` / `*Route`,
binds tipados, módulo síncrono e logs em `kDebugMode`.
