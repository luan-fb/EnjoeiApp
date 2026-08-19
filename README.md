# Enjoei — Android nativo

Lista de produtos consumindo a API pública do Enjoei, construída em Kotlin + Jetpack Compose.
O fio condutor do projeto foi tomar decisões proporcionais ao problema — resistir ao reflexo
de trazer ferramenta pesada para caso que não pede.

**Stack:** Kotlin · Jetpack Compose · Material 3 · Koin · Retrofit · Coil · Coroutines/Flow ·
Konsist

**Qualidade:** 45 testes verdes (35 unitários · 5 de arquitetura · 5 de UI) · regra de
dependência entre camadas verificada por Konsist

> Este repositório tem uma branch por stack. O mesmo app existe em Flutter na branch
> `flutter`, e a `main` junta os dois num app híbrido. Detalhes no fim.

---

## Como rodar

**Requisitos**

- Android Studio recente (com suporte a AGP 9.x)
- JDK 17
- Device ou emulador com Android 7.0+ (API 24)

**Executar**

```bash
./gradlew installDebug
```

Ou abra o projeto no Android Studio e rode em qualquer device conectado. Sem
`local.properties`, sem chave de API, sem setup adicional — a API do Enjoei usada é pública.

**Testes**

```bash
./gradlew test                        # 35 unitários + 5 de arquitetura (Konsist)
./gradlew connectedDebugAndroidTest   # 5 de UI em Compose (requer device/emulador)
```

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/01-home.png" width="240" alt="grid de produtos carregados" />
  <img src="docs/screenshots/02-search-results.png" width="240" alt="busca com resultados e opção limpar busca" />
  <img src="docs/screenshots/03-empty-search.png" width="240" alt="estado vazio: ué, não encontramos nadinha" />
</p>

---

## Arquitetura

Clean architecture enxuta em três camadas, com fluxo de dados unidirecional:

```
┌─────────────────────────────────────────────────────────┐
│  presentation                                           │
│  screen · viewmodel · state                             │
└─────────────────────┬───────────────────────────────────┘
                      │ depende de
                      ▼
┌─────────────────────────────────────────────────────────┐
│  domain                                                 │
│  models · repository (interface) · use case             │
│  kotlin puro — sem android, sem compose, sem retrofit   │
└─────────────────────▲───────────────────────────────────┘
                      │ implementa
┌─────────────────────┴───────────────────────────────────┐
│  data                                                   │
│  api (retrofit) · dtos · mapper · repository impl       │
└─────────────────────────────────────────────────────────┘
```

**A regra de dependência é verificada por teste, não por combinado.** Cinco testes de Konsist
garantem que a camada de domínio nunca importe Android, AndroidX, Retrofit, Coil ou classes de
`data`, e que a presentation nunca fale diretamente com `data`. A arquitetura deixa de ser
documentação e vira algo que quebra o build.

- Módulo único, com pacotes `domain`, `data`, `presentation`, `core` e `di`
- Injeção de dependência: Koin, em DSL pura, sem codegen
- Concorrência: `DispatcherProvider` injetado — I/O e filtragem vão para dispatchers de
  background, deixando a Main Thread livre para renderizar

---

## Decisões

### Paginação manual com cursor na ViewModel

O `pagination.next_page` da resposta é a fonte da verdade do fim da lista (`null` = acabou).
O cursor só é atualizado no sucesso, então falha de página mantém o cursor anterior e o retry
re-pede a mesma página em vez de pular. Há dedup por ID ao anexar, porque a lista "liked" é
mutável no servidor e o mesmo produto pode voltar em duas páginas.

### Busca local com debounce via `Flow.debounce`

Não `delay` manual. A diferença aparece no teste: com o operador de Flow, o debounce responde
ao tempo virtual do dispatcher (`advanceTimeBy`), então os testes de busca são determinísticos
e instantâneos em vez de depender do relógio real.

Normalização com `Normalizer.Form.NFD` para busca sem acento e sem case — "cafe" encontra
"Café".

### Estabilidade de Compose sem sujar o domínio

`ImmutableList<Product>` no state, que o Compose reconhece nativamente como estável, mais um
`stability_config.conf` externo marcando `com.luan.enjoeitest.domain.model.*` como estável.

O domínio continua Kotlin puro — nenhuma anotação de Compose vaza para dentro dele — e mesmo
assim o runtime faz skip dos itens inalterados em vez de recompor o grid inteiro a cada
mudança de estado.

### `DispatcherProvider` injetado

I/O em `Dispatchers.IO`, filtragem em `Dispatchers.Default`, UI em `Dispatchers.Main`. Main
Thread livre para 60fps.

`CancellationException` é relançada explicitamente antes de virar `Result.Error`, preservando
o cancelamento estruturado — sem isso, cancelar uma corrotina viraria um erro visível na tela.

### Material 3 com tema da marca

Componentes e theming do Material 3 como base, pelo que vem junto (acessibilidade, ripple,
tokens), mas com paleta e tipografia próprias e *dynamic color* desligado, para a identidade
visual não mudar de aparelho para aparelho.

A fonte de referência do design é a Proxima Nova, que é proprietária. Para não embarcar um
`.ttf` sem licença, usei Montserrat (Google Fonts, SIL Open Font License) como substituta
geometricamente equivalente.

---

## O que não foi feito, e por quê

**Room / persistência local** — sem requisito de offline, a fonte de verdade da sessão é a
lista em memória na ViewModel. Filtrar em memória é sub-milissegundo; entities, DAOs e mappers
DB↔domínio seriam custo alto com ganho nenhum.

**Paging 3** — é excelente para scroll infinito puro, mas briga com busca local: distinguir
"filtrei tudo e não sobrou nada" de "estou carregando mais" exige complexidade extra. A
paginação manual dá controle total dos estados e testes lineares.

