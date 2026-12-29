# Dependências e licenças

Todas as dependências usam licenças permissivas: MIT, zlib, BSD, Apache 2.0, Unlicense ou domínio público. Versões fixas no `gradle/libs.versions.toml` quando gerenciadas pelo Gradle; as nativas serão fixadas por tag ou commit no CMake.

## Build, ferramentas e bibliotecas (Fases 0 a 2)

| Item | Versão | Licença | Onde é usada | Fonte de confirmação |
|---|---|---|---|---|
| Android Gradle Plugin | 9.4.1 | Apache 2.0 | `libs.versions.toml` | Notas de lançamento da AGP 9.4 e Google Maven |
| Gradle | 9.6.0 | Apache 2.0 | Workflow e build | Página oficial de versões do Gradle e nota da AGP 9.4 |
| Kotlin, plugin Compose, plugin JVM e plugin serialization | 2.5.0 | Apache 2.0 | Compilação Kotlin/Compose, `core-model` e `engine-native` | Documentação do Kotlin, Gradle Plugin Portal e Google Maven |
| kotlinx-serialization-json | 1.13.0 | Apache 2.0 | `core-model`: JSON versionado de projetos | Maven Central |
| Compose BOM | 2026.12.00 | Apache 2.0 | Dependências Compose | Google Maven |
| activity-compose | 1.13.0 | Apache 2.0 | `MainActivity` | Google Maven |
| lifecycle-runtime-compose | 2.9.4 | Apache 2.0 | `NativeCoreScreen`: `LocalLifecycleOwner` e ciclo de vida | Google Maven (mesma versão transitiva de activity-compose 1.13.0) |
| TestNG | 7.13.0 | Apache 2.0 | Testes unitários | Maven Central |
| JDK (Temurin) | 17 | GPLv2 com Classpath Exception (uso como ferramenta, não distribuída no app) | CI | Documentação da AGP 9.4 |
| Android SDK Platform 37.2 e Build Tools 36.0.0 | 37.2 (`platforms;android-37.2`) e 36.0.0 | Termos do Android SDK (ferramenta de build, não distribuída no app) | CI | Nota da AGP 9.4, repositório do SDK Manager e exigência do Compose 1.13.1 |
| Android NDK | r30 `30.0.16248370` | Apache 2.0 (ferramenta de build, não distribuída no app) | `engine-native`: compilação C++17 e JNI | Página oficial de downloads do NDK e repositório `android/ndk` |
| CMake (pacote do SDK) | 3.22.1 (`cmake;3.22.1`) | BSD 3-Clause (ferramenta de build, não distribuída no app) | `engine-native`: build nativo e testes de host | CMake.org e pacote do SDK Manager |
| GitHub Actions oficiais | checkout 7.0.1, setup-java 6.3.0, setup-gradle 6.5.0, upload-artifact 7.0.2 | MIT | Workflow | Repositórios oficiais no GitHub |

## Bibliotecas nativas e de runtime (fases futuras)

| Biblioteca | Versão planejada | Licença | Fase | Uso |
|---|---|---|---|---|
| stb_image | commit `1da9ade1e66195252114f5da497f244704a6c58d` | MIT ou domínio público | 3 | Imagens |
| Lua | 5.4.9 | MIT | 4 | Scripts |
| Box2D | 3.2.0 | MIT | 5 | Física 2D |
| Jolt Physics | 5.7.0 | MIT | 7 | Física 3D |
| miniaudio | 0.11.26 | Unlicense ou MIT-0 | 5 | Áudio |
| cgltf | 1.15 | MIT | 7 | Modelos glTF |
| apksig | 9.4.1 | Apache 2.0 | 6 | Assinatura v2/v3 |

Na Fase 2 não há biblioteca nativa de terceiros embutida no app: o motor usa apenas C++17, a STL do NDK, JNI, OpenGL ES 3.0 e a API `android/log`. O OpenGL ES é uma API do sistema Android, não uma biblioteca distribuída no APK.

## NDK e CMake

- NDK r30 (`30.0.16248370`), LTS de 2026, e CMake `3.22.1` estão fixados em `engine-native/build.gradle.kts` e instalados no CI com `sdkmanager "ndk;30.0.16248370" "cmake;3.22.1"`.
- A versão do NDK foi confirmada nas páginas oficiais de download e releases; o CMake `3.22.1` é o pacote estável disponível no SDK Manager.
- O NDK r30 usa alinhamento de 16 KB por padrão em arm64; o projeto reforça com `-Wl,-z,max-page-size=16384` e verifica o APK gerado no CI.

## O que não usamos

- JUnit 4 (EPL 1.0) — trocado por TestNG.
- Qualquer biblioteca GPL, LGPL, AGPL, com anúncios, rastreamento ou exigência de conta.
- Serviços pagos ou que exijam internet no app.

## Controle de licenças

1. Antes de adicionar uma biblioteca, verificar a licença no repositório oficial e registrar nesta tabela e em `THIRD_PARTY_NOTICES.md`.
2. Guardar o texto original da licença em `licenses/<biblioteca>-<versao>.txt` na mesma fase em que a biblioteca entrar.
3. Mostrar a lista na tela “Sobre” na Fase 8.
