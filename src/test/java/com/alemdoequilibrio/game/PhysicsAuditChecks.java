package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ElectricPhysics;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.alemdoequilibrio.game.CoulombCorridorPuzzle.Rail.*;
import static com.alemdoequilibrio.game.PlanaltoFieldMechanics.*;

final class PhysicsAuditChecks {
    @Test void machineConservesChargeInEveryReachableDistribution() {
        // A enumeração reexecuta transferências no modelo real, inclusive sequências não ótimas.
        record Path(List<int[]> steps) {}
        var queue = new ArrayDeque<Path>();
        var seen = new HashSet<String>();
        queue.add(new Path(List.of()));
        seen.add("[3, -5, 2]");
        boolean balanced = false;
        while (!queue.isEmpty()) {
            var path = queue.remove();
            var puzzle = new ChargeBalancePuzzle();
            for (var step : path.steps()) assertTrue(puzzle.transferElectron(step[0], step[1]));
            assertEquals(0, puzzle.totalCharge());
            balanced |= puzzle.isBalanced();
            for (int from=0; from<3; from++) for (int to=0; to<3; to++) {
                var copy = new ChargeBalancePuzzle();
                for (var step : path.steps()) copy.transferElectron(step[0],step[1]);
                int beforeFrom=copy.charge(from), beforeTo=copy.charge(to);
                boolean moved=copy.transferElectron(from,to);
                assertEquals(from!=to && beforeFrom<5,moved);
                assertEquals(0,copy.totalCharge());
                if (!moved) continue;
                assertEquals(beforeFrom+1,copy.charge(from));
                assertEquals(beforeTo-1,copy.charge(to));
                int[] charges={copy.charge(0),copy.charge(1),copy.charge(2)};
                assertEquals(Arrays.stream(charges).allMatch(q->q==0),copy.isBalanced());
                if (seen.add(Arrays.toString(charges))) {
                    var steps=new ArrayList<>(path.steps());
                    steps.add(new int[]{from,to});
                    queue.add(new Path(steps));
                }
            }
        }
        assertEquals(136,seen.size()); // C(17,2) distribuições de 15 elétrons.
        assertTrue(balanced);
    }

