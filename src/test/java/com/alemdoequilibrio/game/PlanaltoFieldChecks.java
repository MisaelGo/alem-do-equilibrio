package com.alemdoequilibrio.game;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.alemdoequilibrio.game.PlanaltoFieldMechanics.*;

final class PlanaltoFieldChecks {
    static Sector sector(Id id, Vector... vectors) {
        return new Sector(id, new Region(0, 0, 10, 30), new Region(0, 0, 110, 30),
                new Region(100, 0, 10, 30), new Vector(125, 15), List.of(vectors));
    }

    @Test void forceUsesVectorSumBeforeCharge() {
        var s = sector(Id.FIELD_3, new Vector(2, 3), new Vector(-2, 1));
        assertEquals(4, s.force(ChargeType.POSITIVE).y());
        assertEquals(-4, s.force(ChargeType.NEGATIVE).y());
        assertEquals(0, s.force(ChargeType.POSITIVE).x());
        assertEquals(0, s.force(ChargeType.NEUTRAL).y());
        assertEquals(0, sector(Id.FIELD_3, new Vector(1, 2), new Vector(-1, -2))
                .force(ChargeType.POSITIVE).y());
    }

    @Test void playableBanksFollowTheChargeSequenceAndHaveSafeCheckpoints() {
        var collision = new CollisionManager();
        collision.loadZone(ExplorationZone.FIELD_PLATEAU, List.of());
        for (var sector : PlanaltoSectors.ALL) {
            var start = sector.entry().center();
            var goal = sector.arrival().center();
            assertFalse(collision.collides(sector.safeCenter().x() - 20, sector.safeCenter().y() - 20, 40, 40));
            assertFalse(sector.active().contains(sector.safeCenter().x(), sector.safeCenter().y()));
            for (var charge : ChargeType.values()) {
                var attempt = new PlanaltoFieldMechanics();
                boolean crossed = false;
                for (double x = start.x(); x < goal.x(); x += 2) {
                    assertFalse(collision.collides(x - 20, start.y() - 20, 40, 40));
                    if (attempt.advance(sector, charge, x, start.y(), x + 2, start.y())) {
                        crossed = true;
                        break;
                    }
                }
                boolean expected = switch (sector.id()) {
                    case FIELD_1 -> charge == ChargeType.POSITIVE;
                    case FIELD_2 -> charge == ChargeType.NEGATIVE;
                    case FIELD_3 -> charge == ChargeType.NEUTRAL;
                };
                assertEquals(expected, crossed, sector.id() + " " + charge);
            }
        }
    }

    @Test void firstFieldOpposesWalkingWithNegativeCharge() {
        var sector = PlanaltoSectors.ALL.get(0);
        assertEquals(Id.FIELD_1, sector.id());
        // O deslocamento soma o vetor de marcha (módulo máximo 1) à força local.
        assertTrue(1 + sector.force(ChargeType.NEGATIVE).x() < 0);
        assertTrue(1 + sector.force(ChargeType.POSITIVE).x() > 1);
        assertEquals(0.0, sector.force(ChargeType.NEUTRAL).x());
    }

    @Test void localForceDoesNotDependOnProgress() {
        for (var s : PlanaltoSectors.ALL) {
            var center = s.active().center();
            for (var charge : ChargeType.values()) {
                assertEquals(s.force(charge), PlanaltoFieldMechanics.localForce(
                        PlanaltoSectors.ALL, charge, center.x(), center.y()));
            }
        }
        var outside = PlanaltoFieldMechanics.localForce(PlanaltoSectors.ALL, ChargeType.POSITIVE, 0, 0);
        assertEquals(0, outside.x());
        assertEquals(0, outside.y());
    }

    @Test void thirdSectorRejectsLateNeutralSwitchAndAllowsRetry() {
        var s = sector(Id.FIELD_3, new Vector(0, -1));
        var attempt = new PlanaltoFieldMechanics();
        assertFalse(attempt.advance(s, ChargeType.POSITIVE, 5, 15, 95, 15));
        assertFalse(attempt.advance(s, ChargeType.NEUTRAL, 95, 15, 104, 15));
        assertFalse(attempt.advance(s, ChargeType.NEUTRAL, 104, 15, 115, 15));
        assertTrue(attempt.advance(s, ChargeType.NEUTRAL, 5, 15, 104, 15));
    }

    @Test void lateSwitchBypassAndPushingAgainstWallDoNotCount() {
        var s = sector(Id.FIELD_2, new Vector(-1, 0));
        var attempt = new PlanaltoFieldMechanics();
        assertFalse(attempt.advance(s, ChargeType.NEGATIVE, 90, 15, 104, 15));
        assertFalse(attempt.advance(s, ChargeType.NEUTRAL, 5, 15, 95, 15));
        assertFalse(attempt.advance(s, ChargeType.NEGATIVE, 95, 15, 95, 15));
        assertFalse(attempt.advance(s, ChargeType.NEGATIVE, 95, 15, 104, 15));
        assertFalse(attempt.advance(s, ChargeType.NEGATIVE, 104, 15, 115, 15));
        assertTrue(attempt.advance(s, ChargeType.NEGATIVE, 5, 15, 104, 15));
    }
}
