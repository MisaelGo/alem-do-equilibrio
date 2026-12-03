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
        return switch (this) {
            case SPARK -> "/images/enemy_battle_wandering_spark.png";
            case CHARGE -> ((UncontrolledCharge) enemy).getChargeType() == ChargeType.POSITIVE
                    ? "/images/enemy_battle_charge_pos.png" : "/images/enemy_battle_charge_neg.png";
            case CONDUCTOR -> "/images/enemy_battle_conductor.png";
            case DIPOLE -> "/images/enemy_battle_dipole.png";
        };
    }
}
