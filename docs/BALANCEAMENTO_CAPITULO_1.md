# Balanceamento do Capítulo I — Além do Equilíbrio

**Atenção:** as seções iniciais registram o histórico de balanceamento. A especificação vigente encontra-se em “Balanceamento final aprovado”, ao fim deste documento.

Base auditada: e70e32ff57d0a50b228e15c7fecd0dd1cbef84d7. Objetivo: estudantes sem experiência em RPG devem conseguir aprender por tentativa informada, com vantagem real para leitura de cargas e das técnicas. Não confundir regras fictícias de dano com leis universais de Física.

## Diagnóstico e parâmetros

| Atributo | Antes | Depois | Motivo |
|---|---:|---:|---|
| Herói, vida máxima | 100 | 100 | Compatibilidade sem migração de HP |
| Golpe básico | 20 fixo | 14 normal, 19 oposta, 11 igual | Aproximação favorecida por atração |
| Pulso comum | 8, neutro convertido em + | 12 igual, 6 demais; neutro não interrompe | Controle coerente com a carga real |
| Pulso correto no chefe | 18 | 18 | Preservar demonstração e transição |
| Impulso comum | 12 ou 26 contra negativo | 14 ou 22 com cargas opostas | Campo próprio do emissor e acoplamento, sem bônus unilateral |
| Impulso no chefe | 12/26 | 10/24 | Campo direcional e progressão em duas ações favoráveis |
| Escudo | 50%, remove instabilidade | 50%, mesma duração | Descarga protegida agora custa 9 |
| Aterramento | turno sem dano, indicador visual | neutraliza carga e reduz dano em 50% durante a rodada | Defesa concreta, não abre proteção final |
| Instabilidade | +2 no próximo dano | +2, limpa ao terminar combate ou restaurar vida | Não contaminar exploração ou próximo encontro |
| Madeira / barreira | 12 | 8 | Menor desgaste, mesma equivalência |
| Metal | 25 | 16 | Perigo maior que madeira |
| Intervalo ambiental | 900 ms | 900 ms | Não multiplicar dano no mesmo contato |
| Monólitos 2/4/6 | 20/25/20 | 50% do máximo cada | Reserva para o trecho até o próximo ponto |
| Câmara | 20 | 100% | Testar domínio das fases, não desgaste anterior |

Matriz do golpe: linhas herói + / - / 0, colunas alvo + / - / sem polaridade: 11,19,14 / 19,11,14 / 14,14,14. Dano fictício do golpe de aproximação. A carga neutra não implica imunidade: em golpes carregados reduz o acoplamento em 2 pontos; cargas opostas recebem +1. Campo do Condutor é simplificado: descarga neutra 10, carregada 14; pode aplicar instabilidade mesmo com neutralidade. O Escudo impede a aplicação da instabilidade pelo Condutor. Aterramento protege mas não impede esse estado. Escudo consumido no primeiro dano, expira ao fim do turno inimigo. Aterramento e Escudo não acumulam reduções. Não são blindagens físicas universais.

## Inimigos e encontros

Vida e nível preservados, quantidade/posições/IDs de MapEnemySpawner intactos.

| Classe | Nível / HP | Polaridade | Dano antigo → novo | Comportamento e estratégia | Encontros |
|---|---|---|---|---|---|
| WanderingSpark | 1 / 20 | sem fixa | 7 → 5 | ataque por turno, 2 golpes de 14 | 201,203,302,503 |
| UncontrolledCharge | 2 / 30 | +/- | 13,5 → 5 neutro, 7 igual, 8 oposta | 2 golpes opostos, 3 iguais/neutros; Pulso + golpe oposto após quiz | 202,204,301,303,504 |
| CorruptedDipole | 3 / 45 | alternante | 16,5 → 7 neutro, 9 igual, 10 oposta | alterna após ataque efetivo; controle + golpes, 3 ações estratégicas | 401,501,602 |
| UnstableConductor | 3 / 50 | sem fixa | 22 → 10 neutro, 14 carregado | primeiro turno armazena, segundo descarrega e aplica +2 no próximo dano; 4 golpes, neutralidade antes de Escudo | 402,502,601 |
| BossEnemy | 5 / 100 | polaridade alternante na fase 1 | 9/10/24 → 7/8/18; 6 neutro na fase 2 | três demonstrações, ver abaixo | 701 |

