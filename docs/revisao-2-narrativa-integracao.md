# Segunda revisão narrativa — contrato de integração

Base: feature/novas-melhorias, commit 2dcb30c2b2aaa575c66aab7b1cea5f861f6704e9. Nenhuma alteração de lógica, salvamento, mapas, retratos ou combate nesta branch.

## Gatilhos e estados — feature/revisao-2-mecanicas

| ID | Condição e acionamento | Estado após terminar |
|---|---|---|
| MARA_CROSSROADS | Primeira conversa antes da máquina | Orientação registrada |
| ELIA_CROSSROADS | Máquina com três recipientes neutros, primeira análise de registros | hasConsultedCrossroadsElia |
| SOLDIER_CONFLICT_RESOLUTION_PROTON / SOLDIER_CONFLICT_RESOLUTION_ELECTRON | Análise de Élia concluída, conflito ainda não resolvido, conforme ID original PROTON_SOLDIER / ELECTRON_SOLDIER | resolveFactionConflict() só depois da última fala |
| SOLDIER_PEACEFUL_PROTON / SOLDIER_PEACEFUL_ELECTRON | isFactionConflictResolved() | Nenhuma alteração |
| ELIA_CROSSROADS_RESOLVED | Conflito resolvido, nova conversa com Élia | Nenhuma alteração |
| VECTOR_COULOMB | Primeiro encontro com Vetor no Vale | Registrar orientação/conceito e liberar manipulação |
| COULOMB_PYLON_POS / COULOMB_PYLON_NEG | Examinar obelisco antes da orientação, ou conforme interação existente | Nenhuma alteração |
| COULOMB_MONOLITH_INTERACTION | Primeiro exame do monólito do Vale, com visita anterior ao monólito da Trilha confirmada | Checkpoint/conceito conforme regra existente |
| COULOMB_MONOLITH_FIRST | Primeiro exame no Vale sem visita ao monólito da Trilha | Mesmo tratamento de conclusão de COULOMB_MONOLITH_INTERACTION |
| COULOMB_MONOLITH_REPEAT | Monólito do Vale já examinado | Salvar conforme regra existente |
| VECTOR_CORRIDOR_COMPLETE | Ambos os trilhos estabilizados; exibir automaticamente ou exigir retorno a Vetor antes de saída | Marcar descoberta do Vale apresentada e persistir |
| VECTOR_FIELD | Primeira conversa no Planalto | KNOW_FIELD, notificação de conceito apenas uma vez |
| VECTOR_FIELD_HINT_1/2/3 | Antes de cada setor, selecionar pelo número de setores concluídos | Nenhuma alteração |
| VECTOR_FIELD_DONE | Três setores atravessados; exibir automaticamente ou exigir conversa com Vetor antes de permitir quiz/saída | Marcar descoberta do Planalto apresentada e persistir |
| ION_FIELD_WAIT | Setores ainda não concluídos | Nenhuma alteração |
| ION_INTRO_II | Setores e descoberta concluídos, quiz não aprovado | Iniciar quiz de quatro perguntas ao concluir |
| ION_FIELD_RETRY | Quiz reprovado | Permitir nova tentativa |
| ION_FIELD_DONE | Aprovação, recompensa concedida uma única vez | Registrar orientação pós-aprovação apresentada |
| ION_FIELD_REPEAT | Aprovação e conversa pós-aprovação concluídas | Nenhuma alteração |
| SERA_POTENTIAL / SERA_RUINS_HINT / SERA_RUINS_DONE | Orientação inicial / selos pendentes / ambos estabilizados | Garantir descoberta sobre concentração de energia antes de Íon/saída |
| GUARDIAN_INTRO / GUARDIAN_DEFEATED | Antes do combate / após vitória | Fluxo existente |
| FRAGMENT_SANCTUARY_INTRO / FRAGMENT_RECOVERED / FINAL_WHITE_EXIT / CHAPTER_EPILOGUE / NEXT_CHAPTER_MESSAGE | Santuário, recuperação única, saída branca e encerramento | Fluxo existente |

