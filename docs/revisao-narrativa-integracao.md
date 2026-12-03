# Revisão narrativa — contrato de integração

A primeira região de Eletéria contém todos os cenários do capítulo 1. O Núcleo foi destruído por uma causa desconhecida e dividido em três fragmentos. O Guardião apenas explora as anomalias, sabota a investigação e impede a recuperação do primeiro fragmento. A chegada do herói continua sem explicação.

## Integração com mecânicas

- Na Trilha, após o diálogo inicial de Élia, selecionar ELIA_REPEAT enquanto a ponte não estiver completa; selecionar ELIA_REPEAT_BRIDGE_COMPLETE após a conclusão. Não exigir monólito nem segunda conversa.
- Na Encruzilhada, manter PROTON_SOLDIER e ELECTRON_SOLDIER até a conclusão de ELIA_CROSSROADS. Depois, qualquer soldado deve oferecer SOLDIER_CONFLICT_RESOLUTION até o diálogo terminar. Registrar a resolução somente após a última fala; todos os soldados passam a usar SOLDIER_PEACEFUL. Persistir esse estado conforme a responsabilidade da conversa de mecânicas. A fala de Élia requer a máquina neutralizada. A máquina mantém carga total 0e em todas as transferências.
- Se a resolução dos soldados for requisito de saída, verificar esse estado após ELIA_CROSSROADS; usar CROSSROADS_EXIT_NEED_SOLDIERS (texto fornecido) antes de liberar a saída. Não duplicar recompensas.
- No Vale, usar os nomes obelisco vermelho e obelisco azul nos textos de interação. Os diálogos COULOMB_PYLON_POS, COULOMB_PYLON_NEG, COULOMB_RESEARCH_BENCH, COULOMB_TORSION_BALANCE e COULOMB_MONOLITH_INTERACTION não dependem da conclusão de um monólito anterior. Registrar conceitos apenas quando efetivamente aprendidos, pelo HUD existente.
- Ao estabilizar ambos os obeliscos, apresentar VECTOR_CORRIDOR_COMPLETE antes de sair para o Planalto; ao completar os setores, apresentar VECTOR_FIELD_DONE antes de seguir para as Ruínas. Se já existe interação de retorno ao pesquisador, reutilizá-la. Não repetir notificações de conhecimento.
- Após estabilizar os dois pares de selos, apresentar SERA_RUINS_DONE para transmitir a descoberta da concentração de energia. Não exigir um monólito opcional para conhecer a história.
- O escudo é fictício. A faixa obrigatória dos selos é regra de segurança, não condição do trabalho eletrostático nulo. O banco de questões mantém quatro alternativas e índices de resposta 0–3.
- Após vencer o Guardião, GUARDIAN_DEFEATED precede a entrada no santuário. FRAGMENT_SANCTUARY_INTRO, FRAGMENT_RECOVERED, FINAL_WHITE_EXIT, CHAPTER_EPILOGUE e NEXT_CHAPTER_MESSAGE pertencem à sequência existente de encerramento. A recuperação não conclui o capítulo. Não afirmar que a luz prova a relação entre a chegada e a ruptura.
- O interlocutor genérico Soldado deve reutilizar a apresentação existente de soldados, sem introduzir novo retrato.

## Limites

Esta revisão não altera estados, salvamento, colisão, combate ou transições. Os novos IDs são textos prontos para o controlador responsável pelas mecânicas. Apenas textos de interação e prólogo foram ajustados em classes existentes.
