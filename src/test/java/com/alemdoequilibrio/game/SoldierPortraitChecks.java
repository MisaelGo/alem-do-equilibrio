package com.alemdoequilibrio.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SoldierPortraitChecks {
    @Test void correctPortraitInInitialAndAlternateDialoguesRegardlessOfOrder() {
        var repo = new DialogueRepository();
        for (boolean first : new boolean[]{true,false}) {
            for (boolean proton : new boolean[]{first,!first,first}) {
                var npc = ZoneManager.createFactionSoldier(proton, 1500, 40);
                String name = proton ? "Soldado Próton" : "Soldado Elétron";
                String path = proton ? "/images/proton_soldier_dialogue.png" : "/images/electron_soldier_dialogue.png";
                for (String id : java.util.List.of(npc.getDialogueId(), "SOLDIER_CONFLICT_RESOLUTION", "SOLDIER_PEACEFUL")) {
                    var source = new SceneryInteractable(npc.getName(), id, npc.getX(), npc.getY(), npc.getWidth(), npc.getHeight());
                    var lines = repo.getDialogue(id);
                    assertFalse(lines.isEmpty());
                    boolean seen = false;
                    for (var line : lines) {
                        String speaker = DialogueController.resolveSpeaker(line.getSpeaker(), source);
                        if (speaker.startsWith("Soldado")) {
                            assertEquals(name, speaker);
                            assertEquals(path, DialogueController.getPortraitPath(speaker));
                            assertNotNull(getClass().getResource(path));
                            seen = true;
                        } else assertEquals(line.getSpeaker(), speaker);
                    }
                    assertTrue(seen);
                }
            }
        }
        assertEquals("Soldado", DialogueController.resolveSpeaker("Soldado", null));
        assertNull(DialogueController.getPortraitPath("Soldado"));
    }
}
