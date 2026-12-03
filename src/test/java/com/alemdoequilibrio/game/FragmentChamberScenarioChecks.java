package com.alemdoequilibrio.game;

import java.util.ArrayDeque;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.alemdoequilibrio.game.FragmentChamberLayout.*;
import static org.junit.jupiter.api.Assertions.*;

class FragmentChamberScenarioChecks {
    private static Interactable interactive(Fixture fixture, String id) {
        var foot = fixture.base();
        return new SceneryInteractable(id, id, foot.getMinX(), foot.getMinY(), foot.getWidth(), foot.getHeight());
    }

    private static CollisionManager collisions() {
        var collisions = new CollisionManager();
        collisions.loadZone(ExplorationZone.FRAGMENT_CHAMBER,
                List.of(interactive(SAVE_STONE, MONOLITH)));
        return collisions;
    }

    @Test void allTilesMatchWallsOrVisibleBasesAndGates() {
        var collisions = collisions();
        for (int r = 0; r < COUNT; r++) {
            for (int c = 0; c < COUNT; c++) {
                int x = c*TILE + TILE/2, y = r*TILE + TILE/2;
                boolean solid = wall(c, r) || FIXTURES.stream().anyMatch(f -> f.base().intersects(x, y, 1, 1));
                assertEquals(solid, collisions.collides(x, y, 1, 1));
            }
        }
        for (int y = 0; y < SIZE; y++) {
            assertEquals(y < 1480 || y >= 1680, collisions.collides(0, y, 1, 1));
            // O corredor leste é desenhado e colidido por tiles, cujo centro define a abertura.
            int tileCenterY = (y / TILE) * TILE + TILE / 2;
            assertEquals(tileCenterY < EAST_GATE_TOP || tileCenterY >= EAST_GATE_TOP + EAST_GATE_HEIGHT,
                    collisions.collides(SIZE - 1, y, 1, 1));
        }
    }

    @Test void fullHeroCanReachMonolithBossAndEastGate() {
        var collisions = collisions();
        int step = 10, count = (SIZE - 40) / step + 1;
        boolean[][] visited = new boolean[count][count];
        var open = new ArrayDeque<int[]>();
        open.add(new int[]{6,156});
        visited[6][156] = true;
        assertFalse(collisions.collides(60,1560,40,40));
        int[][] directions = {{1,0},{-1,0},{0,1},{0,-1}};
        while (!open.isEmpty()) {
            var p = open.remove();
            for (var delta : directions) {
                int x = p[0] + delta[0], y = p[1] + delta[1];
                if (x < 0 || y < 0 || x >= count || y >= count || visited[x][y]) continue;
                if (!collisions.collides(x * step, y * step, 40, 40)) {
                    open.add(new int[]{x,y});
                    visited[x][y] = true;
                }
            }
        }
        assertTrue(visited[0][156]);
        assertTrue(visited[GUARDIAN_X/step][GUARDIAN_Y/step]);
        assertTrue(visited[(SIZE-40)/step][EAST_RETURN_Y/step]);
        for (var f : List.of(SAVE_STONE)) {
            // A face sul está ao alcance de interação (30 px a partir do centro do herói).
            assertTrue(visited[(f.x()-20)/step][(f.foot()+9)/step]);
            assertTrue(((f.foot()+9)/step)*step + 20 - f.foot() <= 30);
        }
        for (int x=0; x<count; x++)
            for (int y=0; y<count; y++)
                assertEquals(!collisions.collides(x*step, y*step, 40, 40), visited[x][y]);
    }

    @Test void towersAndObelisksHaveBaseCollisionAndDepth() {
        var map = collisions();
        for (var f : FIXTURES) {
            if (f.kind() != Kind.COLUMN && f.kind() != Kind.SPLINTER) continue;
            assertTrue(map.collides(f.x(), f.foot() - 5, 1, 1));
            assertTrue(ZoneManager.chamberFixtureOccludes(f.x()-20, f.foot()-70, f, f.height()));
            assertFalse(ZoneManager.chamberFixtureOccludes(f.x()-20, f.foot()+1, f, f.height()));
            assertFalse(ZoneManager.chamberFixtureOccludes(f.x()+f.width(), f.foot()-70, f, f.height()));
        }
        assertEquals("/images/boss_capitulo1_dialogue.png", DialogueController.getPortraitPath("Guardião"));
    }

    @Test void guardianGateArtworkFitsOpeningWithoutDistortion() throws Exception {
        try (var stream = getClass().getResourceAsStream(FragmentChamberView.GATE_ART)) {
            assertNotNull(stream);
            var art = javax.imageio.ImageIO.read(stream);
            assertNotNull(art);
            assertEquals(604, art.getWidth());
            assertEquals(922, art.getHeight());
            assertTrue(art.getColorModel().hasAlpha());
            double width = EAST_GATE_HEIGHT * (double) art.getWidth() / art.getHeight();
            assertTrue(1782 - width >= 1200);
            assertEquals(900, EAST_GATE_TOP + EAST_GATE_HEIGHT);
        }
    }

    @Test void chamberTexturesAndGuardianSpriteAreInTheGame() {
        for (String path : List.of(FragmentChamberView.STONE, FragmentChamberView.SIGIL,
                FragmentChamberView.GEM, FragmentChamberView.MONOLITH_ART, "/images/tile_chamber_obsidian.png",
                "/images/tile_chamber_core_floor.png", FragmentChamberView.TOWER_ART,
                "/images/boss_capitulo1.png", "/images/boss_capitulo1_dialogue.png"))
            assertNotNull(getClass().getResource(path), path);
    }
}
