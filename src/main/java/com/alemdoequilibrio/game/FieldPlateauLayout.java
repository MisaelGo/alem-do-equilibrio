package com.alemdoequilibrio.game;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Rectangle2D;

/** Terracos em tiles de 40 px. As duas bocas da trilha ficam na altura do Vale. */
final class FieldPlateauLayout {
    static final int TILE_SIZE = 40;
    static final int GATE_Y = 37 * TILE_SIZE;
    static final int GATE_HEIGHT = 5 * TILE_SIZE;

    record Pylon(double x, double footY, boolean positive) {
        Rectangle2D base() {
            return new Rectangle2D(x - 19, footY - 10, 38, 10);
        }
    }

    static List<Pylon> pylons(PlanaltoFieldMechanics.Sector sector) {
        var area = sector.active();
        var pylons = new ArrayList<Pylon>();
        for (var component : sector.fields()) {
            boolean east = component.x() > 0;
            double left = area.x() - 12;
            double right = area.x() + area.width() + 12;
            double north = area.y() - 8;
            double south = area.y() + area.height() + 16;
            pylons.add(new Pylon(east ? left : right, component.y() < 0 ? south : north, true));
            pylons.add(new Pylon(east ? right : left, component.y() > 0 ? south : north, false));
        }
        return pylons;
    }

    private FieldPlateauLayout() {}

    static final int VETOR_X = 520, VETOR_Y = 1480;
    static final int ION_X = 2780, ION_Y = 1490;
    static final int SPARK_X = 680, SPARK_Y = 1640;
    static final int DIPOLE_X = 1280, DIPOLE_Y = 1360;
    static final int CONDUCTOR_X = 1880, CONDUCTOR_Y = 1360;
    static final int CHARGE_X = 2540, CHARGE_Y = 1400;

    static final int BENCH_X = 400, BENCH_Y = 1360;
    static final int BALANCE_X = 560, BALANCE_Y = 1360;
    static final int MONOLITH_X = 2680, MONOLITH_Y = 1320;
    static final int MONOLITH_WIDTH = 80, MONOLITH_HEIGHT = 100;
    static final String MONOLITH_INTERACTION = "PLATEAU_MONOLITH_INTERACTION";
    static final int MONOLITH_CHECKPOINT_X = 2700, MONOLITH_CHECKPOINT_Y = 1420;

    record Decoration(String image, double x, double y, double width, double height) {
        Rectangle2D base() { return new Rectangle2D(x, y + height - 16, width, 16); }
    }
    static final List<Decoration> DECORATIONS = List.of(
            new Decoration("monolito_isolante.png", MONOLITH_X, MONOLITH_Y, MONOLITH_WIDTH, MONOLITH_HEIGHT),
            new Decoration("coulomb_research_bench.png", BENCH_X, BENCH_Y, 120, 64),
            new Decoration("coulomb_torsion_balance.png", BALANCE_X, BALANCE_Y, 80, 72),
            new Decoration("tile_field_plateau_rock.png", 240, 1440, 40, 40),
            new Decoration("tile_field_plateau_rock.png", 1200, 1680, 40, 40),
            new Decoration("tile_field_plateau_rock.png", 1920, 1640, 40, 40));

    // Field strips span the walkable shelf. In between, the path climbs to
    // overlooks with room to pass the NPCs and optional enemy encounters.
    private static int ridgeRow(int col) {
        int climb = Math.max(0, 3 - Math.abs(col - 32));
        int summit = Math.max(0, 3 - Math.abs(col - 47));
        int descent = Math.max(0, 3 - Math.abs(col - 65));
        return 39 - Math.max(Math.max(climb, summit), descent);
    }

    static boolean isPathTile(int col, int row) {
        return Math.abs(row - ridgeRow(col)) <= 2;
    }

    static boolean isWallTile(int col, int row, int columns, int rows) {
        if (col <= 1 || col >= columns - 2) {
            return row < 37 || row > 41;
        }
        for (var sector : PlanaltoSectors.ALL) {
            var strip = sector.active();
            double tileX = col * TILE_SIZE;
            if (tileX < strip.x() + strip.width() && tileX + TILE_SIZE > strip.x()) {
                // With a 40 px hero the center can only travel inside the active field.
                double centerY = (row + 0.5) * TILE_SIZE;
                return centerY < strip.y() || centerY > strip.y() + strip.height();
            }
        }
        int extra = Math.max(0, 3 - Math.abs(col - 13) / 3);
        int overlook = Math.max(0, 2 - Math.abs(col - 67) / 3);
        return row >= rows - 1 || Math.abs(row - ridgeRow(col)) > 4 + Math.max(extra, overlook);
    }
}
