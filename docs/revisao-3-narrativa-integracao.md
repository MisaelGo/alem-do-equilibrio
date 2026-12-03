# Revisão 3 — integração narrativa

Base: feature/novas-melhorias, commit 58f12781915aae5b13baf4b1a62a1221716fd360. Esta branch contém apenas conteúdo, testes de conteúdo e documentação. Não faz merge nem altera a lógica dos controladores.

## Diálogos e estados

| Identificador | Condição de apresentação | Conclusão |
|---|---|---|
| SERA_POTENTIAL | Primeira conversa com Sera (26 falas aprovadas) | Registrar KNOW_POTENTIAL e notificar uma vez |
| SERA_RUINS_HINT | Já aprendeu, mas faltam pares de selos | Sem alteração |
| RUINS_CENTRAL_OBELISK_UNBRIEFED (novo) | Examinar obelisco antes de aprender KNOW_POTENTIAL | Opcional; não pressupõe conhecimento dos selos |
| RUINS_CENTRAL_OBELISK_BEFORE (novo) | KNOW_POTENTIAL aprendido, antes de estabilizar ambos os pares | Opcional; nenhum progresso obrigatório |
| RUINS_CENTRAL_OBELISK_AFTER (novo) | Ambos restaurados, descoberta ainda não concluída | Opcional; orientar a procurar Sera |
| RUINS_CENTRAL_OBELISK_RESOLVED (novo) | Descoberta concluída | Opcional, sem repetir investigação |
| SERA_RUINS_DONE | Dois pares concluídos e descoberta ainda pendente (13 falas) | Registrar e salvar conclusão somente após última fala |
| SERA_RUINS_REPEAT (novo) | Descoberta concluída | Sem nova recompensa |
| ION_RUINS_WAIT | Falta instrução inicial ou algum par de selos | Não iniciar quiz |
| ION_RUINS_NEED_DISCOVERY (novo) | Dois pares concluídos, descoberta pendente | Não iniciar quiz |
| ION_INTRO_III | KNOW_POTENTIAL, dois pares e descoberta concluídos, prova pendente | Iniciar quiz existente ao terminar as seis falas |
| ION_RUINS_RETRY | Reprovação | Permitir nova tentativa, sem recompensa |
| ION_RUINS_SUCCESS | Aprovação, recompensa concedida uma vez, conversa pendente | Apresentar 14 falas; marcar conclusão da orientação ao final |
| ION_RUINS_REPEAT | Recompensa e conversa concluídas | Despedida; não iniciar quiz nem duplicar habilidade |
| RUINS_EXIT_NEED_DISCOVERY (novo) | Tentar sair após selos sem descoberta de Sera | Bloquear saída |
| RUINS_EXIT_NEED_REWARD_DIALOGUE | Prova aprovada e orientação de Íon pendente | Bloquear saída |
| RUINS_MONOLITH_INTERACTION / RUINS_MONOLITH_REPEAT | Primeiro uso / uso repetido do monólito | Preservar checkpoint e recuperação existentes, nunca exigir para saída |
| GUARDIAN_INTRO / GUARDIAN_DEFEATED | Antes / depois da batalha | Fluxo existente; revelar nome e motivação somente na Câmara |
| FRAGMENT_SANCTUARY_INTRO / FRAGMENT_RECOVERED / FINAL_WHITE_EXIT / CHAPTER_EPILOGUE / NEXT_CHAPTER_MESSAGE | Entrada no Santuário / recuperação / saída branca / epílogo / continuidade | Preservar estados existentes; recuperação não equivale a conclusão |

## Integração funcional — feature/revisao-3-mecanicas

