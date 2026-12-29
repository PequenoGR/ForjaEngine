# Progresso do ForjaEngine

Atualizado em: 29/12/2026

## Resumo

| Fase | Estado |
|---|---|
| 0 — Esqueleto e “Olá, ForjaEngine!” | Concluída: CI verde, APK instalado e tela validada no celular |
| 1 — Projetos | Compilação, testes e lint passaram no CI de 29/12/2026 18:10; aguardando o APK verde |
| 2 — Núcleo nativo | Compilação nativa, testes de host, lint e APK passaram no CI de 29/12/2026 18:10; falhou só a verificação de 16 KB por uma biblioteca `armeabi-v7a` transitiva do Compose; correção (`abiFilters arm64-v8a`) aplicada, aguardando novo CI |
| 3 a 8 | Planejadas em `docs/PLANO.md` |

## Fase 0 — Esqueleto e “Olá, ForjaEngine!”

Status: **concluída e validada no celular**.

### Histórico do CI

- **29/12/2026 — 1ª execução:** o repositório foi criado e os arquivos enviados. O job parou no passo “Instalar componentes do Android SDK” porque `platforms;android-37` não existe: desde a API 37 o Google publica a plataforma por versão menor (`platforms;android-37.0`, `37.1`, `37.2`).
- **Correção 1:** `app/build.gradle.kts` passou a usar o DSL novo da AGP 9 (`compileSdk { version = release(37) { minorApiLevel = 0 } }` e `targetSdk { version = release(37) }`) e o workflow passou a instalar `platforms;android-37.0`.
- **29/12/2026 — 2ª execução:** o SDK instalou e o Gradle 9.6.0 + AGP 9.4.1 configuraram o projeto. A falha passou para `:app:checkDebugAarMetadata`: as bibliotecas Compose 1.13.1 (Compose BOM 2026.12.00) exigem compilação contra a API 37.1 ou mais nova (recomendado 37.2).
- **Correção 2:** `compileSdk` passou a `release(37) { minorApiLevel = 2 }` e o workflow passou a instalar `platforms;android-37.2`.
- **29/12/2026 — 3ª execução:** verde. `BuildInfoFormatterTest` 2/2, lint com 0 erros e 4 avisos, APK debug de 13.038.510 bytes, SHA-256 `f8cdda6e5a991b2e2049a7f7175ffdfa5966ce6722c6297c681773ba64d50699`. O APK foi baixado, conferido (ZIP íntegro, SHA-256 OK, recursos pt-BR/en e `MainActivity` presentes) e instalado; a tela “Olá, ForjaEngine!” abriu com versão, build e fase.

### Feito na Fase 0

- Pesquisa de versões estáveis e compatíveis em fontes oficiais (AGP 9.4.1, Gradle 9.6.0, Kotlin 2.5.0, Compose BOM 2026.12.00, activity-compose 1.13.0, TestNG 7.13.0, compileSdk 37.2 e targetSdk 37, minSdk 26, Build Tools 36.0.0, JDK 17).
- Escolha do modelo de build do AGP 9.4: Kotlin embutido, sem aplicar `org.jetbrains.kotlin.android`, aplicando apenas `com.android.application` e `org.jetbrains.kotlin.plugin.compose`.
- Projeto Gradle Kotlin DSL com version catalog, `settings.gradle.kts`, `gradle.properties`, `.gitignore` e módulo `app`.
- App Compose com tema escuro laranja, logotipo vetorial, textos em pt-BR e inglês e tela “Olá, ForjaEngine!”.
- Teste unitário TestNG de `describeBuild` (continua no projeto e é usado no rodapé da lista de projetos).
- Ícone adaptativo com bigorna e faísca.
- Workflow `Android CI` com testes, lint, geração do APK debug, SHA-256 e publicação de artefatos.
- Documentação completa: `README.md`, `PROGRESSO.md`, `THIRD_PARTY_NOTICES.md` e arquivos em `docs/`.
- Scripts no celular: `Download/forja_enviar.sh` (envio inicial) e `Download/forja_atualizar.sh` (reenvio, CI e download de APK/relatórios).

## Fase 1 — Projetos

Status: **compilação, testes e lint passaram no CI de 29/12/2026 18:10; aguardando o APK verde após a correção da Fase 2**.

### Histórico do CI

