package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Desafio de Mara no mesmo espaço visual dos diálogos. */
public final class ChargeBalanceController {
    private static final String FONT = "-fx-font-family: 'Courier New', monospace;";
    private static final String BUTTON = FONT
            + "-fx-font-weight: bold; -fx-font-size: 14px;"
            + "-fx-background-radius: 0; -fx-border-radius: 0;"
            + "-fx-border-width: 2px; -fx-cursor: hand;";
    private final ChargeBalancePuzzle puzzle = new ChargeBalancePuzzle();
    private final StackPane box;
    private final Label instruction = label("", 14);
    private final Label status = label("", 14);
    private final Button[] devices = new Button[ChargeBalancePuzzle.DEVICE_COUNT];
    private final Button finish = new Button("Sair");
    private final Button reset = new Button("Reiniciar");
    private Runnable onSuccess;
    private Runnable onExit;
    private int origin = -1;
    private int cursor;
    private boolean solved;

    public ChargeBalanceController(Pane hud, ResourceManager resources) {
        ImageView portrait = new ImageView(resources.getImage("/images/mara_dialogue.png"));
        portrait.setFitWidth(108);
        portrait.setFitHeight(108);
        portrait.setPreserveRatio(true);
        portrait.setSmooth(false);
        StackPane frame = new StackPane(portrait);
        frame.setMinSize(118, 118);
        frame.setPrefSize(118, 118);
        frame.setMaxSize(118, 118);
        frame.setStyle("-fx-background-color: #20262B;"
                + "-fx-border-color: black; -fx-border-width: 4px;");

        HBox cards = new HBox(10);
        for (int i = 0; i < devices.length; i++) {
            final int device = i;
            Button button = new Button();
            button.setPrefSize(180, 45);
            button.setFocusTraversable(false);
            button.setOnAction(event -> choose(device));
            devices[i] = button;
            cards.getChildren().add(button);
        }

        reset.setStyle(BUTTON + "-fx-background-color: #E7EDF0; -fx-border-color: black;");
        reset.setFocusTraversable(false);
        reset.setOnAction(event -> restart());
        finish.setStyle(BUTTON + "-fx-background-color: #E7EDF0; -fx-border-color: black;");
        finish.setFocusTraversable(false);
        finish.setOnAction(event -> exit());
        HBox actions = new HBox(10, reset, finish);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(3, label("MARA — RESTAURANDO O EQUILÍBRIO", 20),
                instruction, cards, status, actions);
        HBox content = new HBox(18, frame, text);
        content.setAlignment(Pos.TOP_LEFT);
        box = new StackPane(content);
        box.setAlignment(Pos.TOP_LEFT);
        box.setPadding(new Insets(15, 24, 15, 20));
        box.setPrefSize(1050, 195);
        box.setMinSize(1050, 195);
        box.setMaxSize(1050, 195);
        box.relocate(115, 505);
        box.setStyle("-fx-background-color: #F8F8F8;"
                + "-fx-border-color: black; -fx-border-width: 6px;");
        box.setFocusTraversable(true);
        box.setVisible(false);
        hud.getChildren().add(box);
    }

    private static Label label(String value, int size) {
        Label label = new Label(value);
        label.setStyle(FONT + "-fx-font-size: " + size
                + "px; -fx-font-weight: bold; -fx-text-fill: #161616;");
        return label;
    }

    public void open(Runnable onSuccess, Runnable onExit) {
        this.onSuccess = onSuccess;
        this.onExit = onExit;
        restart();
        box.setVisible(true);
        box.toFront();
        box.requestFocus();
    }

    private void restart() {
        puzzle.reset();
        origin = -1;
        cursor = 0;
        solved = false;
        finish.setText("Sair (ESC)");
        reset.setDisable(false);
        refresh("Carga total: 0e | Neutralize A, B e C.");
    }

    private void choose(int device) {
        if (solved) {
            return;
        }
        cursor = device;
        if (origin == -1) {
            origin = device;
            refresh("Origem: " + name(device) + " | Escolha o destino do elétron.");
        } else if (origin == device) {
            origin = -1;
            refresh("Seleção cancelada. Escolha a origem.");
        } else if (puzzle.transferElectron(origin, device)) {
            origin = -1;
            if (puzzle.isBalanced()) {
                solved = true;
                reset.setDisable(true);
                finish.setText("Concluir »");
                refresh("Equilíbrio restaurado! A carga total permaneceu 0e.");
                onSuccess.run();
            } else {
                refresh("Elétron transferido. Carga total: " + puzzle.totalCharge() + "e.");
            }
        } else {
            origin = -1;
            refresh("Esse dispositivo não possui elétrons para transferir.");
        }
    }

    private static String name(int device) {
        return String.valueOf((char) ('A' + device));
    }

    private void refresh(String message) {
        instruction.setText(solved ? "Pressione E ou Enter para concluir."
                : origin < 0 ? "Selecione a origem do elétron (←/→ e E, ou clique)."
                : "Selecione o destino do elétron (←/→ e E, ou clique).");
        for (int i = 0; i < devices.length; i++) {
            int charge = puzzle.charge(i);
            String sign = charge > 0 ? "+" + charge : String.valueOf(charge);
            devices[i].setText(name(i) + "  " + sign + "e  "
                    + (charge == 0 ? "Neutro" : charge > 0 ? "Positivo" : "Negativo"));
            String color = charge == 0 ? "#D4EDDB" : charge > 0 ? "#F5D8D4" : "#D9E8F7";
            devices[i].setStyle(BUTTON + "-fx-background-color: " + color
                    + "; -fx-border-color: "
                    + (i == origin ? "#A67B35" : i == cursor ? "#34698A" : "#000000") + ";");
            devices[i].setDisable(solved);
        }
        status.setText(message);
    }

    public boolean handleKeyPressed(KeyCode key) {
        if (!isOpen()) {
            return false;
        }
        if (key == KeyCode.ESCAPE) {
            exit();
        } else if (key == KeyCode.E || key == KeyCode.ENTER || key == KeyCode.SPACE) {
            if (solved) {
                exit();
            } else {
                choose(cursor);
            }
        } else if (!solved && (key == KeyCode.LEFT || key == KeyCode.A
                || key == KeyCode.RIGHT || key == KeyCode.D)) {
            cursor = Math.floorMod(cursor + (key == KeyCode.LEFT || key == KeyCode.A ? -1 : 1),
                    devices.length);
            refresh(status.getText());
        } else if (!solved && key == KeyCode.R) {
            restart();
        }
        return true;
    }

    private void exit() {
        Runnable callback = onExit;
        close();
        if (callback != null) {
            callback.run();
        }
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
