package com.alemdoequilibrio.game;

/** Valores de jogo inspirados em eletrostática, não leis de dano físico. */
public final class CombatBalance {
    private CombatBalance() {}
    public static final float BASIC = 14, BASIC_OPPOSITE = 19, BASIC_SAME = 11;
    public static final float PULSE_MATCH = 12, PULSE_OTHER = 6;
    public static final float IMPULSE_MATCH = 26, IMPULSE_OTHER = 18;
    public static final float SHIELD_DAMAGE_FACTOR = .20f, BASIC_GUARD_FACTOR = .50f;
    public static final int SHIELD_ROUNDS = 2, INSTABILITY_HITS = 2;
    public static final float INSTABILITY_BONUS = 4, BOSS_DISCHARGE = 25;
    public static final float WET_WOOD = 8, EXPOSED_METAL = 16;
    public static final float REGULAR_HEAL_FRACTION = .50f;
    public static ChargeType enemyCharge(Enemy enemy) {
        if (enemy instanceof BossEnemy b && b.getPhase() == BossEnemy.Phase.POLARITY) return b.getChargeType();
        if (enemy instanceof ChargedEnemy c) return c.getChargeType();
        return ChargeType.NEUTRAL;
    }
    public static boolean same(ChargeType a, ChargeType b) {
        return a != ChargeType.NEUTRAL && a == b;
    }
    public static boolean opposite(ChargeType a, ChargeType b) {
        return a.getSignValue() * b.getSignValue() < 0;
    }
    public static float basicDamage(Hero hero, Enemy enemy) {
        var a = hero.getChargeType(); var b = enemyCharge(enemy);
        return opposite(a,b) ? BASIC_OPPOSITE : same(a,b) ? BASIC_SAME : BASIC;
    }
    public static String basicFeedback(Hero hero, Enemy enemy) {
        var a=hero.getChargeType(); var b=enemyCharge(enemy);
        return opposite(a,b) ? "Atração favorece o golpe." : same(a,b) ? "Repulsão dificulta o golpe." : "Golpe direto.";
    }
    public static boolean pulseMatches(Hero hero, Enemy enemy) {
        return same(hero.getChargeType(), enemyCharge(enemy));
    }
    public static boolean impulseFavorable(Hero hero, Enemy enemy) {
        if (enemy instanceof BossEnemy b) return b.favorableField(hero.getChargeType());
        return opposite(hero.getChargeType(), enemyCharge(enemy));
    }
    // O golpe carregado aproxima o emissor do alvo; postura neutra reduz o acoplamento.
    static float chargedDamage(Hero hero, ChargeType source, float base) {
        return hero.getChargeType()==ChargeType.NEUTRAL ? base-2 : opposite(hero.getChargeType(),source) ? base+1 : same(hero.getChargeType(),source) ? Math.max(1,base-3) : base;
    }
    public static float healRegular(Hero hero) {
        float before=hero.getHealth();
        hero.setHealth(Math.min(hero.getMaxHealth(), before + hero.getMaxHealth()*REGULAR_HEAL_FRACTION));
        return hero.getHealth()-before;
    }
}
