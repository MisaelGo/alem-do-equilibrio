package com.alemdoequilibrio.game;

/** Terracos em tiles de 40 px. As duas bocas da trilha ficam na altura do Vale. */
final class FieldPlateauLayout {
    static final int TILE_SIZE = 40;
    static final int GATE_Y = 37 * TILE_SIZE;
    static final int GATE_HEIGHT = 5 * TILE_SIZE;

    private FieldPlateauLayout() {}

    private static int ridgeRow(int col) {
        if (col < 23) return 39;
        if (col < 32) return 39 - (col - 23);
        if (col < 44) return 30;
        if (col < 48) return 30 - (col - 44);
        if (col < 62) return 27;
        return Math.min(39, 27 + col - 62);
    }

    static boolean isPathTile(int col, int row) {
        return Math.abs(row - ridgeRow(col)) <= 2;
    }

    static boolean isWallTile(int col, int row, int columns, int rows) {
        if (col <= 1 || col >= columns - 2) {
            return row < 37 || row > 41;
        }
        // Clearings widen around the actors and the three field installations.
        int shoulder = (col >= 6 && col <= 22 || col >= 32 && col <= 43
                || col >= 48 && col <= 61 || col >= 70 && col <= 76) ? 5 : 3;
        return row >= rows - 1 || Math.abs(row - ridgeRow(col)) > shoulder;
    }
}
