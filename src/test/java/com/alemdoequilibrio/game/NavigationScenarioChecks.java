package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class NavigationScenarioChecks {

    @Test
    void zonesHaveConsistentForwardAndBackwardConnections() {
        for (ExplorationZone zone : ExplorationZone.values()) {
            ExplorationZone next = zone.next();
            if (next != null) {
                assertEquals(zone, next.previous(),
                        "A próxima zona precisa permitir o retorno.");
            }

            ExplorationZone previous = zone.previous();
            if (previous != null) {
                assertEquals(zone, previous.next(),
                        "O retorno deve levar à zona correta.");
            }
        }
    }

    @Test
    void progressionRequiresAllConceptsAndThreeQuizRewardsBeforeBoss() {
        ChapterProgress progress = new ChapterProgress();
        Hero hero = new Hero(0, 0, 200);
        assertFalse(ExplorationController.canFaceBoss(progress, hero));
        progress.learn(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        progress.markNeutralIonMet();
        progress.learn(KnowledgeTopic.KNOW_ELECTRIZATION);
        progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        assertTrue(progress.markCrossroadsEliaConsulted());
        assertEquals("CROSSROADS_EXIT_NEED_ION", ExplorationController.progressionExitBlocker(
                ExplorationZone.FACTION_CROSSROADS, progress, hero));
        hero.learnAbility(AbilityRegistry.get(AbilityRegistry.REPULSION_PULSE_ID));
        assertFalse(ExplorationController.canFaceBoss(progress, hero)); // Habilidade sem prova.
        progress.completeQuiz(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        assertEquals("CROSSROADS_EXIT_NEED_REWARD_DIALOGUE", ExplorationController.progressionExitBlocker(ExplorationZone.FACTION_CROSSROADS, progress, hero));
        assertTrue(progress.completeRewardDialogue(KnowledgeTopic.KNOW_CHARGE_SIGNS));
        assertNull(ExplorationController.progressionExitBlocker(
                ExplorationZone.FACTION_CROSSROADS, progress, hero));
        assertEquals("COULOMB_EXIT_NEED_CONCEPT", ExplorationController.progressionExitBlocker(
                ExplorationZone.COULOMB_VALLEY, progress, hero));
        progress.learn(KnowledgeTopic.KNOW_COULOMB);
        assertEquals("COULOMB_EXIT_NEED_CONCEPT", ExplorationController.progressionExitBlocker(
                ExplorationZone.COULOMB_VALLEY, progress, hero)); // Só examinou o monólito.
        progress.meetCoulombVector();
        progress.moveCoulombPylon(CoulombCorridorPuzzle.Rail.POSITIVE, 1);
        progress.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE, 1);
        assertEquals("COULOMB_EXIT_NEED_CORRIDOR", ExplorationController.progressionExitBlocker(
                ExplorationZone.COULOMB_VALLEY, progress, hero));
        assertEquals(ExplorationZone.FACTION_CROSSROADS, ExplorationZone.COULOMB_VALLEY.previous());
        progress.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE, 1);
        assertEquals("COULOMB_EXIT_NEED_DISCOVERY", ExplorationController.progressionExitBlocker(ExplorationZone.COULOMB_VALLEY, progress, hero));
        assertTrue(progress.completeCoulombDiscovery());
        assertNull(ExplorationController.progressionExitBlocker(
                ExplorationZone.COULOMB_VALLEY, progress, hero));
        assertEquals("FIELD_EXIT_NEED_VETOR", ExplorationController.progressionExitBlocker(
                ExplorationZone.FIELD_PLATEAU, progress, hero));
        progress.learn(KnowledgeTopic.KNOW_FIELD);
        assertEquals("FIELD_EXIT_NEED_SECTORS", ExplorationController.progressionExitBlocker(
                ExplorationZone.FIELD_PLATEAU, progress, hero));
        for (var sector : PlanaltoSectors.ALL) assertTrue(progress.completeFieldSector(sector.id()));
        assertEquals("FIELD_EXIT_NEED_DISCOVERY", ExplorationController.progressionExitBlocker(ExplorationZone.FIELD_PLATEAU, progress, hero));
        assertTrue(progress.completeFieldDiscovery());

        assertEquals("FIELD_EXIT_NEED_ION", ExplorationController.progressionExitBlocker(
                ExplorationZone.FIELD_PLATEAU, progress, hero));
        progress.completeQuiz(KnowledgeTopic.KNOW_FIELD);
        assertEquals("FIELD_EXIT_NEED_ION", ExplorationController.progressionExitBlocker(
                ExplorationZone.FIELD_PLATEAU, progress, hero)); // Prova sem habilidade.
        Merchant.restoreEarnedRewards(hero, progress);
        assertEquals("FIELD_EXIT_NEED_REWARD_DIALOGUE", ExplorationController.progressionExitBlocker(ExplorationZone.FIELD_PLATEAU, progress, hero));
        assertTrue(progress.completeRewardDialogue(KnowledgeTopic.KNOW_FIELD));
        assertNull(ExplorationController.progressionExitBlocker(
                ExplorationZone.FIELD_PLATEAU, progress, hero));
        assertEquals("RUINS_EXIT_NEED_SERA", ExplorationController.progressionExitBlocker(
                ExplorationZone.EQUIPOTENTIAL_RUINS, progress, hero));
        progress.learn(KnowledgeTopic.KNOW_POTENTIAL);
        assertEquals("RUINS_EXIT_NEED_SEALS", ExplorationController.progressionExitBlocker(
                ExplorationZone.EQUIPOTENTIAL_RUINS, progress, hero));
        assertTrue(progress.completeRuinsSeal(0));
        assertEquals("RUINS_EXIT_NEED_SEALS", ExplorationController.progressionExitBlocker(
                ExplorationZone.EQUIPOTENTIAL_RUINS, progress, hero));
        assertTrue(progress.completeRuinsSeal(1));
        assertEquals("RUINS_EXIT_NEED_DISCOVERY", ExplorationController.progressionExitBlocker(ExplorationZone.EQUIPOTENTIAL_RUINS, progress, hero));
        assertTrue(progress.completeRuinsDiscovery());
        assertEquals("RUINS_EXIT_NEED_ION", ExplorationController.progressionExitBlocker(
                ExplorationZone.EQUIPOTENTIAL_RUINS, progress, hero));
        progress.completeQuiz(KnowledgeTopic.KNOW_POTENTIAL);
        assertFalse(ExplorationController.canFaceBoss(progress, hero));
        Merchant.restoreEarnedRewards(hero, progress);
        assertTrue(progress.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL));
        assertTrue(ExplorationController.canFaceBoss(progress, hero));
        assertEquals(3, hero.getAbilityBook().getAbilities().size());
        Merchant.restoreEarnedRewards(hero, progress);
        assertEquals(3, hero.getAbilityBook().getAbilities().size());
    }

    @Test
    void oldCheckpointCannotSkipRequiredStages() {
        ChapterProgress progress = new ChapterProgress();
        Hero hero = new Hero(0, 0, 200);
        progress.reachCheckpoint(ExplorationZone.EQUIPOTENTIAL_RUINS);
        assertEquals(ExplorationZone.NEUTRAL_BORDER,
                ExplorationController.accessibleCheckpoint(progress, hero));
        progress.learn(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        progress.markNeutralIonMet();
        progress.learn(KnowledgeTopic.KNOW_ELECTRIZATION);
        assertEquals(ExplorationZone.FACTION_CROSSROADS,
                ExplorationController.accessibleCheckpoint(progress, hero));
        // O método de verificação não apaga o save nem altera as conquistas.
        assertEquals(ExplorationZone.EQUIPOTENTIAL_RUINS, progress.getCheckpoint());
        progress.markBossDefeated();
        progress.markFragmentObtained();
        assertEquals(ExplorationZone.FRAGMENT_VAULT,
                ExplorationController.accessibleCheckpoint(progress, hero));
    }

    @Test
    void everyNewExitBlockerHasDialogue() {
        DialogueRepository repository = new DialogueRepository();
        for (String id : new String[]{"CROSSROADS_EXIT_NEED_ION", "COULOMB_EXIT_NEED_CONCEPT",
                "COULOMB_EXIT_NEED_CORRIDOR", "VECTOR_CORRIDOR_COMPLETE", "VECTOR_CORRIDOR_HINT",
                "FIELD_EXIT_NEED_VETOR", "FIELD_EXIT_NEED_SECTORS", "FIELD_EXIT_NEED_ION", "RUINS_EXIT_NEED_SERA",
                "RUINS_EXIT_NEED_ION"}) {
            assertFalse(repository.getDialogue(id).isEmpty(), id);
        }
    }

    @Test
    void coulombValleyHasOpenEntrancesAndSolidCliffs() {
        int columns = (int) (ZoneManager.WORLD_WIDTH / CoulombValleyLayout.TILE_SIZE);
        int rows = (int) (ZoneManager.WORLD_HEIGHT / CoulombValleyLayout.TILE_SIZE);

        assertFalse(CoulombValleyLayout.isWallTile(0, 38, columns, rows),
                "A entrada oeste não pode bloquear a passagem.");
        assertFalse(CoulombValleyLayout.isWallTile(columns - 1, 38, columns, rows),
                "A saída leste não pode bloquear a passagem.");
        assertTrue(CoulombValleyLayout.isWallTile(0, 8, columns, rows),
                "A parede oeste deve impedir sair fora da passagem.");
        assertTrue(CoulombValleyLayout.isWallTile(15, 18, columns, rows),
                "Os penhascos internos devem bloquear a passagem.");
    }
}
