# Contrato de integração científica — revisão final

Base e70e32ff; sem merge das branches paralelas. Preservar mudanças narrativas e balanceamento; reaplicar as correções localizadas se o arquivo compartilhado mudar. Gravidade: crítico = erro de conceito; relevante = ambiguidade; menor = terminologia; sem problema = preservar.

| Arquivo / ID | Região e conceito | Problema / gravidade | Correção nesta branch | Ação após merge / responsável | Justificativa / teste |
|---|---|---|---|---|---|
| dialogues.csv HOUSE_NEUTRAL_INTERACTION, TREE_NEUTRAL_INTERACTION (Herói) | Fronteira | “mesmo sinal que eu” apesar de herói neutro; crítico | Observação de descarga, sem inferência de carga | Narrativa: manter observação | q=0 não implica repulsão pontual |
| NILO_CHARGE_SIGNS (Nilo) | Fronteira | Só sinais; falta neutralidade e prótons/elétrons; relevante | Cargas de mesmo módulo, saldo nulo e interações | Narrativa: preservar três ideias | OpenStax 5.1/5.3 |
| ELIA_ELECTRIZATION (Élia) | Trilha | “A cerâmica é um bom isolante” generaliza; metal sem caminho de corrente; relevante | “Essa cerâmica funciona como isolante”; metal energizado e caminho | Narrativa: reaplicar; balanceamento: HP não é medida de corrente | 5.2; PhysicsAuditChecks.surfacesAndInstalledPlatesUseActualDamageClassification |
| ChargeBalancePuzzle/Controller, MARA_CROSSROADS | Encruzilhada | Sem problema | Preservados | Todos: manter redistribuição e soma | 5.1; enumeração 136 estados |
| ElectricPhysics, VECTOR_COULOMB, VECTOR_CORRIDOR_HINT, COULOMB_MONOLITH_INTERACTION/FIRST | Vale | Entradas NaN/inf; “maiores cargas” deve usar módulo e manter distância; relevante | Rejeição de não finitos e texto contextualizado | Narrativa: manter módulo/condições; não restaurar etiquetas removidas | 5.3; teste dos sensores |
| PlanaltoFieldMechanics, PlateauFieldView | Planalto | Sem problema de cálculo | Vetores preservados | Todos: E independente da carga de prova | 5.4; testes de campo |
| VECTOR_FIELD (Vetor) | Planalto | “não será empurrado” sem hipótese; falta definição e soma; relevante | Modelo explícito; campo permanece; soma vetorial e estados fictícios | Narrativa: preservar; não afirmar cancelamento total no setor 3 | 5.4; actualFieldVectorsAndSuperposition |
| ExplorationController, RuinsSealMechanics | Ruínas | HUD “V” sem escala SI; relevante | ΔV rel., potencial relativo e setas diagonais | Narrativa/UI: preservar unidade relativa; não alterar raios | 7.3/7.5; radialPotentialMatchesRealSealGeometry |
| SERA_POTENTIAL (Sera) | Ruínas | “região” em vez de linha; independência do caminho implícita; relevante | Linha de fonte central; campo não nulo; regra dos selos distinta do trabalho eletrostático | Narrativa: preservar texto simples e independência do percurso | 7.1/7.2/7.5 |
| questions.csv A08, F01/F02, B05, C01/C05, E02 | Geral | Ponto de aplicação, distância vs força, contexto do risco, limiar, teste externo; relevante | Gabaritos e IDs preservados, enunciados/feedback contextualizados | Narrativa: manter condições e respostas após edição | PhysicsAuditChecks.allQuestionBankTopicsHaveValidUniqueIdsAndFeedback |
| RepulsionPulse, BattleView | Combate | Neutro convertido implicitamente em positivo; crítico | Removida conversão; previsão acompanha regra; teste de todos sinais | Balanceamento: se reescrever, manter sinal igual não nulo; não mudar dano por esta revisão | repulsionRequiresEqualNonzeroSignsForOrdinaryEnemies |
| ION_FIELD_DONE, BattleView | Combate | Bônus contra negativos parecia universal; relevante | Bônus explicitamente fictício | Narrativa/balanceamento: adequar texto aos valores finais | F=qE; módulos iguais dão forças de igual intensidade |
| BattleView/UnstableConductor | Combate | “Acumula carga” mas estado é energia; relevante | “Acumula energia” | Balanceamento: armazenamento fictício, não condutividade intrínseca | 7.1; CombatScenarioChecks |
| CorruptedDipole, BattleView | Combate | Alternância não é dipolo real; relevante | “Polo ativo” | Narrativa: contextualizar criatura fictícia de dois polos, um ativo; não dizer que dipolo físico troca carga líquida | 5.4 |
| BattleView grounding | Combate | Botão diz “Escoa cargas para o solo” mas ação marca postura e passa turno sem neutralizar; relevante | Não alterado, depende de decisão do balanceamento | Balanceamento: descrever postura fictícia ou implementar transferência explícita; não afirmar que aterramento garante q=0 | 5.2 |
| BossEnemy, EquipotentialShield | Guardião | Sem problema no modelo de sinais; escudo fictício | Sem alterações em fases, proteção ou números | Balanceamento: validar após novas regras | GuardianBattleChecks |
| Prólogo, monólitos, Santuário | História | Sem problema | Preservados | Narrativa: não justificar cura por carga/energia real | Ficção |

## Contrato de combate
- Não equiparar atração a dano universal; se ataque básico favorecer aproximação por sinais opostos, explicitar convenção. Não confundir força com velocidade, impulso, energia ou HP.
- Pulso: só sinais iguais não nulos provocam repulsão no modelo; dano básico fictício pode existir sem repulsão. Interrupção e cooldown são convenções. Não transformar neutro em positivo implicitamente. Atualizar sinergia, feedback e testes de acordo com regras finais.
- Impulso: campo favorável ao Guardião à direita exige q positiva para E à direita, q negativa para E à esquerda, neutra não demonstra o fenômeno. Bônus por alvo negativo não é universal; pode ser regra da técnica. Não confundir efeito sobre carga do herói com efeito sobre carga inimiga.
- Escudo: proteção fictícia, não Faraday nem resultado necessário de uma equipotencial; não eliminar campo da superfície por justificativa indevida. Preservar instruções compatíveis com efeito/tempo reais.
- Faísca: criatura fictícia inspirada em descarga e ionização; Carga Descontrolada: sinal explícito; Condutor: energia acumulada por dispositivo fictício; Dipolo: configuração interna fictícia com polo ativo. Guardião: conservar três estratégias e indicação do sentido do campo.
- Monólitos, barreira, cura, HP e multiplicadores não são unidades físicas. Se mudar números, revisar descrições de BattleView, Ability, CSV e testes de combate. A validação definitiva do novo sistema depende do merge e nova execução.

## Pendências de integração
Revalidar IDs e textos após merge, ajustar o nome e comportamento de aterramento junto ao balanceamento, conferir arte e setas em partida real. A revisão não afirma ter executado interface JavaFX ou validado novas regras de combate ainda não integradas.
