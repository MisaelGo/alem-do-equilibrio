package com.alemdoequilibrio.game;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A thin animated layer on the floor, below characters and obelisks. */
final class PlateauFieldView extends Canvas {
    private static final Color GLOW = Color.web("#80eede", 0.20);
    private static final Color TRACE = Color.web("#a9f4e4", 0.82);
    private static final Color ARC = Color.web("#e4fff4");
    private static final Color COPPER = Color.web("#f2aa71");
    private static final Color ICE = Color.web("#80cee9");
    private static final Color SHADOW = Color.web("#16393e", 0.85);
    private final PlanaltoFieldMechanics.Vector field;
    private final java.util.List<PlanaltoFieldMechanics.Vector> components;

    PlateauFieldView(PlanaltoFieldMechanics.Sector sector) {
        super(sector.active().width(), sector.active().height());
        // A +1 test charge exposes E in the model's world coordinates.
        field = sector.force(ChargeType.POSITIVE);
        components = java.util.List.copyOf(sector.fields());
        relocate(sector.active().x(), sector.active().y());
        setMouseTransparent(true);
        draw(0);
        AnimationTimer timer = new AnimationTimer() {
            private long lastFrame;
            @Override public void handle(long now) {
                if (now - lastFrame >= 33_000_000L) {
                    draw((now % 1_000_000_000_000L) / 1_000_000_000.0);
                    lastFrame = now;
                }
            }
        };
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) timer.stop();
            else timer.start();
        });
    }

    private void draw(double seconds) {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        g.clearRect(0, 0, w, h);
        g.setFill(Color.web("#16393e", 0.12));
        g.fillRect(0, 0, w, h);
        double strength = Math.hypot(field.x(), field.y());
        if (strength < 1e-9) return;

        // Opposite collector strips are wired to the corresponding obelisks.
        boolean horizontal = Math.abs(field.x()) >= Math.abs(field.y());
        boolean forward = horizontal ? field.x() > 0 : field.y() > 0;
        for (int side = 0; side <= 1; side++) {
            g.setFill(SHADOW);
            if (horizontal) g.fillRect(side * (w - 6), 0, 6, h);
            else g.fillRect(0, side * (h - 6), w, 6);
            g.setFill((side == 0) == forward ? COPPER : ICE);
            if (horizontal) g.fillRect(2 + side * (w - 6), 0, 2, h);
            else g.fillRect(0, 2 + side * (h - 6), w, 2);
        }

        g.save();
        g.translate(w / 2, h / 2);
        g.rotate(Math.toDegrees(Math.atan2(field.y(), field.x())));
        double radius = Math.hypot(w, h) / 2;
        double spacing = Math.max(34, 52 - 12 * strength);
        for (int lane = (int) -Math.ceil(radius / spacing); lane * spacing <= radius; lane++) {
            double y = lane * spacing;
            g.setStroke(GLOW);
            g.setLineWidth(4);
            g.strokeLine(-radius, y, radius, y);
            g.setStroke(TRACE);
            g.setLineWidth(1.5);
            g.strokeLine(-radius, y, radius, y);
            for (int x = -96; x <= radius; x += 96) {
                g.setStroke(SHADOW);
                g.setLineWidth(5);
                arrow(g, x, y);
                g.setStroke(ARC);
                g.setLineWidth(2);
                arrow(g, x, y);
            }
            double drift = (seconds * (32 + 48 * strength) + 19 * Math.abs(lane)) % 80;
            for (double x = -radius + drift; x < radius; x += 80) {
                g.setFill(GLOW);
                g.fillOval(x - 4, y - 3, 10, 6);
                g.setFill(ARC);
                g.fillOval(x, y - 1.5, 4, 3);
            }
        }
        g.restore();
        if (components.size() > 1) {
            // Separate sample vectors, not extra physical forces or streamlines.
            for (double x : new double[]{w * 0.25, w * 0.75}) {
                for (int i = 0; i < components.size(); i++) {
                    var v = components.get(i);
                    g.save();
                    g.translate(x, h * 0.72);
                    g.rotate(Math.toDegrees(Math.atan2(v.y(), v.x())));
                    g.setStroke(i == 0 ? COPPER : ICE);
                    g.setLineWidth(2.5);
                    double length = 58 * Math.hypot(v.x(), v.y());
                    g.strokeLine(0, 0, length, 0);
                    arrow(g, length, 0);
                    g.restore();
                }
            }
        }
    }

    private static void arrow(GraphicsContext g, double x, double y) {
        g.strokeLine(x - 6, y - 4, x, y);
        g.strokeLine(x - 6, y + 4, x, y);
    }
}
