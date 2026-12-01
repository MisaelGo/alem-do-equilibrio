package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class NavigationScenarioChecks {

    @Test
    void zonesHaveConsistentForwardAndBackwardConnections() {
        for (ExplorationZone zone : ExplorationZone.values()) {
            ExplorationZone next = zone.next();
            if (next != null) {
                assertEquals(zone, next.previous(),
                        "A próxima zona precisa permitir o retorno.");
            }

            ExplorationZone previous = zone.previous();
            if (previous != null) {
                assertEquals(zone, previous.next(),
                        "O retorno deve levar à zona correta.");
            }
        }
    }

    @Test
    void coulombValleyHasOpenEntrancesAndSolidCliffs() {
        int columns = (int) (ZoneManager.WORLD_WIDTH / CoulombValleyLayout.TILE_SIZE);
        int rows = (int) (ZoneManager.WORLD_HEIGHT / CoulombValleyLayout.TILE_SIZE);

        assertFalse(CoulombValleyLayout.isWallTile(0, 38, columns, rows),
                "A entrada oeste não pode bloquear a passagem.");
        assertFalse(CoulombValleyLayout.isWallTile(columns - 1, 38, columns, rows),
                "A saída leste não pode bloquear a passagem.");
        assertTrue(CoulombValleyLayout.isWallTile(0, 8, columns, rows),
                "A parede oeste deve impedir sair fora da passagem.");
        assertTrue(CoulombValleyLayout.isWallTile(15, 18, columns, rows),
                "Os penhascos internos devem bloquear a passagem.");
    }
}