Fronteira: 0; Trilha: 4; Encruzilhada: 3; Vale: 2; Planalto: 4; Ruínas: 2; Câmara: 1; Santuário: 0. Os encontros comuns dependem da proximidade espacial; não são requisitos universais de saída. Simulação eficiente omite 203 e 503; extensa inclui os 15 comuns. Não se presume que a rota de cada jogador seja idêntica. Pulso concedido por quiz KNOW_CHARGE_SIGNS na Encruzilhada; Impulso pelo KNOW_FIELD no Planalto; Escudo pelo KNOW_POTENTIAL nas Ruínas. Nenhum inimigo anterior precisa da técnica posterior.

## Guardião: sequência real

Vida 100. Limites 66,6667 e 33,3333 exigem demonstração antes de transitar. Proteções não são erros nem imunidade eterna. O dano aplicado é limitado ao HP disponível da fase. O HUD usa diferença de HP e informa proteção; não anuncia dano não aplicado. Transição suprime reação extra.

1. Escolher carga igual ao sinal atual e Pulso: 18, interrompe a reação. Durante a recarga, usar golpe básico com carga oposta; duas ações chegam a 66,67 e iniciam FIELD.
2. Herói à esquerda, Guardião à direita. Campo esquerdo exige carga negativa, campo direito positiva, pois F=qE. Impulso favorável 24, seguido de golpe básico na recarga; duas ações chegam a 33,33. Reação de campo 8 (6 se neutro); direção alterna após a reação.
3. Preparação: golpe normal sofre redução a 25%. Descarga anunciada: Escudo, 18/2=9 de dano recebido, abre vulnerabilidade. Um contra-ataque integral; se necessário repete ciclo. Sem Escudo, a descarga não abre vulnerabilidade. A proteção não permite reduzir HP abaixo de 1 antes de uma vulnerabilidade legítima.

Sequência estratégica observada no CI: pulso/golpe/impulso/golpe/golpe/escudo/golpe/golpe/escudo/golpe. HP do chefe por ação: 82, 66,67, 42,67, 33,33, 29,83, 29,83, 15,83, 12,33, 12,33, 0. HP final 74. 10 ações; 8 + 9 + 9 de dano recebido. Erros deliberados de golpe neutro em lugar da técnica levaram a 11 ações e HP 67. Ataque básico sem demonstrar polaridade acaba em derrota; teste de nova tentativa preserva habilidades e progresso.

## Simulações executadas

CombatBalanceChecks utiliza classes reais Hero/Enemy/BattleController/AbilityRegistry/ChapterProgress e recompensas via Merchant.restoreEarnedRewards. Determinístico, sem sorteio. Log COMMON/BOSS/JOURNEY no GitHub Actions. Resultados da execução 47154863037, commit 96bf9c8a2537ba8e2f09f0c528701080cc04ed3e (100 testes, 0 falhas, 0 erros):

| Perfil | Trilha saída | Encruzilhada saída | Vale saída | Planalto saída | Ruínas saída | Ações da jornada | Ações chefe | HP final |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Iniciante (alterna neutro e oposta, erros no chefe) | 95 | 80 | 100 | 68 | 91 | 46 | 11 | 67 |
| Intermediário (oposta, Impulso; um erro chefe) | 92 | 71 | 91 | 53 | 73 | 46 | 11 | 67 |
| Estratégico (Pulso para controle, Impulso, evita ambiente) | 92 | 79 | 100 | 80 | 100 | 45 | 10 | 74 |
| Explorador (todos comuns, madeira e metal) | 92 | 79 | 100 | 75 | 100 | 49 | 10 | 74 |

Neutro explica a menor perda de HP do iniciante em relação ao intermediário: é uma estratégia defensiva legítima, não uma carga inútil. Estratégico poupa vida com controle: exemplo 303, duas ações e nenhum dano recebido, versus ataque oposto que recebe 8. Dipolo 3 ações, recebe 10; Condutor 4 ações, recebe 10 em postura neutra. As simulações registram os encontros reais mas não executam caminhada, colisão, duração física dos pisos, escolhas de diálogo ou interface JavaFX. A ordem dentro da região é uma rota representativa; recompensas simulam conclusão de quiz, não respostas individuais. Não constituem playtest integral. Distâncias de checkpoints e exposição ambiental de uma partida real ainda exigem medição gráfica.

