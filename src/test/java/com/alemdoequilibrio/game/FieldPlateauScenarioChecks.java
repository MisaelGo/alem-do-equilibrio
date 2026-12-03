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
    @Test
    void enemiesAndFormerMonolithAreaAreAccessibleFromTheEntrance() {
        CollisionManager collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.FIELD_PLATEAU, List.of());
        int[][] targets = {
                {FieldPlateauLayout.SPARK_X, FieldPlateauLayout.SPARK_Y},
                {FieldPlateauLayout.DIPOLE_X, FieldPlateauLayout.DIPOLE_Y},
                {FieldPlateauLayout.CONDUCTOR_X, FieldPlateauLayout.CONDUCTOR_Y},
                {FieldPlateauLayout.CHARGE_X, FieldPlateauLayout.CHARGE_Y},
                {2700, 1420} // former monolith approach remains accessible
        };
        // Sample the configuration space of a full-sized hero on a 20 px grid.
        int cols = (int) ZoneManager.WORLD_WIDTH / 20;
        int rows = (int) ZoneManager.WORLD_HEIGHT / 20;
        boolean[][] visited = new boolean[cols][rows];
        var queue = new java.util.ArrayDeque<int[]>();
        queue.add(new int[]{3, 78});
        visited[3][78] = true;
        int[][] directions = {{1,0},{-1,0},{0,1},{0,-1}};
        while (!queue.isEmpty()) {
            var point = queue.removeFirst();
            for (var d : directions) {
                int x = point[0] + d[0], y = point[1] + d[1];
                if (x < 0 || y < 0 || x >= cols - 1 || y >= rows - 1 || visited[x][y]) continue;
                if (collisions.collides(x * 20, y * 20, 40, 40)) continue;
                visited[x][y] = true;
                queue.add(new int[]{x,y});
            }
        }
        for (var target : targets) {
            assertFalse(collisions.collides(target[0], target[1], 40, 40),
                    "Blocked target at " + target[0] + "," + target[1]);
            assertTrue(visited[target[0] / 20][target[1] / 20],
                    "Unreachable target at " + target[0] + "," + target[1]);
            for (var sector : PlanaltoSectors.ALL) {
                assertFalse(sector.active().contains(target[0] + 20, target[1] + 20));
            }
        }
        assertTrue(visited[147][78], "Eastern approach must remain reachable");
        for (var decoration : FieldPlateauLayout.DECORATIONS) {
            assertNotNull(getClass().getResource("/images/" + decoration.image()));
        }
    }
    @Test void removedDecorationsLeaveNoInvisibleBases() {
        assertTrue(FieldPlateauLayout.DECORATIONS.stream().allMatch(d -> d.image().equals("tile_field_plateau_rock.png")));
        var collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.FIELD_PLATEAU, List.of());
        for (int[] point : new int[][]{{460,1416},{600,1424},{2720,1410}}) {
            assertFalse(collisions.collides(point[0],point[1],1,1), "Former decoration: " + java.util.Arrays.toString(point));
        }
        for (var sector : PlanaltoSectors.ALL) for (var pylon : FieldPlateauLayout.pylons(sector)) {
            var b = pylon.base();
            assertEquals(44.0, b.getWidth());
            assertEquals(16.0, b.getHeight());
            assertEquals(pylon.footY(), b.getMaxY());
            assertTrue(collisions.collides(b.getMinX(),b.getMinY(),b.getWidth(),b.getHeight()));
        }
    }

    @Test void redObeliskDepthUsesFootAndHorizontalOverlap() {
        assertTrue(ZoneManager.plateauRedObeliskOccludes(980, 1400, 1000, 1492, 100));
        assertFalse(ZoneManager.plateauRedObeliskOccludes(980, 1492, 1000, 1492, 100));
        assertFalse(ZoneManager.plateauRedObeliskOccludes(900, 1400, 1000, 1492, 100));
        assertFalse(ZoneManager.plateauRedObeliskOccludes(980, 1300, 1000, 1492, 100));
    }
}