    @Test void coulombMagnitudeAndActualRailSensors() {
        double f = ElectricPhysics.coulombForce(1e-6,1e-6,1);
        assertEquals(0.009,f,1e-12);
        assertEquals(f,ElectricPhysics.coulombForce(-1e-6,1e-6,1),1e-12);
        assertEquals(f/4,ElectricPhysics.coulombForce(1e-6,1e-6,2),1e-12);
        assertEquals(f/9,ElectricPhysics.coulombForce(1e-6,1e-6,3),1e-12);
        assertEquals(2*f,ElectricPhysics.coulombForce(2e-6,1e-6,1),1e-12);
        assertEquals(4*f,ElectricPhysics.coulombForce(2e-6,-2e-6,1),1e-12);
        assertEquals(0,ElectricPhysics.coulombForce(0,1e-6,1));
        assertEquals(0,ElectricPhysics.electricFieldMagnitude(0,1));
        for (double invalid : new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,()->ElectricPhysics.coulombForce(1,1,invalid));
            assertThrows(IllegalArgumentException.class,()->ElectricPhysics.electricFieldMagnitude(1,invalid));
        }
        assertThrows(IllegalArgumentException.class,()->ElectricPhysics.coulombForce(Double.NaN,1,1));
        assertThrows(IllegalArgumentException.class,()->ElectricPhysics.electricFieldMagnitude(Double.NEGATIVE_INFINITY,1));
        var p = new ChapterProgress();
        p.meetCoulombVector();
        p.moveCoulombPylon(POSITIVE,1);
        assertTrue(p.getCorridor().isSafe(POSITIVE));
        p.moveCoulombPylon(NEGATIVE,1);
        assertFalse(p.getCorridor().isSafe(NEGATIVE));
        assertFalse(p.getCorridor().stabilized());
        p.moveCoulombPylon(NEGATIVE,1);
        assertTrue(p.getCorridor().stabilized());
        var locked=p.getCorridor();
        p.moveCoulombPylon(POSITIVE,-1);
        assertEquals(locked,p.getCorridor());
    }

    @Test void actualFieldVectorsAndSuperposition() {
        for (var s : PlanaltoSectors.ALL) {
            var c=s.active().center();
            var plus=localForce(PlanaltoSectors.ALL,ChargeType.POSITIVE,c.x(),c.y());
            var minus=localForce(PlanaltoSectors.ALL,ChargeType.NEGATIVE,c.x(),c.y());
            assertEquals(plus.times(-1),minus);
            assertEquals(new Vector(0,0),localForce(PlanaltoSectors.ALL,ChargeType.NEUTRAL,c.x(),c.y()));
        }
        assertEquals(new Vector(0.8,0),PlanaltoSectors.ALL.get(0).force(ChargeType.POSITIVE));
        assertEquals(new Vector(-0.8,0),PlanaltoSectors.ALL.get(1).force(ChargeType.POSITIVE));
        assertEquals(new Vector(0,-1),PlanaltoSectors.ALL.get(2).force(ChargeType.POSITIVE));
        assertEquals(new Vector(3,0),PlanaltoFieldChecks.sector(Id.FIELD_3,new Vector(1,0),new Vector(2,0)).force(ChargeType.POSITIVE));
        assertEquals(new Vector(0,0),PlanaltoFieldChecks.sector(Id.FIELD_3,new Vector(1,2),new Vector(-1,-2)).force(ChargeType.POSITIVE));
        assertEquals(new Vector(1,3),PlanaltoFieldChecks.sector(Id.FIELD_3,new Vector(2,1),new Vector(-1,2)).force(ChargeType.POSITIVE));
    }

    @Test void radialPotentialMatchesRealSealGeometry() {
        for(int pair=0;pair<2;pair++){
            int r=RuinsSealMechanics.radius(pair), start=RuinsSealMechanics.startY(pair), end=RuinsSealMechanics.endY(pair);
            double v=RuinsSealMechanics.potential(900,start);
            assertEquals(v,RuinsSealMechanics.potential(900,end),1e-10);
            assertEquals(v,RuinsSealMechanics.potential(900+r,820),1e-10);
            assertEquals(v,RuinsSealMechanics.potential(900-r,820),1e-10);
            var mechanics=new RuinsSealMechanics();
            assertTrue(mechanics.begin(pair,900,start));
            assertEquals(0,mechanics.deltaPotential(900,start),1e-10);
            assertFalse(mechanics.finish(pair,900,end)); // atalho viola apenas a regra fictícia
            assertEquals(-1,mechanics.activePair());
        }
        assertEquals(10,RuinsSealMechanics.potential(900,1080),1e-10);
        assertEquals(6.5,RuinsSealMechanics.potential(900,1220),1e-10);
    }

    @Test void surfacesAndInstalledPlatesUseActualDamageClassification() {
        int ceramic=0, wet=0, metal=0;
        for(int col=0;col<80;col++) for(int row=0;row<45;row++){
            if(InsulatorTrailLayout.isWallTile(col,row,80,45)) continue;
            var initial=ExplorationController.insulatorSurface(col,row,0);
            var complete=ExplorationController.insulatorSurface(col,row,ChapterProgress.CERAMIC_BRIDGE_PLATES);
            switch(initial){
                case SAFE -> {ceramic++; assertEquals(initial,complete);}
                case WET_WOOD -> {wet++; assertEquals(initial,complete);}
                case EXPOSED_METAL -> {
                    metal++; int section=InsulatorTrailLayout.getBridgeSectionForTile(col,row);
                    assertEquals(initial,ExplorationController.insulatorSurface(col,row,section));
                    assertEquals(ExplorationController.InsulatorSurface.SAFE,ExplorationController.insulatorSurface(col,row,section+1));
                    assertEquals(ExplorationController.InsulatorSurface.SAFE,complete);
                }
            }
        }
        assertTrue(ceramic>0 && wet>0 && metal>0);
    }

    @Test void repulsionRequiresEqualNonzeroSignsForOrdinaryEnemies() {
        for(var heroCharge:ChargeType.values()) for(var enemyCharge:List.of(ChargeType.POSITIVE,ChargeType.NEGATIVE)){
            var hero=new Hero(0,0,200);
            hero.setChargeType(heroCharge);
            hero.learnAbility(new RepulsionPulse(),true);
            var battle=new BattleController(hero,new UncontrolledCharge(1,enemyCharge));
            battle.performPlayerAbility(); battle.performEnemyTurn();
            assertEquals(heroCharge==enemyCharge,battle.wasLastEnemyTurnInterrupted());
        }
    }

    @Test void allQuestionBankTopicsHaveValidUniqueIdsAndFeedback() {
        var bank=new QuestionBank(); bank.loadQuestionsFromFile("/questions/questions.csv");
        assertEquals(58,bank.getTotalQuestions());
        var ids=new HashSet<String>();
        var counts=Map.of(KnowledgeTopic.KNOW_CHARGE_SIGNS,8,KnowledgeTopic.KNOW_ELECTRIZATION,10,
                KnowledgeTopic.KNOW_FACTION_CONFLICT,10,KnowledgeTopic.KNOW_COULOMB,10,
                KnowledgeTopic.KNOW_FIELD,10,KnowledgeTopic.KNOW_POTENTIAL,10);
        for(var entry:counts.entrySet()){
            var questions=bank.getQuestionsForQuiz(entry.getKey(),100);
            assertEquals(entry.getValue().intValue(),questions.size());
            for(var q:questions){
                assertTrue(ids.add(q.getId())); assertEquals(entry.getKey(),q.getTopic());
                assertFalse(q.getPrompt().isBlank()); assertEquals(4,q.getOptions().length);
                assertTrue(q.getCorrectIndex()>=0 && q.getCorrectIndex()<4);
                for(int i=0;i<4;i++) assertTrue(q.getFeedbackForOption(i).startsWith(i==q.getCorrectIndex()?"Correto!":"Incorreto."));
            }
        }
        assertEquals(58,ids.size());
    }
}
