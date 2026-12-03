package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnemyAnalysisChecks {
    @Test void analysisConsumesActionAndEnemyAttacksNormally() {
        var h = new Hero(0,0,200);
        var e = new WanderingSpark(1);
        var b = new BattleController(h,e);
        assertFalse(b.isEnemyAnalyzed());
        float hp = e.getHealth();
        assertTrue(b.performAnalyze());
        assertTrue(b.isEnemyAnalyzed());
        assertEquals(hp,e.getHealth());
        assertEquals(100,h.getHealth(),.001);
        assertTrue(h.isObservationGuardActive());
        assertEquals(BattleController.BattleTurn.ENEMY_TURN,b.getCurrentTurn());
        assertThrows(IllegalStateException.class,b::performAnalyze);
        assertThrows(IllegalStateException.class,b::performPlayerAttack);
        b.performEnemyTurn();
        assertEquals(97.5,h.getHealth(),.001);
        assertFalse(h.isObservationGuardActive());
        assertEquals(1,b.getCompletedRounds());
        assertFalse(b.performAnalyze());
        assertEquals(1,b.getCompletedRounds());
        assertEquals(BattleController.BattleTurn.PLAYER_TURN,b.getCurrentTurn());
        b.performPlayerAttack();
        assertTrue(e.getHealth()<hp);
    }

    @Test void blindAttacksRemainPossibleAndNewEncounterRequiresNewAnalysis() {
        var h = new Hero(0,0,200);
        var e = new WanderingSpark(2);
        var b = new BattleController(h,e);
        while(!b.isBattleFinished()){
            b.performPlayerAttack();
            if(!b.isBattleFinished()) b.performEnemyTurn();
        }
        assertFalse(b.isEnemyAnalyzed());
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        var analyzed = new BattleController(h,new WanderingSpark(3));
        assertTrue(analyzed.performAnalyze()); analyzed.performEnemyTurn();
        assertTrue(analyzed.isEnemyAnalyzed());
        var next = new BattleController(h,new WanderingSpark(4));
        assertFalse(next.isEnemyAnalyzed());
    }

    @Test void revealedEnemyStateContinuesChangingWithoutAnotherAnalysis() {
        var h = new Hero(0,0,200);
        var dipole = new CorruptedDipole(5,ChargeType.POSITIVE);
        var b = new BattleController(h,dipole);
        assertTrue(b.performAnalyze()); b.performEnemyTurn();
        assertEquals(ChargeType.NEGATIVE,dipole.getChargeType());
        b.performPlayerAttack(); b.performEnemyTurn();
        assertEquals(ChargeType.POSITIVE,dipole.getChargeType());
        assertTrue(b.isEnemyAnalyzed());
        var conductor = new UnstableConductor(6);
        var other = new BattleController(new Hero(0,0,200),conductor);
        assertTrue(other.performAnalyze()); other.performEnemyTurn();
        assertTrue(conductor.hasStoredEnergy());
        other.performGrounding(); other.performEnemyTurn();
        assertFalse(conductor.hasStoredEnergy());
        assertTrue(other.isEnemyAnalyzed());
    }

    @Test void analysisCountsAsRoundForAbilityCooldown() {
        var h = new Hero(0,0,200);
        var pulse = new RepulsionPulse();
        h.learnAbility(pulse,true);
        var b = new BattleController(h,new Enemy(7,"Alvo",1,100));
        assertTrue(b.performPlayerAbility()); b.performEnemyTurn();
        assertEquals(1,b.getAbilityCooldown(pulse));
        assertTrue(b.performAnalyze()); b.performEnemyTurn();
        assertEquals(0,b.getAbilityCooldown(pulse));
        assertTrue(b.isAbilityAvailable(pulse));
    }

    @Test void guardianCanBeAnalyzedFirstAndDefeatedWithLegalActions() {
        var h = new Hero(0,0,200);
        var pulse = new RepulsionPulse(); var impulse = new FieldImpulse(); var shield = new EquipotentialShield();
        h.learnAbility(pulse,true); h.learnAbility(impulse); h.learnAbility(shield);
        var boss = new BossEnemy(701,"Guardião",5,100);
        var b = new BattleController(h,boss);
        assertTrue(b.performAnalyze()); b.performEnemyTurn();
        assertEquals(96.5,h.getHealth(),.001);
        assertTrue(b.isEnemyAnalyzed());
        int actions=1;
        while(!b.isBattleFinished() && actions<20) {
            actions++;
            switch(boss.getPhase()) {
                case POLARITY -> {
                    if(b.isAbilityAvailable(pulse)){
                        b.setHeroChargeType(boss.getChargeType());
                        h.getAbilityBook().equipAbility(pulse);
                        assertTrue(b.performPlayerAbility());
                    }else{
                        b.setHeroChargeType(boss.getChargeType()==ChargeType.POSITIVE?ChargeType.NEGATIVE:ChargeType.POSITIVE);
                        b.performPlayerAttack();
                    }
                }
                case FIELD -> {
                    b.setHeroChargeType(boss.getFieldDirection()==BossEnemy.FieldDirection.LEFT?ChargeType.NEGATIVE:ChargeType.POSITIVE);
                    if(b.isAbilityAvailable(impulse)){
                        h.getAbilityBook().equipAbility(impulse); assertTrue(b.performPlayerAbility());
                    }else b.performPlayerAttack();
                }
                case POTENTIAL -> {
                    b.setHeroChargeType(ChargeType.NEUTRAL);
                    if(boss.getPotentialCycle()==BossEnemy.PotentialCycle.DISCHARGE){
                        assertTrue(b.isAbilityAvailable(shield));
                        h.getAbilityBook().equipAbility(shield); assertTrue(b.performPlayerAbility());
                    } else b.performPlayerAttack();
                }
            }
            if(!b.isBattleFinished()) b.performEnemyTurn();
        }
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        assertEquals(11,actions);
        assertEquals(78.5,h.getHealth(),.001);
        System.out.printf("ANALYSIS BOSS actions=%d HP=%.2f%n",actions,h.getHealth());
    }
}