- **1º CI (29/12/2026 15:12) — falhou na compilação.** Gradle configurou, `:core-model:compileKotlin` e os recursos do `:app` passaram; erros em `:core-model:compileTestKotlin` e `:app:compileDebugKotlin`:
  - `ProjectEditingTest.kt` (linhas 36, 37, 60, 61, 79, 124, 180) e `ProjectStoreTest.kt` (linha 224): `Assert` do TestNG 7.13 trata parâmetros como não nulos e rejeitou `String?`, `SceneDocument?`, `Int?` e `ProjectDocument?`. Corrigido com `?.name.orEmpty()`, `?.entities.orEmpty().size`, `assertTrue(x == null)` e `assertTrue(store.list().none { ... })`; `assertNull` removido dos testes.
  - `UiHelpers.kt` (linha 15): `format.groupingUsed = false` não existe em Kotlin; trocado por `format.isGroupingUsed = false`.
  - Correções feitas localmente; aguardando reenvio.

### Feito na Fase 1

- `gradle/libs.versions.toml`, `build.gradle.kts` e `settings.gradle.kts`: módulo `core-model`, plugins `kotlin-jvm` e `kotlin-serialization` 2.5.0, biblioteca `kotlinx-serialization-json` 1.13.0.
- `core-model/build.gradle.kts`: Kotlin/JVM puro, JVM 17, TestNG.
- `core-model` fontes:
  - `ProjectDocument.kt`: documento do projeto, configurações, cena, entidade, `EntityKind`, `Ids`, `NameRules` (normalização, validação de 60 caracteres e nome de cópia) e `ProjectFormatException`.
  - `JsonMigrations.kt`: versão atual 1, migração 0 → 1 e rejeição de formato futuro.
  - `ProjectJson.kt`: codificação e decodificação com `formatVersion`, JSON legível, chaves padrão incluídas e chaves desconhecidas ignoradas.
  - `ProjectEditing.kt`: funções puras para renomear projeto, renomear/adicionar/remover cena e adicionar/atualizar/remover entidade; a última cena não pode ser removida.
  - `ProjectStore.kt`: listar, criar, carregar, salvar (atômico), renomear, duplicar e excluir projetos em `<root>/projects/<id>/project.json` com pasta `assets/`; rejeita IDs inseguros e ignora projetos corrompidos na listagem.
- `core-model` testes:
  - `ProjectJsonTest`: ida e volta, versão normalizada, chaves desconhecidas, migração 0 → 1 (incluindo conflitos e padrões), rejeição de versão futura, JSON inválido, raiz não objeto, campos obrigatórios ausentes e `formatVersion` inválido.
  - `ProjectEditingTest`: todas as operações de edição, validações, última cena, remoção de entidade inexistente e regras de nome/cópia/IDs.
  - `ProjectStoreTest`: criação com arquivo e `assets/`, nomes inválidos, ordenação, persistência, renomeação, duplicação independente, exclusão, projetos corrompidos/pastas inseguras ignorados, IDs inseguros e arquivo corrompido.
- App: telas `ProjectListScreen`, `ProjectScreen` e `SceneScreen`, estado `ForjaAppState` (operações em `Dispatchers.IO`), navegação com pilha e botão voltar do sistema, diálogos de texto e confirmação, cabeçalho com versão/build/fase, tema e ícone mantidos.
- `MainActivity`: pasta de projetos em `<filesDir>/forja-projects`, fase 1 no rodapé, `versionCode 2` e `versionName 0.2.0-fase1`.
- Recursos pt-BR (`values/strings.xml`) e inglês (`values-en/strings.xml`) atualizados; strings antigas da tela “Olá” removidas.
- Workflow: testes agora `:app:testDebugUnitTest :core-model:test` e relatórios do `core-model` incluídos no artefato.

### Decisões e justificativas

| Decisão | Motivo |
|---|---|
| Um único `project.json` por projeto na Fase 1 | Mantém o formato simples e atômico enquanto cenas/entidades são pequenas; o formato já tem `formatVersion` para separar cenas em arquivos próprios numa migração futura. |
| Pasta raiz `forja-projects/projects/<id>` | O `ProjectStore` recebe uma raiz e cria `projects/` dentro; a pasta privada `forja-projects` separa os dados do editor de outros arquivos do app. |
| Escrita atômica com `.tmp` + rename | Evita deixar `project.json` pela metade se o app for encerrado durante o salvamento. |
| `kotlinx-serialization-json` 1.13.0 | Biblioteca oficial do Kotlin, Apache 2.0, com suporte a `ignoreUnknownKeys` e JSON legível. |
| Estado de navegação em pilha na composição | Evita dependência extra de navegação nesta fase; o botão voltar do Android é tratado por `BackHandler`. |
| Entidades novas com tipo `EMPTY` | O seletor de tipo e os componentes de sprite/câmera entram na Fase 3; nesta fase só os campos de transformação são editáveis. |
| Sem `material-icons` | Botões continuam com texto (“Voltar”, “Opções”, “Renomear”, “Duplicar”, “Excluir”), evitando depender de artefato incerto do BOM. |

### Não feito nesta fase

