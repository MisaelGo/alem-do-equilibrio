package com.alemdoequilibrio.game;

import java.util.List;
import javafx.geometry.Rectangle2D;

/** Coordenadas de mundo. NPCs e objetos usam o canto superior esquerdo; selos usam o centro. */
public final class EquipotentialRuinsLayout {
    public static final int SIZE = 1800, TILE = 40, CENTER_X = 900, CENTER_Y = 820;
    public static final int INNER_RADIUS = 140, FIRST_RADIUS = 260, SECOND_RADIUS = 400;
    public static final int SPAWN_X = 60, SPAWN_Y = 1540, RETURN_X = 1700, RETURN_Y = 280;
    static final int WEST_Y = 1460, EAST_Y = 200, GATE_HEIGHT = 200;
    static final int SERA_X = 350, SERA_Y = 1340, ION_X = 1460, ION_Y = 400;
    static final int CONDUCTOR_X = 1460, CONDUCTOR_Y = 1090, DIPOLE_X = 300, DIPOLE_Y = 700;
    static final int PRACTICE_CONDUCTOR_ID = 603, PRACTICE_CONDUCTOR_X = 1690, PRACTICE_CONDUCTOR_Y = 280;
    public static final String MONOLITH_INTERACTION = "RUINS_MONOLITH_INTERACTION";
    public static final String CENTRAL_OBELISK_INTERACTION = "RUINS_CENTRAL_OBELISK";

    record Seal(String id, int y, int pair, boolean start) {}
    static final List<Seal> SEALS = List.of(
            new Seal("RUINS_SEAL_1_START", CENTER_Y + FIRST_RADIUS, 1, true),
            new Seal("RUINS_SEAL_1_END", CENTER_Y - FIRST_RADIUS, 1, false),
            new Seal("RUINS_SEAL_2_START", CENTER_Y + SECOND_RADIUS, 2, true),
            new Seal("RUINS_SEAL_2_END", CENTER_Y - SECOND_RADIUS, 2, false));

    enum Kind { PILLAR, BROKEN, DEBRIS, CORE, MONOLITH }
    record Relic(Kind kind, double x, double y, double w, double h) {
        double foot() { return y + h; }
        boolean elevated() { return kind == Kind.PILLAR || kind == Kind.CORE; }
        Rectangle2D base() {
            if (kind == Kind.MONOLITH) return new Rectangle2D(x, y, w, h);
            if (!elevated()) return new Rectangle2D(x + 1, y, w - 2, h);
            double depth = Math.min(26, h * .21);
            return new Rectangle2D(x + 2, foot() - depth, w - 4, depth);
        }
        List<Rectangle2D> collisionAreas() {
            if (kind != Kind.MONOLITH) return List.of(base());
            // O monólito tem corpo estreito e pedestal largo. As três faixas
            // cobrem toda a estrutura visível sem preencher os cantos transparentes.
            return List.of(new Rectangle2D(x + w * .14, y, w * .72, h * .60),
                    new Rectangle2D(x + w * .07, y + h * .60, w * .86, h * .21),
                    new Rectangle2D(x, y + h * .81, w, h * .19));
        }
    }
    private static Relic atFoot(Kind kind, double x, double foot, double width, double ratio) {
        double height = width * ratio;
        return new Relic(kind, x, foot - height, width, height);
    }
    private static Relic pillar(double x, double foot, double width) {
        return atFoot(Kind.PILLAR, x, foot, width, 831.0 / 384);
    }
    private static Relic broken(double x, double foot, double width) {
        return atFoot(Kind.BROKEN, x, foot, width, 831.0 * .37 / 384);
    }
    private static Relic debris(double x, double foot, double width) {
        return atFoot(Kind.DEBRIS, x, foot, width, 831.0 * .18 / (384 * .78));
    }
    static final Relic MONOLITH = atFoot(Kind.MONOLITH, 1521, 352, 128, 153.0 / 105);
    static final Relic CORE = atFoot(Kind.CORE, CENTER_X - 38, CENTER_Y + 13, 76, 821.0 / 387);
    static final List<Relic> RELICS = List.of(
            MONOLITH, CORE,
            broken(824, 778, 29), broken(945, 778, 29),
            broken(824, 879, 29), broken(945, 879, 29),
            pillar(210, 1408, 52), broken(218, 1639, 54),
            pillar(445, 1378, 52), broken(455, 1562, 54),
            pillar(200, 600, 56), debris(295, 560, 62),
            broken(205, 998, 50), broken(475, 303, 50),
            pillar(1305, 303, 52), pillar(1630, 478, 52),
            broken(1535, 1039, 54), debris(1405, 1277, 67),
            // Base antes sobre a parede da ala leste; sobe para a galeria pavimentada.
            pillar(1540, 1332, 54),
            broken(1085, 1538, 54), debris(1147, 1563, 55));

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
