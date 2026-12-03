# Revisão 2 — contrato de integração funcional

## Estados e gatilhos
- O diálogo ELIA_CROSSROADS inicial conclui a investigação dos registros; SOLDIER_CONFLICT_RESOLUTION completo resolve o conflito compartilhado. As falas genéricas Soldado recebem o nome do NPC de origem antes da apresentação; nenhuma mudança no renderizador de retratos.
- Élia: ELIA_CROSSROADS_PENDING antes da máquina; ELIA_CROSSROADS depois da máquina, ELIA_CROSSROADS_REMINDER depois dos registros; ELIA_CROSSROADS_RESOLVED depois do conflito.
- Vale: E afasta cada obelisco até seu sensor verde; a tentativa após estabilização mantém o aviso de bloqueio. VECTOR_CORRIDOR_COMPLETE é obrigatório e registrado ao terminar; a passagem não avança antes da descoberta.
- Planalto: VECTOR_FIELD inicial registra o conceito; VECTOR_FIELD_HINT_1/2/3 seguem o setor; VECTOR_FIELD_DONE após os três setores é obrigatório antes de ION_INTRO_II. ION_FIELD_DONE completa as instruções da recompensa; ION_FIELD_REPEAT nas interações futuras.
- Íon: as três aprovações concedem a habilidade uma vez, mas a saída também exige conclusão do diálogo de recompensa. A conclusão toca o check e salva. Repetições não reiniciam quiz.
- O monólito do Planalto é excluído da seleção de interações; as decorações e colisões físicas serão removidas na branch de cenários. Checkpoints do Planalto são a entrada ou centro seguro do último setor concluído.

## Identificadores para narrativa
Além de ELIA_CROSSROADS_RESOLVED e ION_FIELD_REPEAT, solicitar ELIA_CROSSROADS_REMINDER, VECTOR_CORRIDOR_REPEAT, VECTOR_FIELD_REPEAT, ION_FIELD_NEED_DISCOVERY, COULOMB_EXIT_NEED_DISCOVERY, FIELD_EXIT_NEED_DISCOVERY, CROSSROADS_EXIT_NEED_REWARD_DIALOGUE, FIELD_EXIT_NEED_REWARD_DIALOGUE, RUINS_EXIT_NEED_REWARD_DIALOGUE, ION_CROSSROADS_REPEAT, ION_RUINS_REPEAT. Todos são opcionais antes da integração; o HUD fornece orientação curta sem repetir descobertas. Atualizar instruções de obeliscos em CSV para somente E, sem Shift. Não alterar efeitos das habilidades.

## Cenários
DialogueController.identifySoldier entrega os nomes Soldado Próton e Soldado Elétron à apresentação; preservar o método e a chamada antes da primeira fala. Preservar updateBlueObeliskDepth ou fornecer integração equivalente para o Planalto. Remover as decorações e respectivas bases do monólito, bancada e balança do Planalto (não do Vale). As forças do Planalto passam por moveHeroWithCollisions. Vetor permanece no local original; considerar uma posição de encontro após a travessia em integração para reduzir o retorno, sem teletransporte do herói.

## Salvamentos
Campos opcionais coulombDiscoveryCompleted, fieldDiscoveryCompleted e rewardDialogue_KNOW_CHARGE_SIGNS/KNOW_FIELD/KNOW_POTENTIAL. Antigos saves com checkpoint posterior e desafio/prova concluído inferem a conclusão; na própria região a conversa pode ser recuperada sem repetir o desafio. Os estados não são apagados na morte; apenas inimigos comuns reaparecem.

## Auditoria e testes manuais após merge
Prólogo: tecla E e início normal. Fronteira: Nilo, Íon e conceitos obrigatórios. Trilha: Élia obrigatória, monólito e ponte opcionais conforme regra aprovada. Encruzilhada: Mara, máquina, Élia, soldados opcionais, quiz e recompensa. Vale: Vetor, obeliscos, descoberta. Planalto: Vetor, setores, descoberta, Íon, teste e recompensa. Ruínas: Sera, selos, Íon, recompensa; monólito opcional. Câmara: introdução do Guardião e vitória, sem recriação após morte. Santuário: recuperação do Fragmento antes da saída branca, epílogo e encerramento.
Validar visualmente cada diálogo integral, retrato de ambos os soldados, aviso de bloqueio, sensores, colisões e percurso de ida/retorno; testar desistência no meio de diálogo, recarregamento, morte e saves antigos. A compilação não substitui essa validação.

## Continuidade do encerramento e entrada
O pressionamento prolongado de E não avança repetidamente o diálogo. Após a conclusão da orientação de Íon, o HUD existente apresenta o nome da habilidade sem interromper a explicação. Os campos opcionais guardianAftermathSeen, fragmentRecoverySeen e endingDialoguesCompleted permitem recuperar a primeira conversa final ainda não concluída após carregar. Saves antigos já concluídos mantêm a conclusão.
