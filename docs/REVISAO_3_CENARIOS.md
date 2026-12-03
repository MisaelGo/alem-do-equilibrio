# Terceira revisão dos cenários — Ruínas Equipotenciais

## Geometria e recursos

- Obelisco central: utiliza coulomb_obelisk_pos.png (387 × 821 px), com a coloração violeta existente. Antes: (862,723), 76 × 108. Agora: (862, aproximadamente 671,8), largura 76, altura 161,23; pé em y=833 e centro da base sólida em (900,820). Os raios 140, 260 e 400, selos e tolerâncias não mudaram.
- Obeliscos intactos: coulomb_obelisk_neg.png (384 × 831). A largura e a âncora dos pés são mantidas, salvo o objeto explicitamente reposicionado; altura calculada proporcionalmente. Bases com largura menos 4 px e profundidade limitada a 26 px.
- Obelisco da ala leste: antes (1540,1272), 54 × 100, pé em 1372 (sobre a parede da linha 34). Agora (1540, aproximadamente 1215,14), 54 × 116,86, pé em 1332, na galeria pavimentada (coluna 39, linha 33). Selecionado por ser a inconsistência objetiva de geometria com o piso; sem captura do teste manual não é possível garantir que seja o mesmo objeto observado pelo solicitante.
- Íon: (1420,480) → (1460,400); NPC de 40 × 50. Posição escolhida na faixa de galeria de saída sem runa nem círculo. O sprite e a interação acompanham as mesmas coordenadas.
- Monólito: antes (1550,160), 70 × 104; agora (1521, aproximadamente 165,49), 128 × 186,51, pé y=352. PNG 105 × 153, mesma escala de largura dos níveis 2 e 4 (128 × 185). Posição ajustada para evitar a parede superior. Colisão no corpo inteiro por faixas de silhueta, sem confundir a área de interação com obstáculo.
- Três CRYSTAL recortados removidos: (325,859), (553,214), (1502,780). Não havia justificativa visual para o recorte superior flutuante. Nenhum PNG compartilhado removido. CORE, obeliscos intactos e ruínas intencionais preservados.
- Estruturas BROKEN e DEBRIS: recortes existentes mantidos, proporção natural de cada recorte e pé original; colisão em toda a altura das ruínas baixas. Piso, runas, halos e selos continuam transitáveis.

## Contratos de integração

- ZoneManager.updateBlueObeliskDepth(Node hero, double heroX, double heroY): assinatura já chamada por ExplorationController.updateCamera. Agora delega, somente nas Ruínas, a updateRuinsObeliskDepth com os mesmos argumentos. heroX/heroY são coordenadas do canto superior esquerdo do herói de 40 × 40; compara sobreposição horizontal e posição dos pés em relação ao sprite. Obeliscos elevados são irmãos do herói na worldLayer, não filhos da camada do piso; viewOrder é atualizado individualmente. A lista é limpa na troca de zona. Vale e Planalto mantêm comportamento anterior.
- EquipotentialRuinsLayout.CENTRAL_OBELISK_INTERACTION = RUINS_CENTRAL_OBELISK. SceneryInteractable com nome "obelisco", área na base física; o prompt genérico já mostra "Examinar obelisco". A branch de mecânicas deve tratar o ID antes do fluxo de diálogo genérico e escolher RUINS_CENTRAL_OBELISK_BEFORE, RUINS_CENTRAL_OBELISK_AFTER ou RUINS_CENTRAL_OBELISK_RESOLVED conforme seus estados. O CSV fica sob responsabilidade da narrativa. Não é requisito de saída.
- Monólito mantém ID RUINS_MONOLITH_INTERACTION e alcance existente. O checkpoint atual usa RuinsSealMechanics.RETURN_X/RETURN_Y, que permanece livre; não foram alteradas cura, persistência ou progressão.
- CollisionManager usa Relic.collisionAreas() e ignora o registro automático da interação do monólito e do CORE para não duplicar a geometria sólida.

## Revisão preventiva

Câmara: preserva proporção do monólito estratégico e dos recortes de cristal intencionais, mantendo o pé e a colisão original. Santuário: o altar já possui base registrada como interação; a saída branca, o desaparecimento do Fragmento e as marcas de piso foram preservados. Não foram modificados combate, estados, CSV, banco de questões ou controlador compartilhado.

## Verificação

EquipotentialRuinsScenarioChecks cobre colisões e recursos, geometria e aproximação, conectividade da sala, passagem pelas circunferências com herói 40 × 40 e conclusão dos dois pares em ambos os sentidos usando RuinsSealMechanics. A validação interativa JavaFX é complementar e não foi executada neste ambiente; o alinhamento de textura foi analisado pela lógica de tiles e pelos PNGs reais.
