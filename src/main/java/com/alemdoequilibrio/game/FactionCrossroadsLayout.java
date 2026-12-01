package com.alemdoequilibrio.game;

/** Coordenadas compartilhadas da Encruzilhada; as aldeias serão adicionadas depois. */
final class FactionCrossroadsLayout {
    static final int TILE_SIZE = 40;
    static final int GATE_FIRST_ROW = 34;
    static final int GATE_LAST_ROW = 42;
    static final int CENTRAL_FIRST_COL = 34;
    static final int CENTRAL_LAST_COL = 43;
    static final int GATE_Y = GATE_FIRST_ROW * TILE_SIZE;
    static final int GATE_HEIGHT = (GATE_LAST_ROW - GATE_FIRST_ROW + 1) * TILE_SIZE;

    static final int MARA_X = 1200;
    static final int ELIA_X = 1840;
    static final int NPC_Y = 1290;
    static final int DEVICES_X = 460;
    static final int DEVICES_Y = 1240;
    static final int DEVICE_SPACING = 75;
    static final int ENTRY_ENEMY_X = 440;
    static final int CENTRAL_ENEMY_X = 1580;
    static final int CENTRAL_ENEMY_Y = 740;
    static final int EXIT_ENEMY_X = 2620;
    static final int MAIN_ENEMY_Y = 1520;

    private FactionCrossroadsLayout() {}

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
                    && row >= 3 && row < GATE_FIRST_ROW);
    }
}
