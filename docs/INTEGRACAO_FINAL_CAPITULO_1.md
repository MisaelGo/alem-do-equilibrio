# Integração final do capítulo 1

Três revisões integradas: narrativa (bb31237), balanceamento (b1cdca7) e Física (935f737). Base e70e32f. A integração preserva as artes, IDs, mapas e os requisitos de progressão existentes.

## Decisões de integração
- Golpe de aproximação: 19 HP com sinais opostos, 11 iguais e 14 padrão. Pulso comum: 12 com sinais iguais não nulos, 6 demais; interrupção com intervalo contra inimigos comuns. Impulso comum: 22 com sinais opostos, 14 demais; no chefe prevalece a direção do campo. Escudo: metade do próximo dano e remoção de instabilidade. Aterramento fictício neutraliza e reduz dano da rodada. Os textos de Nilo, Íon e indicadores foram conciliados com essas regras; bônus não são leis de dano físico.
- Monólitos dos níveis 2, 4 e 6: até 50% da vida máxima no primeiro uso; Câmara: cura completa no primeiro uso. As flags persistem após morte e mudança de checkpoint. No Vale, o diálogo de repetição consulta a flag de ativação, não simplesmente o checkpoint; o primeiro diálogo depende de o herói ter visto o monólito da Trilha.
- Perguntas e explicações: preservados os ajustes de precisão científica e as questões narrativas que não dependem de interações opcionais. A máquina conserva carga, os trilhos respeitam Coulomb, o Planalto soma vetores e as Ruínas utilizam potencial relativo e um mecanismo fictício de percurso.
- Encontros introdutórios por tipo, independentes das derrotas individuais; a entrada na batalha aguarda conclusão e soltura de E. As chaves de salvamento dos encontros, carga do herói e monólito de Coulomb coexistem.
- Guardião: três fases preservadas e feedback explícito para proteção. O teste integrado confirmou vitória em dez ações com 74 HP restantes e vitória dos perfis com erros.

## Evidência e limites
A primeira execução conjunta (47158619529, c3e601a) compilou com 113 testes aprovados, zero falhas/erros. A revisão complementar acrescenta testes cruzados de persistência e de correspondência dos textos às regras. Os documentos das branches registram decisões históricas; quando divergirem, este documento e o código integrado prevalecem. Não foi executada partida gráfica completa. Validar visualmente enquadramento dos retratos, leitura das mensagens e percurso real no NetBeans.
