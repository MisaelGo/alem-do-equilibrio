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
        assertEquals(160, FactionCrossroadsLayout.GATE_HEIGHT);
        assertEquals(InsulatorTrailLayout.EAST_GATE_LAST_ROW
                - InsulatorTrailLayout.EAST_GATE_FIRST_ROW + 1,
                FactionCrossroadsLayout.PATH_WIDTH_TILES);
        assertEquals(FactionCrossroadsLayout.PATH_WIDTH_TILES,
                FactionCrossroadsLayout.CENTRAL_LAST_COL
                    - FactionCrossroadsLayout.CENTRAL_FIRST_COL + 1);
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
            assertTrue(x > (FactionCrossroadsLayout.CENTRAL_LAST_COL + 1) * tile);
            assertTrue(FactionCrossroadsLayout.DEVICES_Y < FactionCrossroadsLayout.NPC_Y);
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
        assertOnRoad(60, FactionCrossroadsLayout.HERO_SPAWN_Y);
        assertOnRoad(2940, FactionCrossroadsLayout.HERO_SPAWN_Y);
        assertOnRoad(FactionCrossroadsLayout.ION_X, FactionCrossroadsLayout.ION_Y);
    }

    @Test
    void soldierRowsCoverBothSidesWithoutInvadingTheRoad() {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        int size = FactionCrossroadsLayout.SOLDIER_SIZE;
        assertEquals(50, size);
        assertEquals(24, FactionCrossroadsLayout.SOLDIER_COUNT);
        assertTrue(FactionCrossroadsLayout.SOLDIER_SPACING > size);
        assertEquals((FactionCrossroadsLayout.GATE_FIRST_ROW
                - FactionCrossroadsLayout.CENTRAL_FIRST_ROW) * tile
                / FactionCrossroadsLayout.SOLDIER_SPACING,
                FactionCrossroadsLayout.SOLDIER_COUNT);
        assertTrue(FactionCrossroadsLayout.PROTON_SOLDIER_X + size
                <= FactionCrossroadsLayout.CENTRAL_FIRST_COL * tile);
        assertTrue(FactionCrossroadsLayout.ELECTRON_SOLDIER_X
                >= (FactionCrossroadsLayout.CENTRAL_LAST_COL + 1) * tile);
        for (int i = 0; i < FactionCrossroadsLayout.SOLDIER_COUNT; i++) {
            int y = FactionCrossroadsLayout.soldierY(i);
            assertTrue(y >= FactionCrossroadsLayout.CENTRAL_FIRST_ROW * tile);
            if (i > 0) {
                assertEquals(FactionCrossroadsLayout.SOLDIER_SPACING,
                        y - FactionCrossroadsLayout.soldierY(i - 1));
                assertTrue(y >= FactionCrossroadsLayout.soldierY(i - 1) + size);
            }
            assertTrue(y + size <= FactionCrossroadsLayout.GATE_Y);
            assertFalse(FactionCrossroadsLayout.isPathTile(
                    FactionCrossroadsLayout.PROTON_SOLDIER_X / tile, y / tile));
            assertFalse(FactionCrossroadsLayout.isPathTile(
                    FactionCrossroadsLayout.ELECTRON_SOLDIER_X / tile, y / tile));
        }
    }

    @Test
    void factionLeadersHaveClearSpaceFromSoldiers() {
        assertTrue(FactionCrossroadsLayout.PROTON_SOLDIER_X
                - (FactionCrossroadsLayout.MARA_X + 40) >= 80);
        assertTrue(FactionCrossroadsLayout.ELIA_X
                - (FactionCrossroadsLayout.ELECTRON_SOLDIER_X
                + FactionCrossroadsLayout.SOLDIER_SIZE) >= 80);
    }

    private static void assertOnRoad(int x, int y) {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        assertTrue(FactionCrossroadsLayout.isPathTile(x / tile, y / tile));
        assertFalse(FactionCrossroadsLayout.isWallTile(x / tile, y / tile, COLUMNS, ROWS));
    }
}
