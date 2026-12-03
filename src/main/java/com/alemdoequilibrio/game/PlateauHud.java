package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.text.TextAlignment;

/** Arte estática do painel e textos dinâmicos, independentes das mecânicas. */
final class PlateauHud extends Pane {
    static final String ART = "/images/hud_planalto.png";
    static final double WIDTH = 350;
    static final double HEIGHT = WIDTH * 941 / 1671;
    private static final String FONT = "-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px; ";
    private final Label[] sectors = new Label[3];
    private final Label[] charges = new Label[3];
    private final Label goal;
    private final Label vectors;

    PlateauHud(ResourceManager resources) {
        setMinSize(WIDTH, HEIGHT);
        setPrefSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);
        setMouseTransparent(true);
        ImageView art = new ImageView(resources.getImage(ART));
        art.setFitWidth(WIDTH);
        art.setFitHeight(HEIGHT);
        art.setPreserveRatio(true);
        art.setSmooth(false);
        getChildren().add(art);
        String[] keys = {"1 (+)", "2 (−)", "3 (0)"};
        for (int i = 0; i < 3; i++) {
            sectors[i] = label(sectorBounds(i), Pos.CENTER);
            charges[i] = label(chargeBounds(i), Pos.CENTER);
            charges[i].setText(keys[i]);
        }
        goal = label(goalBounds(), Pos.CENTER);
        goal.setStyle(FONT + "-fx-text-fill: #f9e6ae; -fx-font-weight: bold;");
        vectors = label(vectorBounds(), Pos.CENTER_LEFT);
        vectors.setStyle(FONT + "-fx-text-fill: #f1f8ff;");
    }

    private Label label(Rectangle2D b, Pos alignment) {
        Label label = new Label();
        label.setAlignment(alignment);
        label.setTextAlignment(alignment == Pos.CENTER ? TextAlignment.CENTER : TextAlignment.LEFT);
        label.setWrapText(true);
        label.setMinSize(b.getWidth(), b.getHeight());
        label.setPrefSize(b.getWidth(), b.getHeight());
        label.setMaxSize(b.getWidth(), b.getHeight());
        label.relocate(b.getMinX(), b.getMinY());
        getChildren().add(label);
        return label;
    }

    private static Rectangle2D rect(double x, double y, double w, double h) {
        return new Rectangle2D(x * WIDTH, y * HEIGHT, w * WIDTH, h * HEIGHT);
    }
    // Coordenadas relativas à arte (incluem as margens transparentes do PNG).
    static Rectangle2D sectorBounds(int i) { return rect(.075 + i * .282, .143, .239, .104); }
    static Rectangle2D chargeBounds(int i) { return rect(.077 + i * .204, .319, .172, .142); }
    static Rectangle2D goalBounds() { return rect(.080, .525, .840, .145); }
    static Rectangle2D vectorBounds() { return rect(.084, .705, .830, .105); }

    void updateProgress(int completed, ChargeType charge) {
        ChargeType[] types = {ChargeType.POSITIVE, ChargeType.NEGATIVE, ChargeType.NEUTRAL};
        for (int i = 0; i < 3; i++) {
            sectors[i].setText("Setor " + (i + 1) + (i < completed ? " ✓" : i == completed ? " ▸" : " ·"));
            sectors[i].setStyle(FONT + "-fx-font-weight: bold; -fx-text-fill: "
                    + (i < completed ? "#8de1a4" : i == completed ? "#f9e6ae" : "#a4b5c0") + ";");
            charges[i].setStyle(FONT + "-fx-font-weight: bold; -fx-text-fill: white;"
                    + (types[i] == charge
                        ? "-fx-border-color: #f9e6ae; -fx-border-width: 2; -fx-background-color: rgba(48, 110, 137, 0.65);"
                        : "-fx-background-color: transparent; -fx-border-color: transparent; -fx-border-width: 2;"));
        }
    }

    void setGoal(String text) { goal.setText(text); }
    void setVectors(String text) { vectors.setText(text); }
}
