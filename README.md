# Desafio Android Pleno — Enjoei

Lista de produtos consumindo a API pública do Enjoei, construída em Kotlin + Jetpack Compose. O foco foi tomar decisões proporcionais ao problema.

**Stack:** Kotlin · Jetpack Compose · Material 3 · Koin · Retrofit · Coil · Coroutines/Flow · Konsist

**Status:** 45 testes verdes (35 unitários + 5 arquitetura + 5 UI) · Arquitetura verificada por Konsist · Fidelidade ao Figma

---

## Como rodar

**Requisitos**
- Android Studio (versão recente com suporte a AGP 9.x)
- JDK 17
- Device ou emulador com Android 7.0+ (API 24)

**Executar**

```bash
./gradlew installDebug

Ou abra o projeto no Android Studio e rode em qualquer device conectado. sem `local.properties`, sem chaves de API, sem setup adicional, a API do enjoei usada é pública.

**rodar os testes**

```bash
./gradlew test                        # Unitários (35 testes) + arquitetura Konsist (5 testes)
./gradlew connectedDebugAndroidTest   # Testes de ui compose (5 testes, requer device/emulador)
```

O projeto foi versionado com Git durante todo o desenvolvimento, commits granulares por fase (data, domain, presentation, ui, testes) formam o histórico da construção, disponível na pasta `.git` incluída no zip.

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/01-home.png" width="240" alt="grid de produtos carregados" />
  <img src="docs/screenshots/02-search-results.png" width="240" alt="busca com resultados e opção limpar busca" />
  <img src="docs/screenshots/03-empty-search.png" width="240" alt="estado vazio: ué, não encontramos nadinha" />
</p>

---

## Arquitetura

Clean architecture enxuta em três camadas, com fluxo de dados unidirecional (udf):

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
│  puro kotlin — sem android, sem compose, sem retrofit   │
└─────────────────────▲───────────────────────────────────┘
                      │ implementa
┌─────────────────────┴───────────────────────────────────┐
│  data                                                   │
│  api (retrofit) · dtos · mapper · repository impl       │
└─────────────────────────────────────────────────────────┘
```

**A regra de dependência é verificada em CI pelo Konsist:** 5 testes de arquitetura garantem que a camada de domínio nunca importe Android, AndroidX, Retrofit, Coil ou classes de data, e que a presentation nunca fale diretamente com data. A arquitetura deixa de ser apenas um combinado verbal e vira um teste que quebra o build..

- Módulo único, (`domain`, `data`, `presentation`, `core`, `di`)
- Injeção de dependência: Koin (DSL nativa, sem codegen)
- Concorrência: `dispatcherprovider` injetado — i/o e busca offloaded para background dispatchers, Main Thread livre para renderização

---

### Decisões nao implementadas 

**Room / Persistência local** —  Sem requisito de offline no case, a fonte de verdade da sessão é a lista em memória na ViewModel. Filtrar uma lista em memória é sub-milissegundo; adicionar entities, DAOs e mappers DB↔Domain seria custo alto com ganho zero para o que o case avalia. 

**Paging 3** —   O case pede busca **local**, filtrando o que já foi carregado. Paging 3 é excelente para scroll infinito puro, mas briga com "busca local" e com o estado vazio (distinguir "filtrei tudo" de "carregando append" exige complexidade). Paginação manual com cursor na ViewModel dá controle total dos estados e testes lineares.

**Multi-Módulo** —  Modularização paga o próprio custo em build paralelo, ownership por time, ou enforcement da dependency rule via Gradle. Num desafio com uma única tela com um dev, esses três não se aplicam. O projeto é modular-ready as pastas já respeitam a regra de dependência, quebrar em módulos amanhã seria mover arquivos, não reescrever.

**MOVI com effects** —  O app tem uma tela, sem navegação, sem side-effects one-shot (erro é estado, não toast). UDF com state-only + funções de evento é o padrão certo aqui — MVI seria cerimônia sem função, acredito que seria overengineering para esse caso.

**Hilt** —  Koin em DSL pura dispensa KSP/KAPT, o que deixa o build mais simples e reduz a superfície para o sync quebrar. Koin também é o padrão que a stack do Enjoei usa segundo a descrição da vaga, então demonstrar essa skill diretamente pareceu mais valioso que provar adaptabilidade.

**Dark Theme** —  O Figma especifica apenas o tema claro. Entregar um Dark Mode que nunca foi validado contra design é assumir risco de aparecer com contraste ruim em algum estado. Tema claro fixo, com dynamic color desligado, preserva a identidade da marca em qualquer aparelho.

### Decisões implementadas 

**Paginação manual com cursor na ViewModel** — A `pagination.next_page` da resposta é a fonte da verdade do fim da lista (`null` = acabou). Cursor atualizado só no sucesso, falha mantém o cursor anterior, retry re-pede a mesma página em vez de pular. Dedup por ID ao anexar (lista "liked" é mutável no servidor).

