package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;

/** Painel de transferência de elétrons, sobre a arte original da máquina. */
public final class ChargeBalanceController {
    // Coordenadas medidas na arte painel_maquina.png (1671 x 941).
    private static final double VIEW_WIDTH = 1280;
    private static final double VIEW_HEIGHT = 720;
    private static final double ART_WIDTH = 1671;
    private static final double ART_HEIGHT = 941;
    private static final int[] DEVICE_X = {290, 730, 1140};
    private static final int DEVICE_Y = 176;
    private static final int DEVICE_WIDTH = 260;
    private static final int DEVICE_HEIGHT = 388;
    private static final double[] CENTERS = {420, 860, 1270};
    private static final Color CURSOR_COLOR = Color.web("#F8D4FA");
    private static final Color ORIGIN_COLOR = Color.web("#53CEFF");

    private final ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
    private final Pane box = new Pane();
    private final Group panel = new Group();
    private final Group arrow = new Group();
    private final Label total = label("", 48);
    private final Label status = label("", 30);
    private final Label[] chargeLabels = new Label[ChargeBalancePuzzle.DEVICE_COUNT];
    private final ImageView[] deviceViews = new ImageView[ChargeBalancePuzzle.DEVICE_COUNT];
    private final Image[][] deviceArt = new Image[ChargeBalancePuzzle.DEVICE_COUNT][3];
    private final Rectangle[] outlines = new Rectangle[ChargeBalancePuzzle.DEVICE_COUNT];
    private final Button[] devices = new Button[ChargeBalancePuzzle.DEVICE_COUNT];
    private final Button reset;
    private Runnable onSuccess;
    private Runnable onExit;
    private int origin = -1;
    private int cursor;
    private int lastOrigin = -1;
    private int lastDestination = -1;
    private boolean solved;

    public ChargeBalanceController(Pane hud, ResourceManager resources) {
        Image art = resources.getImage("/images/painel_maquina.png");
        if (art.getWidth() != ART_WIDTH || art.getHeight() != ART_HEIGHT
                || art.getPixelReader() == null) {
            throw new IllegalStateException("A arte do painel precisa medir 1671 x 941 pixels.");
        }
        ImageView background = new ImageView(art);
        background.setSmooth(true);
        panel.getChildren().add(background);

        PixelReader reader = art.getPixelReader();
        for (int i = 0; i < devices.length; i++) {
            for (int sign = -1; sign <= 1; sign++) {
                deviceArt[i][sign + 1] = recolorDevice(reader, i, sign);
            }
            ImageView view = new ImageView();
            view.setX(DEVICE_X[i]);
            view.setY(DEVICE_Y);
            view.setSmooth(true);
            deviceViews[i] = view;
            panel.getChildren().add(view);

            Rectangle outline = new Rectangle(DEVICE_X[i] + 2, DEVICE_Y + 2,
                    DEVICE_WIDTH - 4, DEVICE_HEIGHT - 4);
            outline.setArcWidth(26);
            outline.setArcHeight(26);
            outline.setFill(Color.TRANSPARENT);
            outline.setStrokeWidth(7);
            outline.setMouseTransparent(true);
            outlines[i] = outline;
            panel.getChildren().add(outline);

            Label charge = label("", 66);
            place(charge, CENTERS[i] - 110, 345, 220, 104);
            charge.setStyle(charge.getStyle()
                    + "-fx-effect: dropshadow(gaussian, #170E22, 5, 0.8, 0, 2);");
            chargeLabels[i] = charge;
            panel.getChildren().add(charge);
        }

        arrow.setMouseTransparent(true);
        panel.getChildren().add(arrow);
        place(total, 430, 610, 812, 64);
        panel.getChildren().add(total);

        // Apaga somente a frase fixa da arte, preservando o fundo e a moldura.
        ImageView instructionBackground = new ImageView(cleanInstruction(reader));
        instructionBackground.setX(300);
        instructionBackground.setY(688);
        instructionBackground.setSmooth(true);
        panel.getChildren().add(instructionBackground);
        place(status, 300, 688, 1070, 66);
        panel.getChildren().add(status);

        // Áreas clicáveis transparentes sobre os controles desenhados na imagem.
        for (int i = 0; i < devices.length; i++) {
            final int index = i;
            devices[i] = hitArea("Dispositivo " + name(i), DEVICE_X[i], DEVICE_Y,
                    DEVICE_WIDTH, DEVICE_HEIGHT, () -> choose(index));
        }
        hitArea("Selecionar anterior", 152, 795, 82, 65, () -> moveCursor(-1));
        hitArea("Selecionar próximo", 232, 795, 82, 65, () -> moveCursor(1));
        hitArea("Confirmar (E)", 605, 790, 322, 78, this::confirm);
        reset = hitArea("Reiniciar (R)", 952, 790, 290, 78, this::restart);
        hitArea("Sair (ESC)", 1287, 790, 251, 78, this::exit);

        double scale = Math.min(1120 / ART_WIDTH, 630 / ART_HEIGHT);
        panel.getTransforms().add(new Scale(scale, scale, 0, 0));
        panel.setTranslateX((VIEW_WIDTH - ART_WIDTH * scale) / 2);
        panel.setTranslateY((VIEW_HEIGHT - ART_HEIGHT * scale) / 2);
        Rectangle shade = new Rectangle(VIEW_WIDTH, VIEW_HEIGHT,
                Color.rgb(8, 5, 16, 0.76));
        box.getChildren().addAll(shade, panel);
        box.setPrefSize(VIEW_WIDTH, VIEW_HEIGHT);
        box.setMinSize(VIEW_WIDTH, VIEW_HEIGHT);
        box.setMaxSize(VIEW_WIDTH, VIEW_HEIGHT);
        box.setFocusTraversable(true);
        box.setVisible(false);
        hud.getChildren().add(box);
    }

