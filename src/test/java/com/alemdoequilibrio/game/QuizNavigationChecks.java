package com.alemdoequilibrio.game;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Testes de navegação do quiz sem inicializar uma janela JavaFX. */
public final class QuizNavigationChecks {

    @Test
    void arrowsCycleThroughFourAlternatives() {
        assertEquals(1, QuizController.nextSelection(0, 1, 4));
        assertEquals(3, QuizController.nextSelection(0, -1, 4));
        assertEquals(0, QuizController.nextSelection(3, 1, 4));
        assertEquals(2, QuizController.nextSelection(3, -1, 4));
        assertThrows(IllegalArgumentException.class,
                () -> QuizController.nextSelection(0, 1, 0));
    }

    @Test
    void boxGrowsForLongQuestionsAndFeedbackWithoutChangingResultMinimum() {
        assertEquals(285.0, QuizController.heightForContent(240, false));
        assertEquals(362.0, QuizController.heightForContent(361.2, false));
        assertEquals(195.0, QuizController.heightForContent(170, true));
        assertEquals(210.0, QuizController.heightForContent(210, true));
    }

    @Test
    void onlyConfirmationKeysConfirmAnswer() {
        assertTrue(QuizController.isConfirmKey(KeyCode.E));
        assertTrue(QuizController.isConfirmKey(KeyCode.ENTER));
        assertTrue(QuizController.isConfirmKey(KeyCode.SPACE));
        assertFalse(QuizController.isConfirmKey(KeyCode.DOWN));
        assertFalse(QuizController.isConfirmKey(KeyCode.UP));
        assertFalse(QuizController.isConfirmKey(KeyCode.ESCAPE));
    }
}
