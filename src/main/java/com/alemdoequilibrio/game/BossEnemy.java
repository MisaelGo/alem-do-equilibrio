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
    private int mistakes;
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
            int before = mistakes;
            feedback = phase == Phase.POLARITY ? "Pulso sem repulsão efetiva." : "Pulso sem bônus nesta fase.";
            takeDamage(8);
            if (phase == Phase.POLARITY && !demonstrated && mistakes == before) mistakes++;
        }
    }

    void receiveImpulse(ChargeType charge) {
        boolean correct = favorableField(charge);
        int before = mistakes;
        if (correct) {
            demonstrated = true;
            feedback = "Força na direção do Guardião! Impulso amplificado.";
        } else {
            feedback = phase == Phase.FIELD ? "Impulso sem força favorável." : "Impulso sem bônus nesta fase.";
        }
        takeDamage(correct ? 24 : 10);
        if (!correct && phase == Phase.FIELD && !demonstrated && mistakes == before) mistakes++;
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
        float allowed = Math.min(actual, Math.max(0, getHealth() - floor));
        super.takeDamage(allowed);
        if (allowed < damage && phase != Phase.POTENTIAL && !demonstrated) {
            mistakes++;
            feedback = protectionHint();
        } else if (phase == Phase.POTENTIAL && cycle != PotentialCycle.VULNERABLE && damage > 0) {
            feedback = "Proteção ativa. Aguarde uma abertura.";
        }
        if (phase != Phase.POTENTIAL && getHealth() <= floor + 0.0001f && demonstrated) {
            phase = phase == Phase.POLARITY ? Phase.FIELD : Phase.POTENTIAL;
            demonstrated = false;
            mistakes = 0;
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
                if (!skipAttack) hero.takeDamage(7);
                skipAttack = false;
                chargeType = chargeType == ChargeType.POSITIVE ? ChargeType.NEGATIVE : ChargeType.POSITIVE;
            }
            case FIELD -> {
                hero.takeDamage(hero.getChargeType() == ChargeType.NEUTRAL ? 6 : 8);
                fieldDirection = fieldDirection == FieldDirection.LEFT ? FieldDirection.RIGHT : FieldDirection.LEFT;
            }
            case POTENTIAL -> {
                switch (cycle) {
                    case PREPARATION -> {
                        cycle = PotentialCycle.DISCHARGE;
                        feedback = "Descarga iminente!";
                    }
                    case DISCHARGE -> {
                        boolean guarded = hero.isEquipotentialShieldActive();
                        hero.takeDamage(CombatBalance.BOSS_DISCHARGE);
                        if (guarded && hero.isAlive()) {
                            demonstrated = true;
                            cycle = PotentialCycle.VULNERABLE;
                            feedback = "Descarga resistida! Contra-ataque agora.";
                        } else {
                            if (hero.isAlive()) hero.markUnstable();
                            mistakes++;
                            cycle = PotentialCycle.PREPARATION;
                            feedback = "Descarga liberada. Instabilidade elétrica!";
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

    public String protectionHint() {
        return switch (phase) {
            case POLARITY -> demonstrated ? "Polaridade demonstrada." : mistakes >= 2 ? "Limite 2/3: Pulso com a mesma carga." : "Limite 2/3: proteção ativa.";
            case FIELD -> demonstrated ? "Campo demonstrado." : mistakes >= 2 ? "Limite 1/3: Impulso com força à direita." : "Limite 1/3: proteção ativa.";
            case POTENTIAL -> cycle == PotentialCycle.VULNERABLE ? "Vulnerável." : mistakes >= 2 ? "Protegido: use Escudo na descarga." : "Proteção ativa.";
        };
    }
    public boolean needsExplicitHint() { return mistakes >= 2; }
    public Phase getPhase() { return phase; }
    public ChargeType getChargeType() { return chargeType; }
    public FieldDirection getFieldDirection() { return fieldDirection; }
    public PotentialCycle getPotentialCycle() { return cycle; }
    public boolean isPotentialShieldActive() { return phase == Phase.POTENTIAL && cycle != PotentialCycle.VULNERABLE; }
    public boolean isMechanicDemonstrated() { return demonstrated; }
    public String getFeedback() { return feedback; }
}
