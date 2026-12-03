package com.alemdoequilibrio.game;

/** Guardião em três estágios obrigatórios. A proteção é uma regra do jogo. */
public class BossEnemy extends Enemy {
    public enum Phase { POLARITY, FIELD, POTENTIAL }
    public enum FieldDirection { LEFT, RIGHT }
    public enum PotentialCycle { PREPARATION, DISCHARGE, VULNERABLE }
    private final float maxHealth;
    private Phase phase = Phase.POLARITY;
    private ChargeType chargeType = ChargeType.POSITIVE;
    private FieldDirection fieldDirection = FieldDirection.LEFT;
    private PotentialCycle cycle = PotentialCycle.PREPARATION;
    private boolean demonstrated;
    private boolean skipAttack;
    private boolean newPhase;
    private String feedback = "Identifique a polaridade do Guardião.";

    public BossEnemy(int enemyId, String name, int level, float health) {
        super(enemyId, name, level, health);
        maxHealth = health;
    }

    public boolean matchesPolarity(ChargeType charge) {
        return phase == Phase.POLARITY && charge != ChargeType.NEUTRAL && charge == chargeType;
    }

    /** Herói à esquerda, Guardião à direita: a força favorável aponta à direita. */
    public boolean favorableField(ChargeType charge) {
        int e = fieldDirection == FieldDirection.RIGHT ? 1 : -1;
        return phase == Phase.FIELD && charge.getSignValue() * e > 0;
    }

    void receivePulse(ChargeType charge) {
        if (matchesPolarity(charge)) {
            demonstrated = true;
            skipAttack = true;
            feedback = "Repulsão correta! Proteção rompida; ataque interrompido.";
            takeDamage(18);
        } else {
            feedback = "Pulso sem repulsão efetiva. Observe o sinal da carga.";
            takeDamage(8);
        }
    }

    void receiveImpulse(ChargeType charge) {
        boolean correct = favorableField(charge);
        if (correct) {
            demonstrated = true;
            feedback = "F = qE: força favorável! Impulso amplificado.";
        } else {
            feedback = "Impulso comum. A força deve apontar para o Guardião.";
        }
        takeDamage(correct ? 26 : 12);
    }

    @Override public void takeDamage(float damage) {
        if (!Float.isFinite(damage) || damage < 0) throw new IllegalArgumentException("Dano inválido.");
        float floor = switch (phase) {
            case POLARITY -> maxHealth * 2 / 3;
            case FIELD -> maxHealth / 3;
            case POTENTIAL -> demonstrated && cycle == PotentialCycle.VULNERABLE ? 0 : Math.min(1, maxHealth / 3);
        };
        float actual = damage;
        if (phase == Phase.POTENTIAL && cycle != PotentialCycle.VULNERABLE) actual *= 0.25f;
        super.takeDamage(Math.min(actual, Math.max(0, getHealth() - floor)));
        if (phase != Phase.POTENTIAL && getHealth() <= floor + 0.0001f && demonstrated) {
            phase = phase == Phase.POLARITY ? Phase.FIELD : Phase.POTENTIAL;
            demonstrated = false;
            cycle = PotentialCycle.PREPARATION;
            newPhase = true;
            feedback = phase == Phase.FIELD ? "Estágio 2: observe a direção do campo."
                    : "Estágio 3: prepare-se para a descarga.";
        }
    }

    @Override public void performTurn(Hero hero) {
        validateTurnTarget(hero);
        if (!canPerformTurn(hero)) return;
        if (newPhase) {
            newPhase = false;
            skipAttack = false;
            return;
        }
        switch (phase) {
            case POLARITY -> {
                if (!skipAttack) hero.takeDamage(9);
                skipAttack = false;
                chargeType = chargeType == ChargeType.POSITIVE ? ChargeType.NEGATIVE : ChargeType.POSITIVE;
            }
            case FIELD -> {
                hero.takeDamage(10);
                fieldDirection = fieldDirection == FieldDirection.LEFT ? FieldDirection.RIGHT : FieldDirection.LEFT;
            }
            case POTENTIAL -> {
                switch (cycle) {
                    case PREPARATION -> {
                        cycle = PotentialCycle.DISCHARGE;
                        feedback = "Descarga iminente! Use o Escudo Equipotencial agora.";
                    }
                    case DISCHARGE -> {
                        boolean guarded = hero.isEquipotentialShieldActive();
                        hero.takeDamage(24);
                        if (guarded && hero.isAlive()) {
                            demonstrated = true;
                            cycle = PotentialCycle.VULNERABLE;
                            feedback = "Descarga resistida! Contra-ataque agora.";
                        } else {
                            cycle = PotentialCycle.PREPARATION;
                            feedback = "Descarga liberada. Uma nova preparação começou.";
                        }
                    }
                    case VULNERABLE -> {
                        cycle = PotentialCycle.PREPARATION;
                        feedback = "Proteção restaurada. Prepare o próximo escudo.";
                    }
                }
            }
        }
    }

    public Phase getPhase() { return phase; }
    public ChargeType getChargeType() { return chargeType; }
    public FieldDirection getFieldDirection() { return fieldDirection; }
    public PotentialCycle getPotentialCycle() { return cycle; }
    public boolean isPotentialShieldActive() { return phase == Phase.POTENTIAL && cycle != PotentialCycle.VULNERABLE; }
    public boolean isMechanicDemonstrated() { return demonstrated; }
    public String getFeedback() { return feedback; }
}
