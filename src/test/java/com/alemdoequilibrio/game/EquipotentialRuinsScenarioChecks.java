package com.alemdoequilibrio.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.alemdoequilibrio.game.EquipotentialRuinsLayout.*;
import static org.junit.jupiter.api.Assertions.*;

class EquipotentialRuinsScenarioChecks {
    private CollisionManager collisions() {
        List<Interactable> objects = new ArrayList<>();
        for (var s : SEALS) objects.add(new SceneryInteractable("selo", s.id(), CENTER_X - 18, s.y() - 18, 36, 36));
        var foot = MONOLITH.base();
        objects.add(new SceneryInteractable("monólito", MONOLITH_INTERACTION, foot.getMinX(), foot.getMinY(),
                foot.getWidth(), foot.getHeight()));
        var core = CORE.base();
        objects.add(new SceneryInteractable("obelisco", CENTRAL_OBELISK_INTERACTION, core.getMinX(), core.getMinY(), core.getWidth(), core.getHeight()));
        objects.add(new SceneryInteractable("Sera", "SERA_POTENTIAL", SERA_X, SERA_Y, 40, 50));
        objects.add(new SceneryInteractable("Íon", "ION_INTRO_III", ION_X, ION_Y, 40, 50));
        CollisionManager collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.EQUIPOTENTIAL_RUINS, objects);
        return collisions;
    }

    @Test void fullHeroCirclesAndSealCentersAreClear() {
        CollisionManager map = collisions();
        assertEquals(List.of(1080, 560, 1220, 420), SEALS.stream().map(Seal::y).toList());
        for (int radius : new int[]{140, 260, 400}) {
            for (int sample = 0; sample < 4096; sample++) {
                double angle = sample * Math.PI / 2048;
                assertFalse(map.collides(900 + radius * Math.cos(angle) - 20,
                        820 + radius * Math.sin(angle) - 20, 40, 40));
            }
        }
    }

    @Test void sideChambersGatesAndInteractionsShareOneWalkableArea() {
        var map = collisions();
        int step = 10, count = (SIZE - 40) / step + 1;
        boolean[][] free = new boolean[count][count], visited = new boolean[count][count];
        for (int x = 0; x < count; x++)
            for (int y = 0; y < count; y++) free[x][y] = !map.collides(x * step, y * step, 40, 40);
        var queue = new ArrayDeque<int[]>();
        queue.add(new int[]{SPAWN_X / step, SPAWN_Y / step});
        visited[SPAWN_X / step][SPAWN_Y / step] = true;
        int[][] directions = {{0,1},{0,-1},{1,0},{-1,0}};
        while (!queue.isEmpty()) {
            int[] point = queue.remove();
            for (int[] dir : directions) {
                int x = point[0] + dir[0], y = point[1] + dir[1];
                if (x >= 0 && y >= 0 && x < count && y < count && free[x][y] && !visited[x][y]) {
                    visited[x][y] = true;
                    queue.add(new int[]{x,y});
                }
            }
        }
        for (int x = 0; x < count; x++) assertArrayEquals(free[x], visited[x]);
        for (int[] point : new int[][]{{0,1540},{1760,280},{RETURN_X,RETURN_Y},
                {SERA_X, SERA_Y + 50}, {ION_X, ION_Y + 50}, {1560,360},
                {CONDUCTOR_X,CONDUCTOR_Y},{DIPOLE_X,DIPOLE_Y},{PRACTICE_CONDUCTOR_X,PRACTICE_CONDUCTOR_Y},{880,540},{880,1200}}) {
            assertTrue(visited[point[0] / step][point[1] / step]);
        }
        for (int y = 0; y < SIZE; y++) {
            assertEquals(y < 1460 || y >= 1660, map.collides(0, y, 1, 1));
            assertEquals(y < 200 || y >= 400, map.collides(1799, y, 1, 1));
        }
    }

    @Test void resourcesForSanctuaryActorsEnemiesAndTilesExist() {
        for (String resource : List.of(RuinsSanctuaryView.PILLAR, RuinsSanctuaryView.GEM,
                RuinsSanctuaryView.MONOLITH_IMAGE, "/images/tile_ruins_wall.png", "/images/tile_ruins_slab.png",
                "/images/tile_chamber_obsidian.png", "/images/tile_neutral_path.png",
                "/images/tile_ruins_gold_rune.png", "/images/npc_sera.png", "/images/npc_merchant_ion.png",
                "/images/enemy_map_dipole.png", "/images/enemy_map_conductor.png")) {
            assertNotNull(getClass().getResource(resource), resource);
        }
    }
    @Test void allRelicsHaveProportionalGeometryAndCorrectSolidAreas() {
        var map = collisions();
        assertEquals(128, MONOLITH.w(), .001);
        assertEquals(153.0 / 105, MONOLITH.h() / MONOLITH.w(), .001);
        assertEquals(821.0 / 387, CORE.h() / CORE.w(), .001);
        assertEquals(CENTER_X, CORE.x() + CORE.w() / 2, .001);
        assertEquals(CENTER_Y, CORE.base().getMinY() + CORE.base().getHeight() / 2, .001);
        for (var relic : RELICS) {
            for (var area : relic.collisionAreas()) {
                assertTrue(map.collides(area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight()));
            }
            if (relic.elevated()) {
                assertTrue(ZoneManager.ruinsObeliskOccludes(relic.x(), relic.y(), relic));
                assertFalse(ZoneManager.ruinsObeliskOccludes(relic.x(), relic.foot(), relic));
                assertFalse(ZoneManager.ruinsObeliskOccludes(relic.x() - 50, relic.y(), relic));
                assertTrue(relic.base().getHeight() < relic.h());
            } else if (relic.kind() != Kind.MONOLITH) {
                assertEquals(relic.h(), relic.base().getHeight(), .001);
            }
        }
        for (int[] former : new int[][]{{347,900},{573,245},{1526,819}}) {
            assertFalse(map.collides(former[0],former[1],1,1), "Former cut crystal");
        }
        for (double y = MONOLITH.y() + 1; y < MONOLITH.foot(); y += 1)
            assertTrue(map.collides(MONOLITH.x() + MONOLITH.w() / 2,y,1,1));
    }

    @Test void movedActorsAndPillarUsePavedGalleryAndInteractionsAreAccessible() {
        var map = collisions();
        var moved = RELICS.stream().filter(r -> r.kind() == Kind.PILLAR && r.x() == 1540).findFirst().orElseThrow();
        assertTrue(galleryFloor((int)((moved.x()+moved.w()/2)/TILE), (int)((moved.foot()-1)/TILE)));
        assertTrue(galleryFloor((ION_X+20)/TILE,(ION_Y+25)/TILE));
        for (var relic : List.of(CORE, MONOLITH)) {
            var area = relic.base();
            double x = area.getMinX() + area.getWidth()/2 - 20;
            double y = area.getMaxY() + 1;
            assertFalse(map.collides(x,y,40,40));
            assertTrue(y+20-area.getMaxY() <= RuinsSealMechanics.INTERACTION_RADIUS);
        }
        assertFalse(map.collides(ION_X, ION_Y + 50,40,40));
    }

    @Test void bothSealPairsCanBeCompletedAlongEitherHalfCircle() {
        var map = collisions();
        for (int pair = 0; pair < 2; pair++) for (int direction : new int[]{-1,1}) {
            var attempt = new RuinsSealMechanics();
            int radius = RuinsSealMechanics.radius(pair);
            assertTrue(attempt.begin(pair,CENTER_X,CENTER_Y+radius));
            for (int sample = 1; sample <= 360; sample++) {
                double angle = Math.PI/2 + direction*Math.PI*sample/360;
                double x = CENTER_X + radius*Math.cos(angle), y = CENTER_Y+radius*Math.sin(angle);
                assertFalse(map.collides(x-20,y-20,40,40));
                attempt.advance(x,y);
                assertEquals(pair,attempt.activePair());
            }
            assertTrue(attempt.finish(pair,CENTER_X,CENTER_Y-radius));
        }
    }
}
