package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinalBalanceMechanicsChecks {
    @Test void defensivePolarityIsSymmetricAndUseful() {
        for (var sign : new ChargeType[]{ChargeType.POSITIVE,ChargeType.NEGATIVE}) {
            for(var charge: ChargeType.values()) {
                var h=new Hero(0,0,200);
                h.setChargeType(charge);
                new UncontrolledCharge(1,sign).performTurn(h);
                assertEquals(charge==sign?4:charge==ChargeType.NEUTRAL?5:8,100-h.getHealth(),.001);
            }
        }
    }
    @Test void shieldLastsTwoEnemyTurnsAndPreservesChargeWithNoStacking() {
        var h=new Hero(0,0,200);
        h.setChargeType(ChargeType.POSITIVE);
        var shield=new EquipotentialShield();
        h.learnAbility(shield,true);
        var b=new BattleController(h,new Enemy(2,"Alvo",1,100));
        h.markUnstable();
        assertTrue(b.performPlayerAbility()); assertFalse(h.isUnstable());
        assertEquals(ChargeType.POSITIVE,h.getChargeType());
        b.performEnemyTurn();
        assertEquals(98.6,h.getHealth(),.001);
        assertEquals(1,h.getShieldRounds());
        h.markUnstable(); assertFalse(h.isUnstable());
        b.performGrounding(); b.performEnemyTurn();
        assertEquals(97.2,h.getHealth(),.001);
        assertFalse(h.isEquipotentialShieldActive());
        assertEquals(1,b.getAbilityCooldown(shield));
        b.performPlayerAttack(); b.performEnemyTurn();
        assertEquals(90.2,h.getHealth(),.001);
        assertTrue(b.isAbilityAvailable(shield));
    }
    @Test void instabilityAddsFourToTwoHitsAndRefreshDoesNotStack() {
        var h=new Hero(0,0,200);
        h.markUnstable(); h.takeDamage(0);
        assertEquals(2,h.getInstabilityHits());
        h.takeDamage(5); assertEquals(91,h.getHealth(),.001);
        assertEquals(1,h.getInstabilityHits());
        h.markUnstable(); h.markUnstable();
        assertEquals(2,h.getInstabilityHits());
        h.takeDamage(5); h.takeDamage(5);
        assertEquals(73,h.getHealth(),.001);
        assertFalse(h.isUnstable());
        h.takeDamage(5); assertEquals(68,h.getHealth(),.001);
    }
    @Test void groundingClearsButCannotPreventFreshInstability() {
        var h=new Hero(0,0,200);
        var e=new UnstableConductor(3);
        var b=new BattleController(h,e);
        b.performPlayerAttack(); b.performEnemyTurn();
        h.markUnstable();
        b.performGrounding(); assertFalse(h.isUnstable());
        b.performEnemyTurn(); assertEquals(95,h.getHealth(),.001);
        assertEquals(2,h.getInstabilityHits());
        b.performGrounding(); b.performEnemyTurn();
        assertFalse(h.isUnstable());
    }
    @Test void shieldPreventsConductorInstabilityAndAllowsAttackNextRound() {
        var h=new Hero(0,0,200);
        var shield=new EquipotentialShield(); h.learnAbility(shield,true);
        var e=new UnstableConductor(603);
        var b=new BattleController(h,e);
        b.performAnalyze(); b.performEnemyTurn();
        assertTrue(e.hasStoredEnergy());
        assertTrue(b.performPlayerAbility()); b.performEnemyTurn();
        assertEquals(98,h.getHealth(),.001); assertFalse(h.isUnstable());
        assertTrue(h.isEquipotentialShieldActive());
        b.performPlayerAttack(); b.performEnemyTurn();
        assertEquals(36,e.getHealth(),.001);
        assertFalse(h.isEquipotentialShieldActive());
    }
    @Test void guardianDischargeWithoutShieldAppliesInstabilityEvenAfterGrounding() {
        var h=new Hero(0,0,200);
        var boss=new BossEnemy(701,"Guardião",5,100);
        boss.receivePulse(ChargeType.POSITIVE); boss.takeDamage(100);
        boss.receiveImpulse(ChargeType.NEGATIVE); boss.takeDamage(100);
        boss.performTurn(h);
        var b=new BattleController(h,boss);
        b.performPlayerAttack(); b.performEnemyTurn();
        b.performGrounding(); b.performEnemyTurn();
        assertEquals(87.5,h.getHealth(),.001);
        assertEquals(2,h.getInstabilityHits());
        assertFalse(boss.isMechanicDemonstrated());
        assertEquals(BossEnemy.PotentialCycle.PREPARATION,boss.getPotentialCycle());
    }
    @Test void damageNumbersShowFractionalHealthAndPreserveCompactHud() {
        assertEquals("1,4",BattleView.formatBattleNumber(1.4f));
        assertEquals("5",BattleView.formatBattleNumber(5f));
    }
    @Test void newConductorAppearsOnlyAfterShieldDialogueAndRespectsDefeatRules() {
        var p=new ChapterProgress();
        var zone=ExplorationZone.EQUIPOTENTIAL_RUINS;
        int id=EquipotentialRuinsLayout.PRACTICE_CONDUCTOR_ID;
        assertEquals(603,id);
        assertFalse(MapEnemySpawner.canSpawnRuinsPracticeEnemy(zone,p));
        p.completeQuiz(KnowledgeTopic.KNOW_POTENTIAL);
        assertFalse(MapEnemySpawner.canSpawnRuinsPracticeEnemy(zone,p));
        assertTrue(p.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL));
        assertTrue(MapEnemySpawner.canSpawnRuinsPracticeEnemy(zone,p));
        assertFalse(MapEnemySpawner.canSpawnRuinsPracticeEnemy(ExplorationZone.FRAGMENT_CHAMBER,p));
        p.markEnemyDefeated(id);
        assertFalse(MapEnemySpawner.canSpawnRuinsPracticeEnemy(zone,p));
        p.resetDefeatedEnemiesAfterDeath();
        assertTrue(MapEnemySpawner.canSpawnRuinsPracticeEnemy(zone,p));
    }
    @Test void explicitHintsRequireRepeatedMistakesAndResetOnPhaseChange() {
        var boss=new BossEnemy(701,"Guardião",5,100);
        boss.receivePulse(ChargeType.NEUTRAL);
        assertFalse(boss.needsExplicitHint());
        boss.receivePulse(ChargeType.NEUTRAL);
        assertTrue(boss.needsExplicitHint());
        boss.receivePulse(ChargeType.POSITIVE);
        assertEquals(BossEnemy.Phase.FIELD,boss.getPhase());
        assertFalse(boss.needsExplicitHint());
        boss.receiveImpulse(ChargeType.NEUTRAL);
        assertFalse(boss.needsExplicitHint());
        boss.receiveImpulse(ChargeType.NEUTRAL);
        assertTrue(boss.needsExplicitHint());
    }
}
