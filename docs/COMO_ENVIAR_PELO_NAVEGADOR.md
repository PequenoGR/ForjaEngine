# Como enviar o ForjaEngine pelo navegador do celular

Este guia usa só o navegador do celular: criar o repositório no GitHub, enviar os arquivos, rodar o workflow, baixar o APK e coletar o log se algo falhar.

> **Atalho para atualizações (Fase 1 em diante):** com o repositório já criado e o Termux configurado, rode `bash ~/storage/downloads/forja_atualizar.sh`. O script copia a pasta local inteira, cria o commit, envia com `git push --force`, espera o **Android CI** e baixa o APK para `Download/ForjaEngine-fase0-debug.apk` ou o log de erro para `Download/ForjaEngine-erro-ci.txt`. O envio manual pelo navegador continua possível, mas são 67 arquivos. O primeiro build com a Fase 2 baixa o NDK r30 e o CMake e demora mais que os anteriores.

## Antes de começar

- Uma conta gratuita no GitHub.
- Os arquivos da pasta `ForjaEngine` já criados no celular (em `Download/Inteligência artificial/ForjaEngine`).
- Recomendado abrir o site do GitHub no modo “Site para computador” do navegador: menu do navegador, marcar “Site para computador” ou “Desktop site”. Facilita os botões e caminhos longos.

## Parte 1 — Criar o repositório

1. Abra `https://github.com/new`.
2. Em **Repository name**, digite `ForjaEngine`.
3. Escolha **Public** (Actions grátis sem limite prático) ou **Private** (usa os minutos gratuitos mensais; cada build gasta poucos minutos).
4. **Não** marque “Add a README file”, **não** escolha `.gitignore` e **não** escolha licença. O projeto já traz os seus próprios arquivos e marcar essas opções criaria conflito no primeiro envio.
5. Toque em **Create repository**.

## Parte 2 — Enviar os arquivos

No celular, o seletor de arquivos do navegador não preserva pastas: se você usar “Upload files” e escolher arquivos soltos, eles vão todos para a raiz do repositório e o projeto não compila. O jeito confiável pelo navegador é criar cada arquivo pelo botão **Add file → Create new file**, digitando o caminho completo. O GitHub cria as pastas automaticamente.

Para cada arquivo da lista abaixo:

1. No repositório, toque em **Add file** e depois em **Create new file**.
2. No campo de nome do arquivo, digite o caminho completo, por exemplo `.github/workflows/android.yml` ou `app/src/main/res/values/strings.xml`.
3. Abra o arquivo correspondente no celular (app Arquivos ou editor de texto), copie tudo e cole no campo de conteúdo do GitHub.
4. Toque em **Commit changes** e confirme em **Commit changes**.
5. Repita para o próximo arquivo. São 67 arquivos no total.

Dica: o GitHub permite abrir o arquivo original no celular pelo app Arquivos, selecionar tudo, copiar, e colar no navegador. Para arquivos pequenos como XML e Kotlin, confira se a indentação foi preservada.

### Lista de arquivos (na ordem sugerida)

Raiz do repositório:

1. `.gitignore`
2. `gradle.properties`
3. `settings.gradle.kts`
4. `build.gradle.kts`
5. `gradle/libs.versions.toml`
6. `README.md`
7. `PROGRESSO.md`
8. `THIRD_PARTY_NOTICES.md`
9. `.github/workflows/android.yml`

Documentação:

10. `docs/PLANO.md`
11. `docs/ARQUITETURA.md`
12. `docs/ARQUIVOS.md`
13. `docs/RISCOS.md`
14. `docs/DEPENDENCIAS.md`
15. `docs/COMO_ENVIAR_PELO_NAVEGADOR.md`

Módulo `core-model` (novo na Fase 1):

16. `core-model/build.gradle.kts`
17. `core-model/src/main/kotlin/com/forjaengine/coremodel/ProjectDocument.kt`
18. `core-model/src/main/kotlin/com/forjaengine/coremodel/JsonMigrations.kt`
19. `core-model/src/main/kotlin/com/forjaengine/coremodel/ProjectJson.kt`
20. `core-model/src/main/kotlin/com/forjaengine/coremodel/ProjectEditing.kt`
21. `core-model/src/main/kotlin/com/forjaengine/coremodel/ProjectStore.kt`
22. `core-model/src/test/kotlin/com/forjaengine/coremodel/TestSupport.kt`
23. `core-model/src/test/kotlin/com/forjaengine/coremodel/ProjectJsonTest.kt`
24. `core-model/src/test/kotlin/com/forjaengine/coremodel/ProjectEditingTest.kt`
25. `core-model/src/test/kotlin/com/forjaengine/coremodel/ProjectStoreTest.kt`

Módulo do app:

