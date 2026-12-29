# Árvore de arquivos do ForjaEngine

## Fase 2 — arquivos atuais (67 arquivos)

Todos os caminhos abaixo são relativos à raiz do repositório.

```text
ForjaEngine/
├── .gitignore
├── README.md
├── PROGRESSO.md
├── THIRD_PARTY_NOTICES.md
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── scripts/
│   └── verificar_alinhamento_16kb.py
├── .github/
│   └── workflows/
│       └── android.yml
├── docs/
│   ├── ARQUITETURA.md
│   ├── ARQUIVOS.md
│   ├── COMO_ENVIAR_PELO_NAVEGADOR.md
│   ├── DEPENDENCIAS.md
│   ├── PLANO.md
│   └── RISCOS.md
├── core-model/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com/forjaengine/coremodel/
│       │   ├── ProjectDocument.kt
│       │   ├── JsonMigrations.kt
│       │   ├── ProjectJson.kt
│       │   ├── ProjectEditing.kt
│       │   └── ProjectStore.kt
│       └── test/kotlin/com/forjaengine/coremodel/
│           ├── TestSupport.kt
│           ├── ProjectJsonTest.kt
│           ├── ProjectEditingTest.kt
│           └── ProjectStoreTest.kt
├── engine-native/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/forjaengine/engine/
│       │   │   └── NativeEngine.kt
│       │   └── cpp/
│       │       ├── CMakeLists.txt
│       │       ├── jni_bridge.cpp
│       │       ├── core/
│       │       │   ├── Engine.h
│       │       │   └── Engine.cpp
│       │       ├── math/
│       │       │   └── Mat4.h
│       │       ├── render/
│       │       │   ├── Camera2D.h
│       │       │   ├── Camera2D.cpp
│       │       │   ├── Renderer.h
│       │       │   ├── SpriteBatch.h
│       │       │   ├── SpriteBatch.cpp
│       │       │   ├── GlRenderer.h
│       │       │   └── GlRenderer.cpp
│       │       └── scene/
│       │           ├── Scene.h
│       │           └── Scene.cpp
│       └── test/cpp/
│           └── core_tests.cpp
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/forjaengine/editor/
        │   │   ├── MainActivity.kt
        │   │   ├── core/BuildInfoFormatter.kt
        │   │   ├── nativecore/
        │   │   │   ├── NativeEngineView.kt
        │   │   │   └── NativeCoreScreen.kt
        │   │   ├── projects/
        │   │   │   ├── ForjaApp.kt
        │   │   │   ├── ForjaAppState.kt
        │   │   │   ├── ForjaComponents.kt
        │   │   │   ├── Dialogs.kt
        │   │   │   ├── UiHelpers.kt
        │   │   │   ├── ProjectListScreen.kt
        │   │   │   ├── ProjectScreen.kt
        │   │   │   └── SceneScreen.kt
        │   │   └── ui/theme/Theme.kt
        │   └── res/
        │       ├── drawable/ic_launcher_foreground.xml
        │       ├── mipmap-anydpi-v26/ic_launcher.xml
        │       ├── mipmap-anydpi-v26/ic_launcher_round.xml
        │       ├── values/colors.xml
        │       ├── values/strings.xml
        │       ├── values/themes.xml
        │       └── values-en/strings.xml
        └── test/java/com/forjaengine/editor/core/
            └── BuildInfoFormatterTest.kt
```

Arquivos gerados apenas no CI, não versionados: `app/build/`, `core-model/build/`, `engine-native/.cxx/`, `engine-native/build/`, `build-native-host/`, `.gradle/`, `artifacts/` e `licenses/` (quando existir).

## Planejado por fase

### Fases 3 a 5 — Editor 2D, texturas, Lua e física/áudio/UI

```text
engine-native/src/main/cpp/
├── script/LuaRuntime.cpp
├── physics/Physics2D.cpp
├── audio/AudioEngine.cpp
├── assets/ImageLoader.cpp
└── json/JsonParser.cpp
app/src/main/java/com/forjaengine/editor/
├── viewport/ViewportView.kt
├── scene/HierarchyPanel.kt
├── inspector/InspectorPanel.kt
├── console/ConsoleScreen.kt
└── scripts/ScriptEditorScreen.kt
```

### Fase 6 — Exportação de APK

```text
runtime-player/
├── build.gradle.kts
└── src/main/
    ├── AndroidManifest.xml
    └── java/com/forjaengine/player/PlayerActivity.kt
exporter/
├── build.gradle.kts
└── src/
    ├── main/java/com/forjaengine/exporter/
    │   ├── ApkExporter.kt
    │   ├── ManifestPatcher.kt
    │   ├── IconReplacer.kt
    │   ├── Zipalign.kt
    │   ├── ApkSigner.kt
    │   └── KeyVault.kt
    └── test/java/com/forjaengine/exporter/
        ├── ManifestPatcherTest.kt
        └── KeyVaultTest.kt
```

### Fases 7 e 8 — 3D, blocos visuais, profiler e tutorial

```text
engine-native/src/main/cpp/
├── physics3d/JoltPhysics.cpp
├── model/GltfLoader.cpp
└── render/Renderer3D.cpp
app/src/main/java/com/forjaengine/editor/
├── about/AboutScreen.kt
├── profiler/ProfilerOverlay.kt
└── tutorial/TutorialScreen.kt
licenses/
```

## Regras para novos arquivos

- Nada de marcadores de pendência, reticências, pedidos para outra pessoa completar o código ou função vazia.
- Textos de interface sempre em recursos (`strings.xml`), com pt-BR padrão e inglês em `values-en`.
- Chaves, keystores e arquivos `.env` nunca entram no repositório (já cobertos pelo `.gitignore`).
