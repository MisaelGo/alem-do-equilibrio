# Revisão funcional — integração

Branch isolada de narrativa e visual. O prólogo troca a cena ao soltar E para evitar repetição de tecla. As passagens usam gatilhos de 5 px e margem de 20 px, com busca de posição livre. O choque no Vale usa o dano e intervalo da madeira molhada, com recuo de meia célula.

## Integração
O CSV narrativo deve fornecer ELIA_REPEAT_BRIDGE_COMPLETE, SOLDIER_CONFLICT_RESOLUTION e SOLDIER_PEACEFUL. Enquanto ausentes, a exploração utiliza as falas anteriores, sem registrar resolução inexistente. A resolução é opcional para a saída e persistida como factionConflictResolved (campo opcional nos saves anteriores).

## Validação manual após integração
- Segurar E no prólogo e soltá-lo; verificar entrada normal.
- Percorrer todas as passagens nos dois sentidos, verificando colisão e ausência de retorno automático.
- Confirmar falas de Élia antes/depois da ponte e ausência de exigência do monólito.
- Testar R na máquina antes/depois da conclusão e conversar com um soldado de qualquer facção; conferir todos os demais e o save.
- Tocar a barreira energizada de ambos os lados; confirmar dano, som, recuo e ausência de dano quando desligada.
- Conferir ausência de interações com marcos e preservação dos encaixes.
- Verificar notificações de conceitos novos, morte por combate e ambiente, inimigos comuns e preservação da vitória do chefe.
- Percorrer Planalto, Ruínas, Câmara e Santuário até a saída branca.

## Registro de conceitos
A balança de torção e o monólito podem ensinar Coulomb antes de Vetor, sem liberar os trilhos: a conversa com Vetor continua obrigatória para a atividade. A notificação de superposição não se repete se o conceito já estiver registrado em um save anterior.
