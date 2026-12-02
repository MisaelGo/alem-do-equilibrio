package com.alemdoequilibrio.game;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Desenha o Planalto com tiles inteiros da pasta de recursos. */
final class PlateauTerrain {
    private PlateauTerrain() {}

    static void draw(GraphicsContext g, int cols, int rows, double tile,
                     Image ground, Image road, Image cliff, Image background) {
        g.setImageSmoothing(false);
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                Image texture;
                if (FieldPlateauLayout.isWallTile(col, row, cols, rows)) {
                    boolean edge = !FieldPlateauLayout.isWallTile(col, row - 1, cols, rows)
                            || !FieldPlateauLayout.isWallTile(col, row + 1, cols, rows)
                            || !FieldPlateauLayout.isWallTile(col - 1, row, cols, rows)
                            || !FieldPlateauLayout.isWallTile(col + 1, row, cols, rows);
                    texture = edge ? cliff : background;
                } else {
                    texture = FieldPlateauLayout.isPathTile(col, row) ? road : ground;
                }
                g.drawImage(texture, col * tile, row * tile, tile, tile);
            }
        }
    }
}