    private static Label label(String value, int size) {
        Label label = new Label(value);
        label.setAlignment(Pos.CENTER);
        label.setMouseTransparent(true);
        label.setStyle("-fx-font-family: 'Courier New', monospace;"
                + "-fx-font-weight: bold; -fx-font-size: " + size
                + "px; -fx-text-fill: #F5E4F8; -fx-padding: 0;");
        return label;
    }

    private static void place(Label label, double x, double y, double w, double h) {
        label.setManaged(false);
        label.resizeRelocate(x, y, w, h);
    }

    private Button hitArea(String description, double x, double y, double w, double h,
            Runnable action) {
        Button button = new Button();
        button.setAccessibleText(description);
        button.setFocusTraversable(false);
        button.setManaged(false);
        button.resizeRelocate(x, y, w, h);
        button.setStyle("-fx-background-color: transparent; -fx-background-insets: 0;"
                + "-fx-border-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        button.setOnAction(event -> {
            action.run();
            if (isOpen()) {
                box.requestFocus();
            }
        });
        panel.getChildren().add(button);
        return button;
    }

    /** Conserva a textura pixel art e troca somente os pixels de energia/cabo. */
    private static Image recolorDevice(PixelReader reader, int index, int sign) {
        int x = DEVICE_X[index];
        WritableImage result = new WritableImage(reader, x, DEVICE_Y,
                DEVICE_WIDTH, DEVICE_HEIGHT);
        boolean originalPositive = index != 1;
        if ((sign > 0 && originalPositive) || (sign < 0 && !originalPositive)) {
            return result;
        }
        PixelWriter writer = result.getPixelWriter();
        for (int py = 0; py < DEVICE_HEIGHT; py++) {
            for (int px = 0; px < DEVICE_WIDTH; px++) {
                Color color = reader.getColor(x + px, DEVICE_Y + py);
                double hue = color.getHue();
                boolean energy = color.getSaturation() > 0.36
                        && (originalPositive ? hue < 26 || hue > 333
                                : hue > 175 && hue < 253);
                if (!energy) {
                    continue;
                }
                double shift = originalPositive ? hue - 350 : hue - 214;
                if (shift < -180) shift += 360;
                if (shift > 180) shift -= 360;
                double targetHue = sign > 0 ? 350 : sign < 0 ? 214 : 145;
                double saturation = sign == 0 ? color.getSaturation() * 0.14
                        : color.getSaturation();
                writer.setColor(px, py, Color.hsb((targetHue + shift + 360) % 360,
                        saturation, color.getBrightness(), color.getOpacity()));
            }
        }
        return result;
    }

    private static Image cleanInstruction(PixelReader reader) {
        int width = 1070;
        int height = 66;
        WritableImage result = new WritableImage(width, height);
        PixelWriter writer = result.getPixelWriter();
        for (int y = 0; y < height; y++) {
            Color left = reader.getColor(299, 688 + y);
            Color right = reader.getColor(1370, 688 + y);
            for (int x = 0; x < width; x++) {
                writer.setColor(x, y, left.interpolate(right, x / (double) (width - 1)));
            }
        }
        return result;
    }

    public void open(Runnable onSuccess, Runnable onExit) {
        open(false, onSuccess, onExit);
    }

    public void open(boolean alreadyCompleted, Runnable onSuccess, Runnable onExit) {
        this.onSuccess = alreadyCompleted ? null : onSuccess;
        this.onExit = onExit;
        prepareForInspection(alreadyCompleted);
        box.setVisible(true);
        box.toFront();
        box.requestFocus();
    }

    private void prepareForInspection(boolean alreadyCompleted) {
        puzzle.prepareForInspection(alreadyCompleted);
        origin = -1;
        cursor = 0;
        lastOrigin = lastDestination = -1;
        solved = puzzle.isBalanced();
        reset.setDisable(solved);
        refresh(solved ? "Máquina já estabilizada! Pressione E ou ESC para sair."
                : "Neutralize os três dispositivos. Selecione a origem.");
    }

    private void restart() {
        if (solved) return;
        prepareForInspection(false);
    }

    private void choose(int device) {
        if (solved) return;
        cursor = device;
        if (origin == -1) {
            lastOrigin = lastDestination = -1;
            origin = device;
            refresh("Origem " + name(device) + ": selecione o destino.");
        } else if (origin == device) {
            origin = -1;
            refresh("Seleção cancelada. Escolha a origem.");
        } else if (puzzle.transferElectron(origin, device)) {
            lastOrigin = origin;
            lastDestination = device;
            origin = -1;
            if (puzzle.isBalanced()) {
                solved = true;
                reset.setDisable(true);
                refresh("Equilíbrio restaurado! Pressione E para concluir.");
                if (onSuccess != null) onSuccess.run();
            } else {
                refresh("Elétron transferido! Selecione a origem.");
            }
        } else {
            origin = -1;
            refresh("A origem não possui elétrons. Escolha outra.");
        }
    }

    static String formatCharge(int charge) {
        return (charge > 0 ? "+" : charge < 0 ? "−" : "")
                + Math.abs(charge) + "e";
    }

    private static String name(int device) {
        return String.valueOf((char) ('A' + device));
    }

    private void refresh(String message) {
        total.setText("Carga total: " + formatCharge(puzzle.totalCharge()));
        status.setText(message);
        status.setTextFill(solved ? Color.web("#BFF6C8") : Color.web("#F5E4F8"));
        // O estilo inline do texto tem prioridade sobre setTextFill.
        status.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-weight: bold;"
                + "-fx-font-size: 30px; -fx-padding: 0; -fx-text-fill: "
                + (solved ? "#BFF6C8;" : "#F5E4F8;"));
        for (int i = 0; i < devices.length; i++) {
            int charge = puzzle.charge(i);
            deviceViews[i].setImage(deviceArt[i][Integer.signum(charge) + 1]);
            chargeLabels[i].setText(formatCharge(charge));
            outlines[i].setVisible(!solved && (i == origin || i == cursor));
            outlines[i].setStroke(i == origin ? ORIGIN_COLOR : CURSOR_COLOR);
            devices[i].setDisable(solved);
            devices[i].setAccessibleText("Dispositivo " + name(i) + ", " + formatCharge(charge));
        }
        int from = origin >= 0 ? origin : lastOrigin;
        int to = origin >= 0 ? cursor : lastDestination;
        updateArrow(from, to);
    }

    private void updateArrow(int from, int to) {
        arrow.getChildren().clear();
        if (solved || from < 0 || to < 0 || from == to) return;
        double direction = to > from ? 1 : -1;
        boolean adjacent = Math.abs(to - from) == 1;
        double start = CENTERS[from] + (adjacent ? direction * 140 : 0);
        double end = CENTERS[to] - (adjacent ? direction * 140 : 0);
        double y = adjacent ? 411 : 584;
        Color color = Color.web("#E5BEEB");
        Line shaft = new Line(start, y, end - direction * 15, y);
        shaft.setStroke(color);
        shaft.setStrokeWidth(10);
        Polygon tip = new Polygon(end, y, end - direction * 25, y - 20,
                end - direction * 25, y + 20);
        tip.setFill(color);
        double middle = (start + end) / 2;
        double iconY = adjacent ? y - 54 : y;
        Circle electron = new Circle(middle, iconY, adjacent ? 34 : 20,
                Color.web("#154778"));
        electron.setStroke(ORIGIN_COLOR);
        electron.setStrokeWidth(4);
        Label symbol = label("e⁻", adjacent ? 39 : 24);
        place(symbol, middle - 36, iconY - 30, 72, 60);
        arrow.getChildren().addAll(shaft, tip, electron, symbol);
    }

    private void moveCursor(int delta) {
        if (solved) return;
        cursor = Math.floorMod(cursor + delta, devices.length);
        if (origin < 0) lastOrigin = lastDestination = -1;
        refresh(status.getText());
    }

    private void confirm() {
        if (solved) exit();
        else choose(cursor);
    }

    public boolean handleKeyPressed(KeyCode key) {
        if (!isOpen()) return false;
        if (key == KeyCode.ESCAPE) exit();
        else if (key == KeyCode.E || key == KeyCode.ENTER || key == KeyCode.SPACE) confirm();
        else if (key == KeyCode.LEFT || key == KeyCode.A) moveCursor(-1);
        else if (key == KeyCode.RIGHT || key == KeyCode.D) moveCursor(1);
        else if (key == KeyCode.R && !solved) restart();
        return true;
    }

    private void exit() {
        Runnable callback = onExit;
        close();
        if (callback != null) callback.run();
    }

    public boolean isOpen() {
        return box.isVisible();
    }

    public void close() {
        box.setVisible(false);
        onSuccess = null;
        onExit = null;
    }
}