**Multi-módulo** — modularização se paga em build paralelo, ownership por time, ou enforcement
da regra de dependência via Gradle. O terceiro já está resolvido pelo Konsist, e os outros dois
não se aplicam a uma tela com um dev. As pastas já respeitam a regra de dependência; quebrar em
módulos amanhã seria mover arquivos, não reescrever.

**MVI com effects** — uma tela, sem navegação, sem efeito one-shot (erro é estado, não toast).
UDF com state-only mais funções de evento é o padrão certo aqui; MVI seria cerimônia sem função.

**Hilt** — Koin em DSL pura dispensa KSP/KAPT, o que deixa o build mais simples e reduz a
superfície para o sync quebrar. Num projeto deste tamanho, o custo do processamento de anotação
não se justifica.

**Dark theme** — o design de referência especifica apenas o tema claro. Entregar um escuro que
nunca foi validado contra design é assumir risco de contraste ruim em algum estado.

---

## Testes

45 testes distribuídos onde cada camada paga mais:

- **10 de mapper** — a árvore da regra de desconto derivada do preço (`sale` nulo,
  `sale == listed`, `sale < listed`, `sale > listed`), construção da URL de imagem e
  mapeamento de `next_page`.
- **4 de repository** — sucesso, erro, propagação de `next_page` e `CancellationException`
  relançada.
- **4 de use case** — delegação stateless.
- **17 da ViewModel** — carga inicial (sucesso, erro, retry), paginação (append, dedup,
  `endReached`, concorrência), erro de paginação mantendo o cursor, e busca local
  (normalização, debounce determinístico, pausa da paginação, retomada ao limpar).
- **5 de arquitetura (Konsist)** — as regras da clean architecture verificadas em CI.
- **5 de UI (Compose)** — os quatro estados-chave (loading, sucesso, busca vazia, erro) mais a
  interação de digitar na busca.

Testes de lógica, rápidos e na JVM, cobrem a árvore de decisão da ViewModel em profundidade.
Os de UI cobrem só o roteamento estado → visual, sem replicar o que a ViewModel já garante.

---

## Acessibilidade

- `contentDescription` no `AsyncImage` de cada card, para o leitor de tela anunciar o produto
  pelo título.
- `verticalScroll` no estado vazio: sob fonte ampliada do sistema, o botão "limpar busca"
  continua alcançável em vez de sair da tela.
- Área de toque do botão "limpar busca" respeita o mínimo de 42dp.

---

## IA no processo de desenvolvimento

Usei IA neste projeto de forma deliberada, com papéis distintos em cada etapa. Registro aqui
porque *como* se usa a ferramenta diz mais sobre critério técnico do que *se* se usa.

**Antes de codar — como interlocutor de arquitetura.** Antes da primeira linha, submeti o
plano a um debate ponto a ponto: banco local ou cache em memória, Paging 3 ou paginação
manual, MVI ou UDF state-only, Hilt ou Koin. O objetivo não era receber uma resposta, era
ter as minhas premissas atacadas até sobrar só o que eu conseguisse defender sozinho. Boa
parte da seção *O que não foi feito* saiu desse processo — e as decisões finais contrariam
o que a ferramenta sugeria de início em mais de um caso, porque a sugestão default tende ao
"traga a biblioteca robusta" independentemente do tamanho do problema.

**Durante a implementação — dois modos, conscientemente separados.** Para código de baixa
densidade de decisão (boilerplate de DTOs, scaffolding de tema, módulos de DI) deleguei a
escrita e revisei o resultado. Para a lógica de negócio o fluxo foi invertido: eu definia o
comportamento, a IA escrevia o *Red* do TDD — os testes que falham — e só então eu
implementava o *Green*. Gerar teste antes da implementação evita o viés de escrever teste que
confirma o código que você acabou de escrever, e foi o que fez aparecerem casos como o
cursor que não pode avançar em falha de página e a dedup por ID.

**Na revisão — com viés explícito para rejeitar.** Ao fechar cada componente eu pedia crítica,
e a maior parte das sugestões foi descartada. Sugestão de IA tende a otimizar por
"boa prática genérica": extrair abstração que só tem um uso, adicionar camada de indireção
"para o futuro", cobrir caso que o domínio já torna impossível. Aceitar tudo produz código
que parece maduro e é só complexo. O filtro que apliquei foi sempre o mesmo: isso resolve um
problema que eu tenho hoje, ou um problema que eu imagino ter?

**O limite.** A ferramenta acelera a digitação e amplia a superfície de revisão. Ela não
decide arquitetura, não escolhe trade-off e não assume o custo de manutenção da escolha —
isso continua sendo trabalho de engenharia, e é onde eu quero ser avaliado.

---

## Sobre as branches

Cada stack vive numa branch própria, para que dê para clonar uma e rodar só ela:

| Branch | Conteúdo |
|---|---|
| esta | app Android nativo, sozinho |
| `flutter` | o mesmo app em Flutter, com Cubit e go_router_modular |
| `main` | os dois juntos, com ponte de navegação nativo ↔ Flutter |

A versão em Flutter não é um port mecânico: as mesmas decisões de arquitetura foram
reconstruídas na plataforma, e vários pontos precisaram divergir — não existe
`viewModelScope` para cancelar corrotinas pendentes, `Flow.debounce` não tem par sobre Cubit,
e todo o aparato de estabilidade do Compose deixa de ser necessário.

A `main` é onde as duas implementações convivem no mesmo app, comunicando por `MethodChannel`
— a mesma abordagem que times usam para adotar Flutter incrementalmente dentro de um app
nativo existente.
