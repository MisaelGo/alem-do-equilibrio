package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

final class FinalIntegrationChecks {
    @Test void narrativeAndBalanceStateCoexistInSameSave(@TempDir Path directory) throws Exception {
        var progress = new ChapterProgress();
        var hero = new Hero(0, 0, 200);
        var spark = EnemyIntroEncounter.pending(new WanderingSpark(201), progress);
        assertNotNull(spark);
        assertTrue(spark.complete(progress));
        progress.markEnemyDefeated(201);
        assertTrue(progress.activateCoulombMonolith());
        progress.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
        hero.setHealth(37);
        hero.setChargeType(ChargeType.NEGATIVE);
        var save = new SaveManager(directory.resolve("integrated.txt"));
        save.save(progress, hero);
        var restored = new ChapterProgress();
        var loaded = new Hero(0, 0, 200);
        save.load(restored, loaded);
        assertTrue(restored.hasSeenEnemyIntro(EnemyIntroType.SPARK));
        assertTrue(restored.isCoulombMonolithActivated());
        assertEquals("COULOMB_MONOLITH_REPEAT", ExplorationController.coulombMonolithDialogue(restored));
        assertEquals(37, loaded.getHealth(), .001);
        assertEquals(ChargeType.NEGATIVE, loaded.getChargeType());
        restored.resetDefeatedEnemiesAfterDeath();
        loaded.restoreHealth();
        assertNull(EnemyIntroEncounter.pending(new WanderingSpark(203), restored));
        assertFalse(restored.activateCoulombMonolith());
        assertEquals(loaded.getMaxHealth(), loaded.getHealth(), .001);
    }

    @Test void teachingMatchesIntegratedCombatAndRecovery() {
        var repo = new DialogueRepository();
        String nilo = repo.getDialogue("NILO_CHARGE_SIGNS").stream().map(DialogueLine::getText).collect(java.util.stream.Collectors.joining(" "));
        String field = repo.getDialogue("ION_FIELD_DONE").stream().map(DialogueLine::getText).collect(java.util.stream.Collectors.joining(" "));
        String pulse = repo.getDialogue("ION_SUCCESS_I").stream().map(DialogueLine::getText).collect(java.util.stream.Collectors.joining(" "));
        assertTrue(nilo.contains("cargas opostas"));
        assertTrue(nilo.contains("não impede todo dano"));
        assertTrue(field.contains("mais eficaz com cargas opostas"));
        assertTrue(pulse.contains("carga positiva ou negativa igual"));
        assertEquals(.5f, CombatBalance.REGULAR_HEAL_FRACTION);
        for (String id : java.util.List.of("INSULATOR_MONOLITH_INTERACTION","COULOMB_MONOLITH_FIRST","COULOMB_MONOLITH_INTERACTION","RUINS_MONOLITH_INTERACTION"))
            assertTrue(repo.getDialogue(id).stream().anyMatch(line -> line.getText().contains("metade da minha vida máxima")), id);
        assertTrue(repo.getDialogue("CHAMBER_MONOLITH_INTERACTION").stream().anyMatch(line -> line.getText().contains("toda a minha vida")));
    }
}
