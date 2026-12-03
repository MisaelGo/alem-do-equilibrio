package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CombatBalanceChecks {
    enum Profile { BEGINNER, INTERMEDIATE, STRATEGIC, EXPLORER }
    private static ChargeType opposite(ChargeType c) {
        return c == ChargeType.POSITIVE ? ChargeType.NEGATIVE : ChargeType.POSITIVE;
    }
    private static void ability(BattleController b, String id) {
        b.getHero().getAbilityBook().equipAbility(AbilityRegistry.get(id));
        assertTrue(b.performPlayerAbility(), "Técnica precisa estar disponível: " + id);
    }
    private static Hero hero() { return new Hero(0,0,200); }
    private static void learn(Hero h,String id) { h.learnAbility(AbilityRegistry.get(id)); }
    private static void round(BattleController b) {
        if(!b.isBattleFinished()) b.performEnemyTurn();
    }
    @Test void actualBasicDamageMatrix() {
        for(var enemyCharge : new ChargeType[]{ChargeType.POSITIVE,ChargeType.NEGATIVE}) {
            for(var heroCharge : ChargeType.values()) {
                var h=hero(); var e=new UncontrolledCharge(1,enemyCharge);
                var b=new BattleController(h,e);
                b.setHeroChargeType(heroCharge); b.performPlayerAttack();
                assertEquals(heroCharge==ChargeType.NEUTRAL?14:heroCharge==enemyCharge?11:19,30-e.getHealth(),.001);
                assertThrows(IllegalStateException.class, b::performPlayerAttack);
            }
        }
        for(var charge : ChargeType.values()) {
            var h=hero(); var e=new WanderingSpark(2); var b=new BattleController(h,e);
            b.setHeroChargeType(charge); b.performPlayerAttack();
            assertEquals(6,e.getHealth(),.001);
        }
    }
    @Test void pulseAndImpulseUseActualChargeAndInterruptHasInterval() {
        for(var charge : ChargeType.values()) {
            var h=hero(); learn(h,AbilityRegistry.REPULSION_PULSE_ID);
            var e=new UncontrolledCharge(1,ChargeType.POSITIVE); var b=new BattleController(h,e);
            b.setHeroChargeType(charge); ability(b,AbilityRegistry.REPULSION_PULSE_ID);
            assertEquals(charge==ChargeType.POSITIVE?12:6,30-e.getHealth(),.001);
            round(b); assertEquals(charge==ChargeType.POSITIVE,b.wasLastEnemyTurnInterrupted());
            if(charge==ChargeType.POSITIVE) {
                assertFalse(b.performPlayerAbility());
                b.performPlayerAttack(); round(b);
                assertFalse(b.wasLastEnemyTurnInterrupted());
                assertEquals(96,h.getHealth(),.001);
            }
            h=hero(); learn(h,AbilityRegistry.FIELD_IMPULSE_ID);
            e=new UncontrolledCharge(1,ChargeType.POSITIVE); b=new BattleController(h,e);
            b.setHeroChargeType(charge); ability(b,AbilityRegistry.FIELD_IMPULSE_ID);
            assertEquals(charge==ChargeType.NEGATIVE?26:18,30-e.getHealth(),.001);
        }
    }
    @Test void conductorCanBeDefendedBeforeShieldAndDipoleAlternates() {
        var h=hero(); var e=new UnstableConductor(1); var b=new BattleController(h,e);
        b.setHeroChargeType(ChargeType.POSITIVE); b.performPlayerAttack(); round(b);
        assertTrue(e.hasStoredEnergy()); assertEquals(100,h.getHealth(),.001);
        b.performGrounding(); round(b);
        assertEquals(95,h.getHealth(),.001); assertEquals(ChargeType.NEUTRAL,h.getChargeType());
        assertTrue(h.isUnstable());
        b.performPlayerAttack(); round(b);
        assertTrue(e.hasStoredEnergy());
        b.performPlayerAttack(); round(b);
        assertEquals(81,h.getHealth(),.001); // 10 + 4, defesa expirada
        var dipole=new CorruptedDipole(2,ChargeType.POSITIVE);
        h=hero(); b=new BattleController(h,dipole);
        b.setHeroChargeType(ChargeType.NEGATIVE); b.performPlayerAttack(); round(b);
        assertEquals(ChargeType.NEGATIVE,dipole.getChargeType());
        assertEquals(90,h.getHealth(),.001);
    }
    @Test void monolithRecoveryAndLegacyCompatibleOneTimeFlag(@TempDir Path dir) throws Exception {
        for(float hp : new float[]{1,45,90,100}) {
            var h=hero(); h.setHealth(hp); CombatBalance.healRegular(h);
            assertEquals(Math.min(100,hp+50),h.getHealth(),.001);
        }
        var p=new ChapterProgress(); var h=hero();
        p.reachCheckpoint(ExplorationZone.COULOMB_VALLEY);
        assertTrue(p.activateCoulombMonolith()); assertFalse(p.activateCoulombMonolith());
        p.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
        assertFalse(p.activateCoulombMonolith());
        var save=new SaveManager(dir.resolve("balance.txt"));
        h.setHealth(37); h.setChargeType(ChargeType.NEGATIVE); save.save(p,h);
        var restored=new ChapterProgress(); var other=hero(); save.load(restored,other);
        assertTrue(restored.isCoulombMonolithActivated()); assertEquals(37,other.getHealth(),.001);
        assertEquals(ChargeType.NEGATIVE,other.getChargeType());
        assertFalse(restored.activateCoulombMonolith());
        other.restoreHealth(); assertEquals(100,other.getHealth(),.001);
        assertTrue(restored.activateChamberMonolith()); other.restoreHealth();
        assertFalse(restored.activateChamberMonolith());
    }
    private static int common(Hero h,Enemy e,Profile profile) { return common(h,e,profile,false); }
    private static int common(Hero h,Enemy e,Profile profile,boolean analyze) {
        var b=new BattleController(h,e); int turns=0;
        float start=h.getHealth();
        if(analyze) {
            b.setHeroChargeType(ChargeType.NEUTRAL);
            assertTrue(b.performAnalyze()); round(b);
            turns++;
            assertTrue(h.isAlive());
        }
        while(!b.isBattleFinished() && turns<30) {
            turns++;
            var c=CombatBalance.enemyCharge(e);
            boolean aware=profile!=Profile.BEGINNER || turns%2==0;
            boolean hasPulse=h.getAbilityBook().getAbilities().stream().anyMatch(a->a instanceof RepulsionPulse);
            boolean control=(profile==Profile.STRATEGIC || profile==Profile.EXPLORER) && hasPulse && c!=ChargeType.NEUTRAL && turns==(analyze?2:1);
            b.setHeroChargeType(control?c:aware && c!=ChargeType.NEUTRAL?opposite(c):ChargeType.NEUTRAL);
            boolean hasImpulse=h.getAbilityBook().getAbilities().stream().anyMatch(a->a instanceof FieldImpulse);
            boolean shieldReady=h.getAbilityBook().getAbilities().stream().anyMatch(a->a instanceof EquipotentialShield && b.isAbilityAvailable(a));
            if(e instanceof UnstableConductor conductor && conductor.hasStoredEnergy() && shieldReady && e.getHealth()>CombatBalance.IMPULSE_OTHER) ability(b,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID);
            else if(control) ability(b,AbilityRegistry.REPULSION_PULSE_ID);
            else if(aware && hasImpulse && b.isAbilityAvailable(AbilityRegistry.get(AbilityRegistry.FIELD_IMPULSE_ID)) && (CombatBalance.impulseFavorable(h,e) || e instanceof UnstableConductor))
                ability(b,AbilityRegistry.FIELD_IMPULSE_ID);
            else b.performPlayerAttack();
            round(b);
        }
        System.out.printf("COMMON %s %s #%d actions=%d HP=%.1f->%.1f %s%n",profile,e.getClass().getSimpleName(),e.getEnemyId(),turns,start,h.getHealth(),b.getResult());
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        return turns;
    }
    private static int boss(Hero h,Profile profile) {
        var e=new BossEnemy(701,"Guardião",5,100);
        var b=new BattleController(h,e); int turns=0;
        while(!b.isBattleFinished() && turns<40) {
            turns++;
            var phase=e.getPhase(); var cycle=e.getPotentialCycle();
            String action;
            boolean error=(profile==Profile.BEGINNER && (turns==1 || turns==3)) || (profile==Profile.INTERMEDIATE && turns==1);
            if(error) { b.setHeroChargeType(ChargeType.NEUTRAL); b.performPlayerAttack(); action="golpe neutro"; }
            else switch(phase) {
                case POLARITY -> {
                    if(b.isAbilityAvailable(AbilityRegistry.get(AbilityRegistry.REPULSION_PULSE_ID))) {
                        b.setHeroChargeType(e.getChargeType()); ability(b,AbilityRegistry.REPULSION_PULSE_ID); action="pulso";
                    } else { b.setHeroChargeType(opposite(e.getChargeType())); b.performPlayerAttack(); action="golpe na recarga"; }
                }
                case FIELD -> {
                    b.setHeroChargeType(e.getFieldDirection()==BossEnemy.FieldDirection.LEFT?ChargeType.NEGATIVE:ChargeType.POSITIVE);
                    if(b.isAbilityAvailable(AbilityRegistry.get(AbilityRegistry.FIELD_IMPULSE_ID))) { ability(b,AbilityRegistry.FIELD_IMPULSE_ID); action="impulso"; }
                    else { b.performPlayerAttack(); action="golpe na recarga"; }
                }
                default -> {
                    b.setHeroChargeType(ChargeType.NEUTRAL);
                    if(cycle==BossEnemy.PotentialCycle.DISCHARGE) { ability(b,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID); action="escudo"; }
                    else { b.performPlayerAttack(); action="golpe"; }
                }
            }
            round(b);
            System.out.printf("BOSS %s turn=%d %s/%s %s hero=%.2f boss=%.2f%n",profile,turns,phase,cycle,action,h.getHealth(),e.getHealth());
        }
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        assertTrue(h.getHealth()>0);
        return turns;
    }
    @Test void completeBossWithRealActionsAndMistakes() {
        for(var p:Profile.values()) {
            var h=hero();
            learn(h,AbilityRegistry.REPULSION_PULSE_ID);
            learn(h,AbilityRegistry.FIELD_IMPULSE_ID);
            learn(h,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID);
            int turns=boss(h,p);
            assertTrue(turns<20);
            System.out.printf("BOSS RESULT %s actions=%d remaining=%.2f%n",p,turns,h.getHealth());
        }
    }
    @Test void journeyWithRealEncounterClassesAndRecovery() {
        for(var profile:Profile.values()) {
            var h=hero(); var p=new ChapterProgress();
            boolean all=profile==Profile.EXPLORER;
            int turns=0;
            if(all) turns+=common(h,new WanderingSpark(203),profile);
            turns+=common(h,new WanderingSpark(201),profile);
            turns+=common(h,new UncontrolledCharge(202,ChargeType.NEGATIVE),profile);
            if(profile!=Profile.STRATEGIC) h.takeDamage(CombatBalance.WET_WOOD);
            if(all) h.takeDamage(CombatBalance.EXPOSED_METAL);
            assertTrue(p.activateMonolithCheckpoint()); CombatBalance.healRegular(h);
            turns+=common(h,new UncontrolledCharge(204,ChargeType.POSITIVE),profile);
            System.out.printf("JOURNEY %s trail exit HP=%.1f%n",profile,h.getHealth());
            turns+=common(h,new WanderingSpark(302),profile);
            turns+=common(h,new UncontrolledCharge(301,ChargeType.POSITIVE),profile);
            p.completeQuiz(KnowledgeTopic.KNOW_CHARGE_SIGNS); Merchant.restoreEarnedRewards(h,p);
            turns+=common(h,new UncontrolledCharge(303,ChargeType.NEGATIVE),profile);
            System.out.printf("JOURNEY %s crossroads exit HP=%.1f%n",profile,h.getHealth());
            turns+=common(h,new CorruptedDipole(401,ChargeType.POSITIVE),profile);
            turns+=common(h,new UnstableConductor(402),profile);
            assertTrue(p.activateCoulombMonolith()); CombatBalance.healRegular(h);
            System.out.printf("JOURNEY %s valley exit HP=%.1f%n",profile,h.getHealth());
            if(all) turns+=common(h,new WanderingSpark(503),profile);
            turns+=common(h,new CorruptedDipole(501,ChargeType.NEGATIVE),profile);
            turns+=common(h,new UnstableConductor(502),profile);
            p.completeQuiz(KnowledgeTopic.KNOW_FIELD); Merchant.restoreEarnedRewards(h,p);
            turns+=common(h,new UncontrolledCharge(504,ChargeType.POSITIVE),profile);
            System.out.printf("JOURNEY %s plateau exit HP=%.1f%n",profile,h.getHealth());
            turns+=common(h,new UnstableConductor(601),profile);
            turns+=common(h,new CorruptedDipole(602,ChargeType.POSITIVE),profile);
            p.learn(KnowledgeTopic.KNOW_POTENTIAL); p.completeRuinsSeal(0); p.completeRuinsSeal(1);
            assertTrue(p.activateRuinsMonolith()); CombatBalance.healRegular(h);
            p.completeQuiz(KnowledgeTopic.KNOW_POTENTIAL); Merchant.restoreEarnedRewards(h,p);
            turns+=common(h,new UnstableConductor(603),profile);
            System.out.printf("JOURNEY %s ruins exit HP=%.1f%n",profile,h.getHealth());
            assertTrue(p.activateChamberMonolith()); h.restoreHealth();
            turns+=boss(h,profile);
            p.markBossDefeated(); p.recoverFragment();
            assertTrue(p.hasFragmentObtained());
            System.out.printf("JOURNEY RESULT %s actions=%d HP=%.2f%n",profile,turns,h.getHealth());
        }
    }
    @Test void failedAttemptRespawnsWithoutLosingProgressAndNewBossStartsClean() {
        var h=hero(); var p=new ChapterProgress();
        ExplorationController.prepareBossPreviewProgress(p,h);
        p.markEnemyDefeated(201); p.markEnemyDefeated(602);
        assertTrue(p.activateChamberMonolith());
        var old=new BossEnemy(701,"Guardião",5,100);
        var b=new BattleController(h,old);
        while(!b.isBattleFinished()) { b.performPlayerAttack(); round(b); }
        assertEquals(BattleController.BattleResult.DEFEAT,b.getResult());
        p.resetDefeatedEnemiesAfterDeath(); h.restoreHealth(); h.setChargeType(ChargeType.NEUTRAL);
        assertEquals(100,h.getHealth(),.001); assertFalse(h.isUnstable());
        assertTrue(p.getDefeatedEnemyIds().isEmpty());
        assertEquals(3,h.getAbilityBook().getAbilities().size());
        assertTrue(p.ruinsStabilized()); assertTrue(p.isChamberMonolithActivated());
        assertTrue(ExplorationController.canFaceBoss(p,h));
        assertTrue(boss(h,Profile.STRATEGIC)<20);
    }
    @Test void realAttacksCannotSkipProtectionAndWrongTimingCanBeRecovered() {
        var h=hero();
        learn(h,AbilityRegistry.REPULSION_PULSE_ID);
        learn(h,AbilityRegistry.FIELD_IMPULSE_ID);
        learn(h,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID);
        var e=new BossEnemy(701,"Guardião",5,100);
        var b=new BattleController(h,e);
        // Normal attack only, never injected damage.
        for(int i=0;i<3;i++){
            b.setHeroChargeType(opposite(e.getChargeType()));
            b.performPlayerAttack(); round(b);
        }
        assertEquals(100f*2/3,e.getHealth(),.001);
        assertEquals(BossEnemy.Phase.POLARITY,e.getPhase());
        assertTrue(e.protectionHint().contains("Pulso"));
        b.setHeroChargeType(ChargeType.NEUTRAL);
        ability(b,AbilityRegistry.REPULSION_PULSE_ID); round(b);
        assertFalse(e.isMechanicDemonstrated());
        b.performGrounding(); round(b);
        b.setHeroChargeType(e.getChargeType());
        ability(b,AbilityRegistry.REPULSION_PULSE_ID); round(b);
        assertEquals(BossEnemy.Phase.FIELD,e.getPhase());
        b.setHeroChargeType(ChargeType.NEUTRAL);
        ability(b,AbilityRegistry.FIELD_IMPULSE_ID); round(b);
        assertFalse(e.isMechanicDemonstrated());
        for(int i=0;i<3 && e.getPhase()==BossEnemy.Phase.FIELD;i++){
            b.setHeroChargeType(e.getFieldDirection()==BossEnemy.FieldDirection.LEFT?ChargeType.NEGATIVE:ChargeType.POSITIVE);
            if(b.isAbilityAvailable(AbilityRegistry.get(AbilityRegistry.FIELD_IMPULSE_ID))) ability(b,AbilityRegistry.FIELD_IMPULSE_ID);
            else b.performPlayerAttack();
            round(b);
        }
        assertEquals(BossEnemy.Phase.POTENTIAL,e.getPhase());
        assertEquals(BossEnemy.PotentialCycle.PREPARATION,e.getPotentialCycle());
        // Aterramento sozinho não abre a proteção. Escudo pode ser antecipado.
        b.performPlayerAttack(); round(b);
        assertEquals(BossEnemy.PotentialCycle.DISCHARGE,e.getPotentialCycle());
        float hp=h.getHealth();
        b.performGrounding(); round(b);
        assertEquals(hp-12.5,h.getHealth(),.001);
        assertTrue(h.isUnstable());
        assertFalse(e.isMechanicDemonstrated());
        assertEquals(BossEnemy.PotentialCycle.PREPARATION,e.getPotentialCycle());
        for(int i=0;i<12&&!b.isBattleFinished();i++){
            if(e.getPotentialCycle()==BossEnemy.PotentialCycle.DISCHARGE){
                hp=h.getHealth();
                ability(b,AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID); round(b);
                assertEquals(hp-5,h.getHealth(),.001);
                assertEquals(BossEnemy.PotentialCycle.VULNERABLE,e.getPotentialCycle());
            } else { b.performPlayerAttack(); round(b); }
        }
        assertEquals(BattleController.BattleResult.VICTORY,b.getResult());
        assertTrue(h.isAlive());
        assertFalse(h.isEquipotentialShieldActive());
    }
    @Test void regularMonolithFlagsSurviveDeathAndRepeatedVisits(@TempDir Path dir) throws Exception {
        var h=hero(); var p=new ChapterProgress();
        h.setHealth(10);
        assertTrue(p.activateMonolithCheckpoint());
        CombatBalance.healRegular(h);
        assertEquals(60,h.getHealth(),.001);
        assertFalse(p.activateMonolithCheckpoint());
        assertTrue(p.activateCoulombMonolith());
        CombatBalance.healRegular(h);
        assertEquals(100,h.getHealth(),.001);
        p.learn(KnowledgeTopic.KNOW_POTENTIAL);
        p.completeRuinsSeal(0); p.completeRuinsSeal(1);
        h.setHealth(21);
        assertTrue(p.activateRuinsMonolith());
        CombatBalance.healRegular(h);
        assertEquals(71,h.getHealth(),.001);
        var save=new SaveManager(dir.resolve("monoliths.txt"));
        save.save(p,h);
        var restored=new ChapterProgress(); var other=hero();
        save.load(restored,other);
        assertEquals(71,other.getHealth(),.001);
        restored.resetDefeatedEnemiesAfterDeath(); other.restoreHealth();
        assertEquals(100,other.getHealth(),.001);
        assertFalse(restored.activateMonolithCheckpoint());
        assertFalse(restored.activateCoulombMonolith());
        assertFalse(restored.activateRuinsMonolith());
    }
    @Test void strategicExplorerCanAnalyzeEveryCommonEnemyOnRepresentativeRoute() {
        var h=hero(); var p=new ChapterProgress();
        int turns=0;
        var profile=Profile.EXPLORER;
        turns+=common(h,new WanderingSpark(203),profile,true);
        turns+=common(h,new WanderingSpark(201),profile,true);
        turns+=common(h,new UncontrolledCharge(202,ChargeType.NEGATIVE),profile,true);
        h.takeDamage(CombatBalance.WET_WOOD);
        h.takeDamage(CombatBalance.EXPOSED_METAL);
        assertTrue(p.activateMonolithCheckpoint()); CombatBalance.healRegular(h);
        turns+=common(h,new UncontrolledCharge(204,ChargeType.POSITIVE),profile,true);
        turns+=common(h,new WanderingSpark(302),profile,true);
        turns+=common(h,new UncontrolledCharge(301,ChargeType.POSITIVE),profile,true);
        p.completeQuiz(KnowledgeTopic.KNOW_CHARGE_SIGNS); Merchant.restoreEarnedRewards(h,p);
        turns+=common(h,new UncontrolledCharge(303,ChargeType.NEGATIVE),profile,true);
        turns+=common(h,new CorruptedDipole(401,ChargeType.POSITIVE),profile,true);
        turns+=common(h,new UnstableConductor(402),profile,true);
        assertTrue(p.activateCoulombMonolith()); CombatBalance.healRegular(h);
        turns+=common(h,new WanderingSpark(503),profile,true);
        turns+=common(h,new CorruptedDipole(501,ChargeType.NEGATIVE),profile,true);
        turns+=common(h,new UnstableConductor(502),profile,true);
        p.completeQuiz(KnowledgeTopic.KNOW_FIELD); Merchant.restoreEarnedRewards(h,p);
        turns+=common(h,new UncontrolledCharge(504,ChargeType.POSITIVE),profile,true);
        turns+=common(h,new UnstableConductor(601),profile,true);
        turns+=common(h,new CorruptedDipole(602,ChargeType.POSITIVE),profile,true);
        float before=h.getHealth();
        p.learn(KnowledgeTopic.KNOW_POTENTIAL); p.completeRuinsSeal(0); p.completeRuinsSeal(1);
        assertTrue(p.activateRuinsMonolith()); CombatBalance.healRegular(h);
        p.completeQuiz(KnowledgeTopic.KNOW_POTENTIAL); Merchant.restoreEarnedRewards(h,p);
        turns+=common(h,new UnstableConductor(603),profile,true);
        System.out.printf("ANALYSIS ROUTE 16 encounters actions=%d before ruins heal HP=%.2f exit HP=%.2f%n",turns,before,h.getHealth());
        assertTrue(h.isAlive());
        assertTrue(p.activateChamberMonolith()); h.restoreHealth();
        assertTrue(boss(h,profile)<20);
    }
}
