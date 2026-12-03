# Segunda revisão de cenários — integração

## Retratos
DialogueController.startDialogue(String dialogueId, Interactable source) recebe o NPC atual, com nome e geometria preservados; o callback recebe o ID alternativo, como antes na resolução. Usar para SOLDIER_CONFLICT_RESOLUTION e SOLDIER_PEACEFUL. O nome genérico Soldado é resolvido a partir do interlocutor atual, sem armazenar facção de conversa anterior. O nome explícito do herói ou outros personagens é preservado. A chamada mínima já foi feita no ExplorationController; conservar durante a integração com feature/revisao-2-mecanicas. Retratos existentes mantidos.

## Planalto
DECORATIONS contém apenas as pedras decorativas. Bancada, balança e monólito deixam de ser desenhados e de registrar bases; registro interagível do monólito removido. Os PNGs compartilhados e instrumentos do Vale permanecem. A base dos obeliscos mede 44 × 16 px, com âncora no pé do sprite de largura 48. CollisionManager já consome Pylon.base e Decoration.base; não precisa de nova regra. Os vetores, setores e requisitos permanecem intactos.

ZoneManager.updateBlueObeliskDepth(Node hero, double heroX, double heroY) mantém a assinatura usada em ExplorationController.updateCamera. Agora também atualiza exclusivamente os obeliscos vermelhos do Planalto, com viewOrder relativo ao herói quando há sobreposição atrás da base. O algoritmo existente do obelisco azul do Vale permanece. A lista dos sprites vermelhos é limpa na troca de zona.

## Dependências
A branch de mecânicas é responsável pelos estados de salvamento associados ao antigo monólito, remoção de aproximação Shift+E e avisos de movimento. O texto de interface de último encaixe já não menciona Shift+E. Não foram alterados estados de progresso, salvamento, banco de questões ou diálogos narrativos. Os monólitos dos níveis 2, 4 e 6 e o checkpoint estratégico da Câmara permanecem.

## Verificação
Testes de retratos verificam as falas efetivas do CSV e ambas as ordens de conversa. Testes do Planalto verificam bases, ausência de obstáculos nos pontos dos objetos removidos, rotas e predicado de profundidade. A inspeção JavaFX interativa deve confirmar oclusão, avisos, e retratos em tela, não apenas a seleção programática dos recursos.