26. `app/build.gradle.kts`
27. `app/src/main/AndroidManifest.xml`
28. `app/src/main/java/com/forjaengine/editor/MainActivity.kt`
29. `app/src/main/java/com/forjaengine/editor/core/BuildInfoFormatter.kt`
30. `app/src/main/java/com/forjaengine/editor/projects/ForjaApp.kt`
31. `app/src/main/java/com/forjaengine/editor/projects/ForjaAppState.kt`
32. `app/src/main/java/com/forjaengine/editor/projects/ForjaComponents.kt`
33. `app/src/main/java/com/forjaengine/editor/projects/Dialogs.kt`
34. `app/src/main/java/com/forjaengine/editor/projects/UiHelpers.kt`
35. `app/src/main/java/com/forjaengine/editor/projects/ProjectListScreen.kt`
36. `app/src/main/java/com/forjaengine/editor/projects/ProjectScreen.kt`
37. `app/src/main/java/com/forjaengine/editor/projects/SceneScreen.kt`
38. `app/src/main/java/com/forjaengine/editor/ui/theme/Theme.kt`
39. `app/src/test/java/com/forjaengine/editor/core/BuildInfoFormatterTest.kt`

Recursos:

40. `app/src/main/res/values/strings.xml`
41. `app/src/main/res/values-en/strings.xml`
42. `app/src/main/res/values/colors.xml`
43. `app/src/main/res/values/themes.xml`
44. `app/src/main/res/drawable/ic_launcher_foreground.xml`
45. `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
46. `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`

Novos na Fase 2 (núcleo nativo e tela de teste):

47. `engine-native/build.gradle.kts`
48. `engine-native/src/main/AndroidManifest.xml`
49. `engine-native/src/main/java/com/forjaengine/engine/NativeEngine.kt`
50. `engine-native/src/main/cpp/CMakeLists.txt`
51. `engine-native/src/main/cpp/jni_bridge.cpp`
52. `engine-native/src/main/cpp/core/Engine.h`
53. `engine-native/src/main/cpp/core/Engine.cpp`
54. `engine-native/src/main/cpp/math/Mat4.h`
55. `engine-native/src/main/cpp/render/Camera2D.h`
56. `engine-native/src/main/cpp/render/Camera2D.cpp`
57. `engine-native/src/main/cpp/render/Renderer.h`
58. `engine-native/src/main/cpp/render/SpriteBatch.h`
59. `engine-native/src/main/cpp/render/SpriteBatch.cpp`
60. `engine-native/src/main/cpp/render/GlRenderer.h`
61. `engine-native/src/main/cpp/render/GlRenderer.cpp`
62. `engine-native/src/main/cpp/scene/Scene.h`
63. `engine-native/src/main/cpp/scene/Scene.cpp`
64. `engine-native/src/test/cpp/core_tests.cpp`
65. `scripts/verificar_alinhamento_16kb.py`
66. `app/src/main/java/com/forjaengine/editor/nativecore/NativeEngineView.kt`
67. `app/src/main/java/com/forjaengine/editor/nativecore/NativeCoreScreen.kt`

### Caminho alternativo (recomendado): Termux com git e gh

Com o Termux e os scripts `Download/forja_enviar.sh` (primeiro envio) e `Download/forja_atualizar.sh` (atualizações), o envio e o download do APK são automáticos:

```sh
bash ~/storage/downloads/forja_atualizar.sh
```

O GitHub vai pedir login: use um token de acesso pessoal (Settings → Developer settings → Personal access tokens) como senha, ou o navegador com `gh auth login` depois de instalar `gh`. Nunca salve tokens ou chaves dentro da pasta do projeto.

## Parte 3 — Rodar o workflow

1. No repositório, abra a aba **Actions**.
2. Toque no workflow **Android CI** na lista da esquerda.
3. Se não houver execução automática, toque em **Run workflow**, escolha a branch `main` e confirme.
4. Aguarde o job **Testes, lint e APK debug** terminar (alguns minutos no primeiro build, porque baixa Gradle e dependências).
5. Verde indica sucesso. Vermelho indica falha: siga a Parte 5 para coletar o log.

## Parte 4 — Baixar e instalar o APK

1. Na execução concluída, role até **Artifacts**.
2. Baixe **ForjaEngine-Fase0-APK**. O GitHub entrega um ZIP.
3. Extraia o ZIP pelo app Arquivos. Dentro dele estarão `ForjaEngine-fase0-debug.apk` e `SHA256SUMS.txt`.
4. Toque no APK. Se o Android pedir permissão para instalar apps desconhecidos, permita para o app Arquivos ou para o navegador.
5. Instale e abra o ForjaEngine. Na Fase 2 deve aparecer a tela **ForjaEngine** com a lista de projetos (ou o logotipo e “Nenhum projeto ainda”), os botões **Novo projeto** e **Núcleo** no topo e, no rodapé, **Versão 0.3.0-fase2 • build 3 • Fase 2**.
6. Toque em **Núcleo** para abrir a tela do núcleo nativo: deve aparecer um quadrado colorido com sprites girando, o nome do renderizador OpenGL ES, FPS, tempo de quadro, sprites, vértices, chamadas de desenho e o tamanho da superfície. Toque em **Teste: 1.000 sprites** e confira se aparecem 1.000 sprites, 6.000 vértices e 1 chamada de desenho, com FPS atualizando.
7. Opcional: mude o idioma do sistema para inglês e reabra o app; os textos devem ficar em inglês (New project, No projects yet, Core, Native core).

O nome do APK e do artefato continua `ForjaEngine-fase0-debug.apk` e `ForjaEngine-Fase0-APK` porque o script de download depende desse nome; o conteúdo é o build mais recente enviado.

O APK debug é assinado com a chave de depuração do runner do GitHub e serve para testes. Ele não é um APK de produção.

## Parte 5 — Coleta de log e relatórios

Se algo falhar, colete os dois itens abaixo e envie para análise:

1. **Artefato de relatórios:** em **Artifacts**, baixe **ForjaEngine-Fase0-relatorios** (ZIP). Dentro dele ficam os relatórios de testes e de lint:
   - `app/build/reports/tests/testDebugUnitTest/index.html` (testes do app)
   - `core-model/build/reports/tests/test/index.html` (testes do `core-model`, Fase 1 em diante)
   - `app/build/reports/lint-results-debug.html` (lint)
   - Com o script: os relatórios ficam em `Download/ForjaEngine-relatorios/`.
2. **Log do job:** abra o job **Testes, lint e APK debug**, toque no menu de engrenagem no canto superior direito e escolha **Download log archive**. O arquivo vem em ZIP. O passo que falhou aparece em vermelho na tela; toque nele para ver as últimas linhas.

Diga também em qual passo o job parou e a mensagem de erro em vermelho.

## Problemas comuns

| Sintoma | Causa provável | O que fazer |
|---|---|---|
| Job nem começa | Arquivo `.github/workflows/android.yml` não foi criado no caminho certo | Confira na aba **Code** se a pasta `.github/workflows` existe |
| Erro no passo de SDK | Pacote de plataforma errado ou licença | Desde a API 37 o pacote tem versão menor (`platforms;android-37.2`, por causa do Compose 1.13.1); confira se o workflow está atualizado |
| Erro de plugin ou Gradle | Algum arquivo Kotlin/Gradle copiado com trecho faltando | Compare o arquivo no GitHub com o original e corrija pelo botão de lápis |
| Erro de recurso `R.string` ou `R.drawable` | Arquivo de `res/` não enviado ou com caminho errado | Confira os sete arquivos da pasta `res` na lista |
| Erro de módulo `:core-model` não encontrado | `settings.gradle.kts`, `core-model/build.gradle.kts` ou fontes do `core-model` não foram enviados | Use o script ou confira os itens 16 a 25 da lista |
| Erro de módulo `:engine-native`, NDK ou CMake | `engine-native` ou `scripts/verificar_alinhamento_16kb.py` não foram enviados, ou o pacote `ndk;30.0.16248370` / `cmake;3.22.1` não instalou | Use o script ou confira os itens 47 a 67; no log, veja o passo “Instalar componentes do Android SDK” |
| Teste nativo de host falhou | Erro em `core_tests` ou no `CMakeLists.txt` | Veja no log o passo “Rodar testes nativos (host)” e envie a mensagem |
| Falha de alinhamento 16 KB | Biblioteca nativa sem `p_align` de 16 KB, `.so` comprimido no APK ou biblioteca de ABI 32 bits (`armeabi-v7a`) | Veja no log o passo “Verificar alinhamento 16 KB das bibliotecas nativas”; o app filtra `arm64-v8a` no `app/build.gradle.kts` |
| Lint falhou | Regra de lint apontando problema | Veja `lint-results-debug.html`, envie o trecho e corrija |
| APK não instala no celular | Pacote já instalado com outra assinatura ou Android anterior ao 8.0 | Desinstale a versão anterior e confirme Android 8.0 ou superior |
| Tela em branco ao abrir | Build ou tema com problema | Envie o log do Android: Configurações → Sobre o telefone → Informações do software → Toque em Número da versão, depois use `adb logcat` se tiver ADB |

## Segurança

- Nunca envie keystores, senhas ou tokens para o repositório.
- O `.gitignore` já bloqueia `*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `*.pem`, `*.key`, `.env` e `local.properties`.
- O projeto não tem permissão de internet e não coleta dados.
