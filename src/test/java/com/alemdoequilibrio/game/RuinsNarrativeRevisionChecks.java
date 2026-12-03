package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import javafx.geometry.Rectangle2D;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

final class RuinsNarrativeRevisionChecks {
    private static Merchant ion() {
        var bank = new QuestionBank();
        bank.loadQuestionsFromFile("/questions/questions.csv");
        return new Merchant("Íon",0,0,40,50,"ION_INTRO_III",bank,
                KnowledgeTopic.KNOW_POTENTIAL,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID,
                "ION_RUINS_SUCCESS","ION_RUINS_RETRY",KnowledgeTopic.KNOW_POTENTIAL);
    }
    @Test void dialogueSequenceAndOptionalObelisk() {
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        var ion = ion();
        assertEquals("SERA_POTENTIAL",ExplorationController.ruinsSeraDialogue(p));
        assertEquals("ION_RUINS_NEED_SERA",ExplorationController.ruinsIonDialogue(p));
        assertEquals("RUINS_CENTRAL_OBELISK_UNBRIEFED",ExplorationController.ruinsObeliskDialogue(p));
        assertFalse(p.completeRuinsDiscovery());
        assertFalse(ion.canStartQuiz(p));
        assertTrue(ExplorationController.recordNewKnowledge(p,KnowledgeTopic.KNOW_POTENTIAL));
        assertFalse(ExplorationController.recordNewKnowledge(p,KnowledgeTopic.KNOW_POTENTIAL));
        assertEquals("SERA_RUINS_HINT",ExplorationController.ruinsSeraDialogue(p));
        assertEquals("ION_RUINS_WAIT",ExplorationController.ruinsIonDialogue(p));
        assertEquals("RUINS_CENTRAL_OBELISK_BEFORE",ExplorationController.ruinsObeliskDialogue(p));
        assertTrue(p.completeRuinsSeal(0));
        assertFalse(p.completeRuinsDiscovery());
        assertTrue(p.completeRuinsSeal(1));
        assertEquals("SERA_RUINS_DONE",ExplorationController.ruinsSeraDialogue(p));
        assertEquals("ION_RUINS_NEED_DISCOVERY",ExplorationController.ruinsIonDialogue(p));
        assertEquals("RUINS_CENTRAL_OBELISK_AFTER",ExplorationController.ruinsObeliskDialogue(p));
        assertFalse(p.hasCompletedRuinsDiscovery());
        assertFalse(ion.completeQuiz(hero,p,4));
        assertEquals("RUINS_EXIT_NEED_DISCOVERY",ExplorationController.progressionExitBlocker(ExplorationZone.EQUIPOTENTIAL_RUINS,p,hero));
        assertTrue(p.completeRuinsDiscovery());
        assertFalse(p.completeRuinsDiscovery());
        assertEquals("SERA_RUINS_REPEAT",ExplorationController.ruinsSeraDialogue(p));
        assertEquals("RUINS_CENTRAL_OBELISK_RESOLVED",ExplorationController.ruinsObeliskDialogue(p));
        assertEquals("ION_INTRO_III",ExplorationController.ruinsIonDialogue(p));
        assertEquals(4,ion.startQuiz(p,4).size());
        assertFalse(ion.completeQuiz(hero,p,2));
        assertTrue(hero.getAbilityBook().getAbilities().isEmpty());
        assertTrue(ion.canStartQuiz(p));
        assertTrue(ion.completeQuiz(hero,p,3));
        assertEquals(1,hero.getAbilityBook().getAbilities().size());
        assertEquals("ION_RUINS_SUCCESS",ExplorationController.ruinsIonDialogue(p));
        assertEquals("RUINS_EXIT_NEED_REWARD_DIALOGUE",ExplorationController.progressionExitBlocker(ExplorationZone.EQUIPOTENTIAL_RUINS,p,hero));
        assertTrue(p.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL));
        assertFalse(p.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL));
        assertEquals("ION_RUINS_REPEAT",ExplorationController.ruinsIonDialogue(p));
        assertFalse(ion.canStartQuiz(p));
        assertNull(ExplorationController.progressionExitBlocker(ExplorationZone.EQUIPOTENTIAL_RUINS,p,hero));
        assertFalse(p.isRuinsMonolithActivated());
        assertEquals(1,hero.getAbilityBook().getAbilities().size());
    }

    @Test void discoveryAndShieldSurviveSaveAndDeath(@TempDir Path dir) throws Exception {
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        p.learn(KnowledgeTopic.KNOW_POTENTIAL);
        p.completeRuinsSeal(0); p.completeRuinsSeal(1);
        p.completeRuinsDiscovery();
        assertTrue(ion().completeQuiz(hero,p,3));
        p.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL);
        p.markEnemyDefeated(601);
        p.resetDefeatedEnemiesAfterDeath(); hero.restoreHealth();
        var save = new SaveManager(dir.resolve("ruins.txt"));
        save.save(p,hero);
        var restored = new ChapterProgress();
        var loadedHero = new Hero(0,0,200);
        save.load(restored,loadedHero);
        assertTrue(restored.hasCompletedRuinsDiscovery());
        assertEquals(2,restored.getRuinsSealsCompleted());
        assertTrue(restored.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL));
        assertTrue(restored.getDefeatedEnemyIds().isEmpty());
        assertEquals(1,loadedHero.getAbilityBook().getAbilities().size());
        assertTrue(loadedHero.getAbilityBook().getAbilities().get(0) instanceof EquipotentialShield);
    }

    @Test void oldSaveInRuinsRequiresDiscoveryButLaterSaveDoesNot(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("old.txt");
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        ExplorationController.prepareBossPreviewProgress(p,hero);
        var save = new SaveManager(file);
        for (var zone : List.of(ExplorationZone.EQUIPOTENTIAL_RUINS,ExplorationZone.FRAGMENT_CHAMBER)) {
            p.reachCheckpoint(zone);
            save.save(p,hero);
            Files.writeString(file,Files.readString(file).replaceAll("(?m)^ruinsDiscoveryCompleted=.*\\R?",""));
            var loaded = new ChapterProgress();
            save.load(loaded,hero);
            assertEquals(zone == ExplorationZone.FRAGMENT_CHAMBER,loaded.hasCompletedRuinsDiscovery());
            assertTrue(loaded.hasCompletedQuiz(KnowledgeTopic.KNOW_POTENTIAL));
            assertEquals(3,hero.getAbilityBook().getAbilities().size());
        }
    }

    @Test void monolithBodySolidAndCheckpointOutside() {
        var body = ExplorationController.ruinsMonolithBounds();
        var map = new CollisionManager();
        var marker = new SceneryInteractable("monólito","RUINS_MONOLITH_INTERACTION",
                body.getMinX(),body.getMinY(),body.getWidth(),body.getHeight());
        map.loadZone(ExplorationZone.EQUIPOTENTIAL_RUINS,List.of(marker));
        for (var solid : EquipotentialRuinsLayout.MONOLITH.collisionAreas()) {
            assertTrue(map.collides(solid.getMinX()+1,solid.getMinY()+1,1,1));
            assertTrue(map.collides(solid.getMaxX()-2,solid.getMaxY()-2,1,1));
        }
        Rectangle2D spawn = ExplorationController.ruinsCheckpointSpawn(map);
        assertNotNull(spawn);
        assertFalse(spawn.intersects(body));
        assertFalse(map.collides(spawn.getMinX(),spawn.getMinY(),spawn.getWidth(),spawn.getHeight()));
    }
    @Test void guardianIntroductionSurvivesDeathAndReload(@TempDir Path dir) throws Exception {
        var p = new ChapterProgress();
        var hero = new Hero(0,0,200);
        assertFalse(p.hasSeenGuardianIntro());
        assertTrue(p.markGuardianIntroSeen());
        assertFalse(p.markGuardianIntroSeen());
        p.markEnemyDefeated(601);
        p.resetDefeatedEnemiesAfterDeath();
        var save = new SaveManager(dir.resolve("guardian.txt"));
        save.save(p,hero);
        var restored = new ChapterProgress();
        save.load(restored,hero);
        assertTrue(restored.hasSeenGuardianIntro());
        assertFalse(restored.isBossDefeated());
        assertTrue(restored.getDefeatedEnemyIds().isEmpty());
    }
}