## Pontos exatos encontrados no código base

- ExplorationController.factionCrossroadsAlternateDialogue retorna atualmente SOLDIER_CONFLICT_RESOLUTION ou SOLDIER_PEACEFUL sem distinguir facção. Alterar retorno para sufixos _PROTON / _ELECTRON; em startInteractionDialogue e completeInteraction reconhecer ambos os IDs de resolução (preservar SceneryInteractable com nome e coordenadas do NPC para callback). Selecionar ELIA_CROSSROADS_RESOLVED se isFactionConflictResolved. Os IDs genéricos foram mantidos como compatibilidade, mas não devem ser usados no fluxo final.
- ExplorationController.startInteractionDialogue já seleciona VECTOR_CORRIDOR_COMPLETE quando corridor.stabilized() e VECTOR_FIELD_DONE quando crossedPlateau(). Porém progressionExitBlocker libera o Vale apenas pela estabilização; o Planalto por setores e quiz. Não há garantia de exibição da descoberta. Adicionar marcos persistentes de leitura após última fala; usar COULOMB_EXIT_NEED_DISCOVERY e FIELD_EXIT_NEED_DISCOVERY se necessário. Antes do quiz de Íon, garantir a conclusão de VECTOR_FIELD_DONE. Não confundir estado de desafio concluído com estado de diálogo concluído.
- No Planalto, startInteractionDialogue para Íon aprovado atualmente retorna ION_FIELD_DONE, repetindo recompensa. Trocar por ION_FIELD_REPEAT após a conversa completa. No callback de resultado do quiz, manter ION_FIELD_DONE uma única vez; preservar recompensas e teste existentes.
- Para monólito do Vale, startInteractionDialogue usa checkpoint == COULOMB_VALLEY como critério de repetição. Garantir que checkpoint não substitua estado de exame quando não forem equivalentes. Selecionar COULOMB_MONOLITH_FIRST quando monólito da Trilha não foi ativado. completeInteraction deve tratar a variante como a original. Não remover checkpoint.
- A orientação de afastamento no Vale menciona somente E, conforme pedido. Remover Shift+E do controlador e HUD na branch de mecânicas.
- Os diálogos PLATEAU_MONOLITH_INTERACTION e PLATEAU_MONOLITH_REPEAT foram removidos porque o monólito será removido. Retirar quaisquer chamadas residuais junto com os objetos; nenhum conceito ou pergunta depende deles.

## Retratos — feature/revisao-2-cenarios

Os IDs específicos usam exatamente os interlocutores Soldado Próton e Soldado Elétron, compatíveis com o mapeamento existente do DialogueController. Confirmar assets e retratos durante teste visual.

## Fidelidade e complementos

As falas explicitamente aprovadas foram preservadas sem cortes: Élia (10 + solicitação aos soldados), Vetor no Vale (8 + 15 + instrução E), equipamentos, descoberta do Vale (7), Planalto (20 + 3 dicas + 9), Íon (espera, 6 falas pré-quiz, reprovação, 6 falas de recompensa + instrução + 6 sobre Ruínas). A introdução alternativa do monólito foi criada conforme solicitado. A fala de neutralidade do Planalto refere-se ao modelo de carga pontual do jogo. As questões não exigem a fórmula F=qE nem cálculos de módulo não ensinados. As explicações de Pulso e Escudo usam o menu Técnicas e efeitos atuais; a escolha de mesma polaridade é válida contra o chefe e inimigos comuns (a regra legada de carga neutra dos comuns permanece inalterada). Nenhum roteiro aprovado foi resumido.

Os ajustes conservadores fora das falas aprovadas explicitam a origem externa da perturbação na máquina, a orientação de Íon a Sera e a confissão do Guardião quanto à sabotagem, sem atribuir a ele a destruição original do Núcleo.
