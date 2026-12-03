package com.alemdoequilibrio.game;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/** Encerramento cinematográfico: tela preta, narração e retorno automático ao menu. */
public class ChapterCompleteView {
    // Os três identificadores preservam os marcos narrativos dos saves existentes.
    private static final List<String> STAGES = List.of(
            "FINAL_WHITE_EXIT", "CHAPTER_EPILOGUE", "NEXT_CHAPTER_MESSAGE");
    private final DialogueRepository dialogues = new DialogueRepository();
    private final StackPane root = new StackPane();
    private final ImageView lastFrame = new ImageView();
    private final Label text = new Label();
    private final Scene scene;
    private SequentialTransition sequence;

    public ChapterCompleteView() {
        root.setStyle("-fx-background-color: black;");
        root.setPadding(Insets.EMPTY);
        lastFrame.setPreserveRatio(false);
        lastFrame.fitWidthProperty().bind(root.widthProperty());
        lastFrame.fitHeightProperty().bind(root.heightProperty());
        text.setWrapText(true);
        text.setAlignment(Pos.CENTER);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setTextFill(Color.WHITE);
        text.setMouseTransparent(true);
        text.maxWidthProperty().bind(root.widthProperty().multiply(.78));
        text.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 30px;");
        text.setOpacity(0);
        root.getChildren().addAll(lastFrame, text);
        scene = new Scene(root, 1280, 720, Color.BLACK);
    }

    static List<String> narrationForStage(DialogueRepository repo, int stage) {
        return repo.getDialogue(STAGES.get(stage)).stream().map(DialogueLine::getText).toList();
    }

    public void start(Image previousScene, int completedStages, Runnable onBlack,
            IntConsumer onStageCompleted, Runnable onFinished) {
        Objects.requireNonNull(onBlack);
        Objects.requireNonNull(onStageCompleted);
        Objects.requireNonNull(onFinished);
        if (completedStages < 0 || completedStages > STAGES.size())
            throw new IllegalArgumentException("Etapa final inválida");
        stop();
        lastFrame.setImage(previousScene);
        lastFrame.setOpacity(previousScene == null ? 0 : 1);
        text.setText("");
        text.setOpacity(0);
        sequence = new SequentialTransition();

        FadeTransition blackout = fade(lastFrame, 1.3, 0);
        blackout.setOnFinished(event -> {
            lastFrame.setImage(null);
            onBlack.run();
        });
        sequence.getChildren().add(blackout);
        sequence.getChildren().add(new PauseTransition(Duration.seconds(.7)));

        for (int stage = completedStages; stage < STAGES.size(); stage++) {
            for (String line : narrationForStage(dialogues, stage)) {
                double readingSeconds = Math.max(3.5, line.trim().split("\\s+").length / 2.7 + .7);
                addCaption(line, readingSeconds, false);
            }
            final int index = stage;
            PauseTransition milestone = new PauseTransition(Duration.millis(100));
            milestone.setOnFinished(event -> onStageCompleted.accept(index));
            sequence.getChildren().add(milestone);
        }
        addCaption("FIM DE JOGO", 4, true);
        sequence.getChildren().add(new PauseTransition(Duration.seconds(.5)));
        sequence.setOnFinished(event -> onFinished.run());
        sequence.playFromStart();
    }

    private void addCaption(String line, double seconds, boolean endTitle) {
        PauseTransition prepare = new PauseTransition(Duration.millis(200));
        prepare.setOnFinished(event -> {
            text.setText(line);
            text.setStyle(endTitle
                    ? "-fx-font-family: 'Georgia'; -fx-font-size: 48px; -fx-font-weight: bold;"
                    : "-fx-font-family: 'Georgia'; -fx-font-size: 30px;");
            text.setOpacity(0);
        });
        sequence.getChildren().addAll(prepare, fade(text, .8, 1),
                new PauseTransition(Duration.seconds(seconds)), fade(text, .8, 0));
    }

    private static FadeTransition fade(javafx.scene.Node node, double seconds, double target) {
        FadeTransition transition = new FadeTransition(Duration.seconds(seconds), node);
        transition.setToValue(target);
        return transition;
    }

    public void stop() {
        if (sequence != null) {
            sequence.stop();
            sequence = null;
        }
        lastFrame.setImage(null);
        text.setOpacity(0);
    }

    public Scene getScene() { return scene; }
}
