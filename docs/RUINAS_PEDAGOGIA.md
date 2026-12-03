# Ruínas Equipotenciais — contrato pedagógico e integração

## Percurso obrigatório

O diálogo SERA_POTENTIAL deve ser concluído integralmente antes de registrar KNOW_POTENTIAL. A implementação de mecânicas deve impedir o início do quiz antes desse diálogo e da restauração dos dois pares de selos. Todos os conceitos avaliados já estão explícitos em SERA_POTENTIAL, sem depender de dicas, monólito ou falas de conclusão. Os valores numéricos das questões são hipotéticos, não coordenadas ou valores fixos do mapa.

A versão de origem já registra KNOW_POTENTIAL ao concluir a interação com Sera e exige esse tópico em Merchant.canStartQuiz. Ainda não exige os selos nem encaminha as falas de resultado de Íon nas Ruínas. Saves antigos podem conter KNOW_POTENTIAL obtido com o diálogo anterior: a integração deve exigir a nova apresentação antes do quiz quando necessário, sem invalidar recompensas já obtidas. Não modificar essas regras nesta branch de conteúdo.

## Matriz de alinhamento

| Questão | Conceito e evidência no diálogo obrigatório | Aplicação e resposta |
|---|---|---|
| E01 | Sera: potencial é escalar e energia potencial por unidade de carga | Interpretar o valor de um selo: B |
| E02 | Sera: U = qV; unidades V, C, J | Comparar cargas +1 C e +2 C no mesmo 3 V: 3 J e 6 J, D |
| E03 | Sera: ΔV = V final − V inicial | 3 − 8 = −5 V, A |
| E04 | Sera: cada círculo reúne pontos de mesmo potencial | Reconhecer V comum aos selos: C |
| E05 | Sera: W = q(V inicial − V final); entre pontos equipotenciais W = 0 | 2 × (5 − 5) = 0 J, B |
| E06 | Sera: fórmula do trabalho e unidades | 2 × (6 − 2) = +8 J, D |
| E07 | Sera: campo não nulo perpendicular à equipotencial | Identificar ângulo reto: A |
| E08 | Sera: campo não nulo aponta para potenciais menores | Prever diminuição de V: C |
| E09 | Sera: trabalho total independe do percurso para carga fixa; mecanismo exige a faixa | Distinguir ficção e eletrostática: B |
| E10 | Sera: U = qV; mantendo q em uma equipotencial U não muda | Reconhecer energia constante, não necessariamente nula: D |

Cada questão possui quatro alternativas, gabarito único e feedback específico. O sorteio existente seleciona quatro questões; a aprovação exige três acertos. Não se cobra blindagem, habilidade futura, comportamento dinâmico de cargas livres ou conteúdo opcional.

## Contrato de diálogos

| ID | Momento de disparo |
|---|---|
| SERA_POTENTIAL | Primeira conversa completa; só ao final registrar aprendizagem |
| SERA_RUINS_HINT | Repetição antes de restaurar ambos os pares |
| SERA_RUINS_DONE | Após restaurar os dois pares; aponta para Íon no nordeste |
| ION_RUINS_WAIT | Antes de concluir a conversa obrigatória ou os selos; não iniciar quiz |
| ION_INTRO_III | Após ambos os pré-requisitos; ao concluir, iniciar quiz |
| ION_RUINS_SUCCESS | Depois da aprovação e concessão da habilidade; também pode ser repetido |
| ION_RUINS_RETRY | Depois de tentativa insuficiente; permitir nova tentativa |
| RUINS_EXIT_NEED_SERA | Bloqueio de saída sem instrução |
| RUINS_EXIT_NEED_SEALS | Bloqueio de saída sem ambos os pares |
| RUINS_EXIT_NEED_ION | Bloqueio de saída sem quiz/recompensa |
| RUINS_MONOLITH_INTERACTION | Primeira interação com monólito |
| RUINS_MONOLITH_REPEAT | Interação posterior |

As falas do monólito não afirmam que o salvamento ocorreu. A lógica responsável deve confirmar cura e persistência. O Escudo Equipotencial é uma habilidade fictícia inspirada na estabilidade do santuário, não blindagem eletrostática real.

## Verificação de integração futura

- Íon não deve iniciar o teste após a fala de espera.
- A conclusão de Sera deve liberar os selos; a conclusão dos selos deve liberar Íon.
- A saída deve verificar os três requisitos na ordem adequada.
- A habilidade deve ser concedida antes da fala de sucesso; a reprovação não deve conceder habilidade.
- Conferir o comportamento com saves anteriores e a impossibilidade de ignorar o diálogo pedagógico.
