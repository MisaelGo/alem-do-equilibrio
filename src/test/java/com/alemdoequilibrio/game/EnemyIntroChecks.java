package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Files;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnemyIntroChecks {
    @Test
    void firstEncounterIsRecordedOnlyAfterCompletionAndBattleWaits() {
        ChapterProgress progress = new ChapterProgress();
        Enemy spark = new WanderingSpark(201);
        var intro = EnemyIntroEncounter.pending(spark, progress);
        assertNotNull(intro);
        assertEquals("ENEMY_SPARK_INTRO", intro.getDialogueId());
        assertFalse(progress.hasSeenEnemyIntro(EnemyIntroType.SPARK));
        assertNull(intro.takeReadyEnemy(true));
        assertNull(intro.takeReadyEnemy(false));
        // Abandono antes de completar não registra o tipo.
        assertNotNull(EnemyIntroEncounter.pending(spark, progress));
        assertTrue(intro.complete(progress));
        assertTrue(progress.hasSeenEnemyIntro(EnemyIntroType.SPARK));
        assertNull(intro.takeReadyEnemy(true));
        assertSame(spark, intro.takeReadyEnemy(false));
        assertNull(intro.takeReadyEnemy(false));
        assertFalse(intro.complete(progress));
        assertNull(EnemyIntroEncounter.pending(new WanderingSpark(302), progress));
    }

    @Test
    void allSpeciesAndPolaritiesUseStableIndependentKeys() {
        var progress = new ChapterProgress();
        Enemy[] enemies = {new WanderingSpark(201), new UncontrolledCharge(202, ChargeType.NEGATIVE),
                new UnstableConductor(402), new CorruptedDipole(401, ChargeType.POSITIVE)};
        var repository = new DialogueRepository();
        for (Enemy enemy : enemies) {
            var intro = EnemyIntroEncounter.pending(enemy, progress);
            assertNotNull(intro);
            var lines = repository.getDialogue(intro.getDialogueId());
            assertTrue(lines.size() >= 2 && lines.size() <= 6);
            assertTrue(lines.stream().allMatch(l -> l.getSpeaker().equals("Herói")
                    || l.getSpeaker().equals(enemy.getName())));
            assertTrue(lines.stream().anyMatch(l -> l.getSpeaker().equals(enemy.getName())));
            String portrait = intro.portraitPath(enemy.getName());
            assertNotNull(portrait);
            assertNotNull(getClass().getResource(portrait));
            assertNull(intro.portraitPath("Herói"));
            assertTrue(intro.complete(progress));
        }
        assertEquals(Set.of(EnemyIntroType.values()), progress.getSeenEnemyIntros());
        assertNull(EnemyIntroEncounter.pending(new UncontrolledCharge(204, ChargeType.POSITIVE), progress));
        assertNull(EnemyIntroEncounter.pending(new CorruptedDipole(501, ChargeType.NEGATIVE), progress));
        assertNull(EnemyIntroEncounter.pending(new BossEnemy(701, "Guardião da Ruptura", 5, 100), progress));
        assertFalse(progress.hasSeenGuardianIntro());
        assertNotEquals(EnemyIntroType.CHARGE.portraitPath(new UncontrolledCharge(202, ChargeType.NEGATIVE)),
                EnemyIntroType.CHARGE.portraitPath(new UncontrolledCharge(204, ChargeType.POSITIVE)));
        assertEquals("/images/boss_capitulo1_dialogue.png", DialogueController.getPortraitPath("Guardião"));
    }

    @Test
    void saveLoadDeathAndNewGameSeparateNarrativeFromIndividualDefeats() throws Exception {
        var file = Files.createTempFile("enemy-intro-", ".txt");
        try {
            var manager = new SaveManager(file);
            var progress = new ChapterProgress();
            var hero = new Hero(0, 0, 200);
            var intro = EnemyIntroEncounter.pending(new WanderingSpark(201), progress);
            assertTrue(intro.complete(progress));
            progress.markEnemyDefeated(201);
            manager.save(progress, hero);
            var restored = new ChapterProgress();
            manager.load(restored, new Hero(0, 0, 200));
            assertTrue(restored.hasSeenEnemyIntro(EnemyIntroType.SPARK));
            assertTrue(restored.getDefeatedEnemyIds().contains(201));
            restored.resetDefeatedEnemiesAfterDeath();
            hero.takeDamage(20);
            hero.restoreHealth();
            assertTrue(hero.isAlive());
            assertTrue(restored.getDefeatedEnemyIds().isEmpty());
            assertNull(EnemyIntroEncounter.pending(new WanderingSpark(201), restored));
            manager.save(restored, hero);
            var afterDeath = new ChapterProgress();
            manager.load(afterDeath, new Hero(0, 0, 200));
            assertTrue(afterDeath.hasSeenEnemyIntro(EnemyIntroType.SPARK));
            assertTrue(afterDeath.getDefeatedEnemyIds().isEmpty());
            assertTrue(new ChapterProgress().getSeenEnemyIntros().isEmpty());
            // Um save anterior não possui o campo; o próximo encontro poderá apresentar a fala.
            Files.write(file, Files.readAllLines(file).stream()
                    .filter(l -> !l.startsWith("seenEnemyIntros=")).toList());
            manager.load(afterDeath, new Hero(0, 0, 200));
            assertTrue(afterDeath.getSeenEnemyIntros().isEmpty());
            assertNotNull(EnemyIntroEncounter.pending(new WanderingSpark(201), afterDeath));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
