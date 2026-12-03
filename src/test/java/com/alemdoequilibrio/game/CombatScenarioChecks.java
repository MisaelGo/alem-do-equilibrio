package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;

/**
 * Verificações automatizadas de combate usando JUnit.
 *
 * Executados automaticamente pelo Maven com JUnit.
 */
public final class CombatScenarioChecks {

    @Test
    public void runAll() {
        checkBossRequiresAllAbilities();
        checkRepulsionAndTurnOrder();
        checkChargeSelectionDuringBattle();
        checkFieldImpulseAndShield();

        checkDefeatRecovery();
        checkQuizQuestionAvailability();
        checkQuizRewards();
        System.out.println("Combate: todos os cenarios passaram.");
    }

    private static void checkBossRequiresAllAbilities() {
        Hero hero = new Hero(0, 0, 200);
        Ability pulse = new RepulsionPulse(), impulse = new FieldImpulse(), shield = new EquipotentialShield();
        hero.learnAbility(pulse, true);
        hero.learnAbility(impulse);
        hero.learnAbility(shield);
        BossEnemy boss = new BossEnemy(701, "Guardião", 5, 100);
        BattleController battle = new BattleController(hero, boss);
        battle.performPlayerAttack(1000);
        check(boss.getPhase() == BossEnemy.Phase.POLARITY, "Não pode pular polaridade.");
        battle.performEnemyTurn();
        battle.setHeroChargeType(ChargeType.NEUTRAL);
        battle.performPlayerAbility();
        check(!boss.isMechanicDemonstrated(), "Neutro não produz repulsão.");
        battle.performEnemyTurn();
        check(!battle.performPlayerAbility(), "Pulso em recarga não consome turno.");
        battle.performGrounding();
        battle.performEnemyTurn();
        battle.setHeroChargeType(boss.getChargeType());
        battle.performPlayerAbility();
        check(boss.getPhase() == BossEnemy.Phase.FIELD, "Pulso correto libera campo.");
        battle.performEnemyTurn();
        battle.performPlayerAttack(1000);
        check(boss.getPhase() == BossEnemy.Phase.FIELD, "Não pode pular campo.");
        battle.performEnemyTurn();
        hero.getAbilityBook().equipAbility(impulse);
        battle.setHeroChargeType(ChargeType.NEUTRAL);
        battle.performPlayerAbility();
        check(!boss.isMechanicDemonstrated(), "Carga neutra não recebe força.");
        battle.performEnemyTurn();
        check(!battle.performPlayerAbility(), "Impulso em recarga não consome turno.");
        battle.performGrounding();
        battle.performEnemyTurn();
        battle.setHeroChargeType(boss.getFieldDirection() == BossEnemy.FieldDirection.LEFT
                ? ChargeType.NEGATIVE : ChargeType.POSITIVE);
        battle.performPlayerAbility();
        check(boss.getPhase() == BossEnemy.Phase.POTENTIAL, "Impulso correto libera potencial.");
        battle.performEnemyTurn();
        battle.performPlayerAttack(1000);
        check(boss.isAlive(), "Não pode vencer antes do escudo.");
        battle.performEnemyTurn();
        check(boss.getPotentialCycle() == BossEnemy.PotentialCycle.DISCHARGE, "Aviso antes da descarga.");
        hero.getAbilityBook().equipAbility(shield);
        battle.performPlayerAbility();
        battle.performEnemyTurn();
        check(boss.getPotentialCycle() == BossEnemy.PotentialCycle.VULNERABLE, "Escudo abre contra-ataque.");
        battle.performPlayerAttack(1000);
        check(battle.getResult() == BattleController.BattleResult.VICTORY, "Vitória após três mecanismos.");
        check(hero.isAlive(), "Estratégia correta deve sobreviver.");
    }

