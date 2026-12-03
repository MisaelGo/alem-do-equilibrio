package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.text.TextAlignment;

/** Arte compartilhada: a letra E já está no PNG. */
final class InteractionPromptArt extends Pane {
    static final double WIDTH = 280;
    private final Label textLabel = new Label();

    InteractionPromptArt(ResourceManager resources, String text) {
        Image image = resources.getImage("/images/press_E_hud.png");
        double height = WIDTH * image.getHeight() / image.getWidth();
        ImageView background = new ImageView(image);
        background.setFitWidth(WIDTH);
        background.setPreserveRatio(true);
        background.setSmooth(false);
        textLabel.getStyleClass().add("hud-interaction-text");
        textLabel.setAlignment(Pos.CENTER_LEFT);
        textLabel.setTextAlignment(TextAlignment.LEFT);
        textLabel.setWrapText(true);
        textLabel.setMinSize(0, 0);
        textLabel.setPrefSize(WIDTH * .64, height * .48);
        textLabel.setMaxSize(WIDTH * .64, height * .48);
        textLabel.relocate(WIDTH * .287, height * .26);
        textLabel.setTextOverrun(javafx.scene.control.OverrunStyle.CLIP);
        getChildren().addAll(background, textLabel);
        setMinSize(WIDTH, height);
        setPrefSize(WIDTH, height);
        setMaxSize(WIDTH, height);
        setPrompt(text);
    }
    Label textLabel() { return textLabel; }
    void setPrompt(String text) {
        textLabel.setText(compactText(text));
    }

    static String compactText(String text) {
        return text
                .replace("o Monólito de Coulomb", "monólito")
                .replace("o monólito do Planalto", "monólito")
                .replace("o monólito das Ruínas", "monólito")
                .replace("a bancada de pesquisa", "bancada")
                .replace("o pesquisador", "Vetor");
    }
}
