package com.alemdoequilibrio.game;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.alemdoequilibrio.core.ResourceManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Controla a sequência e a exibição dos diálogos.
 */
public class DialogueController {

    private static final String HERO_PORTRAIT =
            "/images/hero_dialogue.png";

    private static final String NILO_PORTRAIT =
            "/images/nilo_dialogue.png";

    private static final String ION_PORTRAIT =
            "/images/ion_dialogue.png";

    private static final String ELIA_PORTRAIT =
            "/images/elia_dialogue.png";

    private static final String VETOR_PORTRAIT =
            "/images/vetor_dialogue.png";

    private static final String SERA_PORTRAIT = "/images/sera_dialogue.png";
    private static final String GUARDIAN_PORTRAIT = "/images/boss_capitulo1_dialogue.png";

    private static final String MARA_PORTRAIT =
            "/images/mara_dialogue.png";

    private final Label speakerLabel;

    private final Label dialogueLabel;

    private final Label continueLabel;

    private final ImageView portraitView;

    private final StackPane portraitFrame;

    private final StackPane dialogueBox;
    private final VBox textArea;

    private final ResourceManager
            resourceManager;

    private final DialogueRepository
            dialogueRepository;

    private final Consumer<Interactable>
            onDialogueCompleted;

    private Interactable currentInteractable;

    private List<DialogueLine> currentLines;

    private int currentLineIndex;

    public DialogueController(
            Pane hudLayer,
            ResourceManager resourceManager,
            DialogueRepository dialogueRepository,
            Consumer<Interactable>
                    onDialogueCompleted) {

        Objects.requireNonNull(
                hudLayer
        );

        this.resourceManager =
                Objects.requireNonNull(
                        resourceManager
                );

        this.dialogueRepository =
                Objects.requireNonNull(
                        dialogueRepository
                );

        this.onDialogueCompleted =
                Objects.requireNonNull(
                        onDialogueCompleted
                );

        portraitView =
                new ImageView();

        portraitView.setFitWidth(
                108
        );

        portraitView.setFitHeight(
                108
        );

        portraitView.setPreserveRatio(
                true
        );

        portraitView.setSmooth(
                false
        );

        portraitFrame =
                new StackPane(
                        portraitView
                );

        portraitFrame.setPrefSize(
                118,
                118
        );

        portraitFrame.setMinSize(
                118,
                118
        );

        portraitFrame.setMaxSize(
                118,
                118
        );

        portraitFrame.setStyle(
                "-fx-background-color: #20262B;"
                + "-fx-border-color: #000000;"
                + "-fx-border-width: 4px;"
        );

        speakerLabel =
                new Label("");

        speakerLabel.setTextFill(
                Color.BLACK
        );

        speakerLabel.setStyle(
                "-fx-font-family: 'Courier New', monospace;"
                + "-fx-font-size: 20px;"
                + "-fx-font-weight: bold;"
        );

        dialogueLabel =
                new Label("");

        dialogueLabel.setTextFill(
                Color.BLACK
        );

        dialogueLabel.setWrapText(
                true
        );

        dialogueLabel.setMaxWidth(
                Double.MAX_VALUE
        );

        /*
         * Mantém a altura necessária para todas as linhas
         * quebradas e evita o "..." no fim de falas maiores.
         */
        dialogueLabel.setMinHeight(
                Region.USE_PREF_SIZE
        );

        dialogueLabel.setStyle(
                "-fx-font-family: 'Courier New', monospace;"
                + "-fx-font-size: 19px;"
                + "-fx-font-weight: bold;"
        );

        textArea =
                new VBox(
                        5,
                        speakerLabel,
                        dialogueLabel
                );

        textArea.setAlignment(
                Pos.TOP_LEFT
        );

        textArea.setPadding(
                new Insets(
                        0,
                        0,
                        28,
                        0
                )
        );

        textArea.setMinWidth(0);
        HBox.setHgrow(
                textArea,
                Priority.ALWAYS
        );

        HBox dialogueContent =
                new HBox(
                        18,
                        portraitFrame,
                        textArea
                );

        dialogueContent.setAlignment(
                Pos.TOP_LEFT
        );

        continueLabel =
                new Label(
                        "Pressione E para continuar"
                );

        continueLabel.setTextFill(
                Color.BLACK
        );

        continueLabel.setStyle(
                "-fx-font-family: 'Courier New', monospace;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
        );

        StackPane.setAlignment(
                dialogueContent,
                Pos.TOP_LEFT
        );

        StackPane.setAlignment(
                continueLabel,
                Pos.BOTTOM_RIGHT
        );

        dialogueBox =
                new StackPane(
                        dialogueContent,
                        continueLabel
                );

        dialogueBox.setPrefSize(
                1050,
                195
        );

        dialogueBox.setPadding(
                new Insets(
                        15,
                        24,
                        15,
                        20
                )
        );

        dialogueBox.setStyle(
                "-fx-background-color: #F8F8F8;"
                + "-fx-border-color: #000000;"
                + "-fx-border-width: 6px;"
        );

        dialogueBox.relocate(
                115,
                505
        );

        dialogueBox.setVisible(
                false
        );

        hidePortrait();

        hudLayer.getChildren().add(
                dialogueBox
        );
    }