### Escolha da cura
50% preserva administração de vida e margem para erro. Exemplo intermediário: HP 41 imediatamente antes da cura do Vale, 91 depois, perda 38 no Planalto e 30 nas Ruínas antes da cura. Mantendo a mesma chegada, cura hipotética 30 deixaria apenas 3 HP antes do monólito das Ruínas; 40 deixaria 13; 50 deixa 23. Isso é projeção aritmética sobre danos medidos, não nova simulação de rota. Recuperação completa em todos os pontos eliminaria parte desse desgaste; completa na Câmara é necessária para garantir tentativa com margem. Os usos regulares são únicos por save. Cura é limitada a maxHealth; após derrota HP completo e inimigos comuns reaparecem, sem reativar bônus já usados. O uso do monólito de Coulomb agora é uma flag independente e não pode ser farmado mudando o checkpoint. Saves sem a flag permitem uma primeira ativação (não era possível distinguir uso antigo de simples chegada). Chamber e Ruins mantêm as flags existentes; localização e requisitos de ativação preservados.

## Persistência e integração
SaveManager mantém versão existente, acrescenta chaves opcionais coulombMonolithActivated e heroCharge; legados assumem false e NEUTRAL, valores inválidos de carga são rejeitados antes de restaurar estado. Sem alteração de vida máxima, IDs ou habilidades. Carga persiste entre combates e ao salvar; morte retorna neutro. Efeitos temporários não persistem.

BattleView chama BattleController.performPlayerAttack() sem dano definido na interface. Sobrecarga com float mantida para testes e compatibilidade; grounding usa método próprio. CombatBalance centraliza valores básicos, sinergias e cura. As mensagens de interface indicam bônus, dano real e proteção. BattleController valida turno e encerra estados ao finalizar.

### Contrato para feature/revisao-final-narrativa
Atualizar as explicações de golpe de aproximação, Pulso com mesma carga não neutra, controle alternado, Impulso com campo próprio (sinais opostos) e campo direcional do chefe, aterramento defensivo, neutralidade parcial, Escudo fictício no turno de descarga, monólitos 50%/100%. Não ensinar que carga oposta sempre causa mais dano físico ou neutralidade implica imunidade. Guardião: proteção explícita em 2/3 e 1/3 e escudo na descarga. Verificar falas que mencionem 20/25 HP, dano 20, 8, 26 ou descarga dupla. CSV e perguntas não editados. Preservar mudanças localizadas de ExplorationController, BattleView, ChapterProgress e SaveManager ao integrar. Não alterar recursos boss_capitulo1.png, boss_capitulo1_dialogue.png, torrer_boss.png.

## Validação e limites
Testes anteriores mantidos; expectativas numéricas de CombatScenarioChecks atualizadas apenas para regras deliberadamente modificadas. Novos testes cobrem matriz, técnicas, aterramento, Condutor/Dipolo, cura, flag persistente, perfis, jornada e morte. Nenhuma fusão de branches. A execução JavaFX interativa, percepção de dificuldade, medição de distâncias e teste manual de cada rota permanecem necessários; não foram realizados nesta sessão.

## Recarga individual de técnicas

A partir de feature/recarga-habilidades: Pulso e Impulso bloqueiam a próxima rodada do jogador; Escudo bloqueia as duas seguintes. Todas começam disponíveis, são independentes e a contagem avança somente após o turno inimigo (inclusive quando interrompido). Ataque e aterramento mantêm seus custos anteriores. Análise passa a consumir uma ação (ver seção seguinte); alteração de polaridade permanece livre. Tentativa durante recarga não consome turno nem aplica efeito. O estado pertence ao BattleController e não ao registro compartilhado ou save. A interface desabilita as técnicas em recarga, mostra a quantidade restante e o menu principal informa quantas estão prontas. Íon explica os intervalos ao entregar as técnicas. O ciclo de descarga do Guardião permite o Escudo nas rodadas 6 e 9, com duas ações entre elas. Simulação de 10 ações, HP final 74, observada no CI 47200203510 após a adaptação dos testes. As três provas e os valores de dano permanecem inalterados.

## Analisar como ação estratégica

