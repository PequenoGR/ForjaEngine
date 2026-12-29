# Arquitetura do ForjaEngine

## Visão geral

O ForjaEngine é um app Android com um editor em Kotlin + Jetpack Compose e um motor nativo em C++17. O editor guarda o documento em memória usando o módulo `core-model`, renderiza o viewport chamando o motor pela JNI e salva o projeto em JSON versionado. O jogo exportado é um APK separado que contém o mesmo motor e um runtime enxuto, e carrega a mesma cena pelo mesmo caminho de serialização.

## Módulos

### `app`

- Ponto de entrada Android (`MainActivity`), navegação, permissões e integração com o sistema.
- Carrega `engine-native` e oferece telas de projetos, editor, console, exportação e “Sobre”.
- Na Fase 1 contém a lista de projetos, a lista de cenas de um projeto e a lista de entidades de uma cena, com diálogos de criação, renomeação, duplicação e exclusão.
- `ForjaApp` guarda a pilha de navegação em memória (`ProjectList` → `Project` → `Scene` e `NativeCore`) e `ForjaAppState` executa as operações do `ProjectStore` em `Dispatchers.IO`, mantendo o projeto aberto em estado observável do Compose.
- A pasta de dados é `<filesDir>/forja-projects`, com um subdiretório `projects/<id>/project.json` e `assets/` por projeto.
- Na Fase 2, `nativecore/NativeEngineView` é um `GLSurfaceView` OpenGL ES 3.0 que chama o motor nativo no thread de renderização e trata pausa, retomada e destruição; `nativecore/NativeCoreScreen` mostra o viewport, informações do renderizador e estatísticas (FPS, tempo de quadro, sprites, vértices e chamadas de desenho), com botões para 4 e 1.000 sprites. A tela é aberta pelo botão “Núcleo” na barra da lista de projetos.

### `core-model`

- Modelos Kotlin de projeto, cena, entidades, componentes e assets (`ProjectDocument`, `ProjectSettings`, `SceneDocument`, `EntityDocument`, `EntityKind`).
- Serialização JSON com `kotlinx-serialization-json` em `ProjectJson`, com `formatVersion` no projeto e na cena e migração em `JsonMigrations` (versão atual 1; migração 0 → 1 cobre `title`, `posX`/`posY` e padrões de campos).
- Edição imutável em `ProjectEditing` (renomear, adicionar, atualizar e remover cenas e entidades; a última cena não pode ser removida) e regras de nome em `NameRules`.
- Armazenamento em `ProjectStore` com escrita atômica (`.tmp` + rename), listagem que ignora projetos corrompidos, validação de IDs seguros, duplicação com novos IDs de cena e exclusão recursiva.
- Testes de ida e volta, migração, edição e fluxo de armazenamento em TestNG.

### `editor`

- Telas e lógica do editor: lista de projetos, hierarquia de cena, inspetor de componentes, viewport, console Lua, navegador de assets e ferramentas.
- Mantém o estado do documento e envia comandos ao motor (criar entidade, alterar transformação, iniciar/parar execução).
- Gera o snapshot JSON consumido tanto pelo modo play do editor quanto pelo jogo exportado.

### `engine-native`

- Biblioteca Android C++17 compilada com NDK r30 (`30.0.16248370`) e CMake `3.22.1`, ligada por JNI, ABI `arm64-v8a`.
- Implementado na Fase 2:
  - **Núcleo (`core/Engine`):** loop de quadro (`frame`), `advance` determinístico, relógio monotônico, pausa/retomada atômica, animação das rotações, FPS, tempo de quadro, layout da grade de sprites conforme o aspecto da tela e limites de 1 a 20.000 sprites.
  - **Renderizador (`render/Renderer` + `render/GlRenderer`):** interface abstrata (inicializar, desligar, redimensionar, início/fim de quadro, desenhar cena, estatísticas e info) com implementação OpenGL ES 3.0: shaders GLSL ES 3.00, VAO/VBO, textura branca 1×1, mistura alfa e um lote de sprites por quadro.
  - **Câmera (`render/Camera2D`):** viewport, posição, zoom, altura visível e projeção ortográfica.
  - **Cena e sprites (`scene/Scene`, `render/SpriteBatch`):** sprites com posição, tamanho, rotação, escala e cor; cada sprite vira 6 vértices (posição, UV e cor).
  - **JNI (`jni_bridge.cpp` + `NativeEngine.kt`):** criar, destruir, redimensionar, pausar, definir sprites, renderizar quadro, ler estatísticas e info do renderizador.
