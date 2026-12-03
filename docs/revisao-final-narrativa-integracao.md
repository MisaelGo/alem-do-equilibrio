# Revisão final narrativa — integração técnica

Base remota:  e70e32ff57d0a50b228e15c7fecd0dd1cbef84d7 (feature/novas-melhorias). Não realizar merge automático das branches de revisão.

## Contrato dos encontros

EnemyIntroType associa subclasses WanderingSpark, UncontrolledCharge, UnstableConductor e CorruptedDipole às chaves estáveis SPARK, CHARGE, CONDUCTOR e DIPOLE; cada chave resolve ENEMY_SPARK_INTRO, ENEMY_CHARGE_INTRO, ENEMY_CONDUCTOR_INTRO e ENEMY_DIPOLE_INTRO. BossEnemy não entra nesse mapeamento. EnemyIntroEncounter implementa Interactable somente como origem transitória do diálogo, sem criar objeto no mapa ou modificar colisão. A escolha de retrato usa o próprio inimigo.

ExplorationController.handleEnemyEncounter utiliza a mesma detecção de proximidade que já iniciava batalhas. Se o tipo ainda não foi apresentado, guarda pendingEnemyIntro, limpa movimento, abre a conversa e chama onDialogueStarted. completeInteraction reconhece a própria instância pendente, registra o tipo após a última fala e solicita salvamento. handleInteraction aguarda a soltura de E. configureInput consome o pressionamento e a soltura que encerram a introdução; finishPendingEnemyIntro chama onDialogueFinished e, somente então, onEnemyEncounter. A espera por soltura impede que a tecla utilizada para concluir o diálogo seja interpretada como mudança de polaridade no combate. loadZone e closeDialogue descartam pendências transitórias. O Guardião conserva o fluxo GUARDIAN_INTRO existente e também aguarda a soltura de E antes de entrar em combate. Não criar um novo estágio ou janela de diálogo.

## Persistência

ChapterProgress.seenEnemyIntros é EnumSet separado de defeatedEnemyIds. hasSeenEnemyIntro, markEnemyIntroSeen, getSeenEnemyIntros e restoreSeenEnemyIntros são os métodos adicionados. resetDefeatedEnemiesAfterDeath continua limpando exclusivamente as derrotas individuais; a recuperação de vida e o carregamento do checkpoint permanecem os mesmos. A conclusão de uma conversa permanece válida mesmo se o herói perder o combate subsequente.

SaveManager grava seenEnemyIntros como lista de chaves separadas por vírgula (ordenadas); a versão continua 5 porque o campo é opcional e compatível. parseEnemyIntros valida chaves e duplicações antes de alterar o progresso. O campo ausente significa conjunto vazio; não inferimos encontros de IDs individuais porque o histórico de derrotas pode ser apagado pela morte e o diálogo não existia no save antigo. Isso não exige retornar a mapas anteriores: eventual encontro futuro apresenta a fala, escrita para funcionar antes ou depois da vitória do Guardião. Nova partida e restauração reinicializam o conjunto antes de aplicar os dados salvos.

## Retratos

Reutilizam-se as artes individuais existentes: enemy_battle_wandering_spark.png, enemy_battle_charge_pos.png, enemy_battle_charge_neg.png, enemy_battle_conductor.png, enemy_battle_dipole.png. A escolha da Carga depende da polaridade inicial real; o Dipolo usa sua arte própria. DialogueController.updatePortrait escolhe imagem da instância para a fala do inimigo e usa o mapeamento normal para o Herói; se faltar o recurso, oculta o retrato conforme comportamento existente. Nenhuma imagem de outro personagem é reutilizada. Preservado boss_capitulo1_dialogue.png. Não há necessidade funcional de novas imagens. Eventual arte exclusiva de retrato pode ser produzida posteriormente em PNG transparente quadrado (por exemplo 256×256), com enquadramento compatível com o quadro de 108 px; verificar visualmente se a arte de batalha existente tem enquadramento satisfatório.

## Revisão textual

Mantidos os roteiros aprovados de descobertas obrigatórias. Foram acrescentados os quatro encontros, a confissão do Guardião sobre os subordinados e a consequência do enfraquecimento de seu fluxo de energia. Diálogos de repetição de Élia, Sera, Íon, quartéis e monólito foram adequados ao progresso. Novos textos de fallback agora carregáveis: ELIA_CROSSROADS_REMINDER, VECTOR_CORRIDOR_REPEAT, VECTOR_FIELD_REPEAT, ION_FIELD_NEED_DISCOVERY, ION_CROSSROADS_REPEAT, CROSSROADS_EXIT_NEED_REWARD_DIALOGUE, FIELD_EXIT_NEED_REWARD_DIALOGUE. MARA_CROSSROADS_RESEARCH substitui orientação de procurar Élia depois que os registros já foram analisados. A07, F02, C01 e C08 foram revisadas; índices de respostas e número de questões preservados. Em especial C08 deixa de depender da balança opcional, C01 não depende do monólito.

## Revisão complementar

O método coulombMonolithDialogue seleciona COULOMB_MONOLITH_FIRST quando o monólito da Trilha não foi ativado, COULOMB_MONOLITH_INTERACTION quando foi ativado e COULOMB_MONOLITH_REPEAT quando o checkpoint atual é o Vale. A conclusão de todas as variantes reutiliza o mesmo tratamento de salvamento, cura e conhecimento. Nenhuma regra de checkpoint foi alterada. O teste NarrativeFlowRevisionChecks valida as três opções. A pendência do Guardião também é descartada ao fechar o diálogo, e a batalha só começa na soltura de E após a conclusão.

## Pontos de merge

ExplorationController: pendingEnemyIntro, loadZone, configureInput, finishPendingEnemyIntro, handleInteraction, completeInteraction, handleEnemyEncounter, closeDialogue e seleção de Mara. ChapterProgress: campo e métodos citados, restoreFromSave. SaveManager: gravação, leitura e parseEnemyIntros. DialogueController: updatePortrait. BattleView: grafia de mensagens. WanderingSpark e UnstableConductor: somente acentos no nome exibido; IDs, classe, valores e comportamento preservados. EnemyIntroType e EnemyIntroEncounter são classes novas. MapEnemySpawner, renderização dos mapas, habilidades, atributos e fases do Guardião não foram modificados. Conservar essas mudanças localizadas ao integrar com outras branches; se alterarem o fluxo de entrada de batalha, manter a condição de conclusão e o bloqueio até a soltura de E.

## Validação

EnemyIntroChecks testa seleção por tipo, diferenças de polaridade, não repetição, proteção do Guardião, existência de recursos, liberação apenas após conclusão/fechamento, persistência, save anterior, nova partida e independência das derrotas comuns. O GitHub Actions executou a suíte após o commit ed180c58b7870a0694d13183e47f6f6e51606081: 96 testes, 0 falhas, 0 erros (run 47152798824). A execução no commit final deve ser confirmada separadamente. Validação em janela JavaFX e integração entre branches não foram realizadas neste ambiente. Testar manualmente a primeira colisão de cada espécie, manter E pressionado na última fala, soltar a tecla, perder a luta, salvar/carregar, repetir a espécie, retornar a regiões anteriores e conferir enquadramento dos retratos. Não tratar os testes unitários do contrato como prova da experiência gráfica integral.
