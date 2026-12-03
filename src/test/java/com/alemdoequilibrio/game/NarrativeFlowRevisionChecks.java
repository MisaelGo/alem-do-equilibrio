package com.alemdoequilibrio.game;

import java.util.List;
import java.nio.file.Files;
import com.alemdoequilibrio.core.SaveManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class NarrativeFlowRevisionChecks {
    @Test void soldierIdentityIsLocalAndPreservesOtherSpeakers() {
        var lines = List.of(new DialogueLine("Herói", "Olá"), new DialogueLine("Soldado", "Boa sorte"));
        for (boolean proton : new boolean[]{true, false}) {
            NPC soldier = ZoneManager.createFactionSoldier(proton, 100, 40);
            var result = DialogueController.identifySoldier(lines, soldier);
            assertEquals("Herói", result.get(0).getSpeaker());
            assertEquals(soldier.getName(), result.get(1).getSpeaker());
            assertEquals("Boa sorte", result.get(1).getText());
        }
        assertEquals("Soldado", lines.get(1).getSpeaker());
    }

    @Test void eliaUsesActualConflictState() {
        var p = new ChapterProgress();
        var elia = new NPC("Élia", 0, 0, 40, 40, "ELIA_CROSSROADS");
        p.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        p.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(elia,p));
        p.markCrossroadsEliaConsulted();
        assertEquals("ELIA_CROSSROADS_REMINDER", ExplorationController.factionCrossroadsAlternateDialogue(elia,p));
        p.resolveFactionConflict();
        assertEquals("ELIA_CROSSROADS_RESOLVED", ExplorationController.factionCrossroadsAlternateDialogue(elia,p));
    }

    @Test void progressionAndSaveRetainCompletedNarrativeWithoutReversingRails() throws Exception {
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        assertFalse(p.completeCoulombDiscovery());
        assertFalse(p.completeFieldDiscovery());
        p.meetCoulombVector();
        p.moveCoulombPylon(CoulombCorridorPuzzle.Rail.POSITIVE,1);
        p.moveCoulombPylon(CoulombCorridorPuzzle.Rail.POSITIVE,-1);
        p.moveCoulombPylon(CoulombCorridorPuzzle.Rail.POSITIVE,1);
        assertEquals(2,p.getCorridor().positiveDistance());
        p.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE,1);
        p.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE,1);
        assertTrue(p.getCorridor().stabilized());
        assertTrue(p.completeCoulombDiscovery());
        assertFalse(p.completeCoulombDiscovery());
        p.learn(KnowledgeTopic.KNOW_FIELD);
        for (var sector : PlanaltoSectors.ALL) assertTrue(p.completeFieldSector(sector.id()));
        assertTrue(p.completeFieldDiscovery());
        assertFalse(p.completeRewardDialogue(KnowledgeTopic.KNOW_FIELD));
        p.completeQuiz(KnowledgeTopic.KNOW_FIELD);
        assertTrue(p.completeRewardDialogue(KnowledgeTopic.KNOW_FIELD));
        assertFalse(p.completeRewardDialogue(KnowledgeTopic.KNOW_FIELD));
        p.resetDefeatedEnemiesAfterDeath();
        var path = Files.createTempFile("narrative-flow", ".txt");
        try {
            var manager = new SaveManager(path);
            manager.save(p, hero);
            var restored = new ChapterProgress();
            manager.load(restored, hero);
            assertTrue(restored.hasCompletedCoulombDiscovery());
            assertTrue(restored.hasCompletedFieldDiscovery());
            assertTrue(restored.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_FIELD));
        } finally { Files.deleteIfExists(path); }
    }

    @Test void coulombMonolithUsesHistoryWithoutRequiringOptionalTrailVisit() {
        var p = new ChapterProgress();
        var repo = new DialogueRepository();
        assertEquals("COULOMB_MONOLITH_FIRST", ExplorationController.coulombMonolithDialogue(p));
        assertTrue(repo.hasDialogue(ExplorationController.coulombMonolithDialogue(p)));
        p.activateMonolithCheckpoint();
        assertEquals("COULOMB_MONOLITH_INTERACTION", ExplorationController.coulombMonolithDialogue(p));
        p.reachCheckpoint(ExplorationZone.COULOMB_VALLEY);
        assertEquals("COULOMB_MONOLITH_INTERACTION", ExplorationController.coulombMonolithDialogue(p));
        p.activateCoulombMonolith();
        p.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
        assertEquals("COULOMB_MONOLITH_REPEAT", ExplorationController.coulombMonolithDialogue(p));
        assertTrue(repo.hasDialogue(ExplorationController.coulombMonolithDialogue(p)));
    }

    @Test void endingResumesAtFirstUnfinishedDialogueAfterReload() throws Exception {
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        assertFalse(p.markGuardianAftermathSeen());
        assertFalse(p.markFragmentRecoverySeen());
        assertFalse(p.completeEndingDialogue(0));
        p.markBossDefeated();
        assertTrue(p.markGuardianAftermathSeen());
        assertFalse(p.markGuardianAftermathSeen());
        assertTrue(p.recoverFragment());
        assertTrue(p.markFragmentRecoverySeen());
        assertTrue(p.crossFinalWhiteExit());
        assertFalse(p.completeEndingDialogue(1));
        assertTrue(p.completeEndingDialogue(0));
        var path = Files.createTempFile("ending-narrative", ".txt");
        try {
            var manager = new SaveManager(path);
            manager.save(p, hero);
            var restored = new ChapterProgress();
            manager.load(restored, hero);
            assertTrue(restored.hasSeenGuardianAftermath());
            assertTrue(restored.hasSeenFragmentRecovery());
            assertEquals(1, restored.getEndingDialoguesCompleted());
            assertFalse(restored.completeEndingDialogue(0));
            assertTrue(restored.completeEndingDialogue(1));
            assertTrue(restored.completeEndingDialogue(2));
            assertFalse(restored.completeEndingDialogue(3));
            assertTrue(restored.completeChapter());
        } finally { Files.deleteIfExists(path); }
    }
}
