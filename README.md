# Enjoei — Flutter

Lista de produtos consumindo a API pública do Enjoei, construída em Flutter com **Cubit**
para controle de estado e **go_router_modular** para injeção de dependências e rotas.

Este é o mesmo app que escrevi em Kotlin + Jetpack Compose, reconstruído do zero em Flutter.
O objetivo não foi traduzir sintaxe, e sim descobrir o que muda de verdade quando as mesmas
decisões de arquitetura precisam sobreviver em outra plataforma — e onde insistir no padrão
nativo custa mais do que entrega.

**Stack:** Flutter 3.44 · Dart 3.12 · flutter_bloc · go_router_modular · Dio · Equatable ·
intl · google_fonts · flutter_svg · cached_network_image

**Qualidade:** 59 testes verdes · `very_good_analysis` · regra de dependência entre camadas
verificada por lint

> Este repositório tem uma branch por stack. A versão em Kotlin/Compose vive em outra
> branch, e a `main` junta as duas num app híbrido. Detalhes no fim.

---

## Como rodar

**Requisitos:** Flutter 3.44+ e um emulador ou device conectado.

```bash
flutter pub get
flutter run
```

Sem chave de API, sem arquivo de configuração local — a API do Enjoei usada é pública.

Config por ambiente usa `--dart-define`, que é o equivalente ao `buildConfigField` do Gradle
(não existe `BuildConfig` gerado em Flutter):

```bash
flutter run --dart-define=API_BASE_URL=https://www.enjoei.com.br/api/v5/
```

**Verificação completa:**

```bash
make check
```

Roda formatação, lints, regra de arquitetura e os 59 testes. É o `./gradlew check` deste
projeto — existe porque as checagens moram em três ferramentas separadas, e regra que
depende de alguém lembrar de rodar não é regra.

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/01-home.png" width="240" alt="grid de produtos carregados" />
  <img src="docs/screenshots/02-search-results.png" width="240" alt="busca com resultados e opção limpar busca" />
  <img src="docs/screenshots/03-empty-search.png" width="240" alt="estado vazio: ué, não encontramos nadinha" />
</p>

Capturas do app Flutter rodando. A paridade com a versão nativa é intencional: o mesmo
design, os mesmos estados e a mesma formatação de moeda, para que a comparação entre as duas
implementações seja sobre o código e não sobre a aparência.

---

## Arquitetura

Clean architecture em três camadas com fluxo de dados unidirecional:

```
┌─────────────────────────────────────────────────────────┐
│  presentation                                           │
│  screen · components · cubit · module (DI + rota)       │
└─────────────────────┬───────────────────────────────────┘
                      │ depende de
                      ▼
┌─────────────────────────────────────────────────────────┐
│  domain                                                 │
│  models · repository (interface) · use case             │
│  dart puro — sem flutter, sem dio, sem widget           │
└─────────────────────▲───────────────────────────────────┘
                      │ implementa
┌─────────────────────┴───────────────────────────────────┐
│  data                                                   │
│  api (dio) · dtos · mapper · repository impl            │
└─────────────────────────────────────────────────────────┘
```

A camada de domínio não importa `package:flutter` nem `package:dio` — e isso não é
combinado verbal, é **verificado por lint** (ver *Regra de arquitetura*).

O `go_router_modular` junta duas coisas que no Android são sistemas separados: o `Module`
declara **binds e rotas no mesmo arquivo**, e as dependências vivem e morrem com a rota —
sair do módulo dispara dispose automático, sem equivalente ao escopo manual do Koin.

---

## Decisões

### Estado: Cubit, não Bloc

O app tem uma tela e nenhum efeito colateral one-shot — erro é estado, não toast. Cubit
entrega fluxo unidirecional com métodos diretos; Bloc adicionaria uma hierarquia de eventos
que ninguém leria. A única coisa que Bloc traria de útil aqui seria `EventTransformer` para
o debounce, e isso se resolve com um `Timer` em quatro linhas.

### Guarda de `isClosed` depois de todo `await`

