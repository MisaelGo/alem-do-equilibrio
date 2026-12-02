package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class ChargeBalanceScenarioChecks {
    @Test
    void transfersConserveTotalChargeAndNeutralizeAllDevices() {
        ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
        assertEquals(3, puzzle.charge(0));
        assertEquals(-5, puzzle.charge(1));
        assertEquals(2, puzzle.charge(2));
        assertEquals(0, puzzle.totalCharge());
        assertFalse(puzzle.isBalanced());

        for (int i = 0; i < 3; i++) {
            assertTrue(puzzle.transferElectron(1, 0));
            assertEquals(0, puzzle.totalCharge());
        }
        assertEquals(0, puzzle.charge(0));
        assertEquals(-2, puzzle.charge(1));
        assertFalse(puzzle.isBalanced());
        for (int i = 0; i < 2; i++) {
            assertTrue(puzzle.transferElectron(1, 2));
            assertEquals(0, puzzle.totalCharge());
        }
        assertTrue(puzzle.isBalanced());
        for (int i = 0; i < ChargeBalancePuzzle.DEVICE_COUNT; i++) {
            assertEquals(0, puzzle.charge(i));
        }
    }

    @Test
    void panelFormatsCurrentChargesAndUsesExistingArtwork() {
        ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
        assertEquals("+3e", ChargeBalanceController.formatCharge(puzzle.charge(0)));
        assertEquals("−5e", ChargeBalanceController.formatCharge(puzzle.charge(1)));
        assertEquals("0e", ChargeBalanceController.formatCharge(puzzle.totalCharge()));
        assertTrue(puzzle.transferElectron(1, 0));
        assertEquals("+2e", ChargeBalanceController.formatCharge(puzzle.charge(0)));
        assertEquals("−4e", ChargeBalanceController.formatCharge(puzzle.charge(1)));
        assertNotNull(getClass().getResource("/images/maquina_encruzilhada.png"));
        assertNotNull(getClass().getResource("/images/painel_maquina.png"));
    }

    @Test
    void invalidTransfersDoNotChangeChargesAndResetRestoresInitialState() {
        ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
        assertFalse(puzzle.transferElectron(-1, 0));
        assertFalse(puzzle.transferElectron(0, 3));
        assertFalse(puzzle.transferElectron(0, 0));
        assertTrue(puzzle.transferElectron(0, 1));
        assertTrue(puzzle.transferElectron(0, 1));
        assertFalse(puzzle.transferElectron(0, 1));
        assertEquals(5, puzzle.charge(0));
        assertEquals(-7, puzzle.charge(1));
        assertEquals(0, puzzle.totalCharge());
        puzzle.reset();
        assertEquals(3, puzzle.charge(0));
        assertEquals(-5, puzzle.charge(1));
        assertEquals(2, puzzle.charge(2));
        assertFalse(puzzle.isBalanced());
    }

    @Test
    void inspectionRestoresAllNeutralDevicesFromSavedCompletion() throws Exception {
        Path file = Files.createTempFile("machine-inspection-", ".txt");
        try {
            ChapterProgress progress = new ChapterProgress();
            progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
            ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
            puzzle.prepareForInspection(false);
            assertFalse(puzzle.isBalanced());
            for (int i = 0; i < 3; i++) assertTrue(puzzle.transferElectron(1, 0));
            for (int i = 0; i < 2; i++) assertTrue(puzzle.transferElectron(1, 2));
            assertTrue(puzzle.isBalanced());
            assertTrue(ExplorationController.recordNewKnowledge(
                    progress, KnowledgeTopic.KNOW_CHARGE_CONSERVATION));

            SaveManager manager = new SaveManager(file);
            Hero hero = new Hero(0, 0, 200);
            manager.save(progress, hero);
            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, hero);
            ChargeBalancePuzzle reopened = new ChargeBalancePuzzle();
            reopened.prepareForInspection(restored.hasLearned(
                    KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            assertTrue(reopened.isBalanced());
            assertEquals(0, reopened.totalCharge());
            for (int i = 0; i < ChargeBalancePuzzle.DEVICE_COUNT; i++) {
                assertEquals(0, reopened.charge(i));
            }
            assertFalse(ExplorationController.recordNewKnowledge(
                    restored, KnowledgeTopic.KNOW_CHARGE_CONSERVATION));

            // Uma partida nova ou um save ainda incompleto não herda o equilíbrio.
            reopened.prepareForInspection(new ChapterProgress().hasLearned(
                    KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            assertFalse(reopened.isBalanced());
            assertEquals(3, reopened.charge(0));
            assertEquals(-5, reopened.charge(1));
            assertEquals(2, reopened.charge(2));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void completedChallengeIsSavedSeparatelyFromMaraDialogue() throws Exception {
        Path file = Files.createTempFile("mara-charge-balance-", ".txt");
        try {
            ChapterProgress progress = new ChapterProgress();
            progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
            assertFalse(progress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            assertTrue(ExplorationController.recordNewKnowledge(
                    progress, KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            assertFalse(ExplorationController.recordNewKnowledge(
                    progress, KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            SaveManager manager = new SaveManager(file);
            manager.save(progress, new Hero(0, 0, 200));
            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, new Hero(0, 0, 200));
            assertTrue(restored.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT));
            assertTrue(restored.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
            assertFalse(restored.hasCompletedQuiz(KnowledgeTopic.KNOW_CHARGE_CONSERVATION));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
