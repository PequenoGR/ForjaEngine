# Plano do ForjaEngine

## Objetivo

Construir um editor de jogos 2D e 3D que roda inteiro em um celular Android, no estilo Unity: cena editada visualmente, componentes, scripts em Lua, física 2D e 3D, áudio, UI, exportação de APK assinado no próprio aparelho e build na nuvem pelo GitHub Actions, sem custo e sem conta.

## Princípios

- **Tudo no celular:** o usuário cria, testa e exporta sem computador.
- **Grátis e offline:** sem conta, anúncios, telemetria ou coleta de dados; rede só é usada se o usuário pedir (por exemplo, acessar o GitHub).
- **Licenças permissivas:** apenas MIT, zlib, BSD, Apache 2.0, Unlicense ou domínio público.
- **Um só núcleo:** editor e jogo exportado usam o mesmo motor nativo e o mesmo formato de cena.
- **Sem atalhos:** cada fase entrega código completo, compilação, roteiro de teste, limitações e coleta de log.
- **Chaves nunca no repositório:** a chave de assinatura dos jogos fica só no aparelho, cifrada e com backup exportável.

## Metas técnicas

- `minSdk 26`, `targetSdk` na versão estável mais recente confirmável.
- ABI principal `arm64-v8a`; bibliotecas nativas alinhadas para páginas de 16 KB.
- 60 FPS em cena 2D com 1.000 sprites em aparelho intermediário de 4 GB.
- APK exportado instalável, com manifest editado, recursos ajustados, zipalign e assinatura v2/v3.
- Exportação no celular sem Gradle.

## Stack

- Kotlin + Jetpack Compose para o editor e o runtime Kotlin de apoio.
- C++17 + NDK/CMake + JNI para o motor nativo.
- OpenGL ES 3.0 com uma camada de abstração que permita Vulkan no futuro.
- Lua 5.4 para scripts; Box2D para física 2D; Jolt para física 3D; miniaudio para áudio; stb_image para imagens; cgltf para modelos 3D.
- JSON versionado com migração para projetos, cenas e configurações.
- Gradle Kotlin DSL, version catalog e versões fixas compatíveis.

## Módulos

| Módulo | Responsabilidade | Fase |
|---|---|---|
| `app` | Aplicativo editor: telas, navegação, integração com Android | 0 |
| `core-model` | Modelo de projeto, cena, componentes, serialização JSON versionada e migração | 1 |
| `editor` | Telas e lógica do editor: hierarquia, inspetor, viewport, console, assets | 1 a 5 |
| `engine-native` | Motor C++17: renderização, entrada, áudio, física, Lua, JNI | 2 |
| `runtime-player` | Modelo de APK do jogo exportado, sem permissões, sem providers, com assets do jogo | 5 e 6 |
| `exporter` | Injeção de cenas/scripts/assets, patch de manifest, zipalign, assinatura v2/v3, backup de chave | 6 |

## Fases

### Fase 0 — Esqueleto e “Olá, ForjaEngine!” (esta entrega)

- Projeto Gradle com catálogo de versões.
- App Compose com tela inicial, tema, ícone e textos pt-BR/en.
- Teste unitário TestNG.
- Workflow com testes, lint, APK debug e artefatos.
- Documentação de plano, arquitetura, arquivos, riscos, licenças e guia de envio.

Critério de aceite: workflow verde, teste passando, APK debug baixado e instalado, mostrando “Olá, ForjaEngine!” com versão, build e fase.

### Fase 1 — Projetos

- Módulo `core-model` com JSON versionado e migração.
- Tela de lista de projetos, criar, abrir, renomear, excluir e duplicar.
- Estrutura de projeto em pasta própria do app com `project.json` e `assets/`.
- Testes de serialização, migração e fluxo de projetos.

### Fase 2 — Núcleo nativo

- Módulos `engine-native` com CMake/NDK, JNI e carregamento da biblioteca.
- Loop de jogo, ciclo de vida Android, contexto OpenGL ES 3.0, abstração de renderizador.
- Renderização de sprites e câmera 2D; teste de 1.000 sprites.
- Verificação de alinhamento 16 KB das bibliotecas nativas.

### Fase 3 — Editor 2D

- Cena 2D com hierarquia, inspetor, gizmo de transformação e seleção.
- Sprites, texturas, camadas, ordenação, câmera.
- Salvar e reabrir cenas pelo mesmo snapshot JSON usado no jogo exportado.
- Desfazer e refazer.

### Fase 4 — Lua, console e editor de scripts

- Lua 5.4 embutido com API de cena, entrada e tempo.
- Editor de scripts com destaque de sintaxe, console de saída e erros.
- Recarregamento rápido de scripts sem reiniciar o jogo.

### Fase 5 — Física 2D, áudio, UI e jogo exemplo

- Box2D com corpos, colisores e juntas expostos no editor.
- miniaudio com reprodução de sons e músicas.
- Componentes de UI (botão, texto, imagem) e âncoras.
- Jogo de plataforma de exemplo montado no editor.

### Fase 6 — Exportação de APK no celular

- `runtime-player` compilado no CI e incluído como asset do app.
- `exporter` injeta cenas, scripts e assets; aplica patch no manifest AXML; substitui ícones em caminhos fixos; mantém `resources.arsc`; executa zipalign e assina com apksig v2/v3.
- Chave por usuário cifrada com senha e backup exportável.
- `applicationId` dos jogos `com.forjaengine.games.<slug>`.
- AAB e Play Store ficam para uma fase futura.

### Fase 7 — 3D

- Jolt, cgltf, câmera 3D, malhas, materiais e iluminação básica.
- Editor 3D com gizmos e visualização de cena.

### Fase 8 — Blocos visuais, profiler e tutorial

- Blocos visuais gerando ou organizando lógica em Lua.
- Profiler de FPS, tempo de quadro, memória e draw calls.
- Tutorial interativo e tela “Sobre” com licenças.

## Regras do projeto

- Proibido deixar marcadores de pendência, reticências, pedidos para outra pessoa completar o código ou função vazia com nome enganoso.
- Dizer claramente quando algo não compilou.
- Nunca afirmar que um APK existe sem tê-lo gerado.
- Manter `PROGRESSO.md` atualizado ao fim de cada fase.
- Nunca colocar chaves no repositório.
- O workflow roda testes, lint e gera APK como artefato.
