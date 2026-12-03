package com.alemdoequilibrio.game;

import java.util.function.BooleanSupplier;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import static com.alemdoequilibrio.game.FragmentVaultLayout.*;

/** Altar e Fragmento da sala posterior. Sem inimigos ou novos recursos externos. */
final class FragmentVaultView extends Group {
    FragmentVaultView(BooleanSupplier recovered) {
        setMouseTransparent(true);
        Rectangle doorway = new Rectangle(EXIT_X, EXIT_Y, EXIT_WIDTH, EXIT_HEIGHT);
        doorway.setArcWidth(28);
        doorway.setArcHeight(28);
        doorway.setFill(Color.web("#f9fcff"));
        doorway.setEffect(new javafx.scene.effect.DropShadow(38, Color.web("#e1f3ff")));
        getChildren().add(doorway);
        Circle ring = new Circle(ALTAR_X, ALTAR_FOOT - 36, 125, Color.TRANSPARENT);
        ring.setStroke(Color.web("#b99c64"));
        ring.setStrokeWidth(3);
        getChildren().add(ring);
        for (int i = 0; i < 3; i++) {
            Rectangle base = new Rectangle(ALTAR_X - 80 + i * 13,
                    ALTAR_FOOT - 24 - i * 22, 160 - i * 26, 24);
            base.setFill(Color.web(i == 2 ? "#817187" : "#52445f"));
            base.setStroke(Color.web("#bb9e68"));
            getChildren().add(base);
        }
        Group relic = new Group();
        Circle glow = new Circle(0, 0, 90);
        glow.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fff1b8", .85)),
                new Stop(.4, Color.web("#dca75b", .35)), new Stop(1, Color.TRANSPARENT)));
        Polygon crystal = new Polygon(-19, 1, 4, -36, 19, -3, -2, 32);
        crystal.setFill(Color.web("#e9b45b"));
        crystal.setStroke(Color.web("#fff0b9"));
        crystal.setStrokeWidth(2);
        Polygon facet = new Polygon(4, -36, 19, -3, -2, 32, 4, 3);
        facet.setFill(Color.web("#9960a7"));
        relic.getChildren().addAll(glow, crystal, facet);
        relic.setTranslateX(ALTAR_X);
        relic.setTranslateY(ALTAR_FOOT - 94);
        relic.setVisible(!recovered.getAsBoolean());
        getChildren().add(relic);
        AnimationTimer timer = new AnimationTimer() {
            @Override public void handle(long now) {
                relic.setVisible(!recovered.getAsBoolean());
                double t = now / 1e9;
                relic.setTranslateY(ALTAR_FOOT - 94 + Math.sin(t * 1.8) * 4);
                glow.setOpacity(.8 + .18 * Math.sin(t * 2));
            }
        };
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) timer.stop(); else timer.start();
        });
    }
}
