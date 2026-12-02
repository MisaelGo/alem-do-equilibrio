package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class FactionCrossroadsLayoutChecks {
    private static final int COLUMNS = 80;
    private static final int ROWS = 45;

    @Test
    void bothGatesMatchTheRoadWithoutGapsOrInvisibleWalls() {
        for (int row = 0; row < ROWS; row++) {
            boolean gate = row >= FactionCrossroadsLayout.GATE_FIRST_ROW
                    && row <= FactionCrossroadsLayout.GATE_LAST_ROW;
            for (int col : new int[]{0, 1, 78, 79}) {
                assertEquals(gate,
                        !FactionCrossroadsLayout.isWallTile(col, row, COLUMNS, ROWS));
                if (gate) {
                    assertTrue(FactionCrossroadsLayout.isPathTile(col, row));
                }
            }
        }
        assertEquals(160, FactionCrossroadsLayout.GATE_HEIGHT);
        assertEquals(InsulatorTrailLayout.EAST_GATE_LAST_ROW
                - InsulatorTrailLayout.EAST_GATE_FIRST_ROW + 1,
                FactionCrossroadsLayout.PATH_WIDTH_TILES);
        assertEquals(FactionCrossroadsLayout.PATH_WIDTH_TILES,
                FactionCrossroadsLayout.CENTRAL_LAST_COL
                    - FactionCrossroadsLayout.CENTRAL_FIRST_COL + 1);
    }

    @Test
    void charactersAndMachineAreOutsideTheRoadOnTheirRespectiveSides() {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        int row = FactionCrossroadsLayout.NPC_Y / tile;
        int maraCol = FactionCrossroadsLayout.MARA_X / tile;
        int eliaCol = FactionCrossroadsLayout.ELIA_X / tile;
        assertTrue(maraCol < FactionCrossroadsLayout.CENTRAL_FIRST_COL);
        assertTrue(eliaCol > FactionCrossroadsLayout.CENTRAL_LAST_COL);
        assertFalse(FactionCrossroadsLayout.isPathTile(maraCol, row));
        assertFalse(FactionCrossroadsLayout.isPathTile(eliaCol, row));
        var machine = ZoneManager.createChargeBalanceMachine();
        assertTrue(machine.getX() > (FactionCrossroadsLayout.CENTRAL_LAST_COL + 1) * tile);
        assertTrue(machine.getY() + machine.getHeight() < FactionCrossroadsLayout.NPC_Y);
        assertFalse(FactionCrossroadsLayout.isPathTile(
                (int) machine.getX() / tile, (int) machine.getY() / tile));
        assertEquals(ChargeBalancePuzzle.INTERACTION_ID, machine.getDialogueId());
        var collision = new CollisionManager();
        collision.loadZone(ExplorationZone.FACTION_CROSSROADS, java.util.List.of(machine));
        assertTrue(collision.collides(machine.getX() + 1, machine.getY() + 1, 1, 1));
        assertFalse(collision.collides(machine.getX() - 40, machine.getY(), 40, 40));
    }

    @Test
    void threeEnemyPositionsAndBothHeroSpawnsAreOnTheRoad() {
        assertOnRoad(FactionCrossroadsLayout.ENTRY_ENEMY_X,
                FactionCrossroadsLayout.MAIN_ENEMY_Y);
        assertOnRoad(FactionCrossroadsLayout.CENTRAL_ENEMY_X,
                FactionCrossroadsLayout.CENTRAL_ENEMY_Y);
        assertOnRoad(FactionCrossroadsLayout.EXIT_ENEMY_X,
                FactionCrossroadsLayout.MAIN_ENEMY_Y);
        assertOnRoad(60, FactionCrossroadsLayout.HERO_SPAWN_Y);
        assertOnRoad(2940, FactionCrossroadsLayout.HERO_SPAWN_Y);
        assertOnRoad(FactionCrossroadsLayout.ION_X, FactionCrossroadsLayout.ION_Y);
    }

    @Test
    void soldierRowsCoverBothSidesWithoutInvadingTheRoad() {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        int size = FactionCrossroadsLayout.SOLDIER_SIZE;
        assertEquals(50, size);
        assertEquals(24, FactionCrossroadsLayout.SOLDIER_COUNT);
        assertTrue(FactionCrossroadsLayout.SOLDIER_SPACING > size);
        assertEquals((FactionCrossroadsLayout.GATE_FIRST_ROW
                - FactionCrossroadsLayout.CENTRAL_FIRST_ROW) * tile
                / FactionCrossroadsLayout.SOLDIER_SPACING,
                FactionCrossroadsLayout.SOLDIER_COUNT);
        assertTrue(FactionCrossroadsLayout.PROTON_SOLDIER_X + size
                <= FactionCrossroadsLayout.CENTRAL_FIRST_COL * tile);
        assertTrue(FactionCrossroadsLayout.ELECTRON_SOLDIER_X
                >= (FactionCrossroadsLayout.CENTRAL_LAST_COL + 1) * tile);
        for (int i = 0; i < FactionCrossroadsLayout.SOLDIER_COUNT; i++) {
            int y = FactionCrossroadsLayout.soldierY(i);
            assertTrue(y >= FactionCrossroadsLayout.CENTRAL_FIRST_ROW * tile);
            if (i > 0) {
                assertEquals(FactionCrossroadsLayout.SOLDIER_SPACING,
                        y - FactionCrossroadsLayout.soldierY(i - 1));
                assertTrue(y >= FactionCrossroadsLayout.soldierY(i - 1) + size);
            }
            assertTrue(y + size <= FactionCrossroadsLayout.GATE_Y);
            assertFalse(FactionCrossroadsLayout.isPathTile(
                    FactionCrossroadsLayout.PROTON_SOLDIER_X / tile, y / tile));
            assertFalse(FactionCrossroadsLayout.isPathTile(
                    FactionCrossroadsLayout.ELECTRON_SOLDIER_X / tile, y / tile));
        }
    }

    @Test
    void factionLeadersHaveClearSpaceFromSoldiers() {
        assertTrue(FactionCrossroadsLayout.PROTON_SOLDIER_X
                - (FactionCrossroadsLayout.MARA_X + 40) >= 80);
        assertTrue(FactionCrossroadsLayout.ELIA_X
                - (FactionCrossroadsLayout.ELECTRON_SOLDIER_X
                + FactionCrossroadsLayout.SOLDIER_SIZE) >= 80);
    }

    @Test
    void villagesHaveSixHousesAndOneBarracksEach() {
        var buildings = ZoneManager.createFactionBuildings();
        assertEquals(14, buildings.size());
        for (String prefix : new String[]{"PROTON", "ELECTRON"}) {
            assertEquals(6, buildings.stream()
                    .filter(b -> b.getDialogueId().equals(prefix + "_HOUSE")).count());
            assertEquals(1, buildings.stream()
                    .filter(b -> b.getDialogueId().equals(prefix + "_BARRACKS")).count());
        }
        for (var b : buildings) {
            assertTrue(b.getY() + b.getHeight() < FactionCrossroadsLayout.GATE_Y);
            assertTrue(b.getX() + b.getWidth() < FactionCrossroadsLayout.PROTON_SOLDIER_X
                    || b.getX() > FactionCrossroadsLayout.ELECTRON_SOLDIER_X
                            + FactionCrossroadsLayout.SOLDIER_SIZE);
        }
    }

    @Test
    void villageBuildingsAreStaggeredAndLeaveRoomForWalking() {
        var buildings = ZoneManager.createFactionBuildings();
        for (String prefix : new String[]{"PROTON", "ELECTRON"}) {
            assertTrue(buildings.stream()
                    .filter(b -> b.getDialogueId().equals(prefix + "_HOUSE"))
                    .map(Interactable::getY).distinct().count() >= 4);
        }
        for (int i = 0; i < buildings.size(); i++) {
            var a = buildings.get(i);
            assertTrue(a.getX() >= 80 && a.getY() >= 120);
            assertTrue(a.getX() + a.getWidth() <= ZoneManager.WORLD_WIDTH - 80);
            for (int j = i + 1; j < buildings.size(); j++) {
                var b = buildings.get(j);
                assertTrue(a.getX() + a.getWidth() + 40 <= b.getX()
                        || b.getX() + b.getWidth() + 40 <= a.getX()
                        || a.getY() + a.getHeight() + 40 <= b.getY()
                        || b.getY() + b.getHeight() + 40 <= a.getY());
            }
            if (a.getDialogueId().startsWith("ELECTRON")) {
                var machine = ZoneManager.createChargeBalanceMachine();
                assertTrue(a.getX() + a.getWidth() + 40 <= machine.getX()
                        || machine.getX() + machine.getWidth() + 40 <= a.getX()
                        || a.getY() + a.getHeight() + 40 <= machine.getY()
                        || machine.getY() + machine.getHeight() + 40 <= a.getY());
            }
        }
    }

    @Test
    void structuresAndSoldiersAreSolidAndHaveShortDialogues() {
        var interactables = new java.util.ArrayList<Interactable>(
                ZoneManager.createFactionBuildings());
        for (int i = 0; i < FactionCrossroadsLayout.SOLDIER_COUNT; i++) {
            double y = FactionCrossroadsLayout.soldierY(i);
            interactables.add(ZoneManager.createFactionSoldier(true, y, 46));
            interactables.add(ZoneManager.createFactionSoldier(false, y, 41));
        }
        assertEquals(14 + 2 * FactionCrossroadsLayout.SOLDIER_COUNT,
                interactables.size());
        var collision = new CollisionManager();
        collision.loadZone(ExplorationZone.FACTION_CROSSROADS, interactables);
        var dialogues = new DialogueRepository();
        for (var item : interactables) {
            assertTrue(collision.collides(item.getX() + 1, item.getY() + 1, 1, 1));
            assertEquals(1, dialogues.getDialogue(item.getDialogueId()).size());
        }
        assertFalse(collision.collides(1580, 900, 40, 40));
        assertFalse(collision.collides(1000, FactionCrossroadsLayout.HERO_SPAWN_Y, 40, 40));
        assertFalse(collision.collides(2200, FactionCrossroadsLayout.HERO_SPAWN_Y, 40, 40));
    }

    private static void assertOnRoad(int x, int y) {
        int tile = FactionCrossroadsLayout.TILE_SIZE;
        assertTrue(FactionCrossroadsLayout.isPathTile(x / tile, y / tile));
        assertFalse(FactionCrossroadsLayout.isWallTile(x / tile, y / tile, COLUMNS, ROWS));
    }
}
