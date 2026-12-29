# ForjaEngine

Editor de jogos 2D e 3D para Android, feito para rodar inteiro no celular: edição visual, scripts em Lua, física 2D e 3D, exportação de APK assinado e build na nuvem pelo GitHub Actions. Gratuito, offline, sem conta, sem anúncios e sem coleta de dados.

**Status atual: Fases 1 e 2 compiladas e aprovadas em testes, lint e geração de APK no CI de 29/12/2026 18:10; falhou apenas a verificação final de alinhamento 16 KB por uma biblioteca `armeabi-v7a` transitiva do Compose.** A correção (`abiFilters arm64-v8a` no app) já está aplicada e aguarda o próximo CI para gerar o APK verde. A Fase 0 já foi compilada, instalada e validada no celular.

## O que já existe

### Fase 0 — base

- Projeto Gradle Kotlin DSL com version catalog e versões fixas.
- Módulo `app` em Kotlin + Jetpack Compose, com tema escuro laranja, ícone adaptativo e textos em português do Brasil e inglês.
- Workflow `Android CI` que roda testes, lint, gera o APK debug e o publica como artefato.

### Fase 1 — projetos

- Módulo `core-model` em Kotlin/JVM puro:
  - Documento do projeto (`ProjectDocument`, `ProjectSettings`, `SceneDocument`, `EntityDocument`, `EntityKind`).
  - JSON versionado com `formatVersion` e migração de versão 0 para 1 (`title` → `name`, `posX`/`posY` → `x`/`y`, padrões de `settings`, rotação, escala e tipo).
  - Edição imutável de projeto, cenas e entidades, com validação de nomes (até 60 caracteres).
  - Armazenamento em `<filesDir>/forja-projects/projects/<id>/project.json` com escrita atômica (`.tmp` + rename), pasta `assets/` por projeto, ordenação por atualização, exclusão, renomeação e duplicação.
- Telas de projetos, cenas e entidades no app: criar, abrir, renomear, duplicar e excluir projeto; criar, abrir, renomear e excluir cena (a última cena não pode ser excluída); criar, editar e excluir entidade com nome, posição X/Y, rotação e escala X/Y.
- Testes unitários em TestNG no `app` e no `core-model` (JSON, migração, edição, armazenamento e formatação do texto de build).

### Fase 2 — núcleo nativo

- Módulo `engine-native` (biblioteca Android com CMake/NDK r30 e JNI).
- `NativeEngine.kt`: carrega `libforja_engine.so` e expõe criar, destruir, redimensionar, pausar, definir sprites, renderizar quadro e ler estatísticas.
- Motor em C++17:
  - `core/Engine`: loop de quadro com tempo, pausa/retomada, animação das rotações, FPS e estatísticas.
  - `render/Renderer`: interface abstrata de renderizador, preparada para Vulkan no futuro.
  - `render/GlRenderer`: implementação OpenGL ES 3.0 (shaders GLSL ES 3.00, VAO/VBO, textura branca 1×1, lote de sprites em uma chamada de desenho).
  - `render/Camera2D`: câmera 2D com posição, zoom, altura visível e projeção ortográfica.
  - `render/SpriteBatch`: gera 6 vértices por sprite com posição, UV e cor; usado também no teste de host.
  - `scene/Scene`: sprites com posição, tamanho, rotação, escala e cor.
- Tela **Núcleo nativo** no app (botão “Núcleo” na lista de projetos): viewport OpenGL ES com ciclo de vida Android (pausa, retomada, destruição no thread de renderização), estatísticas de FPS/quadro/sprites/vértices/chamadas de desenho e alternância entre demonstração com 4 sprites e teste com 1.000 sprites.
- Teste nativo de host em C++ (`engine-native/src/test/cpp/core_tests.cpp`) para câmera, lote de sprites (inclusive 1.000 sprites = 6.000 vértices) e motor com renderizador simulado.
- Linkagem das bibliotecas nativas com `-Wl,-z,max-page-size=16384` e verificação automática no CI do alinhamento ELF e ZIP em 16 KB (`scripts/verificar_alinhamento_16kb.py`).
- `packaging.jniLibs.useLegacyPackaging = false` no app para manter as bibliotecas sem compressão e alinhadas no APK.

