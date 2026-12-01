package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Questionário apresentado como uma conversa com Íon: mesma moldura,
 * retrato, fonte e instrução inferior das conversas normais.
 *
 * A lógica de pontuação e recompensa permanece no Merchant.
 */
public class QuizController {

    private static final String FONT =
            "-fx-font-family: 'Courier New', monospace;";

    private static final String FRAME_STYLE =
            "-fx-background-color: #F8F8F8;"
            + "-fx-border-color: #000000;"
            + "-fx-border-width: 6px;";

    private static final String OPTION_BASE =
            FONT + "-fx-font-size: 16px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #161616;"
            + "-fx-alignment: center-left;"
            + "-fx-background-radius: 0px;"
            + "-fx-border-radius: 0px;"
            + "-fx-padding: 2px 9px;"
            + "-fx-cursor: hand;";

    private final StackPane quizBox;
    private final Label titleLabel;
    private final Label progressLabel;
    private final Label questionLabel;
    private final Button[] optionButtons;
    private final VBox optionsBox;
    private final ScrollPane contentScroll;
    private final Label feedbackLabel;
    private final Button continueButton;
    private final Label controlHint;

    private List<PhysicsQuestion> currentQuestions;
    private IntConsumer onQuizFinished;
    private int currentQuestionIndex;
    private int correctAnswers;
    private int selectedOptionIndex;
    private boolean answered;
    private boolean showingResult;

