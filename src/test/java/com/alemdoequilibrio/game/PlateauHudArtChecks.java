package com.alemdoequilibrio.game;

import java.util.ArrayList;
import javax.imageio.ImageIO;
import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlateauHudArtChecks {
    @Test void bothPngResourcesAreReadableAndSeraHasHerOwnPortrait() throws Exception {
        try (var stream = getClass().getResourceAsStream(PlateauHud.ART)) {
            assertNotNull(stream);
            var art = ImageIO.read(stream);
            assertNotNull(art);
            assertEquals(1671, art.getWidth());
            assertEquals(941, art.getHeight());
            assertTrue(art.getColorModel().hasAlpha());
            assertEquals(PlateauHud.HEIGHT, PlateauHud.WIDTH * art.getHeight() / art.getWidth(), .001);
        }
        String path = DialogueController.getPortraitPath("Sera");
        assertEquals("/images/sera_dialogue.png", path);
        try (var stream = getClass().getResourceAsStream(path)) {
            assertNotNull(stream);
            var portrait = ImageIO.read(stream);
            assertNotNull(portrait);
            assertTrue(portrait.getColorModel().hasAlpha());
        }
        assertNotEquals(DialogueController.getPortraitPath("Vetor"), path);
    }

    @Test void ruinsHudUsesOriginalTransparentArtworkAndAspectRatio() throws Exception {
        try (var stream = getClass().getResourceAsStream(ExplorationController.RUINS_HUD_ART)) {
            assertNotNull(stream);
            var art = ImageIO.read(stream);
            assertNotNull(art);
            assertEquals(2048, art.getWidth());
            assertEquals(552, art.getHeight());
            assertTrue(art.getColorModel().hasAlpha());
            assertEquals(87.8671875,
                    ExplorationController.RUINS_HUD_WIDTH * art.getHeight() / art.getWidth(), .001);
        }
    }

    @Test void overlayRegionsFitArtworkWithoutIntersecting() {
        var panel = new Rectangle2D(0, 0, PlateauHud.WIDTH, PlateauHud.HEIGHT);
        var boxes = new ArrayList<Rectangle2D>();
        for (int i = 0; i < 3; i++) {
            boxes.add(PlateauHud.sectorBounds(i));
            boxes.add(PlateauHud.chargeBounds(i));
            assertEquals(PlateauHud.chargeBounds(0).getWidth(), PlateauHud.chargeBounds(i).getWidth(), .001);
            assertEquals(PlateauHud.chargeBounds(0).getHeight(), PlateauHud.chargeBounds(i).getHeight(), .001);
        }
        boxes.add(PlateauHud.goalBounds());
        boxes.add(PlateauHud.vectorBounds());
        for (int i = 0; i < boxes.size(); i++) {
            assertTrue(panel.contains(boxes.get(i)));
            for (int j = i + 1; j < boxes.size(); j++) assertFalse(boxes.get(i).intersects(boxes.get(j)));
        }
    }
}
