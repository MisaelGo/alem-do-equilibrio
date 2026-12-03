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
        var bases = java.util.stream.Stream.concat(
                PlanaltoSectors.ALL.stream().flatMap(s -> FieldPlateauLayout.pylons(s).stream())
                        .map(FieldPlateauLayout.Pylon::base),
                FieldPlateauLayout.DECORATIONS.stream().map(FieldPlateauLayout.Decoration::base)).toList();
        int previousMiddle = 39;
        for (int col = 0; col < columns; col++) {
            int first = rows, last = -1;
            for (int row = 0; row < rows; row++) {
                boolean wall = FieldPlateauLayout.isWallTile(col, row, columns, rows);
                var footprint = new javafx.geometry.Rectangle2D(col * tile + 1, row * tile + 1, 38, 38);
                boolean base = bases.stream().anyMatch(rect -> rect.intersects(footprint));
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

    @Test
    void fieldsCanBeCrossedAndSafeCentersAreOnOpenGround() {
        CollisionManager collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.FIELD_PLATEAU, List.of());
        for (var sector : PlanaltoSectors.ALL) {
            var start = sector.entry().center();
            var finish = sector.arrival().center();
            var safe = sector.safeCenter();
            assertFalse(sector.active().contains(safe.x(), safe.y()));
            assertFalse(collisions.collides(safe.x() - 20, safe.y() - 20, 40, 40));
            for (double x = start.x(); x <= finish.x(); x += 1) {
                assertFalse(collisions.collides(x - 20, start.y() - 20, 40, 40));
            }
            double x = sector.active().center().x();
            for (int y = 20; y < ZoneManager.WORLD_HEIGHT - 20; y++) {
                if (!collisions.collides(x - 20, y - 20, 40, 40)) {
                    assertTrue(sector.active().contains(x, y));
                }
            }
        }
    }
}