    /**
     * Inicia um diálogo associado
     * a um objeto interagível.
     */
    public boolean hasDialogue(String id) { return dialogueRepository.hasDialogue(id); }

    public void startDialogue(
            Interactable interactable) {

        Objects.requireNonNull(
                interactable
        );

        currentInteractable =
                interactable;

        startDialogueById(
                interactable
                        .getDialogueId()
        );
    }

    /**
     * Inicia um diálogo diretamente pelo ID.
     *
     * É usado em cenas que não dependem
     * de interação com NPC, como a introdução.
     */
    public void startDialogue(
            String dialogueId) {

        currentInteractable =
                null;

        startDialogueById(
                dialogueId
        );
    }

    /** Diálogo alternativo que preserva a identidade e a área do interlocutor. */
    public void startDialogue(String dialogueId, Interactable source) {
        Objects.requireNonNull(source);
        startDialogue(new SceneryInteractable(source.getInteractionName(), dialogueId,
                source.getX(), source.getY(), source.getWidth(), source.getHeight()));
    }

    static String resolveSpeaker(String speaker, Interactable source) {
        if (speaker == null || !"Soldado".equalsIgnoreCase(speaker.trim()) || source == null) return speaker;
        return switch (source.getDialogueId()) {
            case "PROTON_SOLDIER" -> "Soldado Próton";
            case "ELECTRON_SOLDIER" -> "Soldado Elétron";
            default -> switch (source.getInteractionName().trim().toLowerCase(java.util.Locale.ROOT)) {
            case "soldado próton" -> "Soldado Próton";
                case "soldado elétron" -> "Soldado Elétron";
                default -> speaker;
            };
        };
    }

    private void startDialogueById(
            String dialogueId) {

        if (dialogueId == null
                || dialogueId.isBlank()) {

            throw new IllegalArgumentException(
                    "O ID do diálogo não pode ser vazio."
            );
        }

        currentLines =
                dialogueRepository
                        .getDialogue(
                                dialogueId
                        );

        currentLines = identifySoldier(currentLines, currentInteractable);
        currentLineIndex = 0;

        if (currentLines.isEmpty()) {

            closeDialogue();

            return;
        }

        showCurrentLine();

        dialogueBox.setVisible(
                true
        );
    }

    // Contrato funcional: o renderizador recebe o nome real do interlocutor.
    static List<DialogueLine> identifySoldier(List<DialogueLine> lines, Interactable source) {
        if (source == null) return lines;
        String name = source.getInteractionName();
        if (source instanceof NPC npc) name = npc.getName();
        if (!"Soldado Próton".equals(name) && !"Soldado Elétron".equals(name)) return lines;
        final String speaker = name;
        return lines.stream().map(line -> "Soldado".equalsIgnoreCase(line.getSpeaker())
                ? new DialogueLine(speaker, line.getText()) : line).toList();
    }

    public boolean advanceDialogue() {

        if (!isOpen()) {

            return false;
        }

        currentLineIndex++;

        if (currentLineIndex
                >= currentLines.size()) {

            Interactable completed =
                    currentInteractable;

            closeDialogue();

            onDialogueCompleted.accept(
                    completed
            );

            return false;
        }

        showCurrentLine();

        return true;
    }

