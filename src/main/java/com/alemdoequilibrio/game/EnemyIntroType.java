package com.alemdoequilibrio.game;

/** Identidade narrativa independente do nome, ID individual e polaridade. */
public enum EnemyIntroType {
    SPARK("ENEMY_SPARK_INTRO"),
    CHARGE("ENEMY_CHARGE_INTRO"),
    CONDUCTOR("ENEMY_CONDUCTOR_INTRO"),
    DIPOLE("ENEMY_DIPOLE_INTRO");

    private final String dialogueId;
    EnemyIntroType(String dialogueId) { this.dialogueId = dialogueId; }
    public String dialogueId() { return dialogueId; }

    public static EnemyIntroType of(Enemy enemy) {
        if (enemy instanceof WanderingSpark) return SPARK;
        if (enemy instanceof UncontrolledCharge) return CHARGE;
        if (enemy instanceof UnstableConductor) return CONDUCTOR;
        if (enemy instanceof CorruptedDipole) return DIPOLE;
        return null; // O Guardião conserva sua introdução própria.
    }

    public String portraitPath(Enemy enemy) {
        if (of(enemy) != this) return null;
        return EnemyArtwork.portraitPath(enemy);
    }
}
