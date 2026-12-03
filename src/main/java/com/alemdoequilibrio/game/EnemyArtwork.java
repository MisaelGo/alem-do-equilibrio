package com.alemdoequilibrio.game;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.Map;
import java.util.WeakHashMap;

/** Seleção visual compartilhada entre mapa, batalha e diálogos. */
final class EnemyArtwork {
    private EnemyArtwork() {}
    private static final Map<Image, Rectangle2D> CONTENT_BOUNDS = new WeakHashMap<>();

    static String spritePath(Enemy enemy) {
        if (enemy instanceof BossEnemy) return "/images/boss_capitulo1.png";
        if (enemy instanceof UnstableConductor) return "/images/condutor_estavel.png";
        if (enemy instanceof CorruptedDipole) return "/images/dipolo_corrompido.png";
        if (enemy instanceof ChargedEnemy charged) {
            return charged.getChargeType() == ChargeType.POSITIVE
                    ? "/images/carga_descontrolada_positiva.png"
                    : "/images/carga_descontrolada_negativa.png";
        }
        return "/images/faisca_errante2.png";
    }

    static String portraitPath(Enemy enemy) {
        if (enemy instanceof BossEnemy) return "/images/boss_capitulo1_dialogue.png";
        if (enemy instanceof UnstableConductor) return "/images/condutor_instavel_dialogue.png";
        if (enemy instanceof CorruptedDipole) return "/images/dipolo_corrompido_dialogue.png";
        if (enemy instanceof ChargedEnemy charged) {
            return charged.getChargeType() == ChargeType.POSITIVE
                    ? "/images/carga_descontrolada_positiva_dialogue.png"
                    : "/images/carga_descontrolada_negativa_dialogue.png";
        }
        return "/images/faisca_errante_dialogues.png";
    }

    static synchronized Rectangle2D contentBounds(Image image) {
        return CONTENT_BOUNDS.computeIfAbsent(image, DialogueController::opaqueBounds);
    }

    /** Ajusta somente a arte; a área lógica do encontro permanece a mesma. */
    static void fitSprite(ImageView view, Image image, double width, double height) {
        if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0)
            throw new IllegalArgumentException("Imagem de inimigo inválida.");
        view.setImage(image);
        view.setViewport(contentBounds(image));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        var bounds = view.getBoundsInLocal();
        view.setLayoutX((width - bounds.getWidth()) / 2);
        view.setLayoutY(height - bounds.getHeight());
    }
}