    public QuizController(Pane hudLayer, ResourceManager resourceManager) {
        Objects.requireNonNull(hudLayer, "A camada HUD é obrigatória.");
        Objects.requireNonNull(resourceManager, "Recursos do jogo são obrigatórios.");

        ImageView ionPortrait = new ImageView(
                resourceManager.getImage("/images/ion_dialogue.png"));
        ionPortrait.setFitWidth(108);
        ionPortrait.setFitHeight(108);
        ionPortrait.setPreserveRatio(true);
        ionPortrait.setSmooth(false);

        StackPane portraitFrame = new StackPane(ionPortrait);
        portraitFrame.setPrefSize(118, 118);
        portraitFrame.setMinSize(118, 118);
        portraitFrame.setMaxSize(118, 118);
        portraitFrame.setStyle(
                "-fx-background-color: #20262B;"
                + "-fx-border-color: #000000;"
                + "-fx-border-width: 4px;");

        titleLabel = new Label("TESTE DO ÍON");
        titleLabel.setStyle(FONT + "-fx-font-size: 20px;"
                + "-fx-font-weight: bold; -fx-text-fill: #000000;");

        progressLabel = new Label("");
        progressLabel.setStyle(FONT + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold; -fx-text-fill: #555555;");

        questionLabel = new Label("");
        questionLabel.setWrapText(true);
        questionLabel.setMaxWidth(Double.MAX_VALUE);
        questionLabel.setMinHeight(Region.USE_PREF_SIZE);
        questionLabel.setStyle(FONT + "-fx-font-size: 18px;"
                + "-fx-font-weight: bold; -fx-text-fill: #000000;");

        optionButtons = new Button[4];
        optionsBox = new VBox(2);
        optionsBox.setFillWidth(true);

        for (int i = 0; i < optionButtons.length; i++) {
            final int index = i;
            Button option = new Button();
            option.setMaxWidth(Double.MAX_VALUE);
            option.setWrapText(true);
            option.setFocusTraversable(false);
            option.setOnMouseEntered(event -> {
                if (!answered && !showingResult) {
                    selectOption(index);
                }
            });
            option.setOnAction(event -> {
                if (!answered && !showingResult) {
                    selectOption(index);
                    answerQuestion(selectedOptionIndex);
                }
            });
            optionButtons[i] = option;
            optionsBox.getChildren().add(option);
        }

        feedbackLabel = new Label("");
        feedbackLabel.setWrapText(true);
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);
        feedbackLabel.setMaxWidth(Double.MAX_VALUE);
        feedbackLabel.setMinHeight(Region.USE_PREF_SIZE);
        feedbackLabel.setStyle(FONT + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-text-fill: #202020;");

        continueButton = new Button("Continuar »");
        continueButton.setFocusTraversable(false);
        continueButton.setVisible(false);
        continueButton.setManaged(false);
        continueButton.setStyle(FONT + "-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #000000;"
                + "-fx-background-color: #E7EDF0;"
                + "-fx-border-color: #000000;"
                + "-fx-border-width: 2px;"
                + "-fx-padding: 2px 12px;"
                + "-fx-cursor: hand;");
        continueButton.setOnAction(event -> goToNextQuestion());

        VBox textArea = new VBox(2,
                titleLabel, progressLabel, questionLabel,
                optionsBox, feedbackLabel, continueButton);
        textArea.setFillWidth(true);
        textArea.setPadding(new Insets(0, 8, 0, 0));

        contentScroll = new ScrollPane(textArea);
        contentScroll.setFitToWidth(true);
        contentScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        contentScroll.setPannable(false);
        contentScroll.setFocusTraversable(false);
        contentScroll.setPrefViewportWidth(830);
        contentScroll.setMinHeight(0);
        HBox.setHgrow(contentScroll, Priority.ALWAYS);
        contentScroll.setStyle(
                "-fx-background: #F8F8F8;"
                + "-fx-background-color: #F8F8F8;"
                + "-fx-border-width: 0;");

        HBox content = new HBox(18, portraitFrame, contentScroll);
        content.setAlignment(Pos.TOP_LEFT);
        StackPane.setAlignment(content, Pos.TOP_LEFT);
        // Reserva espaço para a instrução inferior sem sobrepor o conteúdo.
        StackPane.setMargin(content, new Insets(0, 0, 18, 0));

        controlHint = new Label("↑/↓ escolher  •  E ou Enter confirmar");
        controlHint.setStyle(FONT + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold; -fx-text-fill: #000000;");
        StackPane.setAlignment(controlHint, Pos.BOTTOM_RIGHT);

        quizBox = new StackPane(content, controlHint);
        quizBox.setPadding(new Insets(15, 24, 15, 20));
        // Mesmas dimensões e posição da caixa de DialogueController.
        quizBox.setPrefSize(1050, 195);
        quizBox.setMinSize(1050, 195);
        quizBox.setMaxSize(1050, 195);
        quizBox.setStyle(FRAME_STYLE);
        quizBox.relocate(115, 505);
        quizBox.setFocusTraversable(true);
        quizBox.setVisible(false);

        hudLayer.getChildren().add(quizBox);
    }

    public void startQuiz(List<PhysicsQuestion> questions,
            IntConsumer onQuizFinished) {
        Objects.requireNonNull(questions, "As perguntas são obrigatórias.");
        if (questions.size() < 4) {
            throw new IllegalArgumentException(
                    "O quiz precisa de pelo menos quatro questões.");
        }
        this.onQuizFinished = Objects.requireNonNull(
                onQuizFinished, "É necessário informar o fim do quiz.");
        currentQuestions = List.copyOf(questions);
        currentQuestionIndex = 0;
        correctAnswers = 0;
        answered = false;
        showingResult = false;
        quizBox.setVisible(true);
        showCurrentQuestion();
        quizBox.requestFocus();
    }

    private void showCurrentQuestion() {
        PhysicsQuestion question = currentQuestions.get(currentQuestionIndex);
        selectedOptionIndex = 0;
        answered = false;
        showingResult = false;

        progressLabel.setText("Pergunta " + (currentQuestionIndex + 1)
                + " de " + currentQuestions.size());
        questionLabel.setText(question.getPrompt());

        optionsBox.setVisible(true);
        optionsBox.setManaged(true);
        String[] options = question.getOptions();
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText((char) ('A' + i) + ") " + options[i]);
            optionButtons[i].setDisable(false);
            optionButtons[i].setVisible(true);
            optionButtons[i].setManaged(true);
        }
        updateOptionStyles();

        feedbackLabel.setText("");
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);
        contentScroll.setVvalue(0);
        continueButton.setVisible(false);
        continueButton.setManaged(false);
        controlHint.setText("↑/↓ escolher  •  E ou Enter confirmar");
    }

    /** Consome o teclado durante o quiz para não mover o herói. */
    public boolean handleKeyPressed(KeyCode key) {
        if (!isOpen()) {
            return false;
        }

        if (!showingResult && !answered) {
            if (key == KeyCode.UP || key == KeyCode.W) {
                selectOption(nextSelection(selectedOptionIndex, -1,
                        optionButtons.length));
                revealOption();
            } else if (key == KeyCode.DOWN || key == KeyCode.S) {
                selectOption(nextSelection(selectedOptionIndex, 1,
                        optionButtons.length));
                revealOption();
            } else if (isConfirmKey(key)) {
                answerQuestion(selectedOptionIndex);
            }
        } else if (isConfirmKey(key)) {
            goToNextQuestion();
        }

        return true;
    }

    static int nextSelection(int current, int delta, int optionCount) {
        if (optionCount <= 0) {
            throw new IllegalArgumentException("A lista de opções está vazia.");
        }
        return Math.floorMod(current + delta, optionCount);
    }

    static boolean isConfirmKey(KeyCode key) {
        return key == KeyCode.E || key == KeyCode.ENTER
                || key == KeyCode.SPACE;
    }

