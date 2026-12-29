# Riscos e mitigações

| # | Risco | Impacto | Probabilidade | Mitigação |
|---|---|---|---|---|
| 1 | Build da Fase 0 falhar no primeiro CI por detalhe de versão ou configuração | Médio | Média | Versões vêm das notas oficiais; workflow guarda relatórios de teste e lint; correção rápida pelo histórico do Actions. |
| 2 | Pacote de plataforma da API 37 ou Compose BOM 2026.12.00 indisponíveis no runner | Alto | Média (já ocorreu) | API 37 exige o pacote com versão menor; o Compose 1.13.1 exige compileSdk 37.1 ou mais novo, então usamos 37.2 com `compileSdk { version = release(37) { minorApiLevel = 2 } }` e `platforms;android-37.2` no workflow. |
| 3 | Lint bloquear o build por regra nova | Médio | Média | Rodar `lintDebug` separado no CI para ver o relatório; corrigir o código ou ajustar a configuração com justificativa. |
| 4 | Exportação sem Gradle esbarrar em recursos que exigem `aapt2` | Alto | Alta | Limitar o patch a manifest, ícones em caminhos fixos e assets; manter `resources.arsc` intacto; testar com APK modelo gerado no CI. |
| 5 | Assinatura apksig no Android exigir APIs Java não disponíveis ou dex extra grande | Médio | Média | Testar apksig 9.4.1 no aparelho na Fase 6 e medir tamanho; alternativa é usar um assinador menor com licença permissiva. |
| 6 | Alinhamento 16 KB esquecido em bibliotecas nativas | Alto | Média | Flag `-Wl,-z,max-page-size=16384` no CMake, `useLegacyPackaging = false` no app, verificação automática no CI com `scripts/verificar_alinhamento_16kb.py` (ELF e ZIP) e a mesma checagem no `exporter`. |
| 7 | Desempenho abaixo de 60 FPS com 1.000 sprites em 4 GB | Médio | Média | Um lote de sprites por quadro, sem alocações por sprite, teste de host com 1.000 sprites (6.000 vértices) e tela “Núcleo nativo” com 1.000 sprites para medir FPS no aparelho; atlas de texturas nas próximas fases. |
| 8 | Paridade editor/jogo quebrar | Alto | Média | Um único snapshot JSON e testes de ida e volta; o play do editor e o jogo exportado usam o mesmo carregador C++. |
| 9 | Tamanho do APK editor crescer demais com motor, Box2D, Jolt e Lua | Médio | Média | `runtime-player` separado, exclusão de ABIs não usadas, flags de otimização e R8 no release. |
| 10 | Perda da chave de assinatura do usuário | Alto | Baixa | Backup exportável protegido por senha e aviso claro na interface. |
| 11 | Vazamento de chave no repositório | Alto | Baixa | `.gitignore` cobre keystores; nenhum segredo em código ou workflow; chave gerada só no aparelho. |
| 12 | Termux/ADB indisponíveis no aparelho do usuário | Baixo | Alta | O fluxo principal é pelo navegador e GitHub Actions; Termux é opcional. |
| 13 | Dependência com licença incompatível entrar por engano | Médio | Baixa | `THIRD_PARTY_NOTICES.md` e `docs/DEPENDENCIAS.md` revisados a cada fase; JUnit 4 já foi trocado por TestNG. |
| 14 | Falta de teste em aparelho real no CI | Médio | Média | Testes unitários amplos, lint e relatórios; testes instrumentados com emulador arm64 quando estável. |
| 15 | Limite de armazenamento ou memória em celulares de 4 GB durante exportação | Médio | Média | Streaming de ZIP, evitar carregar o APK inteiro em memória e limpar arquivos temporários. |
| 16 | NDK r30 ou CMake 3.22.1 indisponíveis no runner ou build nativo lento demais | Médio | Baixa | Versões fixadas no Gradle e instaladas via `sdkmanager` no CI; primeiro build baixa o NDK e pode levar mais minutos; testes de host em C++ validam o núcleo sem emulador. |