- Build local: impossível neste celular (sem Java/Gradle/Git e Termux sem permissão para o agente).
- CI verde com a Fase 1: 1ª execução falhou na compilação; correções prontas, aguardando o usuário rodar o script de reenvio (o mesmo envio leva a Fase 2).
- APK com a Fase 1: **ainda não gerado**.

### Limitações conhecidas

- Sem viewport, sprites, câmera, scripts ou motor nativo (Fases 2 a 4).
- Sem seletor de tipo de entidade; sem desfazer/refazer; sem edição de `settings` do projeto.
- Campos numéricos usam teclado de texto para aceitar sinal negativo e vírgula decimal em qualquer teclado.
- Mensagens de erro de armazenamento aparecem como texto genérico na tela; o detalhe técnico fica nas exceções do `core-model`.
- A orientação de tela pode reiniciar a navegação para a lista de projetos (o estado é mantido em memória, não em `SavedState`).

## Fase 2 — Núcleo nativo

Status: **compilou e passou nos testes de host, TestNG, lint e geração de APK no CI de 29/12/2026 18:10; falhou apenas no último passo (verificação de 16 KB) por causa de uma biblioteca `armeabi-v7a` transitiva do Compose; correção aplicada no app (`abiFilters arm64-v8a`), aguardando novo CI e teste no aparelho**.

### Histórico do CI

- **29/12/2026 18:10 — execução única das Fases 1 e 2:**
  - Passaram: instalação do SDK/NDK/CMake, testes nativos de host (`forja_core_tests`), testes TestNG (`:app:testDebugUnitTest` e `:core-model:test`), `lintDebug` e `assembleDebug` (APK gerado).
  - Falhou só no passo “Verificar alinhamento 16 KB das bibliotecas nativas”: `lib/armeabi-v7a/libandroidx.graphics.path.so` é ELF32 (ABI 32 bits) e o script exige ELF64. O mesmo APK mostrava `lib/arm64-v8a/libforja_engine.so` e `lib/arm64-v8a/libandroidx.graphics.path.so` já com `p_align` mínimo de 16384 e dados alinhados no ZIP.
  - Causa: o `app` não filtrava ABI e o Compose traz `libandroidx.graphics.path.so` para quatro ABIs; só `arm64-v8a` é suportada pelo motor.
  - Correção: `ndk { abiFilters += listOf("arm64-v8a") }` no `defaultConfig` do `app` (o `engine-native` já filtrava), mensagem mais clara no script para ELF de 32 bits e documentação atualizada. Aguardando o próximo CI.

### Feito na Fase 2

- Módulo `engine-native` (biblioteca Android) com AGP 9.4.1, `compileSdk 37.2`, `minSdk 26`, NDK r30 `30.0.16248370`, CMake `3.22.1` e ABI `arm64-v8a`.
- `CMakeLists.txt`: biblioteca estática `forja_core` (Engine, Scene, Camera2D, SpriteBatch), biblioteca compartilhada `forja_engine` (JNI + GlRenderer + `forja_core`) linkada a `android`, `log` e `GLESv3`, com `-Wl,-z,max-page-size=16384`; alvo de testes de host opcional.
- `NativeEngine.kt`: carrega `libforja_engine.so` e expõe criar, destruir, redimensionar, pausar, quantidade de sprites, renderizar quadro, estatísticas e informações do renderizador.
- C++17:
  - `math/Mat4.h`: matriz ortográfica coluna a coluna.
  - `render/Camera2D`: viewport, posição, zoom, altura visível e projeção.
  - `scene/Scene`: sprites com posição, tamanho, rotação, escala e cor.
  - `render/SpriteBatch`: 6 vértices por sprite (posição, UV e cor), com rotação e escala.
  - `render/Renderer`: interface abstrata (inicializar, desligar, redimensionar, quadro, cena, estatísticas e info) para permitir Vulkan depois.
  - `render/GlRenderer`: OpenGL ES 3.0, shaders GLSL ES 3.00, VAO/VBO, textura branca 1×1, mistura alfa e um lote por quadro.
  - `core/Engine`: ciclo de vida, pausa/retomada com relógio monotônico, animação das rotações, FPS, quadro em ms, estatísticas, layout da grade de sprites conforme o aspecto da tela, limites de 1 a 20.000 sprites.
  - `jni_bridge.cpp`: ligação JNI das oito funções nativas, com log de erros e proteção de exceções na criação/destruição.
- App:
  - `NativeEngineView`: `GLSurfaceView` OpenGL ES 3.0 com config RGBA8888/depth16, preservação de contexto, `onPause`/`onResume`, renderização contínua, limpeza do motor no thread de renderização ao desanexar a view.
  - `NativeCoreScreen`: tela “Núcleo nativo” com viewport, informações do renderizador, FPS, tempo de quadro, sprites, vértices, chamadas de desenho, tamanho da superfície e botões para 4 sprites (demonstração) e 1.000 sprites (teste).
  - Entrada “Núcleo” na barra superior da lista de projetos; navegação e botão voltar integrados.
  - `packaging.jniLibs.useLegacyPackaging = false` para bibliotecas sem compressão e alinhadas no APK.
