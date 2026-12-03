# Trilha sonora — Capítulo 1

Seleção aprovada para Além do Equilíbrio. **Importação concluída:** os 13 arquivos
MP3 estão versionados em `src/main/resources/audio/`, junto de
`soundtrack-sources.json`, que registra as fontes, as licenças declaradas e os hashes SHA-256.
A integração JavaFX é local: o jogo não acessa a internet para reproduzir as músicas.
O código mantém faixas anteriores como fallback quando disponíveis.
Não é necessário baixar novamente os arquivos para executar o projeto.

A conferência auditiva de volumes, loops e transições deve ser feita dentro do jogo.

## Faixas incluídas e fontes originais

| Arquivo MP3 | Faixa | Página original |
| --- | --- | --- |
| music_01_neutral.mp3 | Exploration Theme — Cleyton Kauffman | https://opengameart.org/content/exploration-theme |
| music_02_insulators.mp3 | Kokopelli's Labyrinth Theme — Cleyton Kauffman | https://opengameart.org/content/kokopellis-labyrinth-theme |
| music_03_crossroads.mp3 | Ancient Mysteries — sperrylion | https://opengameart.org/content/ancient-mysteries |
| music_04_coulomb.mp3 | Revelation | https://opengameart.org/content/revelation-0 |
| music_05_field.mp3 | Hard Dungeon — MintoDog | https://opengameart.org/content/hard-dungeon |
| music_06_ruins.mp3 | Great Labyrinth — MintoDog | https://opengameart.org/content/great-labyrinthorchestral-dungeon-music |
| music_07_boss.mp3 | Boss Battle Theme — Cleyton Kauffman | https://opengameart.org/content/boss-battle-theme |
| music_08_ending.mp3 | A New Day | https://opengameart.org/content/a-new-day |
| music_prologue.mp3 | Prologue Theme | https://opengameart.org/content/prologue-theme |
| music_machine.mp3 | Quantum Stone | https://opengameart.org/content/quantum-stone |
| music_battle.mp3 | Chiptune Battle Music | https://opengameart.org/content/chiptune-battle-music |
| music_chamber.mp3 | JRPG - End Dungeon | https://opengameart.org/content/jrpg-end-dungeon |
| music_victory.mp3 | Victory | https://opengameart.org/content/victory |

A seleção pretende utilizar somente CC0 1.0:
https://creativecommons.org/publicdomain/zero/1.0/.
O importador exige confirmação explícita na página original antes do download,
gera um manifesto de URLs e hashes e interrompe a importação de cada faixa
quando não consegue confirmar a licença. Verifique o autor e a variante de áudio
na página antes de distribuir, especialmente se houver múltiplas versões.

## Reimportação opcional em um computador com internet

Somente se for necessário substituir ou regenerar as faixas, instale Python 3 e FFmpeg (no PATH). Na raiz do repositório:

```sh
python scripts/importar_trilha.py
```

O script converte as gravações para MP3 compatível com JavaFX, sem alterar os
recursos de efeitos sonoros. Confira o resultado e escute os loops antes de
adicionar os MP3 e `soundtrack-sources.json` ao Git.
Se alguma página estiver indisponível, obtenha o arquivo na fonte original
e converta-o para o nome indicado na tabela após verificar a licença.