- ExplorationController.startInteractionDialogue atualmente seleciona SERA_RUINS_DONE sempre que ruinsStabilized(), e permite a conversa de teste de Íon após os dois pares. Acrescentar um marco persistente de descoberta de Sera (por exemplo ruinsDiscoveryCompleted) em ChapterProgress/SaveManager. Selecionar SERA_RUINS_REPEAT após o marco e ION_RUINS_NEED_DISCOVERY antes dele. Usar interação com callback que retenha o ID, pois startDialogue(String) sozinho pode não preservar a origem para completeInteraction.
- completeInteraction: registrar a conclusão de SERA_RUINS_DONE apenas após a última fala; atualizar o save. A restauração dos dois pares não deve marcar a descoberta como lida. Em progressionExitBlocker, inserir RUINS_EXIT_NEED_DISCOVERY entre RUINS_EXIT_NEED_SEALS e verificação do quiz. Também impedir o início do quiz antes desse marco, sem alterar a lógica de sorteio/aprovação.
- startRewardOrRepeat e completeRewardDialogue(KNOW_POTENTIAL) já existem; manter a recompensa única e ION_RUINS_REPEAT depois da orientação. A aprovação não equivale à leitura da orientação. Saves antigos com checkpoint posterior e prova aprovada podem migrar o marco de descoberta; na própria região, permitir recuperar a descoberta antes de avançar sem refazer a prova.
- O HUD das Ruínas atualmente orienta procurar Íon quando completed == 2; alterar para procurar Sera até concluir a descoberta, depois Íon. Não apresentar nome do Guardião antes da Câmara. A fase de combate permanece inalterada.
- Obelisco central: registrar interação opcional conforme posição/base da estrutura (em conjunto com cenários); selecionar UNBRIEFED/BEFORE/AFTER/RESOLVED pelos estados acima. Antes da primeira conversa com Sera, usar UNBRIEFED, que não pressupõe que o herói já sabe que os selos precisam ser restaurados. O texto BEFORE aprovado foi mantido integralmente para depois da orientação. Não atrelar acesso à Câmara ao exame.
- Monólito: manter a condição existente de disponibilidade após estabilizar os selos, a cura e o checkpoint. Não obrigar o exame para avançar. Se a condição for alterada pela branch de mecânicas, os textos permanecem válidos.
- Validar salvamento, morte, carregamento, interrupção/repetição das conversas, bloqueios e recuperação do Fragmento em partida normal. Não inferir validação de fluxo a partir de testes de CSV.

## Cenários — feature/revisao-3-cenarios

Manter os três círculos equipotenciais, os dois pares de selos e o obelisco central acessível para interação opcional, sem alterar a função dos selos. Preservar monólito e retratos. A geometria do percurso deve continuar compatível com RuinsSealMechanics (faixa circular, ativação inicial e final, interrupção fora da tolerância).

## Fidelidade, adaptações e perguntas

SERA_POTENTIAL mantém integralmente as 10 falas de apresentação seguidas das 16 de explicação. SERA_RUINS_DONE mantém as 13 falas aprovadas. ION_INTRO_III mantém seis falas; ION_RUINS_SUCCESS mantém sete falas de explicação e seis de despedida, com uma orientação adicional entre as duas partes: menu Técnicas, duração até fim do turno inimigo e natureza fictícia da proteção. Os demais textos aprovados foram mantidos literalmente, inclusive os dois estados do obelisco e a fala de espera após restaurar selos. As repetições e o aviso de saída são complementos solicitados.

O Guardião foi adaptado para revelar explicitamente a identidade, a sabotagem, a intensificação das perturbações e o estímulo dos conflitos, preservando literalmente a fala aprovada sobre liberdade e poder e negando a autoria da ruptura. A reação após a vitória não pressupõe que a declaração do antagonista constitua prova definitiva. O monólito da Câmara e FRAGMENT_LOCKED foram ajustados para não nomear o antagonista antes de GUARDIAN_INTRO, sem alterar as ações. Os textos do Santuário já preservam o primeiro fragmento, o mistério e a saída branca; não precisaram de alteração.

E01–E10 substituídas por perguntas conceituais, sem cálculos ou fórmulas não ensinadas. Todos os IDs e índices corretos permanecem; quatro alternativas e feedback específico por alternativa. Matriz atualizada em RUINAS_PEDAGOGIA.md. Nenhuma alteração no quiz, efeitos das habilidades ou banco de outros tópicos.

## Validação

RuinsPedagogyChecks verifica IDs, conceitos, quantidades, interlocução e ausência de revelação antecipada, além de 10 perguntas, opções, feedbacks, gabaritos e sorteio de quatro. O teste de fluxo integrado e a avaliação visual permanecem dependentes das outras branches.
