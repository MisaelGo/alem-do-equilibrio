package com.alemdoequilibrio.game;

import java.util.List;
import javafx.geometry.Rectangle2D;

/** Geometria compartilhada pelos tiles, objetos, spawn e colisões da última região. */
final class FragmentChamberLayout {
    static final int SIZE = 1800, TILE = 40, COUNT = SIZE / TILE;
    static final int GATE_TOP = 1480, GATE_HEIGHT = 200;
    static final int EAST_GATE_TOP = 740, EAST_GATE_HEIGHT = 160;
    static final int EAST_RETURN_X = 1660, EAST_RETURN_Y = 800;
    static final int GUARDIAN_X = 900, GUARDIAN_Y = 820;
    static final int CENTER_X = 900, CENTER_Y = 840, RADIUS = 590;
    static final String FRAGMENT = "CHAMBER_FRAGMENT";
    static final String MONOLITH = "CHAMBER_MONOLITH_INTERACTION";

    enum Kind { COLUMN, SPLINTER, ALTAR, MONOLITH }

    /** Ponto de ancoragem no centro da base do sprite. */
    record Fixture(Kind kind, int x, int foot, int width, int height) {
        Rectangle2D base() {
            int depth = kind == Kind.ALTAR ? 52 : 22;
            return new Rectangle2D(x - width / 2.0 + 4, foot - depth, width - 8, depth);
        }
    }
    static final Fixture SAVE_STONE = new Fixture(Kind.MONOLITH, 350, 1510, 128, 185);
    static final List<Fixture> FIXTURES = List.of(SAVE_STONE,
            column(135, 1482), column(135, 1680), column(489, 1422), column(610, 1548),
            column(530, 526), column(1270, 526), column(402, 804), column(1398, 804),
            column(478, 1120), column(1322, 1120), column(775, 1334), column(1025, 1334),
            column(758, 413), column(1042, 413),
            splinter(560, 994), splinter(1208, 689), splinter(1190, 1172), splinter(648, 585));

    private static Fixture column(int x, int y) { return new Fixture(Kind.COLUMN, x, y, 58, 114); }
    private static Fixture splinter(int x, int y) { return new Fixture(Kind.SPLINTER, x, y, 46, (int) Math.round(46 * 831.0 / 384)); }

    static boolean wall(int col, int row) {
        int x = col * TILE + TILE / 2, y = row * TILE + TILE / 2;
        if (col == 0) return y < GATE_TOP || y >= GATE_TOP + GATE_HEIGHT;
        if (col == COUNT - 1) return y < EAST_GATE_TOP || y >= EAST_GATE_TOP + EAST_GATE_HEIGHT;
        if (x >= 1200 && y >= EAST_GATE_TOP && y < EAST_GATE_TOP + EAST_GATE_HEIGHT) return false;
        if (Math.hypot(x - CENTER_X, y - CENTER_Y) <= RADIUS) return false;
        // Vestíbulo largo seguido de uma subida diagonal até a boca sudoeste da arena.
        if (x <= 460 && y >= 1400 && y < 1720) return false;
        return x < 380 || x > 820 || Math.abs(y - (1950 - .88 * x)) > 138;
    }

    static boolean inlay(int col, int row) {
        double x = (col + .5) * TILE - CENTER_X, y = (row + .5) * TILE - CENTER_Y;
        double radius = Math.hypot(x, y);
        return radius < 136 || (radius > 455 && radius < 512)
                || (Math.abs(x) < 70 && y < -120 && y > -470);
    }
    private FragmentChamberLayout() {}
}
