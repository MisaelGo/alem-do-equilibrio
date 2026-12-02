package com.alemdoequilibrio.game;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/** Pixel terraces silhouetted against successive ridges of the Coulomb Valley. */
final class PlateauTerrain {
    private PlateauTerrain() {}

    static void draw(GraphicsContext g, int cols, int rows, double tile,
                     Image ground, Image road, Image cliff) {
        double width = cols * tile, height = rows * tile;
        g.setImageSmoothing(false);
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#243e51")), new Stop(.65, Color.web("#63536f")),
                new Stop(1, Color.web("#343850"))));
        g.fillRect(0, 0, width, height);
        ridge(g, width, height, 1090, "#575169", 47);
        ridge(g, width, height, 1180, "#45465e", 59);
        ridge(g, width, height, 1310, "#303c50", 83);

        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                if (FieldPlateauLayout.isWallTile(col, row, cols, rows)) continue;
                double x = col * tile, y = row * tile;
                Image surface = FieldPlateauLayout.isPathTile(col, row) ? road : ground;
                // Sample unmarked stone: only the live field layer carries arrows.
                double side = surface.getHeight() * .17;
                double sx = (col * 13 + row * 7) % Math.max(1, (int)(surface.getWidth() - side));
                g.drawImage(surface, sx, 1, side, side, x, y, tile, tile);
                if (FieldPlateauLayout.isWallTile(col, row - 1, cols, rows)) {
                    g.setFill(Color.web("#acc4bd"));
                    g.fillRect(x, y, tile, 3);
                }
                if (FieldPlateauLayout.isWallTile(col, row + 1, cols, rows)) {
                    // Draw the vertical face below the last walkable pixel.
                    for (int level = 0; level < 3; level++) {
                        double top = y + (level + 1) * tile;
                        g.drawImage(cliff, 0, 0, cliff.getWidth(), cliff.getHeight() * .32,
                                x, top, tile, tile);
                        g.setFill(Color.rgb(25, 31, 49, .12 + level * .21));
                        g.fillRect(x, top, tile, tile);
                    }
                    g.setFill(Color.web("#c0ac93"));
                    g.fillRect(x, y + tile - 3, tile, 3);
                }
            }
        }
    }

    private static void ridge(GraphicsContext g, double width, double height,
                              int baseline, String color, long seed) {
        Random shapes = new Random(seed);
        g.setFill(Color.web(color));
        g.beginPath();
        g.moveTo(0, height);
        int elevation = 0;
        for (int x = 0; x <= width + 120; x += 24) {
            g.lineTo(x, baseline + elevation);
            elevation = Math.clamp(elevation + (shapes.nextInt(5) - 2) * 8, -96, 96);
            g.lineTo(x, baseline + elevation);
        }
        g.lineTo(width + 120, height);
        g.closePath();
        g.fill();
    }
}
