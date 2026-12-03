package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Regressões da primeira etapa da Encruzilhada das Facções. */
public final class FactionCrossroadsScenarioChecks {

    @Test
    void maraTeachesOnlyOnceAndThenUsesShortDialogue() {
        NPC mara = ZoneManager.createFactionCrossroadsMara();
        ChapterProgress progress = new ChapterProgress();

        assertEquals(KnowledgeTopic.KNOW_FACTION_CONFLICT, mara.getKnowledgeTopic());
        assertEquals("MARA_CROSSROADS", mara.getDialogueId());
        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(
                mara, progress));

        assertTrue(ExplorationController.recordNewKnowledge(
                progress, mara.getKnowledgeTopic()));
        assertTrue(progress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT));
        assertEquals("MARA_CROSSROADS_REPEAT",
                ExplorationController.factionCrossroadsAlternateDialogue(mara, progress));
        assertFalse(ExplorationController.recordNewKnowledge(
                progress, mara.getKnowledgeTopic()),
                "A segunda conversa não deve registrar nem notificar o conceito.");
    }

    @Test
    void eliaRecognizesMaraOnlyAfterTheLearning() {
        NPC mara = ZoneManager.createFactionCrossroadsMara();
        NPC elia = new NPC("Élia", 950, 1650, 40, 50, "ELIA_CROSSROADS");
        ChapterProgress progress = new ChapterProgress();

        assertTrue(ExplorationController.shouldBlockCrossroadsElia(elia, progress));
        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(elia, progress));
        assertTrue(ExplorationController.recordNewKnowledge(
                progress, mara.getKnowledgeTopic()));
        assertFalse(ExplorationController.shouldBlockCrossroadsElia(elia, progress));
        assertEquals("ELIA_CROSSROADS_PENDING",
                ExplorationController.factionCrossroadsAlternateDialogue(elia, progress));
        progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(elia, progress));
        assertEquals("MARA_CROSSROADS_COMPLETE",
                ExplorationController.factionCrossroadsAlternateDialogue(mara, progress));
    }

    @Test
    void dialogueFilesExistAndAreConcise() {
        DialogueRepository dialogues = new DialogueRepository();
        for (String id : List.of(
                "MARA_CROSSROADS",
                "MARA_CROSSROADS_REPEAT",
                "MARA_CROSSROADS_COMPLETE",
                "ELIA_CROSSROADS_PENDING",
                "ELIA_CROSSROADS")) {
            List<DialogueLine> lines = dialogues.getDialogue(id);
            assertFalse(lines.isEmpty(), id + " não pode estar vazio.");
            int maxLines = "MARA_CROSSROADS".equals(id) ? 15
                    : "ELIA_CROSSROADS".equals(id) ? 11 : 3;
            assertTrue(lines.size() <= maxLines, id + " deve ser direto ao ponto.");
        }

        assertEquals(11, dialogues.getDialogue("ELIA_CROSSROADS").size());
        assertTrue(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getSpeaker().equals("Mara")
                        && line.getText().contains("algum lugar da Encruzilhada")));
        assertFalse(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("ao norte")));
        assertTrue(dialogues.getDialogue("ELIA_CROSSROADS").stream()
                .anyMatch(line -> line.getSpeaker().equals("Herói")
                        && line.getText().contains("Todos os recipientes estão neutros")));
        assertThrows(IllegalArgumentException.class,
                () -> dialogues.getDialogue("ELIA_CROSSROADS_AFTER_MARA"),
                "A região não deve ter uma segunda versão da conversa com Élia.");

        assertTrue(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("Nilo e Élia")),
                "O Herói deve mencionar o que aprendeu antes de entrar na Encruzilhada.");
        assertTrue(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getSpeaker().equals("Mara")
                        && line.getText().contains("Mara, dos Prótons")),
                "Mara deve se apresentar ao Herói.");
        assertFalse(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("esta região está tão instável")),
                "O Herói não deve afirmar conhecer previamente o estado específico da Encruzilhada.");

        assertTrue(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("sistema isolado")),
                "Mara deve explicar a condição de conservação da carga.");
        assertFalse(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("a energia não sumiu")),
                "Conservação de carga não deve ser confundida com energia.");
    }

    @Test
    void completedMachineSelectsFinalDialoguesAfterSaveAndLoad() throws Exception {
        Path file = Files.createTempFile("crossroads-machine-dialogue-", ".txt");
        try {
            ChapterProgress progress = new ChapterProgress();
            NPC mara = ZoneManager.createFactionCrossroadsMara();
            NPC elia = new NPC("Élia", 950, 1650, 40, 50, "ELIA_CROSSROADS");
            progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
            progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
            SaveManager manager = new SaveManager(file);
            manager.save(progress, new Hero(0, 0, 200));

            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, new Hero(0, 0, 200));
            assertEquals("MARA_CROSSROADS_COMPLETE",
                    ExplorationController.factionCrossroadsAlternateDialogue(mara, restored));
            assertNull(ExplorationController.factionCrossroadsAlternateDialogue(elia, restored));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void exitRequiresMaraThenMachineThenFinalEliaDialogue() {
        ChapterProgress progress = new ChapterProgress();
        DialogueRepository dialogues = new DialogueRepository();

        assertEquals("CROSSROADS_EXIT_NEED_MARA",
                ExplorationController.crossroadsExitBlocker(progress));
        assertFalse(progress.markCrossroadsEliaConsulted());
        progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        assertEquals("CROSSROADS_EXIT_NEED_MACHINE",
                ExplorationController.crossroadsExitBlocker(progress));
        assertFalse(progress.markCrossroadsEliaConsulted());

        progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        assertEquals("CROSSROADS_EXIT_NEED_ELIA",
                ExplorationController.crossroadsExitBlocker(progress));
        assertTrue(progress.markCrossroadsEliaConsulted());
        assertFalse(progress.markCrossroadsEliaConsulted());
        assertNull(ExplorationController.crossroadsExitBlocker(progress));

        for (String id : List.of("CROSSROADS_EXIT_NEED_MARA",
                "CROSSROADS_EXIT_NEED_MACHINE", "CROSSROADS_EXIT_NEED_ELIA")) {
            assertFalse(dialogues.getDialogue(id).isEmpty());
        }
    }

    @Test
    void exitUnlockSurvivesSaveAndLoadAndOldSavesRemainCompatible() throws Exception {
        Path file = Files.createTempFile("crossroads-exit-", ".txt");
        try {
            ChapterProgress progress = new ChapterProgress();
            progress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
            progress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
            assertTrue(progress.markCrossroadsEliaConsulted());
            SaveManager manager = new SaveManager(file);
            Hero hero = new Hero(0, 0, 200);
            manager.save(progress, hero);

            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, hero);
            assertTrue(restored.hasConsultedCrossroadsElia());
            assertNull(ExplorationController.crossroadsExitBlocker(restored));

            // Saves anteriores não continham a confirmação final de Élia.
            List<String> legacy = Files.readAllLines(file).stream()
                    .filter(line -> !line.startsWith("crossroadsEliaConsulted="))
                    .toList();
            Files.write(file, legacy);
            manager.load(restored, hero);
            assertFalse(restored.hasConsultedCrossroadsElia());
            assertEquals("CROSSROADS_EXIT_NEED_ELIA",
                    ExplorationController.crossroadsExitBlocker(restored));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void completedMaraDialogueRemainsCompletedAfterSaveAndLoad() throws Exception {
        Path file = Files.createTempFile("crossroads-learning-", ".txt");
        try {
            ChapterProgress progress = new ChapterProgress();
            NPC mara = ZoneManager.createFactionCrossroadsMara();
            assertTrue(ExplorationController.recordNewKnowledge(
                    progress, mara.getKnowledgeTopic()));

            SaveManager manager = new SaveManager(file);
            manager.save(progress, new Hero(0, 0, 200));

            ChapterProgress restored = new ChapterProgress();
            manager.load(restored, new Hero(0, 0, 200));
            assertTrue(restored.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT));
            assertEquals("MARA_CROSSROADS_REPEAT",
                    ExplorationController.factionCrossroadsAlternateDialogue(mara, restored));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
