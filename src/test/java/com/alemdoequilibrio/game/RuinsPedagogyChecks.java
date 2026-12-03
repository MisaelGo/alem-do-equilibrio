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
                "RUINS_MONOLITH_INTERACTION", "RUINS_MONOLITH_REPEAT",
                "RUINS_CENTRAL_OBELISK_UNBRIEFED", "RUINS_CENTRAL_OBELISK_BEFORE", "RUINS_CENTRAL_OBELISK_AFTER",
                "RUINS_CENTRAL_OBELISK_RESOLVED", "SERA_RUINS_REPEAT",
                "ION_RUINS_NEED_DISCOVERY", "ION_RUINS_REPEAT", "RUINS_EXIT_NEED_DISCOVERY")) {
            assertFalse(repository.getDialogue(id).isEmpty(), id);
        }
        String teaching = repository.getDialogue("SERA_POTENTIAL").stream()
                .map(DialogueLine::getText).collect(Collectors.joining(" "));
        for (String concept : List.of("por unidade de carga", "mesmo potencial", "equipotenciais",
                "sua energia potencial elétrica também permanecerá constante",
                "a força elétrica não realiza trabalho", "campo elétrico", "perpendicularmente",
                "potenciais menores", "mecanismo de segurança", "exigência do santuário")) {
            assertTrue(teaching.contains(concept), "Missing teaching: " + concept);
        }
    }

    @Test
    void approvedScriptKeepsNarrativeOrderAndNoPrematureReveal() {
        var repo = new DialogueRepository();
        var intro = repo.getDialogue("SERA_POTENTIAL");
        assertEquals(26, intro.size());
        assertEquals("Com licença. Você é Sera?", intro.getFirst().getText());
        assertEquals("Certo. Vou tentar.", intro.getLast().getText());
        var done = repo.getDialogue("SERA_RUINS_DONE");
        assertEquals(13, done.size());
        assertEquals("Você conseguiu! O santuário voltou a funcionar.", done.getFirst().getText());
        assertEquals("Converse com Íon antes de partir. Você precisa estar preparado para o que encontrará naquela câmara.", done.getLast().getText());
        assertEquals(6, repo.getDialogue("ION_INTRO_III").size());
        var reward = repo.getDialogue("ION_RUINS_SUCCESS");
        assertEquals(14, reward.size());
        assertEquals("Boa sorte, viajante. Que o equilíbrio esteja com você.", reward.getLast().getText());
        for (String id : List.of("SERA_POTENTIAL", "SERA_RUINS_DONE", "ION_INTRO_III",
                "ION_RUINS_SUCCESS", "ION_RUINS_RETRY", "RUINS_MONOLITH_INTERACTION", "RUINS_MONOLITH_REPEAT",
                "CHAMBER_MONOLITH_INTERACTION", "CHAMBER_MONOLITH_REPEAT", "FRAGMENT_LOCKED")) {
            assertFalse(repo.getDialogue(id).stream().anyMatch(l -> l.getText().contains("Guardião")), id);
        }
        var unbriefed = repo.getDialogue("RUINS_CENTRAL_OBELISK_UNBRIEFED");
        assertEquals(2, unbriefed.size());
        assertTrue(unbriefed.stream().allMatch(line -> line.getSpeaker().equals("Herói")));
        assertFalse(unbriefed.stream().anyMatch(line -> line.getText().contains("restaurar os selos")));
        assertEquals("Estranho. Sua energia parece instável. Talvez eu descubra alguma coisa quando restaurar os selos.",
                repo.getDialogue("RUINS_CENTRAL_OBELISK_BEFORE").getLast().getText());
        var teaching = intro.stream().map(DialogueLine::getText).collect(Collectors.joining(" "));
        for (String obsolete : List.of("U = qV", "W = q", "ΔV =")) assertFalse(teaching.contains(obsolete));
        assertTrue(repo.getDialogue("GUARDIAN_INTRO").stream().anyMatch(l -> l.getText().startsWith("Não fui eu.")));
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
