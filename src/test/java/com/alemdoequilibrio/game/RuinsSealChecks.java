package com.alemdoequilibrio.game;
import com.alemdoequilibrio.core.SaveManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class RuinsSealChecks {
    @Test void bothDirectionsAndRadii() {
        for (int pair=0;pair<2;pair++) for(int sign:new int[]{-1,1}) {
            var m=new RuinsSealMechanics();
            int r=RuinsSealMechanics.radius(pair);
            assertTrue(m.begin(pair,900,820+r));
            for(int i=1;i<=180;i++){
                double a=Math.PI/2+sign*Math.PI*i/180;
                m.advance(900+r*Math.cos(a),820+r*Math.sin(a));
            }
            assertTrue(m.finish(pair,900,820-r));
        }
    }
    @Test void shortcutsAndLeavingBandFail() {
        var m=new RuinsSealMechanics();
        assertFalse(m.finish(0,900,560));
        assertTrue(m.begin(0,900,1080));
        assertFalse(m.finish(0,900,560));
        assertEquals(-1,m.activePair());
        assertTrue(m.begin(0,900,1080));
        m.advance(900,1111);
        assertEquals(-1,m.activePair());
        assertTrue(m.begin(0,900,1080));
        assertEquals(0,m.deltaPotential(900,1080),1e-9);
        assertEquals(RuinsSealMechanics.potential(900,1080),RuinsSealMechanics.potential(900,560),1e-9);
    }
    @Test void orderedProgressAndSave(@TempDir Path dir) throws Exception {
        var p=new ChapterProgress();
        var hero=new Hero(0,0,200);
        assertFalse(p.completeRuinsSeal(0));
        p.learn(KnowledgeTopic.KNOW_POTENTIAL);
        assertFalse(p.completeRuinsSeal(1));
        assertTrue(p.completeRuinsSeal(0));
        assertFalse(p.completeRuinsSeal(0));
        assertFalse(p.activateRuinsMonolith());
        var save=new SaveManager(dir.resolve("ruins.txt"));
        save.save(p,hero);
        var restored=new ChapterProgress();
        save.load(restored,hero);
        assertEquals(1,restored.getRuinsSealsCompleted());
        assertTrue(restored.completeRuinsSeal(1));
        assertTrue(restored.activateRuinsMonolith());
        assertFalse(restored.activateRuinsMonolith());
        save.save(restored,hero);
        save.load(p,hero);
        assertTrue(p.ruinsStabilized());
        assertTrue(p.isRuinsMonolithActivated());
        assertEquals(ExplorationZone.EQUIPOTENTIAL_RUINS,p.getCheckpoint());
    }
}
