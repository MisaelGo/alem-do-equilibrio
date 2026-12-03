package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MechanicsRevisionChecks {
    @Test
    void resolutionRequiresFinalEliaAndChangesBothFactions() {
        ChapterProgress progress = new ChapterProgress();
        NPC proton = ZoneManager.createFactionSoldier(true, 100, 40);
        NPC electron = ZoneManager.createFactionSoldier(false, 100, 40);
        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(proton, progress));
        assertFalse(progress.resolveFactionConflict());
        progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        assertTrue(progress.markCrossroadsEliaConsulted());
        for (NPC npc : new NPC[]{proton, electron})
            assertEquals("SOLDIER_CONFLICT_RESOLUTION", ExplorationController.factionCrossroadsAlternateDialogue(npc, progress));
        assertTrue(progress.resolveFactionConflict());
        assertFalse(progress.resolveFactionConflict());
        for (NPC npc : new NPC[]{proton, electron})
            assertEquals("SOLDIER_PEACEFUL", ExplorationController.factionCrossroadsAlternateDialogue(npc, progress));
    }

    @Test
    void deathResetsEnemiesWithoutUndoingNarrativeAndSaveRetainsResolution() throws Exception {
        ChapterProgress progress = new ChapterProgress();
        Hero hero = new Hero(0, 0, 200);
        progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        progress.markCrossroadsEliaConsulted();
        progress.resolveFactionConflict();
        progress.markEnemyDefeated(201);
        progress.markEnemyDefeated(301);
        progress.markBossDefeated();
        progress.recoverFragment();
        progress.resetDefeatedEnemiesAfterDeath();
        assertTrue(progress.getDefeatedEnemyIds().isEmpty());
        assertTrue(progress.isBossDefeated());
        assertTrue(progress.hasFragmentObtained());
        assertTrue(progress.isFactionConflictResolved());
        assertTrue(progress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
        Path file = Files.createTempFile("mechanics-revision-", ".txt");
        try {
            SaveManager manager = new SaveManager(file);
            manager.save(progress, hero);
            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, hero);
            assertTrue(restored.isFactionConflictResolved());
            assertTrue(restored.isBossDefeated());
            assertTrue(restored.hasFragmentObtained());
            assertTrue(restored.getDefeatedEnemyIds().isEmpty());
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
