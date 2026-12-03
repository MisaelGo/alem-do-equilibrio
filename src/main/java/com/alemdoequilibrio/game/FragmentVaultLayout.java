package com.alemdoequilibrio.game;

/** Sala independente, acessível apenas após vencer o Guardião. */
final class FragmentVaultLayout {
    static final int WIDTH = 1280, HEIGHT = 960, TILE = 40;
    static final int GATE_TOP = 400, GATE_HEIGHT = 160;
    static final int SPAWN_X = 60, SPAWN_Y = 460;
    static final int EXIT_X = 1120, EXIT_Y = 400, EXIT_WIDTH = 80, EXIT_HEIGHT = 160;
    static final int ALTAR_X = 960, ALTAR_FOOT = 520;
    static final FragmentChamberLayout.Fixture ALTAR = new FragmentChamberLayout.Fixture(
            FragmentChamberLayout.Kind.ALTAR, ALTAR_X, ALTAR_FOOT, 160, 72);

    static boolean wall(int col, int row) {
        if (col == 0) return row * TILE < GATE_TOP || row * TILE >= GATE_TOP + GATE_HEIGHT;
        return col < 0 || col >= WIDTH / TILE - 1 || row < 2 || row >= HEIGHT / TILE - 2;
    }

    static boolean inlay(int col, int row) {
        return row >= 11 && row <= 12 && col >= 1 && col <= 25;
    }

    private FragmentVaultLayout() {}
}
