package com.alemdoequilibrio.game;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RuinsPedagogyChecks {
    @Test
    void requiredDialoguesAreLoadableAndTeachingPrecedesQuiz() {
        var repository = new DialogueRepository();
        for (String id : List.of("SERA_POTENTIAL", "SERA_RUINS_HINT", "SERA_RUINS_DONE",
                "ION_RUINS_WAIT", "ION_INTRO_III", "ION_RUINS_SUCCESS", "ION_RUINS_RETRY",
                "RUINS_EXIT_NEED_SERA", "RUINS_EXIT_NEED_SEALS", "RUINS_EXIT_NEED_ION",
                "RUINS_MONOLITH_INTERACTION", "RUINS_MONOLITH_REPEAT")) {
            assertFalse(repository.getDialogue(id).isEmpty(), id);
        }
        String teaching = repository.getDialogue("SERA_POTENTIAL").stream()
                .map(DialogueLine::getText).collect(Collectors.joining(" "));
        for (String concept : List.of("escalar", "por unidade de carga", "U = qV",
                "ΔV = V final − V inicial", "volts", "coulombs", "joules",
                "pontos de mesmo potencial", "W = q(V inicial − V final)",
                "perpendicular", "potenciais menores", "trabalho total depende apenas",
                "exigência do mecanismo")) {
            assertTrue(teaching.contains(concept), "Missing teaching: " + concept);
        }
    }

    @Test
    void potentialBankContainsTenQuestionsWithUniqueAnswersAndFeedback() {
        var bank = new QuestionBank();
        bank.loadQuestionsFromFile("/questions/questions.csv");
        var questions = bank.getQuestionsForQuiz(KnowledgeTopic.KNOW_POTENTIAL, 100);
        assertEquals(10, questions.size());
        var expected = java.util.Map.of("E01", 1, "E02", 3, "E03", 0, "E04", 2,
                "E05", 1, "E06", 3, "E07", 0, "E08", 2, "E09", 1, "E10", 3);
        assertEquals(expected.keySet(), questions.stream().map(PhysicsQuestion::getId)
                .collect(Collectors.toSet()));
        for (var q : questions) {
            assertFalse(q.getPrompt().isBlank(), q.getId());
            assertEquals(4, q.getOptions().length, q.getId());
            assertEquals(4, Set.of(q.getOptions()).size(), q.getId());
            assertEquals(4, Set.of(q.getFeedbacks()).size(), q.getId());
            assertEquals(expected.get(q.getId()).intValue(), q.getCorrectIndex(), q.getId());
            for (int i = 0; i < 4; i++) {
                assertFalse(q.getOptions()[i].isBlank(), q.getId());
                assertEquals(i == q.getCorrectIndex(), q.isCorrect(i), q.getId());
                assertTrue(q.getFeedbackForOption(i).startsWith(
                        q.isCorrect(i) ? "Correto!" : "Incorreto."), q.getId());
            }
        }
        assertEquals(4, bank.getQuestionsForQuiz(KnowledgeTopic.KNOW_POTENTIAL, 4).size());
    }
}
