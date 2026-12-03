package com.alemdoequilibrio.game;

/**
 * Pulso que causa dano leve e repele inimigos da mesma polaridade.
 *
 * A repulsao impede um ataque inimigo. Os valores sao regras de jogo, nao uma
 * simulacao numerica da forca eletrostatica.
 */
public class RepulsionPulse extends Ability {



    public RepulsionPulse() {
        super(
                "Pulso de Repulsão",
                "Mesmo sinal: 12 de dano e interrupção alternada. Outros: 6."
        );
    }

    @Override public int getCooldownRounds() { return 1; }

    @Override
    protected void execute(BattleController battle) {
        Enemy enemy = battle.getEnemy();
        if (enemy instanceof BossEnemy boss) {
            boss.receivePulse(battle.getHero().getChargeType());
            return;
        }
        boolean match = CombatBalance.pulseMatches(battle.getHero(), enemy);
        enemy.takeDamage(match ? CombatBalance.PULSE_MATCH : CombatBalance.PULSE_OTHER);
        boolean interrupts = match && enemy.isAlive() && battle.canInterrupt();
        if (interrupts) battle.interruptNextEnemyTurn();
        battle.setActionFeedback(interrupts ? "Repulsão eficaz: ataque interrompido." : match ? "Repulsão eficaz; inimigo recupera o ritmo." : "Pulso sem repulsão de mesmo sinal.");
    }
}