    private static void checkRepulsionAndTurnOrder() {
        Hero hero = new Hero(0, 0, 200);
        hero.setChargeType(ChargeType.POSITIVE); // A repulsão exige sinais iguais não nulos.
        hero.learnAbility(new RepulsionPulse(), true);
        hero.setChargeType(ChargeType.POSITIVE);
        BattleController battle = new BattleController(
                hero,
                new UncontrolledCharge(1, ChargeType.POSITIVE)
        );

        battle.performPlayerAbility();
        check(battle.getEnemy().getHealth() == 18.0f,
                "O Pulso de mesmo sinal deve causar 12 de dano.");
        check(battle.getCurrentTurn() == BattleController.BattleTurn.ENEMY_TURN,
                "A habilidade deve consumir o turno do jogador.");
        battle.performEnemyTurn();
        check(hero.getHealth() == 100.0f
                        && battle.wasLastEnemyTurnInterrupted(),
                "A mesma polaridade deve interromper o ataque.");

        check(!battle.performPlayerAbility(), "Pulso deve aguardar uma rodada.");
        battle.performPlayerAttack();
        battle.performEnemyTurn();
        check(hero.getHealth() == 96.0f
                        && !battle.wasLastEnemyTurnInterrupted(),
                "A interrupcao nao pode ocorrer em rodadas consecutivas.");

        Hero negativeHero = new Hero(0, 0, 200);
        negativeHero.setChargeType(ChargeType.NEGATIVE);
        negativeHero.learnAbility(new RepulsionPulse(), true);
        BattleController negativeBattle = new BattleController(
                negativeHero,
                new UncontrolledCharge(2, ChargeType.NEGATIVE)
        );
        negativeBattle.performPlayerAbility();
        negativeBattle.performEnemyTurn();
        check(negativeHero.getHealth() == 100.0f,
                "O Pulso deve usar a carga nao neutra do Hero.");
    }

    private static void checkFieldImpulseAndShield() {
        Hero attacker = new Hero(0, 0, 200);
        attacker.learnAbility(new FieldImpulse(), true);
        attacker.setChargeType(ChargeType.POSITIVE);
        BattleController impulseBattle = new BattleController(
                attacker,
                new UncontrolledCharge(3, ChargeType.NEGATIVE)
        );
        impulseBattle.performPlayerAbility();
        check(impulseBattle.getEnemy().getHealth() == 4.0f,
                "O Impulso deve ter bônus por acoplamento de cargas opostas.");

        Hero defender = new Hero(0, 0, 200);
        defender.markUnstable();
        defender.learnAbility(new EquipotentialShield(), true);
        BattleController shieldBattle = new BattleController(
                defender,
                new Enemy(4, "Teste", 1, 20.0f)
        );
        shieldBattle.performPlayerAbility();
        shieldBattle.performEnemyTurn();
        check(Math.abs(defender.getHealth() - 98.6f) < .001f,
                "O Escudo deve reduzir em 80% o dano de 7.");
        check(!defender.isUnstable() && defender.isEquipotentialShieldActive(),
                "Instabilidade limpa e proteção mantida por mais uma rodada.");

        Hero protectedHero = new Hero(0, 0, 200);
        protectedHero.learnAbility(new EquipotentialShield(), true);
        UnstableConductor conductor = new UnstableConductor(9);
        conductor.performTurn(protectedHero);
        BattleController conductorBattle = new BattleController(
                protectedHero, conductor
        );
        conductorBattle.performPlayerAbility();
        conductorBattle.performEnemyTurn();
        check(protectedHero.getHealth() == 98.0f
                        && !protectedHero.isUnstable(),
                "O Escudo deve reduzir a descarga e impedir instabilidade.");
    }

