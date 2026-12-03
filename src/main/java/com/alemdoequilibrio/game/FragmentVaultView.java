package com.alemdoequilibrio.game;

import java.util.function.BooleanSupplier;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import static com.alemdoequilibrio.game.FragmentVaultLayout.*;

/** Santuário silencioso, altar central e passagem branca. Sem combate ou novos assets. */
final class FragmentVaultView extends Group {
    private static final Color GOLD = Color.web("#cbb58a");
    private static final Color IVORY = Color.web("#eee2c8");

    FragmentVaultView(BooleanSupplier recovered) {
        setMouseTransparent(true);

        Canvas decoration = new Canvas(WIDTH, HEIGHT);
        GraphicsContext g = decoration.getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.setStroke(Color.web("#9c8969", .55));
        g.setLineWidth(2);
        g.strokeOval(CENTER_X - 242, CENTER_Y - 242, 484, 484);
        g.setStroke(Color.web("#e8d5ac", .65));
        g.strokeOval(CENTER_X - 228, CENTER_Y - 228, 456, 456);

        // Mosaico central e quatro pequenos ornamentos no piso, sem colisão.
        g.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fceac3", .24)), new Stop(1, Color.TRANSPARENT)));
        g.fillOval(CENTER_X - 210, CENTER_Y - 210, 420, 420);
        g.setStroke(GOLD);
        g.strokeOval(CENTER_X - 102, CENTER_Y - 102, 204, 204);
        g.setLineWidth(3);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            int x = (int)(CENTER_X + Math.cos(a) * 236);
            int y = (int)(CENTER_Y + Math.sin(a) * 236);
            g.setFill(Color.web("#817253"));
            g.fillRect(x - 5, y - 5, 10, 10);
            g.setFill(IVORY);
            g.fillRect(x - 2, y - 2, 4, 4);
        }
        getChildren().add(decoration);

        // Degraus de pedra marfim sobre base escura.
        Rectangle shadow = new Rectangle(ALTAR_X - 67, ALTAR_FOOT - 20, 134, 25);
        shadow.setFill(Color.web("#282a31", .46));
        getChildren().add(shadow);
        for (int i = 0; i < 3; i++) {
            Rectangle base = new Rectangle(ALTAR_X - 60 + i * 10,
                    ALTAR_FOOT - 22 - i * 20, 120 - i * 20, 22);
            base.setFill(Color.web(i == 2 ? "#d2c4a4" : i == 1 ? "#9e927e" : "#746f67"));
            base.setStroke(Color.web("#e0c99b"));
            base.setStrokeWidth(2);
            getChildren().add(base);
            Rectangle highlight = new Rectangle(base.getX() + 3, base.getY() + 2,
                    base.getWidth() - 6, 3);
            highlight.setFill(Color.web("#f2e5cc", .68));
            getChildren().add(highlight);
        }
        Group relic = new Group();
        Circle glow = new Circle(0, 0, 95);
        glow.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fff7d6", .88)), new Stop(.4, Color.web("#e8c48c", .38)),
                new Stop(1, Color.TRANSPARENT)));
        Polygon crystal = new Polygon(-19, 1, 4, -36, 19, -3, -2, 32);
        crystal.setFill(Color.web("#e9c77f"));
        crystal.setStroke(Color.web("#fff3cc"));
        crystal.setStrokeWidth(2);
        Polygon facet = new Polygon(4, -36, 19, -3, -2, 32, 4, 3);
        facet.setFill(Color.web("#c9955d"));
        Polygon shine = new Polygon(4, -36, -19, 1, 4, 3);
        shine.setFill(Color.web("#ffedb7"));
        relic.getChildren().addAll(glow, crystal, facet, shine);
        relic.setTranslateX(ALTAR_X);
        relic.setTranslateY(ALTAR_FOOT - 94);
        relic.setVisible(!recovered.getAsBoolean());
        getChildren().add(relic);

        // A porta permanece na abertura leste, onde o fluxo verifica FINAL_WHITE_EXIT.
        Group portal = new Group();
        Rectangle halo = new Rectangle(WIDTH - 170, EXIT_TOP - 8, 170, EXIT_HEIGHT + 16);
        halo.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT), new Stop(1, Color.web("#fff9e7", .84))));
        Rectangle lintel = new Rectangle(WIDTH - 52, EXIT_TOP - 12, 52, 12);
        lintel.setFill(IVORY);
        Rectangle sill = new Rectangle(WIDTH - 52, EXIT_TOP + EXIT_HEIGHT, 52, 12);
        sill.setFill(IVORY);
        Rectangle light = new Rectangle(WIDTH - 32, EXIT_TOP, 32, EXIT_HEIGHT);
        light.setFill(Color.WHITE);
        portal.getChildren().addAll(halo, lintel, sill, light);
        getChildren().add(portal);
        portal.setOpacity(recovered.getAsBoolean() ? 1 : .40);

        AnimationTimer timer = new AnimationTimer() {
            private long last;
            @Override public void handle(long now) {
                if (now - last < 33_000_000L) return;
                last = now;
                boolean obtained = recovered.getAsBoolean();
                relic.setVisible(!obtained);
                double t = now / 1e9;
                relic.setTranslateY(ALTAR_FOOT - 94 + Math.round(Math.sin(t * 1.8) * 4));
                glow.setOpacity(.8 + .18 * Math.sin(t * 2));
                portal.setOpacity(obtained ? .94 + .06 * Math.sin(t * 2) : .40);
            }
        };
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) timer.stop(); else timer.start();
        });
    }
}
