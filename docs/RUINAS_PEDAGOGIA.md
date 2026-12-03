# Ruínas Equipotenciais — contrato pedagógico (revisão 3)

Esta revisão substitui a matriz anterior baseada em fórmulas. O diálogo obrigatório SERA_POTENTIAL apresenta potencial elétrico por unidade de carga, equipotenciais, energia potencial constante para carga fixa, trabalho nulo ao longo de uma equipotencial e campo perpendicular que aponta para potenciais menores. Nenhum cálculo é exigido. A permanência na faixa é regra fictícia de segurança, não uma lei física.

## Matriz de alinhamento do quiz

| Questão | Conceito avaliado | Resposta |
|---|---|---|
| E01 | Definição de potencial elétrico | B — energia potencial por unidade de carga |
| E02 | Potencial e energia potencial distintos | D — mesmo potencial não nulo e cargas diferentes implicam energias diferentes |
| E03 | Constância do potencial no círculo | A — permanece constante |
| E04 | Dois selos da mesma equipotencial | C — mesmo potencial |
| E05 | Trabalho ao longo da equipotencial com carga fixa | B — nulo |
| E06 | Existência de campo na equipotencial | D — pode existir campo perpendicular |
| E07 | Orientação do campo não nulo | A — perpendicular |
| E08 | Sentido do campo não nulo | C — potenciais menores |
| E09 | Interrupção fora da faixa | B — regra do mecanismo de segurança |
| E10 | Energia potencial com carga fixa | D — constante |

Preservados os dez IDs, as quatro opções por pergunta, os gabaritos por índice, os feedbacks individuais, o sorteio de quatro questões, os três acertos exigidos e a recompensa existente. Não há fórmulas nem cálculos no novo roteiro ou nas questões E01–E10.

## Progressão

A conversa inicial completa de Sera deve registrar KNOW_POTENTIAL uma única vez. A restauração de dois pares deve anteceder a descoberta SERA_RUINS_DONE; sua última fala deve registrar a descoberta antes de permitir o teste de Íon. Depois da aprovação, apresentar integralmente ION_RUINS_SUCCESS e registrar sua conclusão sem duplicar a habilidade. O monólito e o obelisco central são opcionais.

O Escudo Equipotencial é uma habilidade fictícia: EquipotentialShield.execute chama BattleController.activateEquipotentialShield, Hero.activateEquipotentialShield remove a instabilidade, Hero.takeDamage reduz pela metade o próximo dano positivo e consome o escudo, BattleController.updateTemporaryEffects encerra a proteção no final do turno inimigo. BattleView oferece a técnica pelo menu Técnicas. Nenhum efeito foi modificado.

Ver o contrato detalhado em [revisao-3-narrativa-integracao.md](revisao-3-narrativa-integracao.md). A validação do conteúdo não substitui a execução integrada dos gatilhos.
