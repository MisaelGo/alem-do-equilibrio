package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisualReviewChecks {
    @Test void promptPreservesExactPrologueTextAndShortensLongTargets() {
        assertEquals("Pular prólogo", InteractionPromptArt.compactText("Pular prólogo"));
        assertEquals("Conversar com Nilo", InteractionPromptArt.compactText("Conversar com Nilo"));
        assertEquals("Examinar monólito", InteractionPromptArt.compactText("Examinar o Monólito de Coulomb"));
        assertEquals(280, InteractionPromptArt.WIDTH);
    }

    @Test void onlyOverlappingHeroBehindMovingBlueObeliskIsOccluded() {
        for (double x : new double[]{400, 480, 560}) {
            assertTrue(ZoneManager.blueObeliskOccludes(x + 15, 1000, x, 1000));
            assertFalse(ZoneManager.blueObeliskOccludes(x + 15, 1100, x, 1000));
            assertFalse(ZoneManager.blueObeliskOccludes(x - 80, 1000, x, 1000));
            assertFalse(ZoneManager.blueObeliskOccludes(x + 15, 900, x, 1000));
        }
    }
}
