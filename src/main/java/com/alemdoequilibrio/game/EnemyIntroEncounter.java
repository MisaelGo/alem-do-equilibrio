package com.alemdoequilibrio.game;

import java.util.Objects;

/** Origem de diálogo transitória; não é um objeto registrado no mapa. */
final class EnemyIntroEncounter implements Interactable {
    private final Enemy enemy;
    private final EnemyIntroType type;
    private boolean completed;
    private boolean consumed;

    EnemyIntroEncounter(Enemy enemy) {
        this.enemy = Objects.requireNonNull(enemy);
        this.type = Objects.requireNonNull(EnemyIntroType.of(enemy));
    }

    static EnemyIntroEncounter pending(Enemy enemy, ChapterProgress progress) {
        EnemyIntroType type = EnemyIntroType.of(enemy);
        return type == null || progress.hasSeenEnemyIntro(type) ? null : new EnemyIntroEncounter(enemy);
    }

    boolean complete(ChapterProgress progress) {
        if (completed || consumed) return false;
        completed = true;
        return progress.markEnemyIntroSeen(type);
    }

    Enemy takeReadyEnemy(boolean dialogueOpen) {
        if (dialogueOpen || !completed || consumed) return null;
        consumed = true;
        return enemy.isAlive() ? enemy : null;
    }

    String portraitPath(String speaker) {
        return enemy.getName().equals(speaker) ? type.portraitPath(enemy) : null;
    }

    @Override public String getInteractionName() { return enemy.getName(); }
    @Override public String getDialogueId() { return type.dialogueId(); }
    @Override public double getX() { return 0; }
    @Override public double getY() { return 0; }
    @Override public double getWidth() { return 1; }
    @Override public double getHeight() { return 1; }
}
