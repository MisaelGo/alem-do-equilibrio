package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

final class SoundtrackScenarioChecks {
    @Test
    void everyRegionHasItsOwnMusicAndChamberIsNotBossBattle() {
        var paths = new HashSet<String>();
        for (var zone : ExplorationZone.values()) {
            String track = Soundtrack.forZone(zone);
            assertNotNull(track);
            assertTrue(track.startsWith("/audio/music_"));
            assertTrue(paths.add(track), "Faixa repetida: " + track);
        }
        assertEquals(Soundtrack.CHAMBER, Soundtrack.forZone(ExplorationZone.FRAGMENT_CHAMBER));
        assertNotEquals(Soundtrack.BOSS, Soundtrack.CHAMBER);
        assertNotEquals(Soundtrack.BATTLE, Soundtrack.BOSS);
        assertNotEquals(Soundtrack.ENDING, Soundtrack.BOSS);
    }

    @Test
    void previousTracksRemainAvailableAsFallback() {
        assertEquals(Soundtrack.OLD_NEUTRAL,
                Soundtrack.fallbackForZone(ExplorationZone.NEUTRAL_BORDER));
        assertEquals(Soundtrack.OLD_INSULATORS,
                Soundtrack.fallbackForZone(ExplorationZone.INSULATOR_TRAIL));
        assertNull(Soundtrack.fallbackForZone(ExplorationZone.FACTION_CROSSROADS));
    }
}