Cubit não tem `viewModelScope`: **nada cancela sozinho**. Um `await` pendente sobrevive ao
`close()`, e o `emit` seguinte lança. Cada ponto assíncrono do Cubit checa `isClosed` antes
de emitir — dois testes cobrem exatamente isso, incluindo o debounce pendente.

Foi a diferença que mais custou a internalizar vindo de Android, onde o escopo estruturado
resolve isso de graça.

### Paginação por cursor, não Paging

O `pagination.next_page` da resposta é a fonte da verdade do fim da lista (`null` = acabou).
O cursor só avança no sucesso, então falha de página faz o retry re-pedir a mesma página em
vez de pular. Há dedup por id ao anexar, porque a lista "liked" é mutável no servidor e o
mesmo produto pode voltar em duas páginas.

Controle manual dá estados testáveis linearmente e convive com busca local, o que uma
solução de paginação pronta dificultaria — distinguir "filtrei tudo" de "carregando mais"
exigiria complexidade extra.

### Busca local com debounce por `Timer`

`Flow.debounce` não tem par sobre Cubit. As opções eram `rxdart`, trocar Cubit por Bloc, ou
um `Timer` cancelável — o `Timer` resolve em quatro linhas e o `close()` cancela o pendente.

O custo é honesto e vale registrar: os testes de busca esperam **tempo real** (400ms cada).
Em Kotlin o tempo virtual do dispatcher de teste tornava isso instantâneo. Se a suíte
crescer, `fake_async` é a saída.

### Normalização de acento escrita à mão

Dart não tem `java.text.Normalizer`. A decomposição Unicode que vinha de graça virou uma
tabela de ~20 pares (`á→a`, `ç→c`). Preferi isso ao pacote `diacritic` porque é código
legível, e seis testes cobrem ele — incluindo idempotência.

### Divergência deliberada na regra de desconto

A regra ganhou uma guarda de `listed <= 0` que o original não tem. Em Kotlin, dividir por
zero dá `Infinity` e `roundToInt()` devolve `Int.MAX_VALUE` em silêncio; em Dart,
`double.infinity.round()` **lança** e derrubaria a listagem inteira por causa de um item.
Preço zerado é dado degenerado, mas um crash na lista é caro demais. Tem teste nomeando isso.

### Sem parse por codegen

DTOs têm `fromJson` escrito à mão. `freezed`/`json_serializable` existem, mas puxam
`build_runner`, e para um endpoint o codegen não se paga.

O preço aparece num detalhe que só morde em runtime: `(json['x'] as num).toDouble()`, nunca
`as double`. Se a API mandar `45` em vez de `45.0`, o Dart parseia como `int` e o cast direto
lança `TypeError`. Isso o `kotlinx.serialization` resolvia sozinho — aqui passa a ser
responsabilidade nossa, e tem teste cobrindo.

### O que não foi feito, e por quê

**Persistência local** — sem requisito de offline, a fonte de verdade da sessão é a lista em
memória. Filtrar em memória é sub-milissegundo; entities e mappers DB↔domínio seriam custo
sem ganho.

**Dark theme** — o design de referência especifica apenas o tema claro. Entregar um escuro
nunca validado é assumir risco de contraste ruim em algum estado.

**Multi-módulo (pacotes Dart separados)** — modularização se paga em build paralelo,
ownership por time, ou enforcement da regra de dependência. O terceiro já está resolvido por
lint, e os outros dois não se aplicam a uma tela com um dev. As pastas já respeitam a regra;
quebrar em pacotes amanhã seria mover arquivos.

---

## Qualidade de código

| Comando | O que faz |
|---|---|
| `make check` | tudo abaixo, em sequência |
| `make format-check` | falha se algo não está formatado em 80 colunas |
| `make analyze` | `very_good_analysis` + regras deste projeto |
| `make arch` | regra de dependência entre camadas |
| `make test` | 59 testes |

### Lint

Base é o **`very_good_analysis`**, bem mais estrito que o `flutter_lints` do template. Duas
regras estão desligadas, cada uma com o motivo escrito no `analysis_options.yaml`:
`public_member_api_docs` (exigiria dartdoc em todo membro público — regra de pacote
publicado, não de app) e `one_member_abstracts` (`ProductRepository` é contrato de camada,
não callback).

