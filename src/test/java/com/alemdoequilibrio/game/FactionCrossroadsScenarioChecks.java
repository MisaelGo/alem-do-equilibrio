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

        assertNull(ExplorationController.factionCrossroadsAlternateDialogue(elia, progress));
        assertTrue(ExplorationController.recordNewKnowledge(
                progress, mara.getKnowledgeTopic()));
        assertEquals("ELIA_CROSSROADS_AFTER_MARA",
                ExplorationController.factionCrossroadsAlternateDialogue(elia, progress));
    }

    @Test
    void dialogueFilesExistAndAreConcise() {
        DialogueRepository dialogues = new DialogueRepository();
        for (String id : List.of(
                "MARA_CROSSROADS",
                "MARA_CROSSROADS_REPEAT",
                "ELIA_CROSSROADS",
                "ELIA_CROSSROADS_AFTER_MARA")) {
            List<DialogueLine> lines = dialogues.getDialogue(id);
            assertFalse(lines.isEmpty(), id + " não pode estar vazio.");
            assertTrue(lines.size() <= 9, id + " deve ser direto ao ponto.");
        }

        assertTrue(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("sistema isolado")),
                "Mara deve explicar a condição de conservação da carga.");
        assertFalse(dialogues.getDialogue("MARA_CROSSROADS").stream()
                .anyMatch(line -> line.getText().contains("a energia não sumiu")),
                "Conservação de carga não deve ser confundida com energia.");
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