Antes da análise, o HUD mostra HP, inimigo desconhecido, retrato em silhueta, polaridade ? e artes de campo sem informação específica. Previsões de dano, sinergias, fase e estados do inimigo permanecem ocultos. Os sprites reais na arena e as consequências observáveis de golpes são mantidos como pistas visuais, não como leitura confirmada. Analisar usa a ação do jogador sem atacar. O herói observa em guarda, reduzindo pela metade o dano recebido nessa rodada, sem mudar sua polaridade nem remover instabilidade. O inimigo executa seu turno normalmente. A guarda não substitui o Escudo na fase final do Guardião. A análise revela nome, retrato, carga e padrão; a leitura acompanha as mudanças até o fim da batalha. Não é obrigatória, não pode ser repetida na mesma batalha e não é salva. A rodada de análise avança recargas como outra rodada completa. Nilo ensina o custo e benefício. A primeira versão, sem guarda, venceu o Guardião em 11 ações com 67 HP (CI 47201293555), mas uma rota extensa com análise de todos os inimigos chegou às Ruínas com apenas 9 HP e sofreu derrota (CI 47201484527). Foi adicionada a guarda temporária para que o custo de uma ação continue real sem tornar a leitura excessivamente punitiva. Sem análise, o combate continua possível. Valores de dano e proteções preservados.

## Balanceamento final aprovado

Restrições do usuário: não mover, reordenar, remover ou substituir inimigos existentes; acrescentar exclusivamente um Condutor Instável antes da Câmara; manter cura, checkpoints e derrota; HUD compacto, sem novos painéis. Implementado sobre a branch de recarga e análise, sem merge.

| Regra | Valor vigente |
|---|---|
| Golpe básico | 11 igual, 14 normal, 19 oposta |
| Pulso | 12 igual com interrupção, 6 demais; recarga 1 |
| Impulso comum | 18 normal, 26 oposta; recarga 1 |
| Escudo | 80% por 2 turnos inimigos, preserva carga, limpa e impede instabilidade; recarga 2 rodadas após uso |
| Aterramento | 50% por 1 turno, neutraliza e limpa instabilidade anterior, não impede nova |
| Análise | uma ação por batalha, 50% de guarda; informações atualizadas após revelar |
| Instabilidade | +4 por até 2 golpes com dano, renovação sem acumular; termina com batalha/limpeza |
| Dano carregado comum | base-3 mesma carga (mínimo 1), base-2 neutro, base+1 oposta |
| Guardião | 100 HP e 3 fases; Pulso 18/8, Impulso 24/10, descarga 25 (5 com Escudo), aplica instabilidade sem Escudo |
| Monólitos | 50 HP regulares, Câmara 100%, uso único mantido |
| Ambiente | cerâmica 0, madeira/barreira 8, metal 16, intervalo 900 ms |

A guarda de análise/aterramento não acumula com Escudo. Escudo perde uma rodada ao concluir o turno inimigo mesmo sem dano e não é consumido pelo primeiro golpe; termina ao finalizar batalha. HUD usa o indicador existente: INSTÁVEL · +4 · 2x e ESCUDO · 2R · -80%; valores fracionários exibidos com uma casa decimal. Dicas descrevem estado e campo, tornam-se explícitas após dois erros; nenhum requisito pedagógico do chefe removido. Escudo pode ser usado na preparação ou na própria descarga, desde que ainda ativo ao receber o golpe.

Novo inimigo 603, Condutor Instável, coordenadas 1690,280 nas Ruínas, na galeria de saída. Aparece após conclusão do diálogo de recompensa do Escudo, inclusive ao carregar o mapa; não duplica nem reaparece se derrotado até o reset normal de derrota. Os 15 inimigos anteriores não foram movidos; total 16 comuns + Guardião. Novo encontro é opcional, sem criar bloqueio de progressão. Coordenada incluída no teste de conectividade do mapa com colisões e tamanho real de herói. Derrota e monólitos mantidos intactos.

Validação CI 47207927220 (commit 7b9fdc337375e5ed87b395c6566c75f890a8aa9d): 138 testes, zero falhas, zero erros. Simulação completa com análise nos 16 encontros e exposições representativas de madeira/metal: 58 ações comuns, 10,5 HP antes do monólito das Ruínas, 48,5 HP ao sair após o novo Condutor. Guardião com análise inicial: 11 ações e 78,5 HP. Sem análise: perfis iniciante/intermediário 11 ações e 75 HP; estratégico/explorador 10 ações e 82 HP. Os perfis conhecem estratégias e consultam estados reais; não são observações empíricas de estudantes. O teste de rota sem análise não implica que um jogador sem conhecimento prévio adivinhará as cargas. A rota extensa é apertada, mas viável, e não justificou contrariar a cura aprovada. Velocidade de exploração 200 px/s: 180 px de deslocamento teórico entre danos ambientais de 900 ms, contra tiles de 40 px; não garante fuga de qualquer área extensa. A interação gráfica real, percepção de dificuldade, testes de movimento e colisões em JavaFX permanecem para conferência manual. Nenhuma nova mana, habilidade, recurso ou efeito aleatório.
