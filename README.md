# Além do Equilíbrio

RPG 2D educativo desenvolvido em Java e JavaFX, baseado em conceitos de Física III (eletromagnetismo). Explore Eletéria, resolva desafios e utilize os conhecimentos de Física para recuperar o primeiro fragmento do Núcleo do Equilíbrio.

## Download e execução — Windows 64 bits

1. Acesse a [página de versões (Releases)](https://github.com/MisaelGo/alem-do-equilibrio/releases).
2. Na versão mais recente, em **Assets**, baixe `AlemDoEquilibrio-Windows-x64.zip` (não o arquivo Source code).
3. Clique com o botão direito no ZIP e escolha **Extrair tudo**. Use uma pasta em que você tenha permissão de escrita, como Documentos.
4. Abra a pasta `AlemDoEquilibrio` e execute `AlemDoEquilibrio.exe`.

O jogo é portátil: não exige instalação do Java, JavaFX, Maven ou IntelliJ. Mantenha o executável junto às pastas `app` e `runtime`. Não execute diretamente de dentro do ZIP. Guarde seu arquivo de progresso `savegame.txt` ao trocar de versão.

O executável é distribuído sem assinatura digital comercial. Confira a origem no repositório oficial antes de executá-lo. A versão portátil é destinada a Windows x64; não funciona nativamente em Linux ou macOS.

## Execução pelo código-fonte

Requisitos: JDK 26 e Maven. O Maven obtém as dependências JavaFX 26.0.1.

```bash
mvn clean verify
mvn javafx:run
```

## Empacotamento

O workflow **Publicar jogo portátil para Windows**, em Actions, gera a distribuição com `jpackage`, executa os testes, verifica a abertura da janela e publica um ZIP nos Releases. Pode ser executado manualmente na branch `main`.