    private void showCurrentLine() {

        DialogueLine line =
                currentLines.get(
                        currentLineIndex
                );

        String speaker =
                resolveSpeaker(line.getSpeaker(), currentInteractable);

        /*
         * Narração continua sem nome e sem retrato.
         */
        if ("Narração".equalsIgnoreCase(
                speaker
        )) {

            speakerLabel.setVisible(
                    false
            );

            speakerLabel.setManaged(
                    false
            );

            hidePortrait();

            dialogueLabel.setText(line.getText());
            fitDialogueBox();

            return;
        }

        speakerLabel.setText(
                speaker
        );

        speakerLabel.setVisible(
                true
        );

        speakerLabel.setManaged(
                true
        );

        updatePortrait(
                speaker
        );

        dialogueLabel.setText(line.getText());
        fitDialogueBox();
    }

    private void fitDialogueBox() {
        dialogueBox.applyCss();
        double width = 1050 - dialogueBox.getInsets().getLeft() - dialogueBox.getInsets().getRight()
                - (portraitFrame.isManaged() ? 136 : 0);
        double height = Math.max(195, Math.ceil(textArea.prefHeight(width) + dialogueBox.getInsets().getTop()
                + dialogueBox.getInsets().getBottom() + 8));
        dialogueBox.setPrefSize(1050, height);
        dialogueBox.resizeRelocate(115, 700 - height, 1050, height);
    }

    private void updatePortrait(
            String speaker) {

        String portraitPath = currentInteractable instanceof EnemyIntroEncounter encounter
                ? encounter.portraitPath(speaker) : null;
        if (portraitPath == null) portraitPath = getPortraitPath(speaker);

        if (portraitPath == null || DialogueController.class.getResource(portraitPath) == null) {

            hidePortrait();

            return;
        }

        var image = resourceManager.getImage(portraitPath);
        portraitView.setViewport(null);
        if (VETOR_PORTRAIT.equals(portraitPath) || SERA_PORTRAIT.equals(portraitPath) || GUARDIAN_PORTRAIT.equals(portraitPath) || currentInteractable instanceof EnemyIntroEncounter) {
            // Recorta somente margens alfa; mantém a proporção e os pixels originais.
            portraitView.setViewport(currentInteractable instanceof EnemyIntroEncounter
                    ? EnemyArtwork.contentBounds(image) : opaqueBounds(image));
        }
        portraitView.setImage(image);

        portraitFrame.setVisible(
                true
        );

        portraitFrame.setManaged(
                true
        );
    }

    static javafx.geometry.Rectangle2D opaqueBounds(javafx.scene.image.Image image) {
        var pixels = image.getPixelReader();
        int width = (int) image.getWidth(), height = (int) image.getHeight();
        if (pixels == null) return new javafx.geometry.Rectangle2D(0, 0, width, height);
        int left = width, top = height, right = -1, bottom = -1;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            if ((pixels.getArgb(x, y) >>> 24) > 16) {
                left = Math.min(left, x); top = Math.min(top, y);
                right = Math.max(right, x); bottom = Math.max(bottom, y);
            }
        }
        if (right < left) return new javafx.geometry.Rectangle2D(0, 0, width, height);
        return new javafx.geometry.Rectangle2D(left, top, right - left + 1, bottom - top + 1);
    }

    static String getPortraitPath(
            String speaker) {

        if (speaker == null) {

            return null;
        }

        String normalized =
                speaker
                        .trim()
                        .toLowerCase(java.util.Locale.ROOT);

        return switch (normalized) {

            case "herói",
                 "heroi" ->
                    HERO_PORTRAIT;

            case "nilo" ->
                    NILO_PORTRAIT;

            case "íon",
                 "ion" ->
                    ION_PORTRAIT;

            case "élia",
                 "elia" ->
                    ELIA_PORTRAIT;

            case "vetor" ->
                    VETOR_PORTRAIT;

            case "mara" ->
                    MARA_PORTRAIT;

            case "sera" ->
                    SERA_PORTRAIT;

            case "guardião", "guardiao", "guardião da ruptura", "guardiao da ruptura" -> GUARDIAN_PORTRAIT;

            case "soldado próton" ->
                    "/images/proton_soldier_dialogue.png";

            case "soldado elétron" ->
                    "/images/electron_soldier_dialogue.png";

            default ->
                    null;
        };
    }

    private void hidePortrait() {

        portraitView.setImage(
                null
        );

        portraitFrame.setVisible(
                false
        );

        portraitFrame.setManaged(
                false
        );
    }

    public void closeDialogue() {

        dialogueBox.setVisible(
                false
        );

        hidePortrait();

        currentInteractable =
                null;

        currentLines =
                null;

        currentLineIndex = 0;
    }

    public boolean isOpen() {

        return dialogueBox.isVisible();
    }
}