    private void selectOption(int index) {
        if (index < 0 || index >= optionButtons.length) {
            return;
        }
        selectedOptionIndex = index;
        updateOptionStyles();
    }

    private void revealOption() {
        Platform.runLater(() -> {
            if (!isOpen() || answered || showingResult) {
                return;
            }
            quizBox.applyCss();
            quizBox.layout();
            Node target = optionButtons[selectedOptionIndex];
            Node scrollContent = contentScroll.getContent();
            Bounds bounds = scrollContent.sceneToLocal(
                    target.localToScene(target.getBoundsInLocal()));
            double viewportHeight = contentScroll.getViewportBounds().getHeight();
            double overflow = scrollContent.getLayoutBounds().getHeight()
                    - viewportHeight;
            if (overflow <= 0) {
                return;
            }
            double offset = contentScroll.getVvalue() * overflow;
            if (bounds.getMinY() < offset) {
                offset = bounds.getMinY();
            } else if (bounds.getMaxY() > offset + viewportHeight) {
                offset = bounds.getMaxY() - viewportHeight;
            }
            contentScroll.setVvalue(Math.max(0, Math.min(1, offset / overflow)));
        });
    }

    private void updateOptionStyles() {
        for (int i = 0; i < optionButtons.length; i++) {
            boolean selected = i == selectedOptionIndex;
            optionButtons[i].setStyle(OPTION_BASE
                    + (selected
                    ? "-fx-background-color: #E2E9EC;"
                    + "-fx-border-color: #A67B35;"
                    + "-fx-border-width: 0 0 2 0;"
                    : "-fx-background-color: transparent;"
                    + "-fx-border-color: transparent;"
                    + "-fx-border-width: 0 0 2 0;"));
        }
    }

    private void answerQuestion(int selectedIndex) {
        if (!isOpen() || answered || showingResult) {
            return;
        }
        answered = true;
        PhysicsQuestion question = currentQuestions.get(currentQuestionIndex);
        boolean correct = question.isCorrect(selectedIndex);
        if (correct) {
            correctAnswers++;
        }

        for (Button option : optionButtons) {
            option.setDisable(true);
        }

        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
        feedbackLabel.setText((correct ? "✓ Correto! " : "✗ Incorreto. ")
                + question.getFeedbackForOption(selectedIndex));
        feedbackLabel.setStyle(FONT + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + (correct ? "#176A37;" : "#9C2929;"));

        continueButton.setText(
                currentQuestionIndex == currentQuestions.size() - 1
                        ? "Ver resultado »" : "Continuar »");
        continueButton.setVisible(true);
        continueButton.setManaged(true);
        controlHint.setText("Pressione E ou Enter para continuar");
        Platform.runLater(() -> {
            if (isOpen() && answered && !showingResult) {
                contentScroll.setVvalue(1);
            }
        });
        quizBox.requestFocus();
    }

    private void goToNextQuestion() {
        if (!isOpen() || (!answered && !showingResult)) {
            return;
        }
        if (showingResult) {
            IntConsumer callback = onQuizFinished;
            int score = correctAnswers;
            closeQuiz();
            callback.accept(score);
            return;
        }
        if (currentQuestionIndex < currentQuestions.size() - 1) {
            currentQuestionIndex++;
            showCurrentQuestion();
        } else {
            showResult();
        }
        quizBox.requestFocus();
    }

    private void showResult() {
        showingResult = true;
        progressLabel.setText("Resultado final");
        questionLabel.setText("Você acertou " + correctAnswers + " de "
                + currentQuestions.size() + " perguntas.");

        for (Button button : optionButtons) {
            button.setVisible(false);
            button.setManaged(false);
        }
        optionsBox.setVisible(false);
        optionsBox.setManaged(false);
        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
        contentScroll.setVvalue(0);
        feedbackLabel.setText(correctAnswers >= 3
                ? "Você atingiu a pontuação necessária."
                : "Você precisa acertar pelo menos 3 perguntas. "
                + "Converse com Íon novamente para tentar outra vez.");
        feedbackLabel.setStyle(FONT + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-text-fill: #202020;");
        continueButton.setText("Concluir »");
        continueButton.setVisible(true);
        continueButton.setManaged(true);
        controlHint.setText("Pressione E ou Enter para continuar");
    }

    public boolean isOpen() {
        return quizBox.isVisible();
    }

    public void closeQuiz() {
        quizBox.setVisible(false);
        currentQuestions = null;
        currentQuestionIndex = 0;
        correctAnswers = 0;
        selectedOptionIndex = 0;
        answered = false;
        showingResult = false;
        onQuizFinished = null;
    }
}
