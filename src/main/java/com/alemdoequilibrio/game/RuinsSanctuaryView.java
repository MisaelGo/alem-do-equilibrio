package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import static com.alemdoequilibrio.game.EquipotentialRuinsLayout.*;

/** Camada visual do santuário, sem estado de progressão. */
final class RuinsSanctuaryView extends Group {
    static final String PILLAR = "/images/coulomb_obelisk_neg.png";
    static final String GEM = "/images/coulomb_obelisk_pos.png";
    static final String MONOLITH_IMAGE = "/images/monolito_isolante.png";
    private static final Color GOLD = Color.web("#f7cf80"), VIOLET = Color.web("#e4acff");
    record ElevatedRelic(Relic relic, ImageView sprite) {}
    private final java.util.List<ElevatedRelic> elevated = new java.util.ArrayList<>();
    java.util.List<ElevatedRelic> elevatedRelics() { return java.util.List.copyOf(elevated); }
    private final Rectangle[] motes = new Rectangle[16];

    RuinsSanctuaryView(ResourceManager resources) {
        setMouseTransparent(true);
        Canvas floor = new Canvas(880, 880);
        floor.relocate(CENTER_X - 440, CENTER_Y - 440);
        var g = floor.getGraphicsContext2D();
        g.translate(440, 440);
        g.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#6b4382", .43)), new Stop(.85, Color.web("#262036", .31)),
                new Stop(1, Color.TRANSPARENT)));
        g.fillOval(-435, -435, 870, 870);
        ring(g, INNER_RADIUS, Color.web("#a8c4dc"), 1.5);
        ring(g, FIRST_RADIUS, GOLD, 3);
        ring(g, SECOND_RADIUS, VIOLET, 4);
        for (var seal : SEALS) drawSeal(g, seal);
        getChildren().add(floor);

        Group glow = new Group();
        for (int radius : new int[]{INNER_RADIUS, FIRST_RADIUS, SECOND_RADIUS}) {
            Circle halo = new Circle(CENTER_X, CENTER_Y, radius, Color.TRANSPARENT);
            halo.setStroke(radius == FIRST_RADIUS ? GOLD : VIOLET);
            halo.setStrokeWidth(8);
            glow.getChildren().add(halo);
        }
        for (var seal : SEALS) {
            Circle halo = new Circle(CENTER_X, seal.y(), 20, Color.TRANSPARENT);
            halo.setStroke(seal.pair() == 1 ? GOLD : VIOLET);
            halo.setStrokeWidth(5);
            glow.getChildren().add(halo);
        }
        glow.setOpacity(.12);
        getChildren().add(glow);
        Circle aura = new Circle(CENTER_X, CENTER_Y - 48, 83);
        aura.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fff2ba", .85)), new Stop(.42, Color.web("#bd73fc", .57)),
                new Stop(1, Color.TRANSPARENT)));
        getChildren().add(aura);
        for (var relic : RELICS) addRelic(resources, relic);
        for (int i = 0; i < motes.length; i++) {
            motes[i] = new Rectangle(3, 3, i % 2 == 0 ? GOLD : VIOLET);
            getChildren().add(motes[i]);
        }
        AnimationTimer timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double t = now / 1e9;
                glow.setOpacity(.12 + .08 * Math.sin(t * 1.6));
                aura.setOpacity(.75 + .2 * Math.sin(t * 1.8));
                for (int i = 0; i < motes.length; i++) {
                    double phase = (t * .28 + i * .318) % 1;
                    var seal = SEALS.get(i % SEALS.size());
                    boolean atCore = i < 8;
                    double x = CENTER_X + Math.cos(i * 2.4 + phase * 2) * (atCore ? 36 : 15);
                    double y = (atCore ? CENTER_Y - 30 : seal.y()) - phase * (atCore ? 86 : 24);
                    motes[i].relocate(Math.round(x), Math.round(y));
                    motes[i].setOpacity(Math.sin(Math.PI * phase));
                }
            }
        };
        sceneProperty().addListener((obs, before, after) -> {
            if (after == null) timer.stop(); else timer.start();
        });
    }

    private static void ring(GraphicsContext g, int r, Color color, double width) {
        g.setStroke(Color.web("#201628", .9));
        g.setLineWidth(width + 5);
        g.strokeOval(-r, -r, 2 * r, 2 * r);
        g.setStroke(color);
        g.setLineWidth(width);
        g.strokeOval(-r, -r, 2 * r, 2 * r);
        if (r == SECOND_RADIUS) {
            g.setLineDashes(3, 14);
            g.setLineWidth(2);
            g.strokeOval(-r - 6, -r - 6, 2 * r + 12, 2 * r + 12);
            g.setLineDashes();
        }
    }

    private static void drawSeal(GraphicsContext g, Seal seal) {
        g.save();
        g.translate(0, seal.y() - CENTER_Y);
        g.rotate(45);
        g.setFill(Color.web("#35253f"));
        g.fillRect(-16, -16, 32, 32);
        g.setStroke(seal.pair() == 1 ? GOLD : VIOLET);
        g.setLineWidth(3);
        g.strokeRect(-15, -15, 30, 30);
        if (seal.start()) {
            g.setFill(g.getStroke());
            g.fillRect(-5, -5, 10, 10);
        } else g.strokeRect(-6, -6, 12, 12);
        g.restore();
    }

    private void addRelic(ResourceManager resources, Relic relic) {
        var kind = relic.kind();
        String path = switch (kind) {
            case MONOLITH -> MONOLITH_IMAGE;
            case CORE -> GEM;
            default -> PILLAR;
        };
        Image image = resources.getImage(path);
        ImageView sprite = new ImageView(image);
        double w = image.getWidth(), h = image.getHeight();
        switch (kind) {
            case BROKEN -> sprite.setViewport(new Rectangle2D(0, h * .63, w, h * .37));
            case DEBRIS -> sprite.setViewport(new Rectangle2D(w * .12, h * .81, w * .78, h * .18));
            default -> { }
        }
        if (kind == Kind.CORE) sprite.setEffect(new ColorAdjust(-.52, .12, .08, .08));
        else if (kind != Kind.MONOLITH) sprite.setEffect(new ColorAdjust(.13, -.6, -.07, .06));
        sprite.setSmooth(false);
        sprite.setFitWidth(relic.w());
        sprite.setPreserveRatio(true);
        sprite.setMouseTransparent(true);
        sprite.relocate(relic.x(), relic.y());
        // Obeliscos elevados precisam ser irmãos do herói, não filhos do piso.
        if (relic.elevated()) elevated.add(new ElevatedRelic(relic, sprite));
        else getChildren().add(sprite);
    }
}
