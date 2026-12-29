# Avisos de licenças de terceiros — ForjaEngine

O ForjaEngine só usa bibliotecas com licenças permissivas (MIT, zlib, BSD, Apache 2.0, Unlicense ou domínio público). Esta lista será exibida também na tela “Sobre” do app.

## Já usadas nas Fases 0 a 2

| Componente | Versão | Licença | Uso |
|---|---|---|---|
| Android Gradle Plugin e componentes AndroidX / Jetpack Compose | AGP 9.4.1; Compose BOM 2026.12.00; activity-compose 1.13.0; lifecycle-runtime-compose 2.9.4 | Apache License 2.0 | Build, interface e ciclo de vida |
| Kotlin (compilador e stdlib, embutidos no AGP 9.4) e plugins Compose, JVM e serialization | 2.5.0 | Apache License 2.0 | Linguagem, Compose Compiler, `core-model` e `engine-native` |
| kotlinx-serialization-json | 1.13.0 | Apache License 2.0 | JSON versionado de projetos no `core-model` |
| TestNG | 7.13.0 | Apache License 2.0 | Testes unitários |
| Gradle | 9.6.0 | Apache License 2.0 | Sistema de build |
| Android NDK | r30 `30.0.16248370` | Apache License 2.0 (ferramenta de build) | Compilação C++17 e JNI do motor; não é distribuído no APK |
| CMake | 3.22.1 | BSD 3-Clause (ferramenta de build) | Configuração do build nativo; não é distribuído no APK |
| Gradle setup-gradle Action e demais GitHub Actions oficiais | conforme workflow | MIT | Automação do CI |

O OpenGL ES 3.0 usado pelo motor é uma API do sistema Android, não uma biblioteca de terceiros incluída no APK. Não há bibliotecas nativas de terceiros embutidas na Fase 2.

## Planejadas para as próximas fases

| Componente | Versão planejada | Licença | Fase | Uso |
|---|---|---|---|---|
| stb_image | commit `1da9ade1e66195252114f5da497f244704a6c58d` | MIT ou domínio público (dupla) | 3 | Decodificação de imagens |
| Lua | 5.4.9 | MIT | 4 | Scripts de jogos |
| Box2D | 3.2.0 | MIT | 5 | Física 2D |
| Jolt Physics | 5.7.0 | MIT | 7 | Física 3D |
| miniaudio | 0.11.26 | Unlicense ou MIT-0 (dupla) | 5 | Áudio |
| cgltf | 1.15 | MIT | 7 | Carregamento de modelos glTF |
| apksig | 9.4.1 | Apache License 2.0 | 6 | Assinatura APK v2/v3 |

## Itens descartados por licença

- JUnit 4 (EPL 1.0): substituído por TestNG.
- Quaisquer bibliotecas GPL, LGPL, AGPL ou com cláusulas não comerciais: não serão usadas.

## Obrigações

- MIT, BSD, zlib e Apache 2.0 exigem manter o aviso de copyright e a licença originais nos arquivos de terceiros incluídos no repositório e no app.
- Os textos completos das licenças serão adicionados junto com cada biblioteca, na pasta `licenses/` do repositório, e mostrados na tela “Sobre”.

## Observação

As versões listadas como planejadas foram verificadas em fontes oficiais na data de criação deste arquivo. Elas podem ser ajustadas nas fases seguintes se houver incompatibilidade de compilação, mantendo sempre licenças permissivas.
