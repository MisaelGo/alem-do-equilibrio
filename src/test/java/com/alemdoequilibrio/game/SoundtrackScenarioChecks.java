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
    @Test
    void allBattleSoundEffectsArePackaged() throws Exception {
        int checked = 0;
        for (var field : BattleView.class.getDeclaredFields()) {
            if (!field.getName().startsWith("SFX_") || field.getType() != String.class
                    || !java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            String path = (String) field.get(null);
            try (var stream = BattleView.class.getResourceAsStream(path)) {
                assertNotNull(stream, field.getName() + ": " + path);
                assertNotEquals(-1, stream.read(), "Áudio vazio: " + path);
            }
            checked++;
        }
        assertEquals(7, checked);
        assertNotNull(BattleView.class.getResource(Soundtrack.VICTORY));
    }
}