## Versões principais

| Item | Versão |
|---|---|
| compileSdk | 37.2 (Android 17; `release(37)` com `minorApiLevel = 2`) |
| targetSdk | 37 |
| minSdk | 26 (Android 8.0) |
| AGP | 9.4.1 |
| Gradle | 9.6.0 |
| Kotlin (embutido no AGP) e plugins Compose/serialization | 2.5.0 |
| Compose BOM | 2026.12.00 |
| activity-compose | 1.13.0 |
| lifecycle-runtime-compose | 2.9.4 |
| kotlinx-serialization-json | 1.13.0 |
| TestNG | 7.13.0 |
| NDK | r30 `30.0.16248370` |
| CMake (SDK) | 3.22.1 |
| JDK | 17 |
| Build Tools | 36.0.0 |

Não há Gradle wrapper nesta fase: o workflow instala o Gradle 9.6.0 com `gradle/actions/setup-gradle` e chama `gradle` direto.

## Como compilar

A compilação acontece no GitHub Actions, de graça, em repositório público ou privado.

1. Envie o projeto ao repositório `ForjaEngine` seguindo `docs/COMO_ENVIAR_PELO_NAVEGADOR.md` (ou rode `bash ~/storage/downloads/forja_atualizar.sh` no Termux, se ele estiver configurado).
2. Abra a aba **Actions** do repositório e aguarde o fluxo **Android CI** terminar. O primeiro build com NDK/CMake baixa o NDK r30 e demora mais.
3. Baixe o artefato **ForjaEngine-Fase0-APK**, extraia o ZIP e instale o `ForjaEngine-fase0-debug.apk` no celular. O nome do arquivo e do artefato continua “fase0” porque o script de download depende desse nome; o conteúdo é o build da Fase 2 (`versionName 0.3.0-fase2`, `versionCode 3`).

Se a execução falhar, baixe o artefato **ForjaEngine-Fase0-relatorios** e o log do job e guarde para análise.

## Documentação

- `docs/PLANO.md` — objetivo, fases 0 a 8, critérios de aceite e regras do projeto.
- `docs/ARQUITETURA.md` — módulos, fluxo do editor, runtime, exportação de APK e paridade editor/jogo.
- `docs/ARQUIVOS.md` — árvore de arquivos atual e planejada por fase.
- `docs/RISCOS.md` — riscos técnicos e como mitigar.
- `docs/DEPENDENCIAS.md` — bibliotecas usadas e planejadas, versões e licenças.
- `docs/COMO_ENVIAR_PELO_NAVEGADOR.md` — passo a passo de envio, build, instalação e coleta de log.
- `THIRD_PARTY_NOTICES.md` — avisos de licenças de terceiros.
- `PROGRESSO.md` — registro do que foi feito, histórico do CI e do que falta.

## Limitações conhecidas das Fases 1 e 2

- O viewport da cena do projeto e os gizmos entram na Fase 3; a tela “Núcleo nativo” é uma demonstração separada, com sprites procedurais e textura branca.
- Ainda não há carregamento de imagens (stb_image), transparência por textura nem lotes com múltiplos materiais; isso acompanha os assets na Fase 3.
- O motor nativo ainda não lê o `project.json`; o snapshot do editor será ligado ao motor na Fase 3.
- O tipo de entidade (`EMPTY`, `CAMERA`, `SPRITE`) já existe no modelo, mas ainda não há seletor de tipo na interface: entidades novas nascem `EMPTY`.
- Os campos numéricos usam teclado de texto para permitir sinal negativo e vírgula decimal em qualquer teclado.
- A duplicação de projeto gera novos IDs de cena e mantém os IDs das entidades dentro da cópia, pois IDs só precisam ser únicos dentro do próprio projeto.
- Projetos migrados da versão 0 sem data de criação/atualização ficam com `0`, exibido como data de 1970.
- A orientação de tela pode reiniciar a navegação para a lista de projetos (o estado fica em memória, não em `SavedState`).
- O APK é gerado só para `arm64-v8a` (dispositivos 64 bits), porque o motor nativo só é compilado para essa ABI.
