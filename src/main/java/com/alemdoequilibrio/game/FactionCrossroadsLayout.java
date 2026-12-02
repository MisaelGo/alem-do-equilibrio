package com.alemdoequilibrio.game;

/** Coordenadas compartilhadas do caminho, facções e aldeias da Encruzilhada. */
final class FactionCrossroadsLayout {
    static final int TILE_SIZE = 40;
    static final int PATH_WIDTH_TILES = InsulatorTrailLayout.EAST_GATE_LAST_ROW
            - InsulatorTrailLayout.EAST_GATE_FIRST_ROW + 1;
    static final int GATE_LAST_ROW = 42;
    static final int GATE_FIRST_ROW = GATE_LAST_ROW - PATH_WIDTH_TILES + 1;
    static final int CENTRAL_FIRST_COL = 38;
    static final int CENTRAL_LAST_COL = CENTRAL_FIRST_COL + PATH_WIDTH_TILES - 1;
    static final int CENTRAL_FIRST_ROW = 3;
    static final int SOLDIER_SIZE = 50;
    static final int SOLDIER_SPACING = 60;
    static final int SOLDIER_LINE_LENGTH = (GATE_FIRST_ROW - CENTRAL_FIRST_ROW) * TILE_SIZE;
    static final int SOLDIER_COUNT = SOLDIER_LINE_LENGTH / SOLDIER_SPACING;
    static final int SOLDIER_LINE_OFFSET = (SOLDIER_LINE_LENGTH
            - ((SOLDIER_COUNT - 1) * SOLDIER_SPACING + SOLDIER_SIZE)) / 2;
    static final int PROTON_SOLDIER_X = CENTRAL_FIRST_COL * TILE_SIZE
            - SOLDIER_SIZE - 4;
    static final int ELECTRON_SOLDIER_X = (CENTRAL_LAST_COL + 1) * TILE_SIZE + 4;
    static final int GATE_Y = GATE_FIRST_ROW * TILE_SIZE;
    static final int GATE_HEIGHT = (GATE_LAST_ROW - GATE_FIRST_ROW + 1) * TILE_SIZE;

    // Seis casas ao redor do quartel: alturas e colunas desencontradas,
    // com corredores de circulação entre as construções.
    private static final int[][] HOUSE_POSITIONS = {
            {200, 440}, {600, 190}, {1110, 310},
            {230, 950}, {630, 1200}, {1110, 1020}
    };
    static final int HOUSE_COUNT = HOUSE_POSITIONS.length;
    static final int HOUSE_SIZE = 240;
    static final int BARRACKS_X = 560;
    static final int BARRACKS_Y = 620;
    static final int BARRACKS_WIDTH = 360;
    static final int BARRACKS_HEIGHT = 266;

    static final int MARA_X = 1340;
    static final int ELIA_X = 1820;
    static final int NPC_Y = 1500;
    static final int ION_X = 2860;
    static final int ION_Y = 1570;
    static final int MACHINE_X = 2700;
    static final int MACHINE_Y = 190;
    static final int MACHINE_WIDTH = 160;
    static final int MACHINE_HEIGHT = 184;
    static final int ENTRY_ENEMY_X = 440;
    static final int CENTRAL_ENEMY_X = 1580;
    static final int CENTRAL_ENEMY_Y = 740;
    static final int EXIT_ENEMY_X = 2620;
    static final int MAIN_ENEMY_Y = GATE_Y + (GATE_HEIGHT - TILE_SIZE) / 2;
    static final int HERO_SPAWN_Y = MAIN_ENEMY_Y;

    private FactionCrossroadsLayout() {}

    static int houseX(int index) {
        return HOUSE_POSITIONS[index][0];
    }

    static int houseY(int index) {
        return HOUSE_POSITIONS[index][1];
    }

    static int soldierY(int index) {
        return CENTRAL_FIRST_ROW * TILE_SIZE + SOLDIER_LINE_OFFSET
                + index * SOLDIER_SPACING;
    }

    static boolean isWallTile(int col, int row, int columns, int rows) {
        if (row <= 2 || row >= rows - 2) {
            return true;
        }
        return (col <= 1 || col >= columns - 2)
                && (row < GATE_FIRST_ROW || row > GATE_LAST_ROW);
    }

    static boolean isPathTile(int col, int row) {
        return (row >= GATE_FIRST_ROW && row <= GATE_LAST_ROW)
                || (col >= CENTRAL_FIRST_COL && col <= CENTRAL_LAST_COL
                    && row >= CENTRAL_FIRST_ROW && row < GATE_FIRST_ROW);
    }
}
