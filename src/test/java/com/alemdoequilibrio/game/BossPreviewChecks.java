package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossPreviewChecks {
    @Test
    void finalLevelPreviewStartsAfterBossBeforeFragment() {
        ChapterProgress progress = new ChapterProgress();
        Hero hero = new Hero(0, 0, 200);
        ExplorationController.prepareFinalLevelPreviewProgress(progress, hero);
        assertEquals(ExplorationZone.FRAGMENT_VAULT, progress.getCheckpoint());
        assertTrue(progress.isBossDefeated());
        assertTrue(progress.getDefeatedEnemyIds().contains(701));
        assertFalse(progress.hasFragmentObtained());
        assertFalse(progress.hasCrossedFinalWhiteExit());
        assertFalse(progress.isChapterCompleted());
        assertEquals(hero.getMaxHealth(), hero.getHealth());
    }

    @Test
    void previewStartsBeforeBossWithAllPrerequisites() {
        ChapterProgress progress = new ChapterProgress();
        Hero hero = new Hero(0, 0, 200);
        ExplorationController.prepareBossPreviewProgress(progress, hero);
        assertEquals(ExplorationZone.FRAGMENT_CHAMBER, progress.getCheckpoint());
        assertEquals(ExplorationZone.FRAGMENT_CHAMBER,
                ExplorationController.accessibleCheckpoint(progress, hero));
        assertTrue(ExplorationController.canFaceBoss(progress, hero));
        assertTrue(progress.crossedPlateau());
        assertTrue(progress.ruinsStabilized());
        assertEquals(3, hero.getAbilityBook().getAbilities().size());
        assertFalse(progress.isBossDefeated());
        assertFalse(progress.hasFragmentObtained());
        assertFalse(progress.isChapterCompleted());
        assertEquals(hero.getMaxHealth(), hero.getHealth());
    }
}