- Testes nativos de host (`engine-native/src/test/cpp/core_tests.cpp`): câmera (aspecto, zoom, posição), lote de sprites (rotação, UV, cor e 1.000 sprites = 6.000 vértices) e motor com renderizador simulado (inicialização, redimensionamento, 1.000 sprites, um lote por quadro, FPS, pausa, limites e desligamento).
- Workflow: instala `ndk;30.0.16248370` e `cmake;3.22.1`, roda os testes nativos de host antes do Gradle e executa `scripts/verificar_alinhamento_16kb.py` no APK gerado.
- `scripts/verificar_alinhamento_16kb.py`: confere ELF64 little-endian, todos os segmentos `PT_LOAD` com `p_align >= 16384`, `.so` sem compressão no ZIP e dados alinhados em 16384 bytes.
- Versão do app: `versionCode 3`, `versionName 0.3.0-fase2`, fase 2 no rodapé.
- Recursos pt-BR e inglês da tela do núcleo nativo adicionados.

### Decisões e justificativas

| Decisão | Motivo |
|---|---|
| `GLSurfaceView` com motor C++ chamado no thread de renderização | Entrega contexto OpenGL ES 3.0 e ciclo de vida confiáveis sem escrever um EGL próprio; o motor continua independente do Android para permitir Vulkan e testes de host. |
| Loop em `Engine::frame` chamado a cada quadro | Mantém tempo, pausa e estatísticas no C++ e deixa `advance` determinístico para os testes de host. |
| Sprites em lote com `glBufferData` por quadro | 1.000 sprites geram 6.000 vértices (192 KB) e uma única chamada de desenho, simples e suficiente para a meta de 60 FPS. |
| Textura branca 1×1 e cor por vértice | Permite renderizar sprites coloridos sem depender de imagens externas nesta fase; o carregamento de imagens fica para a Fase 3. |
| `stb_image` adiado para a Fase 3 | A Fase 2 não precisa decodificar imagens; adiar evita baixar terceiros no CMake sem necessidade e mantém o build nativo mínimo. |
| Testes de host com renderizador simulado | Validam câmera, lote de 1.000 sprites e ciclo do motor no CI sem emulador; o renderizador GL real é validado no aparelho pela tela “Núcleo nativo”. |
| `lifecycle-runtime-compose` 2.9.4 explícito | `LocalLifecycleOwner` vem desse artefato; a versão acompanha a dependência transitiva de `activity-compose` 1.13.0. |

### Não feito nesta fase

- CI verde com as Fases 1 e 2 e APK gerado: depende de o usuário rodar o script de envio.
- Medição de FPS em aparelho real: depende do APK instalado; a tela “Núcleo nativo” mostra FPS e o botão de 1.000 sprites.
- Carregamento de imagens e do `project.json` no motor: planejado para a Fase 3.

### Limitações conhecidas

- A tela “Núcleo nativo” é uma demonstração isolada; ainda não é o viewport de uma cena do projeto.
- Sem texturas de imagem, sem carregamento de assets e sem múltiplos materiais por quadro.
- O renderizador só usa OpenGL ES 3.0; Vulkan fica para depois, atrás da interface `Renderer`.
- Dispositivos sem OpenGL ES 3.0 mostram a mensagem de falha na tela “Núcleo nativo”; o Android 8.0+ compatível com OpenGL ES 3.0 é o alvo.

## Fases seguintes

- Fase 3 — Editor 2D: cena, hierarquia, inspetor, transformação, sprites, texturas, câmera, salvamento.
- Fase 4 — Lua, console e editor de scripts.
- Fase 5 — Física 2D (Box2D), áudio (miniaudio), UI e jogo de plataforma de exemplo.
- Fase 6 — Exportação de APK assinado no celular com `runtime-player` e apksig.
- Fase 7 — 3D: Jolt, cgltf, câmera 3D e editor 3D.
- Fase 8 — Blocos visuais, profiler, tutorial e tela “Sobre” com licenças.

### Versões usadas e planejadas

- NDK r30 `30.0.16248370` e CMake `3.22.1` usados na Fase 2 (confirmados no repositório oficial e no `sdkmanager`).
- `stb_image` (commit `1da9ade1e66195252114f5da497f244704a6c58d`) adiado para a Fase 3.
- Lua 5.4.9, Box2D 3.2.0, Jolt 5.7.0, miniaudio 0.11.26, cgltf 1.15, apksig 9.4.1 nas fases seguintes.
