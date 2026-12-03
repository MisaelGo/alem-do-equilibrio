package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AbilityCooldownChecks {
    private static Hero hero(Ability... techniques) {
        Hero h = new Hero(0,0,200);
        for (Ability a : techniques) h.learnAbility(a);
        return h;
    }
    private static boolean use(BattleController b, Ability a) {
        b.getHero().getAbilityBook().equipAbility(a);
        return b.performPlayerAbility();
    }

    @Test void eachOffensiveTechniqueBlocksExactlyTheNextRound() {
        for (Ability a : new Ability[]{new RepulsionPulse(), new FieldImpulse()}) {
            var h = hero(a);
            var e = new Enemy(10,"Alvo",1,100);
            var b = new BattleController(h,e);
            assertTrue(b.isAbilityAvailable(a));
            assertTrue(use(b,a));
            assertEquals(1,b.getAbilityCooldown(a));
            b.performEnemyTurn();
            assertEquals(1,b.getAbilityCooldown(a));
            float hp=e.getHealth(), heroHp=h.getHealth();
            int round=b.getCompletedRounds();
            assertFalse(use(b,a));
            assertFalse(use(b,a));
            assertTrue(b.getActionFeedback().contains("1 rodada"));
            assertEquals(round,b.getCompletedRounds());
            assertEquals(BattleController.BattleTurn.PLAYER_TURN,b.getCurrentTurn());
            assertEquals(hp,e.getHealth());
            assertEquals(heroHp,h.getHealth());
            b.setHeroChargeType(ChargeType.POSITIVE);
            b.setHeroChargeType(ChargeType.NEGATIVE);
            assertEquals(1,b.getAbilityCooldown(a));
            b.performPlayerAttack();
            b.performEnemyTurn();
            assertEquals(0,b.getAbilityCooldown(a));
            assertTrue(use(b,a));
        }
    }

    @Test void shieldBlocksTwoRoundsAndOtherTechniquesRemainIndependent() {
        var shield=new EquipotentialShield(); var pulse=new RepulsionPulse(); var impulse=new FieldImpulse();
        var h=hero(shield,pulse,impulse);
        var b=new BattleController(h,new Enemy(11,"Alvo",1,200));
        assertTrue(use(b,shield)); b.performEnemyTurn();
        assertEquals(2,b.getAbilityCooldown(shield));
        assertTrue(h.isEquipotentialShieldActive());
        assertEquals(1,h.getShieldRounds());
        assertFalse(use(b,shield));
        assertTrue(use(b,pulse)); b.performEnemyTurn();
        assertEquals(1,b.getAbilityCooldown(shield));
        assertFalse(h.isEquipotentialShieldActive());
        assertEquals(1,b.getAbilityCooldown(pulse));
        assertFalse(use(b,shield));
        assertTrue(use(b,impulse)); b.performEnemyTurn();
        assertEquals(0,b.getAbilityCooldown(shield));
        assertEquals(0,b.getAbilityCooldown(pulse));
        assertEquals(1,b.getAbilityCooldown(impulse));
        assertTrue(use(b,shield));
    }

    @Test void newEncounterAndVictoryClearCooldownWithoutChangingLearnedAbilities() {
        var pulse=AbilityRegistry.get(AbilityRegistry.REPULSION_PULSE_ID);
        var h=hero(pulse);
        var b=new BattleController(h,new Enemy(12,"Alvo",1,100));
        assertTrue(use(b,pulse)); b.performEnemyTurn();
        assertEquals(1,b.getAbilityCooldown(pulse));
        var independent=new BattleController(hero(pulse),new Enemy(13,"Alvo",1,100));
        assertTrue(independent.isAbilityAvailable(pulse));
        b.performPlayerAttack(100);
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        assertEquals(0,b.getAbilityCooldown(pulse));
        assertFalse(b.isAbilityAvailable(pulse));
        var next=new BattleController(h,new Enemy(14,"Alvo",1,100));
        assertTrue(next.isAbilityAvailable(pulse));
        assertEquals(1,h.getAbilityBook().getAbilities().size());
    }

    @Test void interruptedEnemyTurnCountsAsCompletedRoundAndGroundingCountsNormally() {
        var pulse=new RepulsionPulse(); var h=hero(pulse);
        h.setChargeType(ChargeType.POSITIVE);
        var b=new BattleController(h,new UncontrolledCharge(15,ChargeType.POSITIVE));
        assertTrue(use(b,pulse)); b.performEnemyTurn();
        assertTrue(b.wasLastEnemyTurnInterrupted());
        assertEquals(1,b.getCompletedRounds());
        assertEquals(1,b.getAbilityCooldown(pulse));
        b.performGrounding(); b.performEnemyTurn();
        assertEquals(2,b.getCompletedRounds());
        assertEquals(0,b.getAbilityCooldown(pulse));
        assertTrue(b.isAbilityAvailable(pulse));
    }

    @Test void menuLabelsReportTheActualRemainingRounds() {
        assertEquals("PULSO | RECARGA 1",BattleView.cooldownButtonText(new RepulsionPulse(),1));
        assertEquals("IMPULSO | RECARGA 1",BattleView.cooldownButtonText(new FieldImpulse(),1));
        assertEquals("ESCUDO | RECARGA 2",BattleView.cooldownButtonText(new EquipotentialShield(),2));
        assertEquals("ESCUDO | RECARGA 1",BattleView.cooldownButtonText(new EquipotentialShield(),1));
    }
}
