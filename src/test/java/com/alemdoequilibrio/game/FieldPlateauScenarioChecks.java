package com.alemdoequilibrio.game;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FieldPlateauScenarioChecks {
    @Test
    void paintedCliffsMatchCollisionsAndRoadStaysConnected() {
        CollisionManager collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.FIELD_PLATEAU, List.of());
        int tile = FieldPlateauLayout.TILE_SIZE;
        int columns = (int) ZoneManager.WORLD_WIDTH / tile;
        int rows = (int) ZoneManager.WORLD_HEIGHT / tile;
        int previousMiddle = 39;
        for (int col = 0; col < columns; col++) {
            int first = rows, last = -1;
            for (int row = 0; row < rows; row++) {
                boolean wall = FieldPlateauLayout.isWallTile(col, row, columns, rows);
                var footprint = new javafx.geometry.Rectangle2D(col * tile + 1, row * tile + 1, 38, 38);
                boolean base = PlanaltoSectors.ALL.stream().flatMap(s -> FieldPlateauLayout.pylons(s).stream())
                        .anyMatch(pylon -> pylon.base().intersects(footprint));
                assertEquals(wall || base, collisions.collides(footprint.getMinX(), footprint.getMinY(), 38, 38));
                if (FieldPlateauLayout.isPathTile(col, row)) {
                    assertFalse(wall);
                    first = Math.min(first, row);
                    last = row;
                }
            }
            assertTrue(last - first >= 4);
            int middle = (first + last) / 2;
            // A full hero fits across each seam, including a change in elevation.
            assertFalse(collisions.collides(col * tile - tile / 2, previousMiddle * tile, tile, tile));
            assertTrue(Math.abs(middle - previousMiddle) <= 1);
            previousMiddle = middle;
        }
        assertFalse(collisions.collides(60, 1560, tile, tile));
        assertFalse(collisions.collides(2940, 1560, tile, tile));
    }
}
