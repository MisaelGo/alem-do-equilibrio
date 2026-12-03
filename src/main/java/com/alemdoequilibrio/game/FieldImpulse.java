package com.alemdoequilibrio.game;

/**
 * Ataque inspirado na acao de um campo eletrico sobre uma carga.
 */
public class FieldImpulse extends Ability {

    public FieldImpulse() {
        super(
                "Impulso de Campo",
                "Emissor de campo: 22 com acoplamento oposto; 14 normal."
        );
    }

    @Override
    protected void execute(BattleController battle) {
        Enemy enemy = battle.getEnemy();
        if (enemy instanceof BossEnemy boss) {
            boss.receiveImpulse(battle.getHero().getChargeType());
            return;
        }
        boolean favorable = CombatBalance.impulseFavorable(battle.getHero(), enemy);
        enemy.takeDamage(favorable ? CombatBalance.IMPULSE_MATCH : CombatBalance.IMPULSE_OTHER);
        battle.setActionFeedback(favorable ? "Campo do emissor favorece o impulso." : "Impulso sem bônus de campo.");
    }
}
