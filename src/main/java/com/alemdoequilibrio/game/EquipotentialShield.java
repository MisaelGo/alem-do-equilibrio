package com.alemdoequilibrio.game;

/**
 * Protege o Hero durante duas rodadas inimigas e remove a instabilidade.
 */
public class EquipotentialShield extends Ability {

    public EquipotentialShield() {
        super(
                "Escudo Equipotencial",
                "-80% de dano por 2 rodadas; remove e impede instabilidade."
        );
    }

    @Override public int getCooldownRounds() { return 2; }

    @Override
    protected void execute(BattleController battle) {
        battle.activateEquipotentialShield();
    }
}
