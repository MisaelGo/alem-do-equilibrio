package com.alemdoequilibrio.game;

import java.util.List;
import javafx.geometry.Rectangle2D;

/** Coordenadas de mundo. NPCs e objetos usam o canto superior esquerdo; selos usam o centro. */
public final class EquipotentialRuinsLayout {
    public static final int SIZE = 1800, TILE = 40, CENTER_X = 900, CENTER_Y = 820;
    public static final int INNER_RADIUS = 140, FIRST_RADIUS = 260, SECOND_RADIUS = 400;
    public static final int SPAWN_X = 60, SPAWN_Y = 1540, RETURN_X = 1700, RETURN_Y = 280;
    static final int WEST_Y = 1460, EAST_Y = 200, GATE_HEIGHT = 200;
    static final int SERA_X = 350, SERA_Y = 1340, ION_X = 1420, ION_Y = 480;
    static final int CONDUCTOR_X = 1460, CONDUCTOR_Y = 1090, DIPOLE_X = 300, DIPOLE_Y = 700;
    public static final String MONOLITH_INTERACTION = "RUINS_MONOLITH_INTERACTION";

    record Seal(String id, int y, int pair, boolean start) {}
    static final List<Seal> SEALS = List.of(
            new Seal("RUINS_SEAL_1_START", CENTER_Y + FIRST_RADIUS, 1, true),
            new Seal("RUINS_SEAL_1_END", CENTER_Y - FIRST_RADIUS, 1, false),
            new Seal("RUINS_SEAL_2_START", CENTER_Y + SECOND_RADIUS, 2, true),
            new Seal("RUINS_SEAL_2_END", CENTER_Y - SECOND_RADIUS, 2, false));

    enum Kind { PILLAR, BROKEN, DEBRIS, CRYSTAL, CORE, MONOLITH }
    record Relic(Kind kind, int x, int y, int w, int h) {
        Rectangle2D base() {
            int depth = Math.min(26, h / 2);
            return new Rectangle2D(x + 4, y + h - depth, w - 8, depth);
        }
    }
    static final Relic MONOLITH = new Relic(Kind.MONOLITH, 1550, 160, 70, 104);
    static final List<Relic> RELICS = List.of(
            MONOLITH, new Relic(Kind.CORE, 862, 723, 76, 108),
            new Relic(Kind.BROKEN, 824, 752, 29, 26), new Relic(Kind.BROKEN, 945, 752, 29, 26),
            new Relic(Kind.BROKEN, 824, 853, 29, 26), new Relic(Kind.BROKEN, 945, 853, 29, 26),
            new Relic(Kind.PILLAR, 210, 1310, 52, 98), new Relic(Kind.BROKEN, 218, 1595, 54, 44),
            new Relic(Kind.PILLAR, 445, 1280, 52, 98), new Relic(Kind.BROKEN, 455, 1520, 54, 42),
            new Relic(Kind.PILLAR, 200, 490, 56, 110), new Relic(Kind.DEBRIS, 295, 530, 62, 30),
            new Relic(Kind.CRYSTAL, 325, 859, 44, 69), new Relic(Kind.BROKEN, 205, 956, 50, 42),
            new Relic(Kind.BROKEN, 475, 255, 50, 48), new Relic(Kind.CRYSTAL, 553, 214, 40, 62),
            new Relic(Kind.PILLAR, 1305, 205, 52, 98), new Relic(Kind.PILLAR, 1630, 380, 52, 98),
            new Relic(Kind.CRYSTAL, 1502, 780, 48, 78), new Relic(Kind.BROKEN, 1535, 997, 54, 42),
            new Relic(Kind.DEBRIS, 1405, 1245, 67, 32), new Relic(Kind.PILLAR, 1540, 1272, 54, 100),
            new Relic(Kind.BROKEN, 1085, 1494, 54, 44), new Relic(Kind.DEBRIS, 1147, 1535, 55, 28));

    // Portais, alas laterais e divisórias interrompidas. Há passagem por ambos os lados do altar.
    static boolean wall(int c, int r) {
        if (r == 0 || r == 44) return true;
        if (c == 0) return r < 36 || r > 41;
        if (c == 44) return r < 5 || r > 9;
        return (r == 10 && c >= 3 && c <= 9) || (c == 3 && r >= 11 && r <= 14)
                || (r == 26 && c >= 3 && c <= 8) || (r == 34 && c >= 35 && c <= 41)
                || (c == 41 && r >= 29 && r <= 33) || (r == 3 && c >= 32 && c <= 40)
                || (r == 40 && c >= 17 && c <= 23);
    }
    // Meio tile em cada batente completa a abertura oeste de exatamente 200 px.
    static final List<Rectangle2D> WEST_JAMBS = List.of(
            new Rectangle2D(0, WEST_Y - 20, TILE, 20),
            new Rectangle2D(0, WEST_Y + GATE_HEIGHT, TILE, 20));

    // Rotunda octogonal e galerias pavimentadas que ligam as portas ao altar e às alas.
    static boolean sanctuaryFloor(int col, int row) {
        int dx = Math.abs(col - 22), dy = Math.abs(row - 20);
        return Math.max(dx, dy) <= 11 && dx + dy <= 16;
    }

    static boolean galleryFloor(int col, int row) {
        boolean westHall = col >= 2 && col <= 9 && row >= 11 && row <= 25;
        boolean eastHall = col >= 35 && col <= 40 && row >= 19 && row <= 33;
        boolean entry = col <= 14 && Math.abs(row - (39 - Math.max(0, col - 5))) <= 2;
        boolean exit = col >= 29 && Math.abs(row - (7 + Math.max(0, 39 - col))) <= 2;
        boolean transept = Math.abs(row - 20) <= 1 && col > 7 && col < 37;
        return westHall || eastHall || entry || exit || transept;
    }

    static boolean rune(int c, int r) {
        return (r == 38 && c % 3 == 1 && c < 16)
                || (c == 22 && (r >= 32 && r <= 37 || r >= 4 && r <= 8))
                || (r == 7 && c > 30 && c % 3 == 1)
                || ((r == 12 || r == 30) && (c == 12 || c == 32))
                || ((c == 5 || c == 38) && r % 5 == 2);
    }
    private EquipotentialRuinsLayout() {}
}
