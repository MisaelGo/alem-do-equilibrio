package com.alemdoequilibrio.game;

/**
 * Geometria e coordenadas compartilhadas do Vale de Coulomb.
 *
 * O vale é um desfiladeiro monumental esculpido por forças eletrostáticas,
 * conectando a Encruzilhada das Facções ao Planalto do Campo.
 * Contém o acampamento de medição do sábio Vetor, a histórica Balança de
 * Torção de Coulomb, obeliscos de polaridade (+ e -), as estações de
 * calibração de distância (d, 2d, 3d) e o Monólito Eletrostático de Checkpoint.
 */
final class CoulombValleyLayout {

    static final int TILE_SIZE = 40;

    static final int WEST_GATE_FIRST_ROW = 36;
    static final int WEST_GATE_LAST_ROW = 41;

    static final int EAST_GATE_FIRST_ROW = 36;
    static final int EAST_GATE_LAST_ROW = 41;

    static final double VETOR_X = 480;
    static final double VETOR_Y = 1450;

    static final double TORSION_BALANCE_X = 690;
    static final double TORSION_BALANCE_Y = 1340;
    static final double TORSION_BALANCE_WIDTH = 80;
    static final double TORSION_BALANCE_HEIGHT = 80;
    static final String TORSION_BALANCE_INTERACTION = "COULOMB_TORSION_BALANCE";

    static final double PYLON_POS_X = 1520;
    static final double PYLON_POS_Y = 1220;
    static final double PYLON_POS_WIDTH = 80;
    static final double PYLON_POS_HEIGHT = 120;
    static final String PYLON_POS_INTERACTION = "COULOMB_PYLON_POS";

    static final double PYLON_NEG_X = 1200;
    static final double PYLON_NEG_Y = 1492;
    static final double PYLON_NEG_WIDTH = 80;
    static final double PYLON_NEG_HEIGHT = 120;
    static final String PYLON_NEG_INTERACTION = "COULOMB_PYLON_NEG";

    static final int NOTCH = 4 * TILE_SIZE;
    // A placa de distância fica 30 px abaixo do eixo do trilho.
    static final double MARKER_WIDTH = 44;
    static final double MARKER_HEIGHT = 28;
    static final double MARKER_D_X = PYLON_POS_X + (PYLON_POS_WIDTH - MARKER_WIDTH) / 2;
    static final double MARKER_D_Y = PYLON_POS_Y + PYLON_POS_HEIGHT - 8 + 30;
    static final String MARKER_D_INTERACTION = "COULOMB_MARKER_D";

    static final double MARKER_2D_X = MARKER_D_X - NOTCH;
    static final double MARKER_2D_Y = MARKER_D_Y;
    static final String MARKER_2D_INTERACTION = "COULOMB_MARKER_2D";

    static final double MARKER_3D_X = MARKER_D_X - 2 * NOTCH;
    static final double MARKER_3D_Y = MARKER_D_Y;
    static final String MARKER_3D_INTERACTION = "COULOMB_MARKER_3D";

    static final double MONOLITH_X = 2740;
    static final double MONOLITH_Y = 1210;
    static final double MONOLITH_WIDTH = 128;
    static final double MONOLITH_HEIGHT = 185;
    static final String MONOLITH_INTERACTION = "COULOMB_MONOLITH_INTERACTION";
    static final String MONOLITH_REPEAT_INTERACTION = "COULOMB_MONOLITH_REPEAT";

    static final double MONOLITH_CHECKPOINT_X =
            MONOLITH_X + (MONOLITH_WIDTH - TILE_SIZE) / 2.0;
    static final double MONOLITH_CHECKPOINT_Y =
            MONOLITH_Y + MONOLITH_HEIGHT + 10;

    static final int BENCH_X = 520, BENCH_Y = 1281;
    static final int BENCH_WIDTH = 108, BENCH_HEIGHT = 63;
    static final int RAIL_LEFT = 1000;
    static final int RAIL_RIGHT = 1760;
    static final int BARRIER_COL = 47;
    static final int BARRIER_FIRST_ROW = 35;
    static final int BARRIER_LAST_ROW = 37;
    static final int BARRIER_X = BARRIER_COL * TILE_SIZE;
    static final int BARRIER_Y = BARRIER_FIRST_ROW * TILE_SIZE;
    static final int BARRIER_HEIGHT = (BARRIER_LAST_ROW - BARRIER_FIRST_ROW + 1) * TILE_SIZE;
    static final int BARRIER_WIDTH = 16;
    static final int DIPOLE_X = 2120, DIPOLE_Y = 1400;
    static final int CONDUCTOR_X = 2480, CONDUCTOR_Y = 1500;

    // Última coluna e primeira/última linha livre, de oeste para leste.
    private static final int[][] CANYON = {
        {2, WEST_GATE_FIRST_ROW, WEST_GATE_LAST_ROW}, {6, 34, 41},
        {10, 32, 40}, {17, 30, 40}, {21, 31, 41},
        {24, 32, 41}, {43, 29, 41}, {44, 31, 40}, {45, 33, 39},
        {48, BARRIER_FIRST_ROW, BARRIER_LAST_ROW}, {50, 33, 39},
        {55, 31, 40}, {60, 32, 41}, {65, 33, 40},
        {71, 29, 40}, {74, 33, 41}, {79, EAST_GATE_FIRST_ROW, EAST_GATE_LAST_ROW}
    };

    private CoulombValleyLayout() {
    }

    static boolean isPathTile(int col, int row) {
        int center;
        if (col < 18) {
            center = 39 - col / 6;
        } else if (col < 53) {
            center = 36;
        } else {
            center = Math.min(39, 36 + (col - 53) / 8);
        }
        return Math.abs(row - center) <= 1;
    }

    static boolean isWallTile(int col, int row, int columns, int rows) {
        if (col < 0 || row < 0 || col >= columns || row >= rows) {
            return true;
        }
        for (int[] reach : CANYON) {
            if (col <= reach[0]) {
                return row < reach[1] || row > reach[2];
            }
        }
        return true;
    }
}
