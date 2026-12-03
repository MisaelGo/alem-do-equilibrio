# Defesa física do projeto — guia para apresentação

Além do Equilíbrio é um RPG educativo que utiliza leis eletrostáticas em desafios simplificados e mecânicas fictícias inspiradas nessas leis. Não é um simulador de circuitos, plasma, dinâmica newtoniana ou combate real.

| Demonstração | O que explicar | Implementação e evidência | Limitação consciente |
|---|---|---|---|
| Nilo e carga | Sinais, neutralidade | ChargeType: +1,-1,0; quiz de sinais | Herói alterna estados fictícios; não é próton ou elétron literal |
| Trilha e ponte | Materiais e risco por corrente | InsulatorTrailLayout, classificação de superfície real; PhysicsAuditChecks | Condições energizadas específicas; HP é balanceamento |
| Máquina | Conservação e neutralização | ChargeBalancePuzzle, 136 distribuições alcançáveis; ChargeBalanceScenarioChecks | 5 prótons fixos e elétrons transferidos; sem simulação de corrente |
| Trilhos | Lei de Coulomb | ElectricPhysics, CoulombCorridorPuzzle; sensores e barreira; testes inverso quadrado | Distâncias normalizadas, cargas pontuais e limiar fictício |
| Planalto | E, F=qE e superposição | PlanaltoSectors, PlanaltoFieldMechanics, PlateauFieldView; testes de vetores e travessia | Soma na velocidade de marcha, não integração dinâmica; sem polarização |
| Selos | Potencial radial, trabalho conservativo | RuinsSealMechanics, EquipotentialRuinsLayout; testes de círculos e atalhos | V relativo; faixa e segurança fictícias, não exigência física |
| Guardião | Recuperação dos três conceitos | BossEnemy, GuardianBattleChecks e CombatScenarioChecks | Proteções, dano, fases, habilidades e criatura são regras fictícias |

## Perguntas prováveis e respostas

1. **Por que a carga total da máquina permanece zero?** Porque o conjunto é isolado durante o reparo: cada elétron perdido por um dispositivo é recebido por outro. A configuração inicial tem soma +3-5+2=0 em unidades e. Nenhuma transferência muda a soma.
2. **Neutralização e conservação são iguais?** Não. A conservação diz que a soma permanece constante. Neutralização individual significa que cada dispositivo tem saldo zero; o conjunto pode ser neutro sem cada parte ser neutra.
3. **Por que afastar obeliscos reduz a força?** Para cargas pontuais fixas em módulo e meio, a intensidade é inversamente proporcional ao quadrado da distância.
4. **Por que ao dobrar a distância resulta um quarto?** Porque (2r)²=4r²; a intensidade passa de k|q1q2|/r² para um quarto. Ao triplicar, fica um nono.
5. **Por que carga negativa sofre força contrária ao campo?** F=qE, sendo E definido com uma carga positiva de prova. Multiplicar pelo sinal negativo inverte o vetor.
6. **Como é feita a superposição?** Somamos x e y separadamente. Na terceira faixa, (0,6;-0,5)+(-0,6;-0,5)=(0;-1). Só as componentes horizontais se cancelam.
7. **Por que neutro não é deslocado pelo campo?** No modelo pontual q=0, F=qE=0. A marcha do jogador continua e o campo não desaparece.
8. **Desconsidera polarização?** Sim. Um corpo neutro extenso polarizável pode sofrer força num campo não uniforme. Isso não é simulado nesta atividade.
9. **A movimentação representa aceleração rigorosamente?** Não. Somamos uma parcela de velocidade de marcha proporcional ao vetor qE e respeitamos colisões. O objetivo é compreender sentido e intensidade relativa, sem introduzir massa, inércia e integração temporal.
10. **Por que círculos equipotenciais?** O modelo representa uma fonte central idealizada, com V proporcional a 1/r. Em 2D, a seção de uma superfície de mesmo raio é circular.
11. **Existe campo numa equipotencial?** Pode existir. Onde não nulo, é perpendicular à superfície. V constante ao longo da superfície não significa gradiente nulo em todas as direções.
12. **Potencial e energia potencial?** V é energia por unidade de carga de prova; U=qV. Duas cargas diferentes no mesmo V não nulo têm U diferente.
13. **Por que trabalho eletrostático é nulo entre pontos de mesmo V?** Para q constante, W=q(V_i−V_f)=0. Outras forças podem realizar trabalho.
14. **É necessário seguir a circunferência?** Não para o trabalho eletrostático total; o campo é conservativo. A faixa é uma regra de segurança fictícia do santuário. A tolerância de 30 px também não é lei física.
15. **O Escudo Equipotencial é real?** Não. É uma habilidade fictícia, inspirada na constância de potencial; equipotencial não é automaticamente blindagem. Não é gaiola de Faraday.
16. **Por que atração pode favorecer ataque?** Pode facilitar a aproximação no modelo de combate se o ataque for desenhado assim. É uma convenção, não uma expressão de dano.
17. **Atração implica maior dano?** Não. Força depende de cargas e distância; dano depende de muitas condições. HP e multiplicadores não têm unidade SI.
18. **Dipolo alterna polaridade líquida?** Um dipolo ideal contém cargas opostas separadas, saldo nulo e momento dipolar. A criatura é ficção com polo ativo alternante, não um dipolo físico simulado.
19. **Por que madeira molhada é perigosa?** Umidade com íons dissolvidos facilita condução. A existência de diferença de potencial e caminho de corrente é indispensável para explicar choque; cerâmica específica reduz o risco no modelo.
20. **O que é ciência e o que é ficção?** Conservação, sinais, inverso quadrado, soma vetorial e potencial radial são princípios ou modelos; marchar sob campo é aproximação; habilidades, cura, barreiras e Guardião são ficção. Não medimos corrente, dano, energia de combate ou potencial real em Eletéria.
21. **O campo pode existir sem carga de prova?** Sim, ele é produzido pelas fontes; a prova apenas permite caracterizar o campo.
22. **Por que azul precisa afastar mais?** O modelo usa |q| móvel duas vezes maior que o vermelho e limiar comum: 4,5 mN em 2d ainda supera 2,25 mN; em 3d fica 2 mN.
23. **A balança de torção mede diretamente carga?** A força produz torque e torção do fio; com calibração e geometria conhecidas estima-se força. A representação é ilustrativa.
24. **Por que potencial relativo no HUD?** As coordenadas são pixels e não existe calibração física da fonte em C e da distância em metros. A lei 1/r e as diferenças são coerentes; não se alegam volts medidos.
25. **Como sabem que funciona?** Testes de regressão exercitam as classes reais, conservação em todos os estados, força/sensores, sinais/vetores, selos, superfícies e combate. Relatório final do Actions comprova a compilação e testes; uma demonstração gráfica após merge ainda é necessária.

## Roteiro para demonstrar
Mostre uma transferência e o saldo total; complete cada dispositivo. Compare o sensor vermelho em 2d com o azul em 2d e 3d. No Planalto, alterne carga e explique campo versus força, incluindo as duas componentes da terceira faixa. Nas Ruínas, mostre os selos de mesma distância e a interrupção ao sair da faixa; enfatize que o trabalho eletrostático entre os mesmos pontos não depende do caminho. No Guardião, explique os três conhecimentos e diga explicitamente quais regras são ficção. Não invente medidas, escalas SI ou justificativas para dano. Consulte VALIDACAO_FISICA_CAPITULO_1.md para fundamentação e referências.
