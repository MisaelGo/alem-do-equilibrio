package com.alemdoequilibrio.game;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.alemdoequilibrio.core.SaveFormatException;
import com.alemdoequilibrio.core.SaveManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Verificações automatizadas de registry, progresso e persistência.
 * São executadas pelo Maven/JUnit.
 */
public final class PersistenceScenarioChecks {

    @Test
    void coulombPartialAndCompletedSaves(@TempDir Path dir) throws Exception {
        var path = dir.resolve("vale.txt");
        var manager = new SaveManager(path);
        var progress = new ChapterProgress();
        var hero = new Hero(0, 0, 200);
        progress.meetCoulombVector();
        progress.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE, 1);
        manager.save(progress, hero);
        var restored = new ChapterProgress();
        manager.load(restored, hero);
        assertEquals(progress.getCorridor(), restored.getCorridor());
        restored.meetCoulombVector();
        restored.moveCoulombPylon(CoulombCorridorPuzzle.Rail.POSITIVE, 1);
        restored.moveCoulombPylon(CoulombCorridorPuzzle.Rail.NEGATIVE, 1);
        manager.save(restored, hero);
        manager.load(progress, hero);
        check(progress.getCorridor().stabilized(), "O corredor deve continuar estável ao carregar.");
        String valid = Files.readString(path);
        Files.writeString(path, valid.replace("coulombPositiveDistance=2", "coulombPositiveDistance=7"));
        assertThrows(SaveFormatException.class, () -> manager.load(progress, hero));
        check(progress.getCorridor().stabilized(), "Uma carga inválida deve preservar a partida.");
    }

    @Test
    void legacyCoulombSaveRespectsCheckpoint(@TempDir Path dir) throws Exception {
        Path path = dir.resolve("legado.txt");
        var manager = new SaveManager(path);
        var hero = new Hero(0, 0, 200);
        for (var zone : new ExplorationZone[]{ExplorationZone.COULOMB_VALLEY, ExplorationZone.FIELD_PLATEAU}) {
            var progress = new ChapterProgress();
            progress.learn(KnowledgeTopic.KNOW_COULOMB);
            progress.reachCheckpoint(zone);
            manager.save(progress, hero);
            var legacy = Files.readAllLines(path).stream()
                    .filter(line -> !line.startsWith("coulomb"))
                    .map(line -> line.replace("saveVersion=3", "saveVersion=1")).toList();
            Files.write(path, legacy);
            manager.load(progress, hero);
            assertEquals(zone == ExplorationZone.FIELD_PLATEAU,
                    progress.getCorridor().briefed());
            assertEquals(zone == ExplorationZone.FIELD_PLATEAU,
                    progress.getCorridor().stabilized());
        }
    }

    @Test
    void plateauResumesEachBankAndRejectsUnknownSector(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("planalto.txt");
        var manager = new SaveManager(file);
        var hero = new Hero(0, 0, 200);
        var progress = new ChapterProgress();
        progress.learn(KnowledgeTopic.KNOW_FIELD);
        progress.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
        for (var sector : PlanaltoSectors.ALL) {
            check(progress.completeFieldSector(sector.id()), "Deve registrar a margem em ordem.");
            manager.save(progress, hero);
            progress = new ChapterProgress();
            manager.load(progress, hero);
            assertEquals(sector.id().ordinal() + 1, progress.getFieldSectorsCompleted());
            assertEquals(ExplorationZone.FIELD_PLATEAU, progress.getCheckpoint());
            check(!progress.completeFieldSector(sector.id()), "A margem não pode contar duas vezes.");
        }
        check(progress.hasLearned(KnowledgeTopic.KNOW_SUPERPOSITION), "Deve registrar a superposição.");
        Files.writeString(file, Files.readString(file).replace("plateauLastSector=FIELD_3", "plateauLastSector=BAD"));
        var current = progress;
        assertThrows(SaveFormatException.class, () -> manager.load(current, hero));
        assertEquals(3, current.getFieldSectorsCompleted());
    }

    @Test
    void v2PreservesPassageBeyondPlateau(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("v2.txt");
        var manager = new SaveManager(file);
        var progress = new ChapterProgress();
        var hero = new Hero(0, 0, 200);
        for (var zone : new ExplorationZone[]{ExplorationZone.FIELD_PLATEAU, ExplorationZone.EQUIPOTENTIAL_RUINS}) {
            progress.reachCheckpoint(zone);
            manager.save(progress, hero);
            Files.write(file, Files.readAllLines(file).stream()
                    .filter(line -> !line.startsWith("plateauLastSector="))
                    .map(line -> line.replace("saveVersion=3", "saveVersion=2")).toList());
            manager.load(progress, hero);
            assertEquals(zone == ExplorationZone.EQUIPOTENTIAL_RUINS, progress.crossedPlateau());
        }
    }

    @Test
    public void runAll()
            throws Exception {

        checkGameRegistry();

        checkProgressFlags();

        checkSaveAndLoad();

        checkMonolithAndDefeatedEnemiesSave();

        checkMerchantPrerequisites();

        checkInvalidSave();

        System.out.println(
                "Persistencia: todos os cenarios passaram."
        );
    }

    private static void
            checkGameRegistry() {

        GameRegistry<Ability> registry =
                new GameRegistry<>();

        registry.register(
                "PULSE",
                new RepulsionPulse()
        );

        registry.register(
                "FIELD",
                new FieldImpulse()
        );

        check(
                registry.size() == 2,
                "O registry deve possuir dois elementos."
        );

        check(
                registry.contains("PULSE"),
                "O registry deve localizar um ID registrado."
        );

        check(
                registry.get("PULSE")
                        instanceof RepulsionPulse,
                "O registry deve recuperar a habilidade correta."
        );

        boolean duplicateRejected =
                false;

        try {

            registry.register(
                    "PULSE",
                    new RepulsionPulse()
            );

        } catch (IllegalArgumentException expected) {

            duplicateRejected =
                    true;
        }

        check(
                duplicateRejected,
                "IDs duplicados devem ser rejeitados."
        );
    }

    private static void
            checkProgressFlags() {

        ChapterProgress progress =
                new ChapterProgress();

        progress.learn(
                KnowledgeTopic
                        .KNOW_CHARGE_SIGNS
        );

        progress.completeQuiz(
                KnowledgeTopic
                        .KNOW_CHARGE_SIGNS
        );

        progress.markBossDefeated();

        progress.markFragmentObtained();

        check(
                progress.hasLearned(
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS
                ),
                "O conhecimento deve ser registrado."
        );

        check(
                progress.hasCompletedQuiz(
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS
                ),
                "A prova deve ser registrada."
        );

        check(
                progress.isBossDefeated(),
                "A derrota do boss deve ser registrada."
        );

        check(
                progress.hasFragmentObtained(),
                "O fragmento deve ser registrado."
        );
    }

    /** Confere os pré-requisitos variáveis realmente exigidos pelo quiz. */
    private static void checkMerchantPrerequisites() {
        Merchant merchant = new Merchant(
                "Íon", 0, 0, 40, 50, "ION_QUIZ_I",
                new QuestionBank(), KnowledgeTopic.KNOW_CHARGE_SIGNS,
                AbilityRegistry.REPULSION_PULSE_ID,
                "ION_SUCCESS_I", "ION_FAILURE_I",
                KnowledgeTopic.KNOW_CHARGE_SIGNS,
                KnowledgeTopic.KNOW_ELECTRIZATION,
                KnowledgeTopic.KNOW_CHARGE_SIGNS
        );
        ChapterProgress progress = new ChapterProgress();
        progress.learn(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        check(!merchant.canStartQuiz(progress),
                "O quiz não pode começar sem todos os pré-requisitos.");
        progress.learn(KnowledgeTopic.KNOW_ELECTRIZATION);
        check(merchant.canStartQuiz(progress),
                "O quiz deve abrir após aprender os conceitos exigidos.");
    }

    /** Confere o ciclo completo dos novos campos de persistência. */
    private static void checkMonolithAndDefeatedEnemiesSave()
            throws Exception {
        Path file = Files.createTempFile(
                "alem-equilibrio-monolith-", ".txt");
        try {
            SaveManager manager = new SaveManager(file);
            ChapterProgress original = new ChapterProgress();
            check(original.activateMonolithCheckpoint(),
                    "A primeira ativação deve registrar checkpoint.");
            check(!original.activateMonolithCheckpoint(),
                    "A segunda ativação não pode dar outra cura.");
            original.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
            original.markEnemyDefeated(201);
            original.markEnemyDefeated(204);
            Hero hero = new Hero(0, 0, 200);
            hero.takeDamage(15.0f);
            manager.save(original, hero);

            ChapterProgress loaded = new ChapterProgress();
            Hero loadedHero = new Hero(0, 0, 200);
            manager.load(loaded, loadedHero);
            check(loaded.isMonolithActivated(),
                    "A ativação do monólito deve persistir.");
            check(loaded.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT),
                    "O aprendizado de Mara deve persistir.");
            check(loaded.getCheckpoint() == ExplorationZone.INSULATOR_TRAIL,
                    "O último checkpoint deve ser o monólito.");
            check(loaded.getDefeatedEnemyIds().containsAll(
                    java.util.Set.of(201, 204)),
                    "Os inimigos derrotados devem persistir.");
            check(loadedHero.getHealth() == 85.0f,
                    "A vida salva deve ser restaurada.");
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void
            checkSaveAndLoad()
            throws Exception {

        Path file =
                Files.createTempFile(
                        "alem-equilibrio-save-",
                        ".txt"
                );

        try {

            SaveManager saveManager =
                    new SaveManager(
                            file
                    );

            ChapterProgress originalProgress =
                    new ChapterProgress();

            originalProgress.learn(
                    KnowledgeTopic
                            .KNOW_CHARGE_SIGNS
            );

            originalProgress.learn(
                    KnowledgeTopic
                            .KNOW_FIELD
            );

            originalProgress.completeQuiz(
                    KnowledgeTopic
                            .KNOW_CHARGE_SIGNS
            );

            originalProgress.reachCheckpoint(
                    ExplorationZone
                            .EQUIPOTENTIAL_RUINS
            );

            Hero originalHero =
                    new Hero(
                            0,
                            0,
                            200
                    );

            originalHero.takeDamage(
                    25.0f
            );

            originalHero.learnAbility(
                    AbilityRegistry.get(
                            AbilityRegistry
                                    .REPULSION_PULSE_ID
                    ),
                    true
            );

            saveManager.save(
                    originalProgress,
                    originalHero
            );

            ChapterProgress
                    loadedProgress =
                    new ChapterProgress();

            Hero loadedHero =
                    new Hero(
                            0,
                            0,
                            200
                    );

            saveManager.load(
                    loadedProgress,
                    loadedHero
            );

            check(
                    loadedProgress
                            .getCheckpoint()
                    == ExplorationZone
                            .EQUIPOTENTIAL_RUINS,
                    "O checkpoint deve ser restaurado."
            );

            check(
                    loadedProgress
                            .hasLearned(
                                    KnowledgeTopic
                                            .KNOW_FIELD
                            ),
                    "Os conhecimentos devem ser restaurados."
            );

            check(
                    loadedProgress
                            .hasCompletedQuiz(
                                    KnowledgeTopic
                                            .KNOW_CHARGE_SIGNS
                            ),
                    "As provas concluidas devem ser restauradas."
            );

            check(
                    loadedHero.getHealth()
                    == 75.0f,
                    "A vida deve ser restaurada."
            );

            check(
                    loadedHero
                            .getAbilityBook()
                            .getAbilities()
                            .size()
                    == 1,
                    "As habilidades devem ser restauradas."
            );

            check(
                    loadedHero
                            .getAbilityBook()
                            .getAbilities()
                            .get(0)
                    instanceof RepulsionPulse,
                    "A habilidade correta deve ser restaurada."
            );

        } finally {

            Files.deleteIfExists(
                    file
            );
        }
    }

    /*
     * C1-055:
     * a SaveFormatException e lancada
     * e tratada explicitamente.
     */
    private static void
            checkInvalidSave()
            throws Exception {

        Path file =
                Files.createTempFile(
                        "alem-equilibrio-invalid-",
                        ".txt"
                );

        try {

            String invalidSave =
                    "saveVersion=999\n"
                    + "chapter=1\n"
                    + "checkpoint=NEUTRAL_BORDER\n"
                    + "health=100.0\n"
                    + "learnedTopics=\n"
                    + "abilities=\n"
                    + "completedQuizzes=\n"
                    + "bossDefeated=false\n"
                    + "fragmentObtained=false\n";

            Files.writeString(
                    file,
                    invalidSave,
                    StandardCharsets.UTF_8
            );

            SaveManager saveManager =
                    new SaveManager(
                            file
                    );

            boolean exceptionHandled =
                    false;

            try {

                saveManager.load(
                        new ChapterProgress(),
                        new Hero(
                                0,
                                0,
                                200
                        )
                );

            } catch (SaveFormatException expected) {

                exceptionHandled =
                        true;
            }

            check(
                    exceptionHandled,
                    "SaveFormatException deve ser "
                    + "lancada para um save invalido."
            );

        } finally {

            Files.deleteIfExists(
                    file
            );
        }
    }

    private static void check(
            boolean condition,
            String message) {

        if (!condition) {

            throw new AssertionError(
                    message
            );
        }
    }
}