- `GlRenderer` e `jni_bridge` só são compilados no Android; `forja_core` (Engine, Scene, Camera2D, SpriteBatch) também compila no host para os testes de `engine-native/src/test/cpp/core_tests.cpp` com um renderizador simulado.
- Threads: a thread de renderização do `GLSurfaceView` é dona do contexto gráfico e chama o motor; `setPaused` pode vir da thread principal porque usa `std::atomic`. A limpeza de GL acontece no thread de renderização ao desanexar a view.
- Planejado para as próximas fases: carregar o snapshot JSON no motor, Lua 5.4 (Fase 4), Box2D (Fase 5), miniaudio (Fase 5), Jolt e cgltf (Fase 7), `stb_image` (Fase 3).
- Alinhamento de 16 KB: `-Wl,-z,max-page-size=16384` no CMake, `useLegacyPackaging = false` no app e verificação automática no CI com `scripts/verificar_alinhamento_16kb.py` (segmentos `PT_LOAD` com `p_align >= 16384`, `.so` sem compressão e dados alinhados no ZIP do APK).

### `runtime-player`

- Projeto de app Android mínimo usado como modelo para o jogo exportado.
- Sem permissões, sem providers, sem bibliotecas de terceiros desnecessárias.
- Contém o motor nativo e o runtime Kotlin mínimo que abre o snapshot JSON embutido nos assets e inicia o loop.
- Compilado no CI como APK modelo e guardado como asset do `app` na Fase 6.
- O `applicationId` modelo é neutro; o `exporter` troca por `com.forjaengine.games.<slug>`.

### `exporter`

- Roda dentro do app, sem Gradle.
- Entradas: APK modelo do runtime, snapshot JSON final, scripts, assets do jogo, ícone, nome, versão e chave de assinatura do usuário.
- Etapas:
  1. Copiar o APK modelo para uma pasta de trabalho.
  2. Inserir snapshot, scripts e assets em caminhos fixos dentro do ZIP do APK.
  3. Substituir os ícones do launcher em caminhos fixos (PNG e adaptive icon XML) pelos ícones gerados.
  4. Aplicar patch no `AndroidManifest.xml` em formato AXML: `package`, `versionName`, `versionCode`, `android:label` literal e orientação, sem tocar em permissões.
  5. Manter `resources.arsc` intacto e sem entradas extras que exijam mudança de recursos.
  6. Executar zipalign com `-P 16` para garantir `.so` alinhados a 16 KB e demais entradas a 4 bytes.
  7. Assinar com apksig v2 e v3.
  8. Gravar o APK final na pasta de saída e oferecer instalação.
- Chave do usuário: gerada no aparelho, guardada cifrada com senha (AES-GCM com chave derivada por PBKDF2 ou Argon2 disponível na plataforma) em armazenamento privado do app, com backup exportável em arquivo protegido por senha. Nunca vai para o repositório.

## Fluxo do editor

1. Usuário abre um projeto; `core-model` desserializa o JSON e aplica migrações.
2. `editor` monta a árvore de cena no Compose e o viewport chama o motor nativo.
3. Alterações no inspetor viram comandos para o documento e para o motor, mantendo editor e play sincronizados.
4. “Play” envia o snapshot JSON ao motor, que recria a cena no mesmo caminho usado pelo runtime exportado.
5. “Exportar” gera o snapshot final, chama o `exporter` e produz o APK assinado.

## Paridade editor/jogo

- Editor: documento em Kotlin (`core-model`) para edição rápida e testes unitários.
- Runtime: motor C++ carrega o snapshot JSON gerado pelo mesmo `core-model`.
- Não existe formato escondido exclusivo do editor: toda informação necessária para o jogo está no snapshot.

## Formatos

- `project.json` (Fase 1): metadados do projeto, `formatVersion`, configurações (`designWidth` 1280 e `designHeight` 720), lista de cenas e, dentro de cada cena, as entidades com `id`, `name`, `kind`, `x`, `y`, `rotation`, `scaleX` e `scaleY`. Tudo em um arquivo por projeto em `projects/<id>/project.json`, ao lado de uma pasta `assets/`.
- `scenes/<id>.json` (planejado para migração futura, quando cenas crescerem): entidades, componentes, hierarquia e assets referenciados.
- `scripts/<nome>.lua`: scripts do projeto.
- `assets/`: imagens, áudios, fontes, modelos e tilesets.
- Todo JSON tem o campo `formatVersion` e uma função de migração por versão.

## Segurança e privacidade

- App editor sem permissão de internet por padrão.
- Jogo exportado sem permissões, salvo alguma que o próprio jogo peça em fase futura.
- Sem coleta de dados, sem anúncios, sem conta.
- `android:allowBackup="false"` no app editor; backup de projeto e de chave é explícito e feito pelo usuário.

## CI

- Workflow `Android CI`: checkout, JDK 17, Gradle 9.6.0, componentes do SDK (`platforms;android-37.2`, `build-tools;36.0.0`, `platform-tools`, `ndk;30.0.16248370`, `cmake;3.22.1`), testes nativos de host (CMake + `forja_core_tests`), testes TestNG (`:app:testDebugUnitTest :core-model:test`), lint, `assembleDebug`, verificação de alinhamento 16 KB no APK, SHA-256 e artefatos. Os nomes de artefato continuam `ForjaEngine-Fase0-APK` e `ForjaEngine-Fase0-relatorios` para manter compatibilidade com o script de download no celular.
- Nas fases seguintes o CI também compila `runtime-player`, `exporter` e roda testes instrumentados quando houver aparelho ou emulador configurado.
