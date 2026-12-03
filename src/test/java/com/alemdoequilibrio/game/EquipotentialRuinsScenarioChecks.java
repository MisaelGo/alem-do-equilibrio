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
                {SERA_X, SERA_Y + 50}, {ION_X, ION_Y + 50}, {1550,270},
                {CONDUCTOR_X,CONDUCTOR_Y},{DIPOLE_X,DIPOLE_Y},{880,540},{880,1200}}) {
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
}
