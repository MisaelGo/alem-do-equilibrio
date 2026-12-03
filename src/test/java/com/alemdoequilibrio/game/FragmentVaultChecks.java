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
        assertEquals("GUARDIAN_DEFEATED", ExplorationController.progressionExitBlocker(ExplorationZone.FRAGMENT_CHAMBER, progress, hero));
        assertTrue(progress.markGuardianAftermathSeen());
        assertNull(ExplorationController.progressionExitBlocker(
                ExplorationZone.FRAGMENT_CHAMBER, progress, hero));
        assertFalse(progress.hasFragmentObtained());
    }

    @Test void vaultIsCircularAndBothOpeningsAreAccessible() {
        var bounds = FragmentVaultLayout.ALTAR.base();
        var altar = new SceneryInteractable("o Fragmento", "CHAMBER_FRAGMENT",
                bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        var collision = new CollisionManager();
        collision.loadZone(ExplorationZone.FRAGMENT_VAULT, List.of(altar));
        int w = FragmentVaultLayout.WIDTH, h = FragmentVaultLayout.HEIGHT;
        int y = FragmentVaultLayout.SPAWN_Y, x = FragmentVaultLayout.SPAWN_X;
        assertEquals(1280, w);
        assertEquals(720, h);
        assertFalse(collision.collides(x, y, 40, 40));
        assertFalse(collision.collides(0, y, 40, 40));
        assertFalse(collision.collides(w - 40, y, 40, 40));
        assertFalse(collision.collides(FragmentVaultLayout.EXIT_RETURN_X,
                FragmentVaultLayout.EXIT_RETURN_Y, 40, 40));
        assertTrue(collision.collides(0, 120, 1, 1));
        assertTrue(collision.collides(w - 1, 120, 1, 1));
        assertTrue(collision.collides(120, 120, 40, 40));
        assertFalse(collision.collides(FragmentVaultLayout.CENTER_X - 20, 120, 40, 40));
        // Acesso pelo sul do altar e contorno até a saída sem tocar em objetos sólidos.
        int south = FragmentVaultLayout.ALTAR_FOOT;
        for (int xx = x; xx <= 440; xx += 10)
            assertFalse(collision.collides(xx, y, 40, 40));
        for (int yy = y; yy <= south; yy += 10)
            assertFalse(collision.collides(440, yy, 40, 40));
        for (int xx = 440; xx <= 800; xx += 10)
            assertFalse(collision.collides(xx, south, 40, 40));
        assertTrue(collision.collides(FragmentVaultLayout.ALTAR_X - 20, y, 40, 40));
        for (int yy = y; yy <= south; yy += 10)
            assertFalse(collision.collides(800, yy, 40, 40));
        for (int xx = 800; xx <= w - 40; xx += 10)
            assertFalse(collision.collides(xx, y, 40, 40));
    }
}
