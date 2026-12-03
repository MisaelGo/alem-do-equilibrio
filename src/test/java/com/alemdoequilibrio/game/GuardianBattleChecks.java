package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuardianBattleChecks {
    @Test void ordinaryStrategyWinsWithRealDamage() {
        var hero = new Hero(0,0,200);
        var pulse = new RepulsionPulse();
        var impulse = new FieldImpulse();
        var shield = new EquipotentialShield();
        hero.learnAbility(pulse,true);
        hero.learnAbility(impulse);
        hero.learnAbility(shield);
        var boss = new BossEnemy(701,"Guardião",5,100);
        var battle = new BattleController(hero,boss);
        for(int i=0;i<20 && !battle.isBattleFinished();i++){
            switch(boss.getPhase()){
                case POLARITY -> {
                    if(battle.isAbilityAvailable(pulse)) {
                        battle.setHeroChargeType(boss.getChargeType());
                        hero.getAbilityBook().equipAbility(pulse);
                        assertTrue(battle.performPlayerAbility());
                    } else {
                        battle.setHeroChargeType(boss.getChargeType()==ChargeType.POSITIVE?ChargeType.NEGATIVE:ChargeType.POSITIVE);
                        battle.performPlayerAttack();
                    }
                }
                case FIELD -> {
                    battle.setHeroChargeType(boss.getFieldDirection()==BossEnemy.FieldDirection.LEFT ? ChargeType.NEGATIVE : ChargeType.POSITIVE);
                    if(battle.isAbilityAvailable(impulse)) {
                        hero.getAbilityBook().equipAbility(impulse);
                        assertTrue(battle.performPlayerAbility());
                    } else battle.performPlayerAttack();
                }
                case POTENTIAL -> {
                    if(boss.getPotentialCycle()==BossEnemy.PotentialCycle.DISCHARGE){
                        hero.getAbilityBook().equipAbility(shield);
                        battle.performPlayerAbility();
                    } else battle.performPlayerAttack();
                }
            }
            if(!battle.isBattleFinished()) battle.performEnemyTurn();
        }
        assertEquals(BattleController.BattleResult.VICTORY,battle.getResult());
        assertTrue(hero.isAlive());
    }
    @Test void recklessAttacksEndInDefeat() {
        var hero=new Hero(0,0,200);
        var boss=new BossEnemy(701,"Guardião",5,100);
        var battle=new BattleController(hero,boss);
        for(int i=0;i<20 && !battle.isBattleFinished();i++){
            battle.performPlayerAttack(1000);
            if(!battle.isBattleFinished()) battle.performEnemyTurn();
        }
        assertEquals(BattleController.BattleResult.DEFEAT,battle.getResult());
        assertEquals(BossEnemy.Phase.POLARITY,boss.getPhase());
    }
    @Test void fieldForceDependsOnChargeAndDirection() {
        var boss=new BossEnemy(701,"Guardião",5,100);
        boss.receivePulse(ChargeType.POSITIVE);
        boss.takeDamage(100);
        assertEquals(BossEnemy.Phase.FIELD,boss.getPhase());
        assertTrue(boss.favorableField(ChargeType.NEGATIVE));
        assertFalse(boss.favorableField(ChargeType.POSITIVE));
        assertFalse(boss.favorableField(ChargeType.NEUTRAL));
        var hero=new Hero(0,0,200);
        boss.performTurn(hero);
        boss.performTurn(hero);
        assertTrue(boss.favorableField(ChargeType.POSITIVE));
        assertFalse(boss.favorableField(ChargeType.NEGATIVE));
    }
    @Test void earlyShieldDoesNotUnlockVictoryAndRetryWorks() {
        var hero=new Hero(0,0,200);
        var shield=new EquipotentialShield();
        hero.learnAbility(shield,true);
        var boss=new BossEnemy(701,"Guardião",5,100);
        boss.receivePulse(ChargeType.POSITIVE);
        boss.takeDamage(100);
        boss.receiveImpulse(ChargeType.NEGATIVE);
        boss.takeDamage(100);
        boss.performTurn(hero);
        var battle=new BattleController(hero,boss);
        battle.performPlayerAbility();
        battle.performEnemyTurn();
        assertEquals(BossEnemy.PotentialCycle.DISCHARGE,boss.getPotentialCycle());
        battle.performPlayerAttack(1000);
        battle.performEnemyTurn();
        assertFalse(boss.isMechanicDemonstrated());
        assertEquals(BossEnemy.PotentialCycle.PREPARATION,boss.getPotentialCycle());
        battle.performPlayerAttack(20);
        battle.performEnemyTurn();
        battle.performPlayerAbility();
        battle.performEnemyTurn();
        assertEquals(BossEnemy.PotentialCycle.VULNERABLE,boss.getPotentialCycle());
        battle.performPlayerAttack(20);
        assertEquals(BattleController.BattleResult.VICTORY,battle.getResult());
    }
}
