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

/** Arena do Guardião; a passagem leste se abre após a vitória. */
final class FragmentChamberView extends Group {
    static final String STONE = "/images/tile_chamber_wall.png", SIGIL = "/images/tile_ruins_gold_rune.png";
    static final String GEM = "/images/coulomb_obelisk_neg.png", MONOLITH_ART = "/images/monolito_isolante.png";
    private static final Color GOLD = Color.web("#ad925c"), DARK = Color.web("#241d30");
    static final String TOWER_ART = "/images/torrer_boss.png";
    static final String GATE_ART = "/images/barreira_fragmento.png";
    record ElevatedFixture(ImageView sprite, Fixture fixture, double visualHeight) {}
    private final java.util.List<ElevatedFixture> elevated = new java.util.ArrayList<>();
    private final java.util.Map<String, Rectangle2D> spriteBounds = new java.util.HashMap<>();
    java.util.List<ElevatedFixture> elevatedFixtures() { return java.util.List.copyOf(elevated); }
    private final Group runes = new Group();

    FragmentChamberView(ResourceManager rm, BooleanSupplier defeated) {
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
        Image gateImage = rm.getImage(GATE_ART);
        ImageView gate = new ImageView(gateImage);
        // Mantém a borda direita original e cobre toda a abertura sem deformar a arte.
        double gateWidth = EAST_GATE_HEIGHT * gateImage.getWidth() / gateImage.getHeight();
        gate.setX(1782 - gateWidth);
        gate.setY(EAST_GATE_TOP);
        gate.setFitWidth(gateWidth);
        gate.setFitHeight(EAST_GATE_HEIGHT);
        gate.setPreserveRatio(true);
        gate.setSmooth(false);
        gate.setVisible(!defeated.getAsBoolean());
        getChildren().add(gate);
        AnimationTimer animation = new AnimationTimer() {
            long previous;
            @Override public void handle(long now) {
                if (now - previous < 33_000_000L) return;
                previous = now;
                double t = now / 1e9;
                runes.setOpacity(.60 + .22 * Math.sin(t));
                gate.setVisible(!defeated.getAsBoolean());
                gate.setOpacity(.76 + .16 * Math.sin(t * 3));
            }
        };
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) animation.stop(); else animation.start();
        });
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
        if (f.kind() == Kind.SPLINTER || f.kind() == Kind.MONOLITH || f.kind() == Kind.COLUMN) {
            String art = switch (f.kind()) {
                case MONOLITH -> MONOLITH_ART;
                case COLUMN -> TOWER_ART;
                default -> GEM;
            };
            Image image = rm.getImage(art);
            ImageView view = new ImageView(image);
            // Exibe a estrutura inteira, retirando apenas margens transparentes.
            Rectangle2D bounds = spriteBounds.computeIfAbsent(art, key -> DialogueController.opaqueBounds(image));
            view.setViewport(bounds);
            if (f.kind() == Kind.SPLINTER) view.setEffect(new ColorAdjust(.46, .23, -.06, .12));
            view.setSmooth(false);
            view.setFitWidth(w);
            view.setPreserveRatio(true);
            double naturalHeight = w * bounds.getHeight() / bounds.getWidth();
            view.relocate(f.x() - w / 2.0, f.foot() - naturalHeight);
            if (f.kind() == Kind.MONOLITH) getChildren().add(view);
            else elevated.add(new ElevatedFixture(view, f, naturalHeight));
            return;
        }
        Canvas stone = new Canvas(w, h);
        stone.relocate(f.x() - w / 2.0, f.foot() - h);
        var g = stone.getGraphicsContext2D();
        g.setImageSmoothing(false);
        Image blocks = rm.getImage(STONE);
        for (int i = 0; i < 3; i++) {
            int inset = i * 13, top = h-24-i*22;
            g.drawImage(blocks, inset, top, w-inset*2, 24);
            g.setFill(GOLD);
            g.fillRect(inset+2, top, w-inset*2-4, 3);
        }
        getChildren().add(stone);
    }
}
