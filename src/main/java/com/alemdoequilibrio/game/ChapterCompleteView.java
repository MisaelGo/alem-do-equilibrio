package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

/** Encerramento do primeiro capítulo, sem encerrar a aventura. */
public class ChapterCompleteView {
    private final Scene scene;

    public ChapterCompleteView(Runnable onReturnToExploration) {
        this(onReturnToExploration, onReturnToExploration, new ResourceManager());
    }

    public ChapterCompleteView(Runnable onReturnToExploration, Runnable onMenu, ResourceManager resources) {
        Objects.requireNonNull(onReturnToExploration);
        Objects.requireNonNull(onMenu);
        Objects.requireNonNull(resources);
        Label title = label("ALÉM DO EQUILÍBRIO", 42, "#f3dfaa");
        Label chapter = label("Capítulo I concluído", 30, "#e4f4ef");
        Label fragment = label("◆  Primeiro Fragmento recuperado  ◆", 23, "#e4c67e");
        Label narrative = label("As anomalias começam a ceder. O caminho para casa ainda é um mistério.", 19, "#c4d8db");
        narrative.setWrapText(true);
        narrative.setMaxWidth(620);
        narrative.setAlignment(Pos.CENTER);
        narrative.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        Label continuation = label("A aventura continuará em Eletéria.", 17, "#9bbdbf");
        Button explore = button("Continuar explorando", onReturnToExploration);
        Button menu = button("Voltar ao menu", onMenu);
        HBox actions = new HBox(18, explore, menu);
        actions.setAlignment(Pos.CENTER);
        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(45));
        panel.setMaxWidth(780);
        panel.setMaxHeight(540);
        panel.setStyle("-fx-background-color: #17252e; -fx-border-color: #bba36b; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
        try {
            ImageView emblem = new ImageView(resources.getImage("/images/game_icon.png"));
            emblem.setFitWidth(80);
            emblem.setFitHeight(80);
            emblem.setPreserveRatio(true);
            panel.getChildren().add(emblem);
        } catch (RuntimeException ignored) { }
        panel.getChildren().addAll(title, chapter, fragment, narrative, continuation, actions);
        StackPane root = new StackPane(panel);
        root.setStyle("-fx-background-color: radial-gradient(center 50% 42%, radius 75%, #344c54, #0b141e);");
        scene = new Scene(root, 1280, 720);
    }

    private static Label label(String text, int size, String color) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        return label;
    }

    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #d3bd82; -fx-text-fill: #17252e; -fx-font-size: 17px; -fx-padding: 12 22; -fx-cursor: hand;");
        button.setOnAction(event -> action.run());
        return button;
    }

    public Scene getScene() { return scene; }
}