**Busca local com debounce via `flow.debounce`** — Não `delay` manual. Isso mantém o teste determinístico usando tempo virtual do dispatcher (`advanceTimeBy`), sem depender do relógio real. Normalização com `Normalizer.Form.NFD` para busca sem acento e sem case ("café" acha "cafe").

**Estabilidade de Compose sem sujar o domínio** — `Immutablelist<product>` no state (o compose reconhece nativamente como estável), mais um `stability_config.conf` externo que marca `com.luan.enjoeitest.domain.model.*` como estável. O domínio continua puro Kotlin, e o compose faz skip dos itens inalterados em vez de recompor o grid inteiro a cada mudança.

**DispatcherProvider injetado** — I/O em `Dispatchers.IO`, filtragem em `Dispatchers.Default`, UI em `Dispatchers.Main`. Main Thread livre para 60fps de renderização. CancellationException relançada explicitamente antes de virar Result.Error, cancelamento estruturado preservado.

**Montserrat via Google Fonts** — O design do Figma usa a fonte Proxima Nova, que é proprietária/paga. Para não precisar embarcar `.ttf` sem licença no projeto, eu usei Montserrat (Google Fonts, SIL Open Font License) como substituta geometricamente equivalente.

**Material 3 com tema customizado** — Componentes e theming do Material 3 como base (acessibilidade, ripple, tokens), mas com paleta e tipografia da marca Enjoei, dynamic color desligado para preservar a identidade visual em qualquer aparelho.

---

## Testes

45 testes cobrindo as camadas de forma proporcional:

- **10 testes de mapper** — Regra de desconto derivada do preço (sale null, sale == listed, sale < listed, sale > listed), construção da URL de imagem, mapeamento de `next_page`.
- **4 testes de repository** — Sucesso, erro, propagação de `next_page`, `CancellationException` re-lançada.
- **4 testes de use case** — Delegação stateless.
- **17 testes da ViewModel** — Carga inicial (sucesso/erro/retry), paginação (append, dedup, endreached, concorrência), erro de paginação (retry mantém cursor), busca local (normalização, debounce determinístico, pausa da paginação, retomada ao limpar).
- **5 testes de arquitetura (konsist)** — Regras da Clean Architecture verificadas em CI.
- **5 testes de UI (Compose)** — Os 4 estados-chave (loading, sucesso, busca vazia, erro) + interação de digitar na busca.

Testes de lógica (rápidos, JVM) cobrem a árvore de decisão da VM em profundidade. Testes de UI cobrem só o roteamento estado → visual, sem replicar o que a VM já garante. Cada camada testada onde ela paga mais.

---

## Acessibilidade

- `contentdescription` no `asyncimage` de cada card (leitor de tela anuncia cada produto pelo título).
- `verticalscroll` no estado "nadinha", sob fonte ampliada do sistema, o botão "limpar busca" continua alcançável em vez de sair da tela.
- Área de toque do botão "limpar busca" respeita o mínimo de 42dp.

---

## Superpoderes de IA

A IA foi minha parceira de trabalho. O uso foi consciente e dividido em etapas distintas:

**Antes de codar — como Tech Lead consultora.** Antes de escrever a primeira linha, discuti o projeto inteiro com a IA atuando como Tech Lead. Apresentei meu plano inicial e as decisões que eu acreditava serem as melhores, e usei a conversa para debater cada ponto até chegar num consenso que eu pudesse defender (banco local vs. cache em memória, Paging 3 vs. paginação manual, MVI vs. MVVM). Isso virou um arquivo `claude.md` que serviu como fonte da verdade do projeto.

**Durante a implementação — como parceiro de programação (Claude Code).** Para tarefas repetitivas (boilerplate de DTOs, DI e scaffolding de tema), deleguei o trabalho ao Claude Code. Para a lógica de negócios, o fluxo foi diferente: eu escrevia a base e usava a IA para o *Red* do TDD (gerar testes que quebravam, aproveitando a dica de vocês!), e depois trabalhávamos juntos no *Green* (fazer o teste passar). Isso reduziu o retrabalho e ajudou a cobrir *edge cases*.

**Revisão de Código.** Ao terminar cada componente, pedia sugestões de melhoria. Aplicava apenas o que julgava agregar valor real, evitando o clássico "melhorar por melhorar", que só adiciona complexidade. Várias sugestões foram rejeitadas conscientemente.

**Revisão de Documentação.** E, claro, a IA também serviu como revisora deste próprio README, corrigindo ortografia, capitalização e sugerindo ajustes de clareza para garantir que a comunicação escrita ficasse tão polida quanto o código.

**Resumo:** As decisões técnicas e arquiteturais são minhas, refinadas e elevadas pelo uso da IA. A ferramenta acelerou a execução, mas não substituiu o meu julgamento. Tratei a IA como uma parceira exigente, e não como uma executora cega.

---

## 📦 Entrega

Foi um desafio excelente de construir! Entregue no formato *zap zip*, com a tela brilhando, a arquitetura no lugar e os testes garantindo o fluxo, conforme o combinado. 

Fico à disposição para aprofundarmos qualquer uma dessas escolhas (e os "porquês" por trás delas) em um papo técnico.