package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.SaveManager;
import com.alemdoequilibrio.core.SaveFormatException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ChamberEndingChecks {
    @Test
    void progressionRequiresVictoryAndCollectionBeforeCompletion() {
        var progress = new ChapterProgress();
        assertFalse(progress.recoverFragment());
        assertFalse(progress.completeChapter());
        progress.markBossDefeated();
        assertTrue(progress.isBossDefeated());
        assertFalse(progress.hasFragmentObtained());
        assertFalse(progress.isChapterCompleted());
        assertTrue(progress.recoverFragment());
        assertFalse(progress.recoverFragment());
        assertFalse(progress.isChapterCompleted());
        assertFalse(progress.completeChapter());
        assertTrue(progress.crossFinalWhiteExit());
        assertFalse(progress.crossFinalWhiteExit());
        assertFalse(progress.completeChapter());
        for (int i = 0; i < 3; i++) assertTrue(progress.completeEndingDialogue(i));
        assertTrue(progress.completeChapter());
        assertFalse(progress.completeChapter());
    }

    @Test
    void saveRestoresEachMilestoneAndMonolith(@TempDir Path dir) throws Exception {
        var manager = new SaveManager(dir.resolve("chamber.txt"));
        var hero = new Hero(0, 0, 200);
        var progress = new ChapterProgress();
        assertTrue(progress.activateChamberMonolith());
        assertFalse(progress.activateChamberMonolith());
        progress.markBossDefeated();
        progress.markEnemyDefeated(701);
        for (int stage = 0; stage < 4; stage++) {
            manager.save(progress, hero);
            progress = new ChapterProgress();
            manager.load(progress, hero);
            assertTrue(progress.isBossDefeated());
            assertEquals(stage >= 1, progress.hasFragmentObtained());
            assertEquals(stage >= 2, progress.hasCrossedFinalWhiteExit());
            assertEquals(stage >= 3, progress.isChapterCompleted());
            assertTrue(progress.isChamberMonolithActivated());
            assertFalse(progress.activateChamberMonolith());
            assertTrue(progress.getDefeatedEnemyIds().contains(701));
            assertEquals(stage == 0 ? ExplorationZone.FRAGMENT_CHAMBER : ExplorationZone.FRAGMENT_VAULT, progress.getCheckpoint());
            if (stage == 0) {
                progress.reachCheckpoint(ExplorationZone.FRAGMENT_VAULT);
                assertTrue(progress.recoverFragment());
            }
            if (stage == 1) assertTrue(progress.crossFinalWhiteExit());
            if (stage == 2) {
                assertFalse(progress.completeChapter());
                for (int i = 0; i < 3; i++) assertTrue(progress.completeEndingDialogue(i));
                assertTrue(progress.completeChapter());
            }
        }
    }

    @Test
    void legacyCompletedSaveStaysCompleted(@TempDir Path dir) throws Exception {
        var file = dir.resolve("legacy.txt");
        var manager = new SaveManager(file);
        var hero = new Hero(0, 0, 200);
        var progress = new ChapterProgress();
        progress.markBossDefeated();
        progress.recoverFragment();
        manager.save(progress, hero);
        Files.write(file, Files.readAllLines(file).stream()
                .filter(line -> !line.startsWith("chapterCompleted=") && !line.startsWith("chamberMonolithActivated="))
                .map(line -> line.replace("saveVersion=5", "saveVersion=3")).toList());
        manager.load(progress, hero);
        assertTrue(progress.isChapterCompleted());
        assertTrue(progress.hasCrossedFinalWhiteExit());
        assertTrue(progress.hasFragmentObtained());
        assertFalse(progress.recoverFragment());
    }

    @Test
    void rejectsCompletionWithoutFragment(@TempDir Path dir) throws Exception {
        var file = dir.resolve("invalid.txt");
        var manager = new SaveManager(file);
        var hero = new Hero(0, 0, 200);
        var progress = new ChapterProgress();
        manager.save(progress, hero);
        Files.writeString(file, Files.readString(file).replace("chapterCompleted=false", "chapterCompleted=true"));
        assertThrows(SaveFormatException.class, () -> manager.load(progress, hero));
        assertFalse(progress.isChapterCompleted());
    }

    @Test
    void endingDialoguesExist() {
        var repo = new DialogueRepository();
        for (String id : java.util.List.of("GUARDIAN_INTRO", "GUARDIAN_DEFEATED", "FRAGMENT_LOCKED",
                "FRAGMENT_RECOVERED", "CHAMBER_MONOLITH_INTERACTION", "CHAMBER_MONOLITH_REPEAT", "POST_BOSS_ENDING")) {
            assertFalse(repo.getDialogue(id).isEmpty(), id);
        }
    }
}
