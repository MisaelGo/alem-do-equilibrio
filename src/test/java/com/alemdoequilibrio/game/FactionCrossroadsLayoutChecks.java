package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class FactionCrossroadsLayoutChecks {
    private static final int COLUMNS = 80;
    private static final int ROWS = 45;

    @Test
    void bothGatesMatchTheRoadWithoutGapsOrInvisibleWalls() {
        for (int row = 0; row < ROWS; row++) {
            boolean gate = row >= FactionCrossroadsLayout.GATE_FIRST_ROW
                    && row <= FactionCrossroadsLayout.GATE_LAST_ROW;
            for (int col : new int[]{0, 1, 78, 79}) {
                assertEquals(gate,
                        !FactionCrossroadsLayout.isWallTile(col, row, COLUMNS, ROWS));
                if (gate) {
                    assertTrue(FactionCrossroadsLayout.isPathTile(col, row));
                }
            }
        }
        assertEquals(360, FactionCrossroadsLayout.GATE_HEIGHT);
    }

    @Test
    void charactersAndDevicesAreOutsideTheRoadOnTheirRespectiveSides() {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        int row = FactionCrossroadsLayout.NPC_Y / tile;
        int maraCol = FactionCrossroadsLayout.MARA_X / tile;
        int eliaCol = FactionCrossroadsLayout.ELIA_X / tile;
        assertTrue(maraCol < FactionCrossroadsLayout.CENTRAL_FIRST_COL);
        assertTrue(eliaCol > FactionCrossroadsLayout.CENTRAL_LAST_COL);
        assertFalse(FactionCrossroadsLayout.isPathTile(maraCol, row));
        assertFalse(FactionCrossroadsLayout.isPathTile(eliaCol, row));
        for (int i = 0; i < ChargeBalancePuzzle.DEVICE_COUNT; i++) {
            int x = FactionCrossroadsLayout.DEVICES_X
                    + i * FactionCrossroadsLayout.DEVICE_SPACING;
            assertTrue(x + 52 < FactionCrossroadsLayout.MARA_X);
            assertFalse(FactionCrossroadsLayout.isPathTile(
                    x / tile, FactionCrossroadsLayout.DEVICES_Y / tile));
        }
    }

    @Test
    void threeEnemyPositionsAndBothHeroSpawnsAreOnTheRoad() {
        assertOnRoad(FactionCrossroadsLayout.ENTRY_ENEMY_X,
                FactionCrossroadsLayout.MAIN_ENEMY_Y);
        assertOnRoad(FactionCrossroadsLayout.CENTRAL_ENEMY_X,
                FactionCrossroadsLayout.CENTRAL_ENEMY_Y);
        assertOnRoad(FactionCrossroadsLayout.EXIT_ENEMY_X,
                FactionCrossroadsLayout.MAIN_ENEMY_Y);
        assertOnRoad(60, 1560);
        assertOnRoad(2940, 1560);
    }

    private static void assertOnRoad(int x, int y) {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        assertTrue(FactionCrossroadsLayout.isPathTile(x / tile, y / tile));
        assertFalse(FactionCrossroadsLayout.isWallTile(x / tile, y / tile, COLUMNS, ROWS));
    }
}
