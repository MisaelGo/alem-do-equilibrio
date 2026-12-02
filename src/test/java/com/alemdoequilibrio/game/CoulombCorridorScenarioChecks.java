package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static com.alemdoequilibrio.game.CoulombCorridorPuzzle.Rail.*;
import static org.junit.jupiter.api.Assertions.*;

final class CoulombCorridorScenarioChecks {
    @Test
    void forcesFollowInverseSquareAndBothRailsShareOneSafetyLimit() {
        for (var rail : CoulombCorridorPuzzle.Rail.values()) {
            assertEquals(rail.forceAt(1) / 4, rail.forceAt(2), 1e-12);
            assertEquals(rail.forceAt(1) / 9, rail.forceAt(3), 1e-12);
        }
        var atDoubleDistance = new CoulombCorridorPuzzle(true, 2, 2);
        assertTrue(atDoubleDistance.isSafe(POSITIVE));
        assertFalse(atDoubleDistance.isSafe(NEGATIVE));
        assertFalse(atDoubleDistance.stabilized());
    }

    @Test
    void railsAreReversibleUntilBothAreSafeAndStayLockedAfterwards() {
        var fresh = CoulombCorridorPuzzle.initial();
        assertEquals(fresh, fresh.move(POSITIVE, 1));
        var start = new CoulombCorridorPuzzle(true, 1, 1);
        assertEquals(start, start.move(NEGATIVE, -1));
        var negativeSafe = start.move(NEGATIVE, 1).move(NEGATIVE, 1);
        assertEquals(negativeSafe, negativeSafe.move(NEGATIVE, 1));
        assertFalse(negativeSafe.move(NEGATIVE, -1).isSafe(NEGATIVE));
        assertFalse(negativeSafe.stabilized());
        var complete = negativeSafe.move(POSITIVE, 1);
        assertTrue(complete.stabilized());
        assertEquals(complete, complete.move(NEGATIVE, -1));
    }
}
