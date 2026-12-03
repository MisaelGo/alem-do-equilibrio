# Revisão visual — Capítulo I

## Integração com as outras branches

- PrologueController: o aviso usa a mesma imagem E do HUD, com texto Pular prólogo. O manipulador de teclado permanece ESC nesta branch, por solicitação expressa; a branch de mecânicas deve mudar somente o KeyCode para E.
- ExplorationController: manter a chamada updateBlueObeliskDepth no updateCamera, as mensagens de interface e a ocultação de prompts MARKER_D/2D/3D ao integrar. A remoção funcional das estações de distância continua com a branch de mecânicas.
- ZoneManager: preservar os registros de interação, gatilhos, colisões e atualização dos obeliscos; as mudanças são visuais. Os trilhos e encaixes continuam visíveis.
- Diálogos e banco de questões não foram editados. A caixa de diálogo ajusta a altura para falas longas; recomenda-se dividir falas extensas em unidades curtas na revisão narrativa.

## Retratos integrados

Os dois retratos novos foram adicionados em 128 × 150 px, sem modificar os sprites de mapa.
Caminhos: src/main/resources/images/proton_soldier_dialogue.png e src/main/resources/images/electron_soldier_dialogue.png.
PNG transparente RGBA, canvas 128 × 150 px (referência Élia); enquadramento cabeça/ombros, proporções próximas, sem margem transparente excessiva. O quadro existente mede 118 × 118 e a imagem ocupa até 108 × 108 com proporção preservada e smooth=false.
Estética: pixel art detalhada, contorno escuro, luz superior/lateral, metal sombreado, rosto/visor visível, sem texto. Preservar capacete e símbolo + vermelho ou − azul e identidade dos sprites originais npc_proton_warrior.png e npc_electron_warrior.png. Não ampliar o sprite de mapa como retrato. O DialogueController já associa cada retrato ao respectivo soldado.
Vetor: imagem existente 128 × 150; margens transparentes são recortadas em execução.

## Validação

GitHub Actions, execução 47122129717: 72 testes aprovados, nenhuma falha ou erro (commit 7b396f7d374bb4e8055ee4859a428fe2beeeec75).

## Verificação manual complementar

Em janela normal e maximizada, conferir menu centralizado, aviso do prólogo e interação com Nilo, textos longos, avisos centralizados e contador de cerâmica. No Vale testar oclusão do obelisco azul nas três posições do trilho, à frente e atrás, e confirmar que o vermelho permanece inalterado. Conferir títulos/nomes/saídas em todas as regiões, quiz, HUD das Ruínas/Planalto e tela final. A inspeção interativa não é substituída pela compilação.
