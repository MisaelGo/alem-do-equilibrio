package com.alemdoequilibrio.game;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FragmentVaultChecks {
    @Test void guardianUnlocksSeparateRoom() {
        var progress = new ChapterProgress();
        var hero = new Hero(0, 0, 200);
        assertEquals(ExplorationZone.FRAGMENT_VAULT, ExplorationZone.FRAGMENT_CHAMBER.next());
        assertEquals(ExplorationZone.FRAGMENT_CHAMBER, ExplorationZone.FRAGMENT_VAULT.previous());
        assertNull(ExplorationZone.FRAGMENT_VAULT.next());
        assertEquals("FRAGMENT_LOCKED", ExplorationController.progressionExitBlocker(
                ExplorationZone.FRAGMENT_CHAMBER, progress, hero));
        progress.markBossDefeated();
        assertNull(ExplorationController.progressionExitBlocker(
                ExplorationZone.FRAGMENT_CHAMBER, progress, hero));
        assertFalse(progress.hasFragmentObtained());
    }

    @Test void vaultEntranceAndAltarAreAccessible() {
        var bounds = FragmentVaultLayout.ALTAR.base();
        var altar = new SceneryInteractable("o Fragmento", "CHAMBER_FRAGMENT",
                bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        var collision = new CollisionManager();
        collision.loadZone(ExplorationZone.FRAGMENT_VAULT, List.of(altar));
        for (int x = FragmentVaultLayout.SPAWN_X; x <= 820; x += 10)
            assertFalse(collision.collides(x, FragmentVaultLayout.SPAWN_Y, 40, 40));
        for (int x = 820; x <= 940; x += 10)
            assertFalse(collision.collides(x, 520, 40, 40));
        assertTrue(collision.collides(0, 120, 1, 1));
        assertFalse(collision.collides(0, 480, 1, 1));
        assertFalse(collision.collides(FragmentVaultLayout.WIDTH - 40, 460, 40, 40));
        assertTrue(collision.collides(FragmentVaultLayout.WIDTH - 1, 120, 1, 1));
        for (int x = 940; x <= FragmentVaultLayout.WIDTH - 40; x += 10)
            assertFalse(collision.collides(x, 520, 40, 40));
    }
}
