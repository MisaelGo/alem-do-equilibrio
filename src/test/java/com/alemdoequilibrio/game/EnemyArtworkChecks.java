package com.alemdoequilibrio.game;

import java.util.List;
import java.util.HashSet;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class EnemyArtworkChecks {
    @Test void allNewEnemySpritesAndPortraitsDecodeAndMatchTheirTypes() throws Exception {
        record Art(Enemy enemy, String sprite, String portrait) {}
        var art = List.of(
                new Art(new WanderingSpark(201), "faisca_errante2.png", "faisca_errante_dialogues.png"),
                new Art(new UncontrolledCharge(202, ChargeType.NEGATIVE), "carga_descontrolada_negativa.png", "carga_descontrolada_negativa_dialogue.png"),
                new Art(new UncontrolledCharge(204, ChargeType.POSITIVE), "carga_descontrolada_positiva.png", "carga_descontrolada_positiva_dialogue.png"),
                new Art(new UnstableConductor(402), "condutor_estavel.png", "condutor_instavel_dialogue.png"),
                new Art(new CorruptedDipole(401, ChargeType.POSITIVE), "dipolo_corrompido.png", "dipolo_corrompido_dialogue.png"));
        var paths = new HashSet<String>();
        for (var a : art) {
            assertEquals("/images/" + a.sprite(), EnemyArtwork.spritePath(a.enemy()));
            assertEquals("/images/" + a.portrait(), EnemyArtwork.portraitPath(a.enemy()));
            assertEquals(EnemyArtwork.portraitPath(a.enemy()), EnemyIntroType.of(a.enemy()).portraitPath(a.enemy()));
            for (String path : List.of(EnemyArtwork.spritePath(a.enemy()), EnemyArtwork.portraitPath(a.enemy()))) {
                assertTrue(paths.add(path), path);
                try (var stream = getClass().getResourceAsStream(path)) {
                    assertNotNull(stream, path);
                    var image = ImageIO.read(stream);
                    assertNotNull(image, path);
                    assertTrue(image.getWidth() > 0 && image.getHeight() > 0, path);
                    long visible = 0, transparent = 0;
                    for (int y=0; y<image.getHeight(); y++) for (int x=0; x<image.getWidth(); x++) {
                        int alpha = image.getRGB(x,y) >>> 24;
                        if (alpha > 16) visible++;
                        if (alpha == 0) transparent++;
                    }
                    assertTrue(visible > 0, path);
                    System.out.printf("ENEMY_ART %s %dx%d transparent=%d visible=%d%n",
                            path, image.getWidth(), image.getHeight(), transparent, visible);
                }
            }
        }
        assertEquals(10, paths.size());
    }

    @Test void bossAndDipoleKeepTheirAppearanceAcrossPolarities() {
        var boss = new BossEnemy(701, "Guardião da Ruptura", 5, 100);
        assertEquals("/images/boss_capitulo1.png", EnemyArtwork.spritePath(boss));
        assertEquals("/images/boss_capitulo1_dialogue.png", EnemyArtwork.portraitPath(boss));
        var positive = new CorruptedDipole(401, ChargeType.POSITIVE);
        var negative = new CorruptedDipole(501, ChargeType.NEGATIVE);
        assertEquals(EnemyArtwork.spritePath(positive), EnemyArtwork.spritePath(negative));
        assertEquals(EnemyArtwork.portraitPath(positive), EnemyArtwork.portraitPath(negative));
    }
}