Onde o lint erra num caso específico, a supressão é **pontual e justificada**, nunca global.
São três no projeto inteiro, cada uma com o parágrafo explicando — por exemplo,
`debugLogDiagnostics: kDebugMode` parece redundante porque o analyzer avalia `kDebugMode`
como `const true` em debug, mas em release ele vira `false`, que é o motivo do argumento
existir.

Em `test/` há um `analysis_options.yaml` próprio que relaxa `avoid_redundant_argument_values`:
em teste, repetir o valor default é documentação, não ruído. Override por pasta é como o Dart
faz regra por escopo — não existe `sourceSets`.

### Regra de arquitetura

A versão Kotlin usa Konsist para quebrar o build quando alguém viola a regra de dependência.
Não existe Konsist em Flutter; o equivalente aqui é **`import_lint`**, que declara pares
`(target, from)` proibidos e reporta como diagnóstico do analyzer:

| Regra | Garante |
|---|---|
| `domain_nao_importa_data` | domínio não conhece a camada de dados |
| `domain_nao_importa_presentation` | domínio não conhece a UI |
| `domain_nao_importa_flutter` | domínio é Dart puro, sem widget nem `BuildContext` |
| `domain_nao_importa_infra` | domínio não conhece Dio |
| `cubit/screen/components_nao_importam_data` | UI e estado não falam direto com dados |

As regras foram verificadas introduzindo violações de propósito — regra que nunca dispara
não vale nada.

A última é uma adaptação consciente, e vale explicar. No app Android o DI vivia em `di/`,
fora da presentation, então bastava proibir a pasta inteira. Em Flutter, a convenção do
`go_router_modular` põe o `*_module.dart` junto da feature: o módulo é DI e rota no mesmo
arquivo, e conhecer as implementações concretas é literalmente a função dele. Em vez de
distorcer a estrutura para caber numa regra herdada, a regra passou a mirar o que de fato
protege — tela, componentes e cubit. **Seguir a convenção do framework vale mais que
replicar a regra do outro.**

---

## Testes

59 testes cobrindo as camadas de forma proporcional:

- **6 de normalização** — busca sem acento e sem case, incluindo idempotência.
- **11 de mapper** — a árvore da regra de desconto (sem `sale`, `sale == listed`,
  `sale > listed`, `sale < listed`, `listed` zerado), construção da URL de imagem e
  propagação de `next_page`.
- **6 de parse de DTO** — sobre JSON cru da resposta real, cobrindo `sale` nulo, `sale`
  ausente e `listed` chegando como inteiro.
- **5 de repository** — sucesso, erro de rede, erro de parse, propagação de cursor.
- **20 de cubit** — carga inicial, paginação (append, dedup, `endReached`, concorrência),
  erro de página que não vira erro de tela, retry que não pula o cursor, busca (debounce,
  normalização, pausa da paginação, retomada ao limpar) e dois de ciclo de vida.
- **11 de widget** — os quatro estados-chave, a interação de digitar na busca, o erro de
  página inline, e o formatador de moeda.

Testes de lógica cobrem a árvore de decisão em profundidade; os de widget cobrem só o
roteamento estado → visual, sem repetir o que o Cubit já garante.

Detalhe que vale para quem vem de Android: **os testes de widget rodam na JVM do Dart**, em
milissegundos, junto com o resto da suíte. Os equivalentes em Compose viviam em `androidTest`
e exigiam device ou emulador. E overflow de layout lança exceção em teste, o que faz deles um
detector de layout quebrado de graça.

---

## Sobre as branches

Cada stack vive numa branch própria, para que dê para clonar uma e rodar só ela:

| Branch | Conteúdo |
|---|---|
| esta | app em Flutter, sozinho |
| Kotlin/Compose | app nativo Android, sozinho |
| `main` | os dois juntos, com ponte de navegação nativo ↔ Flutter |

A `main` é onde as duas implementações convivem no mesmo app, comunicando por
`MethodChannel` — a mesma abordagem que times que adotam Flutter incrementalmente usam para
rodar telas Flutter dentro de um app nativo existente.
