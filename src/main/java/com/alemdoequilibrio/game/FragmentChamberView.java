package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import java.util.Random;
import java.util.function.BooleanSupplier;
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
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import static com.alemdoequilibrio.game.FragmentChamberLayout.*;

/** Décor da Câmara. O único dado de progressão consumido é a presença do Fragmento. */
final class FragmentChamberView extends Group {
    static final String STONE = "/images/tile_chamber_wall.png", SIGIL = "/images/tile_ruins_gold_rune.png";
    static final String GEM = "/images/coulomb_obelisk_neg.png", MONOLITH_ART = "/images/monolito_isolante.png";
    private static final Color GOLD = Color.web("#ad925c"), DARK = Color.web("#241d30");
    private final Group runes = new Group(), fragment = new Group();
    private final Rectangle[] sparks = new Rectangle[12];
    private final Circle aura = new Circle(0, 0, 82);
    private final Group shard = new Group();

    FragmentChamberView(ResourceManager rm, BooleanSupplier recovered) {
        setMouseTransparent(true);
        Canvas floor = new Canvas(1220, 1220);
        floor.relocate(CENTER_X - 610, CENTER_Y - 610);
        var g = floor.getGraphicsContext2D();
        g.translate(610, 610);
        g.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#622f77", .40)), new Stop(.75, Color.web("#341839", .20)),
                new Stop(1, Color.TRANSPARENT)));
        g.fillOval(-590, -590, 1180, 1180);
        getChildren().addAll(floor, runes);
        for (var prop : FIXTURES) {
            if (prop.kind() == Kind.SPLINTER) {
                fissure(g, prop.x() - CENTER_X, prop.foot() - CENTER_Y);
            }
            addFixture(rm, prop);
        }
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8;
            Group inscription = new Group();
            for (int j = 0; j < 3; j++) {
                Rectangle notch = new Rectangle(j * 5 - 5, j == 1 ? -8 : -3, 2, j == 1 ? 16 : 7);
                notch.setFill(GOLD);
                inscription.getChildren().add(notch);
            }
            inscription.setTranslateX(CENTER_X + Math.cos(angle) * 470);
            inscription.setTranslateY(CENTER_Y + Math.sin(angle) * 470);
            inscription.setRotate(Math.toDegrees(angle));
            runes.getChildren().add(inscription);
        }
        aura.setFill(new RadialGradient(0, 0, .5, .5, .5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fff2be", .9)), new Stop(.32, Color.web("#f4bb60", .58)),
                new Stop(.68, Color.web("#be55fc", .22)), new Stop(1, Color.TRANSPARENT)));
        shard.getChildren().addAll(facet("#533563", -14,1, 3,-29, 15,-3, -2,26),
                facet("#e7a24a", -12,0, 3,-27, 2,4, -2,23),
                facet("#ffe6a2", 3,-27, 13,-3, 2,4), facet("#a160ab", 2,4, 13,-3, -2,23));
        fragment.getChildren().addAll(aura, shard);
        for (int i = 0; i < sparks.length; i++) {
            sparks[i] = new Rectangle(3, 3, i % 2 == 0 ? Color.WHEAT : Color.PLUM);
            fragment.getChildren().add(sparks[i]);
        }
        fragment.setTranslateX(DAIS.x());
        fragment.setTranslateY(400);
        fragment.setVisible(!recovered.getAsBoolean());
        getChildren().add(fragment);
        AnimationTimer animation = new AnimationTimer() {
            long previous;
            @Override public void handle(long now) {
                if (now - previous < 33_000_000L) return;
                previous = now;
                double t = now / 1e9;
                runes.setOpacity(.60 + .22 * Math.sin(t));
                fragment.setVisible(!recovered.getAsBoolean());
                if (!fragment.isVisible()) return;
                aura.setOpacity(.80 + .18 * Math.sin(t * 2));
                shard.setTranslateY(Math.round(3 * Math.sin(t * 1.8)));
                for (int i = 0; i < sparks.length; i++) {
                    double phase = (t * .3 + i * .317) % 1;
                    sparks[i].relocate(Math.round(27 * Math.sin(i * 2.4 + phase * 1.7)), 18 - 65 * phase);
                    sparks[i].setOpacity(Math.sin(phase * Math.PI));
                }
            }
        };
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) animation.stop(); else animation.start();
        });
    }

    private static Polygon facet(String color, double... points) {
        Polygon face = new Polygon(points);
        face.setFill(Color.web(color));
        return face;
    }

    private static void fissure(GraphicsContext g, double dx, double dy) {
        Random fracture = new Random((long) (dx * 31 + dy));
        double[] x = new double[12], y = new double[12];
        for (int i = 0; i < x.length; i++) {
            double f = .19 + .81 * i / (x.length - 1);
            x[i] = Math.rint((dx * f + (i == 11 ? 0 : fracture.nextInt(28) - 14)) / 3) * 3;
            y[i] = Math.rint((dy * f + (i == 11 ? 0 : fracture.nextInt(26) - 13)) / 3) * 3;
        }
        g.setLineWidth(10);
        g.setStroke(Color.web("#804ba5", .38));
        g.strokePolyline(x, y, x.length);
        g.setStroke(Color.web("#d69ef1"));
        g.setLineWidth(2);
        g.strokePolyline(x, y, x.length);
        for (int i = 3; i < 10; i += 3) {
            double side = i % 2 == 0 ? 1 : -1;
            g.strokePolyline(new double[]{x[i], x[i]+12*side, x[i]+23*side},
                    new double[]{y[i], y[i]-18, y[i]-21}, 3);
        }
    }

    private void addFixture(ResourceManager rm, Fixture f) {
        int w = f.width(), h = f.height();
        if (f.kind() == Kind.SPLINTER || f.kind() == Kind.MONOLITH) {
            Image image = rm.getImage(f.kind() == Kind.MONOLITH ? MONOLITH_ART : GEM);
            ImageView view = new ImageView(image);
            if (f.kind() == Kind.SPLINTER) {
                view.setViewport(new Rectangle2D(image.getWidth() * .15, 0,
                        image.getWidth() * .7, image.getHeight() * .58));
                view.setEffect(new ColorAdjust(.46, .23, -.06, .12));
            }
            view.setSmooth(false);
            view.setFitWidth(w);
            view.setFitHeight(h);
            view.relocate(f.x() - w / 2.0, f.foot() - h);
            getChildren().add(view);
            return;
        }
        Canvas stone = new Canvas(w, h);
        stone.relocate(f.x() - w / 2.0, f.foot() - h);
        var g = stone.getGraphicsContext2D();
        g.setImageSmoothing(false);
        Image blocks = rm.getImage(STONE);
        if (f.kind() == Kind.COLUMN) {
            g.drawImage(blocks, 8, 9, w-16, h-17);
            g.setFill(DARK);
            for (int x = 14; x < w-12; x += 9) g.fillRect(x, 17, 3, h-34);
            g.drawImage(blocks, 0, 0, w, 15);
            g.drawImage(blocks, 1, h-18, w-2, 18);
            g.setFill(GOLD);
            g.fillRect(3, 13, w-6, 3);
            g.fillRect(5, h-17, w-10, 2);
            g.drawImage(rm.getImage(SIGIL), w/2-9, 30, 18, 18);
        } else {
            for (int i = 0; i < 3; i++) {
                int inset = i * 13, top = h-24-i*22;
                g.drawImage(blocks, inset, top, w-inset*2, 24);
                g.setFill(GOLD);
                g.fillRect(inset+2, top, w-inset*2-4, 3);
            }
        }
        getChildren().add(stone);
    }
}