    private static void checkChargeSelectionDuringBattle() {
        Hero hero = new Hero(0, 0, 200);
        hero.learnAbility(new RepulsionPulse(), true);
        BattleController battle = new BattleController(
                hero, new UncontrolledCharge(10, ChargeType.NEGATIVE)
        );

        battle.setHeroChargeType(ChargeType.NEGATIVE);
        check(hero.getChargeType() == ChargeType.NEGATIVE,
                "A polaridade escolhida deve chegar ao Hero.");
        battle.performPlayerAbility();

        boolean rejectedDuringEnemyTurn = false;
        try {
            battle.setHeroChargeType(ChargeType.POSITIVE);
        } catch (IllegalStateException expected) {
            rejectedDuringEnemyTurn = true;
        }
        check(rejectedDuringEnemyTurn,
                "Nao pode mudar a carga durante o turno inimigo.");

        battle.performEnemyTurn();
        check(battle.wasLastEnemyTurnInterrupted()
                        && hero.getHealth() == hero.getMaxHealth(),
                "O Pulso deve interromper o inimigo com a carga escolhida.");

        battle.setHeroChargeType(ChargeType.POSITIVE);
        check(hero.getChargeType() == ChargeType.POSITIVE,
                "A carga deve poder mudar no turno seguinte.");

        boolean rejectedNullCharge = false;
        try {
            battle.setHeroChargeType(null);
        } catch (IllegalArgumentException expected) {
            rejectedNullCharge = true;
        }
        check(rejectedNullCharge,
                "Uma carga nula nao pode ser selecionada.");

        battle.performPlayerAttack(30.0f);
        check(battle.getResult() == BattleController.BattleResult.VICTORY,
                "O ataque deve encerrar a batalha.");

        boolean rejectedAfterVictory = false;
        try {
            battle.setHeroChargeType(ChargeType.NEUTRAL);
        } catch (IllegalStateException expected) {
            rejectedAfterVictory = true;
        }
        check(rejectedAfterVictory,
                "Nao pode mudar a carga depois da batalha.");
    }

    private static void checkDefeatRecovery() {
        Hero hero = new Hero(0, 0, 200, 5.0f);
        hero.learnAbility(new RepulsionPulse());
        BattleController battle = new BattleController(
                hero,
                new WanderingSpark(6)
        );
        battle.performPlayerAttack(0.0f);
        battle.performEnemyTurn();
        check(battle.getResult() == BattleController.BattleResult.DEFEAT,
                "O controlador deve reconhecer a derrota.");

        hero.restoreHealth();
        check(hero.isAlive() && hero.isActive() && hero.getHealth() == 5.0f,
                "A recuperacao deve restaurar o Hero.");
        check(hero.getAbilityBook().getAbilities().size() == 1,
                "A recuperacao nao deve apagar habilidades.");
    }

    private static void checkQuizQuestionAvailability() {
        QuestionBank bank = new QuestionBank();
        bank.loadQuestionsFromFile("/questions/questions.csv");

        check(bank.getQuestionsForQuiz(
                KnowledgeTopic.KNOW_CHARGE_SIGNS, 4).size() == 4,
                "O primeiro quiz precisa de quatro questoes.");
        check(bank.getQuestionsForQuiz(
                KnowledgeTopic.KNOW_FIELD, 4).size() == 4,
                "O segundo quiz precisa de quatro questoes.");
        check(bank.getQuestionsForQuiz(
                KnowledgeTopic.KNOW_POTENTIAL, 4).size() == 4,
                "O terceiro quiz precisa de quatro questoes.");
    }

    private static void checkQuizRewards() {
        check(Merchant.createReward(KnowledgeTopic.KNOW_CHARGE_SIGNS)
                        instanceof RepulsionPulse,
                "O primeiro quiz deve conceder Pulso de Repulsao.");
        check(Merchant.createReward(KnowledgeTopic.KNOW_FIELD)
                        instanceof FieldImpulse,
                "O segundo quiz deve conceder Impulso de Campo.");
        check(Merchant.createReward(KnowledgeTopic.KNOW_POTENTIAL)
                        instanceof EquipotentialShield,
                "O terceiro quiz deve conceder Escudo Equipotencial.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
