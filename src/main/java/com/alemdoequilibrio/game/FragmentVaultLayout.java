package com.alemdoequilibrio.game;

/** Geometria compartilhada da pequena sala final. As duas portas preservam o contrato do fluxo. */
final class FragmentVaultLayout {
    // Uma única tela lógica: sem deslocamento da câmera.
    static final int WIDTH = 1280, HEIGHT = 720, TILE = 40;
    static final int CENTER_X = WIDTH / 2, CENTER_Y = HEIGHT / 2, RADIUS = 300;
    static final int GATE_TOP = 280, GATE_HEIGHT = 160;
    static final int EXIT_TOP = GATE_TOP, EXIT_HEIGHT = GATE_HEIGHT, EXIT_X = WIDTH - 40;
    static final int EXIT_RETURN_X = WIDTH - 100, EXIT_RETURN_Y = CENTER_Y - TILE / 2;
    static final int SPAWN_X = 60, SPAWN_Y = CENTER_Y - TILE / 2;
    static final int ALTAR_X = CENTER_X, ALTAR_FOOT = CENTER_Y + 40;
    static final FragmentChamberLayout.Fixture ALTAR = new FragmentChamberLayout.Fixture(
            FragmentChamberLayout.Kind.ALTAR, ALTAR_X, ALTAR_FOOT, 120, 64);

    static boolean wall(int col, int row) {
        if (col < 0 || col >= WIDTH / TILE || row < 0 || row >= HEIGHT / TILE) return true;
        double x = (col + .5) * TILE, y = (row + .5) * TILE;
        if (y >= GATE_TOP && y < GATE_TOP + GATE_HEIGHT) return false;
        return Math.hypot(x - CENTER_X, y - CENTER_Y) > RADIUS;
    }

    static boolean inlay(int col, int row) {
        double x = (col + .5) * TILE, y = (row + .5) * TILE;
        double radius = Math.hypot(x - CENTER_X, y - CENTER_Y);
        return (radius > 220 && radius < 260)
                || (Math.abs(y - CENTER_Y) < 20 && Math.abs(x - CENTER_X) > 165);
    }

    private FragmentVaultLayout() {}
}
