package com.alemdoequilibrio.game;

/**
 * Representa o personagem controlado pelo jogador.
 */
public class Hero extends GameCharacter
        implements Damageable, Movable {

    private double x;

    private double y;

    private double speed;

    private float health;

    private final float maxHealth;

    private int
            shieldRounds;

    private int instabilityHits;
    private boolean grounded;
    private boolean observing;

    /*
     * POO 1.3 - Enum:
     * restringe a polaridade do Hero
     * a valores conhecidos.
     */
    private ChargeType chargeType;

    /*
     * POO - Composicao:
     * o Hero cria e possui seu proprio AbilityBook.
     */
    private final AbilityBook
            abilityBook;

    public Hero(
            double x,
            double y,
            double speed) {

        this(
                x,
                y,
                speed,
                100.0f
        );
    }

    public Hero(
            double x,
            double y,
            double speed,
            float health) {

        if (!Float.isFinite(health)
                || health < 0.0f) {

            throw new IllegalArgumentException(
                    "A vida inicial deve ser "
                    + "um valor finito e nao negativo."
            );
        }

        this.x = x;

        this.y = y;

        this.speed = speed;

        this.health = health;

        this.maxHealth = health;

        this.abilityBook =
                new AbilityBook();

        this.chargeType =
                ChargeType.NEUTRAL;

        if (!isAlive()) {

            deactivate();
        }
    }

    @Override
    public void takeDamage(
            float damage) {

        if (!Float.isFinite(damage)
                || damage < 0.0f) {

            throw new IllegalArgumentException(
                    "O dano deve ser um valor "
                    + "finito e nao negativo."
            );
        }

        float actualDamage =
                damage;

        if (damage > 0.0f
                && instabilityHits > 0) {

            actualDamage +=
                    CombatBalance.INSTABILITY_BONUS;

            instabilityHits--;
        }

        if (damage > 0.0f && (grounded || observing) && !isEquipotentialShieldActive()) actualDamage *= CombatBalance.BASIC_GUARD_FACTOR;
        if (damage > 0.0f
                && isEquipotentialShieldActive()) {

            actualDamage *=
                    CombatBalance.SHIELD_DAMAGE_FACTOR;
        }

        health =
                Math.max(
                        0.0f,
                        health
                                - actualDamage
                );

        updateState();
    }

    @Override
    public boolean isAlive() {

        return health > 0.0f;
    }

    @Override
    public void updateState() {

        if (!isAlive()) {

            deactivate();
        }
    }

    @Override
    public void updateMovement(
            double directionX,
            double directionY,
            double deltaTime,
            double maxX,
            double maxY) {

        double length =
                Math.sqrt(
                        directionX
                                * directionX
                                + directionY
                                * directionY
                );

        if (length > 0) {

            directionX /= length;

            directionY /= length;
        }

        double newX =
                x
                + directionX
                * speed
                * deltaTime;

        double newY =
                y
                + directionY
                * speed
                * deltaTime;

        x =
                Math.max(
                        0,
                        Math.min(
                                newX,
                                maxX
                        )
                );

        y =
                Math.max(
                        0,
                        Math.min(
                                newY,
                                maxY
                        )
                );
    }

    public double getX() {

        return x;
    }

    public double getY() {

        return y;
    }

    public float getHealth() {

        return health;
    }

    public float getMaxHealth() {

        return maxHealth;
    }

    /**
     * Define a vida ao restaurar um save.
     */
    public void setHealth(
            float health) {

        if (!Float.isFinite(health)
                || health < 0.0f
                || health > maxHealth) {

            throw new IllegalArgumentException(
                    "A vida deve estar entre 0 e "
                    + maxHealth
                    + "."
            );
        }

        this.health = health;

        instabilityHits = 0;
        grounded = false;
        observing = false;

        shieldRounds = 0;

        if (isAlive()) {

            activate();

        } else {

            deactivate();
        }
    }

    /**
     * Recupera o Hero depois de uma derrota
     * sem perder suas habilidades.
     */
    public void restoreHealth() {

        health = maxHealth;

        instabilityHits = 0;
        grounded = false;
        observing = false;

        shieldRounds = 0;

        if (isAlive()) {

            activate();
        }
    }

    void activateEquipotentialShield() {

        shieldRounds = CombatBalance.SHIELD_ROUNDS;

        instabilityHits = 0;
    }

    void expireEquipotentialShield() {

        shieldRounds = 0;
    }

    public boolean isEquipotentialShieldActive() { return shieldRounds > 0; }
    public int getShieldRounds() { return shieldRounds; }
    void advanceShieldRound() { if (shieldRounds > 0) shieldRounds--; }

    void activateGrounding() { grounded = true; }
    void activateObservationGuard() { observing = true; }
    void expireObservationGuard() { observing = false; }
    public boolean isObservationGuardActive() { return observing; }
    void expireGrounding() { grounded = false; }
    void clearInstability() { instabilityHits = 0; }

    public void markUnstable() {

        if (!isEquipotentialShieldActive()) instabilityHits = CombatBalance.INSTABILITY_HITS;
    }

    public int getInstabilityHits() { return instabilityHits; }

    public boolean isUnstable() {

        return instabilityHits > 0;
    }

    public ChargeType
            getChargeType() {

        return chargeType;
    }

    public void setChargeType(
            ChargeType chargeType) {

        if (chargeType == null) {

            throw new IllegalArgumentException(
                    "A carga do Hero nao pode ser nula."
            );
        }

        this.chargeType =
                chargeType;
    }

    public void learnAbility(
            Ability ability) {

        abilityBook.addAbility(
                ability
        );
    }

    /*
     * POO - Sobrecarga:
     * mesmo nome do metodo anterior,
     * mas com um parametro adicional.
     */
    public void learnAbility(
            Ability ability,
            boolean equipNow) {

        learnAbility(
                ability
        );

        if (equipNow) {

            abilityBook
                    .equipAbility(
                            ability
                    );
        }
    }

    public AbilityBook
            getAbilityBook() {

        return abilityBook;
    }

    /**
     * Utilizado pelo SaveManager antes
     * de restaurar as habilidades.
     */
    public void clearAbilities() {

        abilityBook.clear();
    }

    public void setPosition(
            double x,
            double y) {

        if (!Double.isFinite(x)
                || !Double.isFinite(y)
                || x < 0
                || y < 0) {

            throw new IllegalArgumentException(
                    "A posicao deve ser valida."
            );
        }

        this.x = x;

        this.y = y;
    }
}