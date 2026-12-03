package com.alemdoequilibrio.game;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.alemdoequilibrio.core.ResourceManager;

import javafx.animation.AnimationTimer;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;
import javafx.scene.shape.Rectangle;

public class ExplorationController {

    private static final double
            LOGICAL_WIDTH = 1280;

    private static final double
            LOGICAL_HEIGHT = 720;

    private static final double
            TILE_SIZE = 40;

    private static final double
            INTERACTION_RANGE = 30;

    /** Dano ambiental não é aplicado em todos os frames. */
    private static final long ENVIRONMENTAL_DAMAGE_INTERVAL_NANOS =
            900_000_000L;

    private static final float WET_WOOD_DAMAGE = CombatBalance.WET_WOOD;

    private static final float EXPOSED_METAL_DAMAGE = CombatBalance.EXPOSED_METAL;

    private static final double
            ENEMY_RANGE = 70;

    private static final double
            HERO_START_X = 176;

    private static final double
            HERO_START_Y = 832;

    private static final String
            NEUTRAL_ELECTRIC_SFX =
                    "/audio/electric_shock.mp3";

    private static final String
            CERAMIC_SFX =
                    "/audio/ceramics_sound.mp3";

    private final RuinsSealMechanics ruinsAttempt = new RuinsSealMechanics();
    private final javafx.scene.layout.VBox ruinsPanel = new javafx.scene.layout.VBox(5);
    private final javafx.scene.control.Label ruinsProgress = new javafx.scene.control.Label();
    private final javafx.scene.control.Label ruinsStatus = new javafx.scene.control.Label();
    private final javafx.scene.control.Label ruinsPotential = new javafx.scene.control.Label();

    private final PlanaltoFieldMechanics fieldAttempt = new PlanaltoFieldMechanics();
    private final PlateauHud fieldStatus;

    private final Hero hero;

    private final HeroView heroView;

    private final ImageView carriedCeramicView;

    private final Pane worldLayer;

    private final Pane hudLayer;

    private final HUD hud;

    private final Pane gameRoot;

    private final StackPane screenRoot;

    private final Scene scene;

    private final boolean[] keys;

    private final AnimationTimer
            gameLoop;

    private final ZoneManager
            zoneManager;

    private final MapEnemySpawner
            mapEnemySpawner;

    private final CollisionManager
            collisionManager;

    private final ChapterProgress
            chapterProgress;

    private final DialogueController
            dialogueController;

    private final QuizController
            quizController;

    private final ChargeBalanceController chargeBalanceController;

    private final Soundtrack soundtrack;

    private final AudioClip
            neutralElectricShock;

    private final AudioClip
            ceramicSound;

    private final Runnable
            onDialogueStarted;

    private final Runnable
            onDialogueFinished;

    private final Runnable
            onQuizStarted;

    private final Runnable
            onQuizFinished;

    private final Consumer<Enemy>
            onEnemyEncounter;

    private final Runnable
            onProgressChanged;

    private boolean endingJustCompleted;
    private Enemy pendingGuardian;
    private EnemyIntroEncounter pendingEnemyIntro;
    private boolean guardianIntroFinished;
    private Runnable onChapterCompleted = () -> {};
    private long lastTime;

    private long lastEnvironmentalDamageTime;
    private double barrierContactX, barrierContactY;

    private double cameraX;

    private double cameraY;
    
    public ExplorationController(
            ResourceManager resourceManager,
            ChapterProgress chapterProgress,
            Runnable onDialogueStarted,
            Runnable onDialogueFinished,
            Runnable onQuizStarted,
            Runnable onQuizFinished,
            Consumer<Enemy> onEnemyEncounter,
            Runnable onProgressChanged) {

        Objects.requireNonNull(
                resourceManager
        );

        this.chapterProgress =
                Objects.requireNonNull(
                        chapterProgress
                );

        this.onDialogueStarted =
                Objects.requireNonNull(
                        onDialogueStarted
                );

        this.onDialogueFinished =
                Objects.requireNonNull(
                        onDialogueFinished
                );

        this.onQuizStarted =
                Objects.requireNonNull(
                        onQuizStarted
                );

        this.onQuizFinished =
                Objects.requireNonNull(
                        onQuizFinished
                );

        this.onEnemyEncounter =
                Objects.requireNonNull(
                        onEnemyEncounter
                );

        this.onProgressChanged =
                Objects.requireNonNull(
                        onProgressChanged
                );

        hero =
                new Hero(
                        HERO_START_X,
                        HERO_START_Y,
                        200
                );

        heroView =
                new HeroView(
                        resourceManager,
                        TILE_SIZE
                );

        heroView.setPosition(
            HERO_START_X,
            HERO_START_Y
        );

        carriedCeramicView = new ImageView(
                resourceManager.getImage("/images/tile_insulator_ceramic.png")
        );
        carriedCeramicView.setFitWidth(28);
        carriedCeramicView.setFitHeight(28);
        carriedCeramicView.setSmooth(false);
        carriedCeramicView.setMouseTransparent(true);
        carriedCeramicView.setVisible(false);

        worldLayer =
                new Pane();

        worldLayer.setPrefSize(
                ZoneManager.NEUTRAL_BORDER_WIDTH,
                ZoneManager.NEUTRAL_BORDER_HEIGHT
        );

        QuestionBank questionBank =
                new QuestionBank();

        questionBank
                .loadQuestionsFromFile(
                        "/questions/questions.csv"
                );

        zoneManager =
                new ZoneManager(
                        worldLayer,
                        resourceManager,
                        questionBank,
                        chapterProgress
                );

        mapEnemySpawner =
                new MapEnemySpawner(
                        worldLayer,
                        resourceManager
                );

        collisionManager =
                new CollisionManager(chapterProgress);

        hudLayer =
                new Pane();

        hudLayer.setPrefSize(
                LOGICAL_WIDTH,
                LOGICAL_HEIGHT
        );

        hud =
                new HUD(
                        hudLayer,
                        resourceManager
                );

        hud.updateHealth(
                hero.getHealth(),
                hero.getMaxHealth()
        );

        fieldStatus = new PlateauHud(resourceManager);
        fieldStatus.relocate(LOGICAL_WIDTH - PlateauHud.WIDTH - 14, 8);
        fieldStatus.setVisible(false);
        hudLayer.getChildren().add(fieldStatus);
        ruinsPanel.relocate(930, 14);
        ruinsPanel.setPrefWidth(326);
        ruinsPanel.setMouseTransparent(true);
        ruinsPanel.setStyle("-fx-background-color: #162431; -fx-border-color: #72c7d5; -fx-padding: 9;");
        for (var label : java.util.List.of(ruinsProgress, ruinsStatus, ruinsPotential)) {
            label.setWrapText(true);
            label.setStyle("-fx-text-fill: #f9e6ae;");
            ruinsPanel.getChildren().add(label);
        }
        ruinsPanel.setVisible(false);
        hudLayer.getChildren().add(ruinsPanel);

        DialogueRepository
                dialogueRepository =
                new DialogueRepository();

        dialogueController =
                new DialogueController(
                        hudLayer,
                        resourceManager,
                        dialogueRepository,
                        this::completeInteraction
                );

        quizController =
                new QuizController(
                        hudLayer,
                        resourceManager
                );

        chargeBalanceController = new ChargeBalanceController(hudLayer, resourceManager);

        soundtrack = new Soundtrack(resourceManager);

        ceramicSound = resourceManager.getAudioClip(CERAMIC_SFX);
        ceramicSound.setVolume(0.65);

        neutralElectricShock =
                resourceManager.getAudioClip(
                        NEUTRAL_ELECTRIC_SFX
                );

        neutralElectricShock.setVolume(
                0.55
        );

        gameRoot =
                new Pane();

        gameRoot.setPrefSize(
                LOGICAL_WIDTH,
                LOGICAL_HEIGHT
        );

        gameRoot.setMinSize(
                LOGICAL_WIDTH,
                LOGICAL_HEIGHT
        );

        gameRoot.setMaxSize(
                LOGICAL_WIDTH,
                LOGICAL_HEIGHT
        );

        gameRoot.getChildren().addAll(
                worldLayer,
                hudLayer
        );

        Rectangle viewportClip =
                new Rectangle(
                        LOGICAL_WIDTH,
                        LOGICAL_HEIGHT
                );

        gameRoot.setClip(
                viewportClip
        );

        screenRoot =
                new StackPane(
                        gameRoot
                );

        scene =
                new Scene(
                        screenRoot,
                        LOGICAL_WIDTH,
                        LOGICAL_HEIGHT
                );

        NumberBinding scale =
                Bindings.min(
                        scene.widthProperty()
                                .divide(
                                        LOGICAL_WIDTH
                                ),

                        scene.heightProperty()
                                .divide(
                                        LOGICAL_HEIGHT
                                )
                );

        gameRoot
                .scaleXProperty()
                .bind(scale);

        gameRoot
                .scaleYProperty()
                .bind(scale);

        keys =
                new boolean[4];
        
        configureInput();

        gameLoop =
                createGameLoop();

        loadZone(
                ExplorationZone
                        .NEUTRAL_BORDER
        );
    }

    public Scene getScene() {

        return scene;
    }

    private void loadZone(
            ExplorationZone zone) {

        pendingGuardian = null;
        pendingEnemyIntro = null;
        guardianIntroFinished = false;
        ruinsAttempt.reset();
        ruinsPanel.setVisible(zone == ExplorationZone.EQUIPOTENTIAL_RUINS);
        fieldAttempt.reset();
        fieldStatus.setVisible(zone == ExplorationZone.FIELD_PLATEAU);
        mapEnemySpawner.clear();

        zoneManager.loadZone(
                zone
        );

        /*
         * Se o boss ja foi derrotado,
         * ele nao deve reaparecer ao carregar
         * a Camara do Fragmento.
         */
        if (!(zone
                == ExplorationZone
                        .FRAGMENT_CHAMBER
                && chapterProgress
                        .isBossDefeated())) {

            mapEnemySpawner
                    .spawnForZone(
                            zone,
                            chapterProgress.getDefeatedEnemyIds()
                    );
            if (zone == ExplorationZone.EQUIPOTENTIAL_RUINS
                    && chapterProgress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL)) {
                mapEnemySpawner.spawnRuinsPracticeEnemy(chapterProgress);
            }
        }

        collisionManager.loadZone(
                zone,
                zoneManager.getInteractables(),
                chapterProgress.getRemainingCeramicPlates(),
                chapterProgress.getBridgePlatesPlaced()
        );

        positionHeroAtZoneStart(
            zone
        );

        heroView.setPosition(
                hero.getX(),
                hero.getY()
        );

        worldLayer
                .getChildren()
                .add(
                        heroView.getNode()
                );

        worldLayer.getChildren().add(carriedCeramicView);
        updateCarriedCeramicView();
        updateCeramicHud();

        lastEnvironmentalDamageTime = 0L;
        barrierContactX = barrierContactY = 0;
        resetKeys();

        neutralElectricShock.stop();

        if (zone == ExplorationZone.FIELD_PLATEAU) updateFieldStatus();
        updateCamera();
    }
    
    private void updateZoneMusic(ExplorationZone zone) {
        if (zone == ExplorationZone.FRAGMENT_VAULT || (zone == ExplorationZone.FRAGMENT_CHAMBER && chapterProgress.isBossDefeated())) {
            soundtrack.play(Soundtrack.ENDING, Soundtrack.OLD_POSITIVE, 0.28, true);
            return;
        }
        soundtrack.play(Soundtrack.forZone(zone), Soundtrack.fallbackForZone(zone), 0.30, true);
    }

    /** Evita sobrepor música de exploração e combate. */
    public void pauseZoneMusic() {
        soundtrack.pause();
    }

    public void stopZoneMusic() {
        soundtrack.stop();
    }

    private void positionHeroAtZoneStart(
        ExplorationZone zone) {

        if (zone != ExplorationZone.NEUTRAL_BORDER && positionAtPassage(false)) return;
        switch (zone) {

            case NEUTRAL_BORDER ->
                hero.setPosition(
                        176,
                        832
                );

            case INSULATOR_TRAIL ->
                // Entrada oeste: aparece junto à borda, sobre a cerâmica.
                // A passagem de retorno só dispara ao caminhar para a esquerda.
                hero.setPosition(
                        20,
                        1520
                );

            case FACTION_CROSSROADS ->
                hero.setPosition(
                        60,
                        FactionCrossroadsLayout.HERO_SPAWN_Y
                );

            case COULOMB_VALLEY ->
                hero.setPosition(
                        60,
                        1560
                );

            case FIELD_PLATEAU ->
                hero.setPosition(
                        60,
                        1560
                );

            case EQUIPOTENTIAL_RUINS ->
                hero.setPosition(RuinsSealMechanics.SPAWN_X, RuinsSealMechanics.SPAWN_Y);

            case FRAGMENT_CHAMBER ->
                hero.setPosition(60, 1560);
            case FRAGMENT_VAULT -> hero.setPosition(FragmentVaultLayout.SPAWN_X, FragmentVaultLayout.SPAWN_Y);
        }
    }

    private boolean interactionKeyHeld;

    private void configureInput() {

        scene.setOnKeyPressed(
                event -> {

            if (event.getCode() == KeyCode.E) {
                if (interactionKeyHeld) { event.consume(); return; }
                interactionKeyHeld = true;
            }
            if (chargeBalanceController.handleKeyPressed(event.getCode())
                    || quizController.handleKeyPressed(event.getCode())) {
                event.consume();
                return;
            }

            if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU
                    && chapterProgress.hasLearned(KnowledgeTopic.KNOW_FIELD)
                    && !dialogueController.isOpen() && !quizController.isOpen()) {
                ChargeType selected = switch (event.getCode()) {
                    case DIGIT1, NUMPAD1 -> ChargeType.POSITIVE;
                    case DIGIT2, NUMPAD2 -> ChargeType.NEGATIVE;
                    case DIGIT3, NUMPAD3 -> ChargeType.NEUTRAL;
                    default -> null;
                };
                if (selected != null) {
                    hero.setChargeType(selected);
                    updateFieldStatus();
                    event.consume();
                    return;
                }
            }
            if (event.getCode()
                    == KeyCode.W
                    || event.getCode()
                    == KeyCode.UP) {

                keys[0] = true;
            }

            if (event.getCode()
                    == KeyCode.S
                    || event.getCode()
                    == KeyCode.DOWN) {

                keys[1] = true;
            }

            if (event.getCode()
                    == KeyCode.A
                    || event.getCode()
                    == KeyCode.LEFT) {

                keys[2] = true;
            }

            if (event.getCode()
                    == KeyCode.D
                    || event.getCode()
                    == KeyCode.RIGHT) {

                keys[3] = true;
            }

            if (event.getCode()
                    == KeyCode.E) {

                event.consume();
                handleInteraction(event.isShiftDown());
            }
        });

        scene.setOnKeyReleased(
                event -> {
            if (event.getCode() == KeyCode.E) {
                interactionKeyHeld = false;
                if ((pendingEnemyIntro != null || pendingGuardian != null && guardianIntroFinished)
                        && !dialogueController.isOpen()) {
                    event.consume();
                    finishPendingEnemyIntro();
                    return;
                }
            }

            if (event.getCode()
                    == KeyCode.W
                    || event.getCode()
                    == KeyCode.UP) {

                keys[0] = false;
            }

            if (event.getCode()
                    == KeyCode.S
                    || event.getCode()
                    == KeyCode.DOWN) {

                keys[1] = false;
            }

            if (event.getCode()
                    == KeyCode.A
                    || event.getCode()
                    == KeyCode.LEFT) {

                keys[2] = false;
            }

            if (event.getCode()
                    == KeyCode.D
                    || event.getCode()
                    == KeyCode.RIGHT) {

                keys[3] = false;
            }
        });
    }

    private void finishPendingEnemyIntro() {
        if (dialogueController.isOpen()) return;
        Enemy ready;
        if (pendingEnemyIntro != null) {
            ready = pendingEnemyIntro.takeReadyEnemy(false);
            pendingEnemyIntro = null;
        } else if (pendingGuardian != null && guardianIntroFinished) {
            ready = pendingGuardian;
            pendingGuardian = null;
            guardianIntroFinished = false;
        } else {
            return;
        }
        resetKeys();
        onDialogueFinished.run();
        if (ready != null) onEnemyEncounter.accept(ready);
    }

    private void handleInteraction(boolean approach) {

        if (chargeBalanceController.isOpen() || quizController
                .isOpen()) {

            return;
        }

        if (dialogueController
                .isOpen()) {

            boolean stillOpen =
                    dialogueController
                            .advanceDialogue();

            if (!stillOpen) {
                if (chapterProgress.isChapterCompleted() && zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT
                        && endingJustCompleted) {
                    endingJustCompleted = false;
                    onChapterCompleted.run();
                    return;
                }
                if (dialogueController.isOpen()) return;
                // A batalha começa na soltura de E, não no pressionamento que encerra o diálogo.
                if (pendingEnemyIntro != null || pendingGuardian != null && guardianIntroFinished) return;

                if (quizController
                        .isOpen()) {

                    onQuizStarted
                            .run();

                } else {

                    onDialogueFinished
                            .run();
                }

                updateInteractionPrompt();
            }

            return;
        }

        if (handleRuinsSealInteraction()) return;
        Interactable interactable =
                findNearestInteractable();

        if (interactable == null) {

            return;
        }

        if (handleCoulombRail(interactable, approach)
                || handleChargeBalanceInteraction(interactable)
                || handleCeramicInteraction(interactable)) {
            return;
        }

        startInteractionDialogue(
                interactable
        );

        if (dialogueController
                .isOpen()) {

            hud.hideInteractionPrompt();

            onDialogueStarted
                    .run();
        }
    }

    private boolean handleRuinsSealInteraction() {
        if (zoneManager.getCurrentZone() != ExplorationZone.EQUIPOTENTIAL_RUINS) return false;
        double x = hero.getX() + TILE_SIZE / 2.0, y = hero.getY() + TILE_SIZE / 2.0;
        for (int pair = 0; pair < 2; pair++) {
            boolean start = RuinsSealMechanics.near(x, y, RuinsSealMechanics.startY(pair));
            boolean end = RuinsSealMechanics.near(x, y, RuinsSealMechanics.endY(pair));
            if (!start && !end) continue;
            if (!chapterProgress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL)) {
                hud.showCeramicAction("Converse com Sera primeiro.");
            } else if (pair < chapterProgress.getRuinsSealsCompleted()) {
                hud.showCeramicAction("Par de selos já estabilizado.");
            } else if (pair != chapterProgress.getRuinsSealsCompleted()) {
                hud.showCeramicAction("Estabilize o primeiro par antes.");
            } else if (start) {
                ruinsAttempt.begin(pair, x, y);
            } else if (ruinsAttempt.finish(pair, x, y) && chapterProgress.completeRuinsSeal(pair)) {
                hud.playCompletionSound();
                if (chapterProgress.ruinsStabilized()) hud.showCeramicAction("Procure Sera para analisar o santuário.");
                onProgressChanged.run();
            } else {
                hud.showCeramicAction("Conexão incompleta. Ative o selo inicial e siga a faixa.");
            }
            updateRuinsPanel();
            return true;
        }
        return false;
    }

    private void updateRuinsPanel() {
        int completed = chapterProgress.getRuinsSealsCompleted();
        ruinsProgress.setText("SELOS   1 " + (completed > 0 ? "✓" : "·")
                + "    2 " + (completed > 1 ? "✓" : "·"));
        int active = ruinsAttempt.activePair();
        double x = hero.getX() + TILE_SIZE / 2.0, y = hero.getY() + TILE_SIZE / 2.0;
        ruinsStatus.setText(!chapterProgress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL) ? "Converse com Sera"
                : completed == 2 ? (!chapterProgress.hasCompletedRuinsDiscovery() ? "Santuário estabilizado · procure Sera"
                : !chapterProgress.hasCompletedQuiz(KnowledgeTopic.KNOW_POTENTIAL) ? "Procure Íon para o último teste"
                : !chapterProgress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL) ? "Conclua a orientação de Íon"
                : "Santuário estabilizado · siga para a Câmara") : ruinsAttempt.status());
        ruinsPotential.setText(active < 0 ? (completed < 2 ? "Equipotencial: raio " + RuinsSealMechanics.radius(completed)
                + " px" : "ΔV rel. entre selos = 0") : String.format(java.util.Locale.ROOT,
                "Raio %d px | ΔV rel. = %+.2f", RuinsSealMechanics.radius(active), ruinsAttempt.deltaPotential(x,y)));
    }

    private static CoulombCorridorPuzzle.Rail coulombRail(Interactable target) {
        return switch (target.getDialogueId()) {
            case CoulombValleyLayout.PYLON_POS_INTERACTION -> CoulombCorridorPuzzle.Rail.POSITIVE;
            case CoulombValleyLayout.PYLON_NEG_INTERACTION -> CoulombCorridorPuzzle.Rail.NEGATIVE;
            default -> null;
        };
    }

    private boolean handleCoulombRail(Interactable target, boolean approach) {
        if (zoneManager.getCurrentZone() != ExplorationZone.COULOMB_VALLEY) return false;
        var rail = coulombRail(target);
        if (rail == null) return false;
        var before = chapterProgress.getCorridor();
        if (!before.briefed()) {
            hud.showCeramicAction("O trilho está travado. Há alguém no acampamento a oeste.");
            return true;
        }
        if (before.stabilized()) {
            hud.showCeramicAction("Os freios estão travados. A passagem leste está segura.");
            return true;
        }
        chapterProgress.moveCoulombPylon(rail, 1);
        if (before.equals(chapterProgress.getCorridor())) return true;
        zoneManager.refreshCoulombCorridor();
        if (chapterProgress.getCorridor().stabilized()) hud.showCeramicAction("Procure Vetor para analisar os registros.");
        onProgressChanged.run();
        return true;
    }

    /**
     * Ações imediatas na pilha e na entrada da ponte, sem abrir diálogo.
     * Retorna true quando a tecla E foi consumida pela construção.
     */
    private boolean handleChargeBalanceInteraction(Interactable interactable) {
        if (zoneManager.getCurrentZone() != ExplorationZone.FACTION_CROSSROADS
                || !ChargeBalancePuzzle.INTERACTION_ID.equals(interactable.getDialogueId())) {
            return false;
        }
        if (!chapterProgress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT)) {
            hud.showCeramicAction("Converse com Mara antes de usar a máquina.");
            return true;
        }
        hud.hideInteractionPrompt();
        chargeBalanceController.open(
                chapterProgress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION), () -> {
            if (recordNewKnowledge(chapterProgress, KnowledgeTopic.KNOW_CHARGE_CONSERVATION)) {
                hud.showConceptLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
                onProgressChanged.run();
            }
        }, onQuizFinished);
        soundtrack.play(Soundtrack.MACHINE, Soundtrack.CROSSROADS, 0.23, true);
        onQuizStarted.run();
        return true;
    }

    private boolean handleCeramicInteraction(Interactable interactable) {
        if (zoneManager.getCurrentZone() != ExplorationZone.INSULATOR_TRAIL
                || !(interactable instanceof SceneryInteractable)) {
            return false;
        }

        String id = interactable.getDialogueId();
        boolean isPile = InsulatorTrailLayout.CERAMIC_PILE_INTERACTION.equals(id);
        boolean isBridge = InsulatorTrailLayout.CERAMIC_BRIDGE_INTERACTION.equals(id);
        if (!isPile && !isBridge) {
            return false;
        }

        if (chapterProgress.isCeramicBridgeComplete()) {
            // Nenhum dos dois objetos oferece ação após o reparo completo.
            return true;
        }

        if (!chapterProgress.hasLearned(KnowledgeTopic.KNOW_ELECTRIZATION)) {
            hud.showCeramicAction("Converse com Élia antes de mexer nas placas.");
            return true;
        }

        if (isPile) {
            if (chapterProgress.isCarryingCeramicPlate()) {
                hud.showCeramicAction(
                        "Você já carrega uma placa. Leve-a até a passarela."
                );
            } else if (chapterProgress.pickUpCeramicPlate()) {
                refreshCeramicConstruction();
                ceramicSound.play();
                onProgressChanged.run();
                hud.showCeramicAction(
                        "Placa coletada! Vá ao ponto de instalação da passarela."
                );
            } else {
                hud.showCeramicAction("A pilha está vazia. A passarela já foi reparada.");
            }
            return true;
        }

        if (chapterProgress.isCeramicBridgeComplete()) {
            hud.showCeramicAction("A passarela está protegida. Travessia liberada!");
        } else if (!chapterProgress.isCarryingCeramicPlate()) {
            hud.showCeramicAction(
                    "Você precisa pegar uma placa na pilha antes de instalá-la."
            );
        } else if (chapterProgress.installCeramicPlate()) {
            refreshCeramicConstruction();
            ceramicSound.play();
            onProgressChanged.run();

            if (chapterProgress.isCeramicBridgeComplete()) {
                hud.playCompletionSound();
            }

            int count = chapterProgress.getBridgePlatesPlaced();
            hud.showCeramicAction(
                    chapterProgress.isCeramicBridgeComplete()
                            ? "Última placa instalada! A passarela está protegida."
                            : "Placa " + count + "/"
                                + ChapterProgress.CERAMIC_BRIDGE_PLATES
                                + " instalada! Volte à pilha buscar outra."
            );
        }
        return true;
    }

    private void refreshCeramicConstruction() {
        zoneManager.refreshCeramicConstruction();
        collisionManager.loadZone(
                zoneManager.getCurrentZone(),
                zoneManager.getInteractables(),
                chapterProgress.getRemainingCeramicPlates(),
                chapterProgress.getBridgePlatesPlaced()
        );
        updateCarriedCeramicView();
        updateCeramicHud();
        updateInteractionPrompt();
    }

    private void updateCarriedCeramicView() {
        boolean show = zoneManager.getCurrentZone()
                == ExplorationZone.INSULATOR_TRAIL
                && chapterProgress.isCarryingCeramicPlate();
        carriedCeramicView.setVisible(show);
        if (show) {
            carriedCeramicView.relocate(hero.getX() + 6, hero.getY() - 24);
        }
    }

    private void updateCeramicHud() {
        if (zoneManager.getCurrentZone() == ExplorationZone.INSULATOR_TRAIL
                && !chapterProgress.isCeramicBridgeComplete()) {
            hud.showCeramicProgress(
                    chapterProgress.getBridgePlatesPlaced(),
                    ChapterProgress.CERAMIC_BRIDGE_PLATES,
                    chapterProgress.isCarryingCeramicPlate()
            );
        } else {
            hud.hideCeramicProgress();
        }
    }

    private void startInteractionDialogue(
            Interactable interactable) {

        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_CHAMBER || zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT) {
            String id = interactable.getDialogueId();
            if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT && "CHAMBER_FRAGMENT".equals(id)) {
                if (!chapterProgress.isBossDefeated()) {
                    dialogueController.startDialogue("FRAGMENT_LOCKED");
                } else if (!chapterProgress.hasSeenSanctuaryIntro()) {
                    startChamberDialogue("FRAGMENT_SANCTUARY_INTRO");
                } else if (chapterProgress.recoverFragment()) {
                    onProgressChanged.run();
                    hud.playCompletionSound();
                    startChamberDialogue("FRAGMENT_RECOVERED");
                }
                return;
            }
            if ("CHAMBER_MONOLITH_INTERACTION".equals(id) && chapterProgress.isChamberMonolithActivated()) {
                startChamberDialogue("CHAMBER_MONOLITH_REPEAT");
                return;
            }
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
            if (interactable instanceof Merchant merchant) {
                String id = ruinsIonDialogue(chapterProgress);
                switch (id) {
                    case "ION_INTRO_III" -> { /* O Merchant original inicia o quiz somente ao concluir. */ }
                    case "ION_RUINS_SUCCESS", "ION_RUINS_REPEAT" -> {
                        startRewardOrRepeat(merchant, "ION_RUINS_SUCCESS", "ION_RUINS_REPEAT"); return;
                    }
                    case "ION_RUINS_NEED_SERA" -> { optionalDialogue(id, "Procure Sera e conheça o santuário."); return; }
                    case "ION_RUINS_NEED_DISCOVERY" -> { optionalDialogue(id, "Converse novamente com Sera."); return; }
                    default -> { dialogueController.startDialogue(id); return; }
                }
            }
            if ("SERA_POTENTIAL".equals(interactable.getDialogueId())) {
                String id = ruinsSeraDialogue(chapterProgress);
                if ("SERA_RUINS_DONE".equals(id)) {
                    if (dialogueController.hasDialogue(id)) startTrackedDialogue(id);
                    else hud.showCeramicAction("A descoberta de Sera ainda não está disponível.");
                    return;
                }
                if ("SERA_RUINS_REPEAT".equals(id)) {
                    optionalDialogue(id, "A investigação continua na antiga câmara."); return;
                }
                if ("SERA_RUINS_HINT".equals(id)) {
                    dialogueController.startDialogue(id); return;
                }
            }
            if ("RUINS_CENTRAL_OBELISK".equals(interactable.getDialogueId())) {
                String id = ruinsObeliskDialogue(chapterProgress);
                String fallback = switch (id) {
                    case "RUINS_CENTRAL_OBELISK_UNBRIEFED" -> "Um obelisco cercado por círculos luminosos.";
                    case "RUINS_CENTRAL_OBELISK_BEFORE" -> "O obelisco parece instável.";
                    case "RUINS_CENTRAL_OBELISK_AFTER" -> "Converse com Sera sobre o obelisco.";
                    default -> "A energia segue para a antiga câmara.";
                };
                optionalDialogue(id, fallback);
                return;
            }
            if ("RUINS_MONOLITH_INTERACTION".equals(interactable.getDialogueId())
                    && chapterProgress.isRuinsMonolithActivated()) {
                dialogueController.startDialogue(new SceneryInteractable(interactable.getInteractionName(),
                        "RUINS_MONOLITH_REPEAT", interactable.getX(), interactable.getY(),
                        interactable.getWidth(), interactable.getHeight()));
                return;
            }
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU) {
            if (interactable instanceof Merchant) {
                if (!chapterProgress.crossedPlateau()) {
                    dialogueController.startDialogue("ION_FIELD_WAIT");
                    return;
                }
                if (!chapterProgress.hasCompletedFieldDiscovery()) {
                    optionalDialogue("ION_FIELD_NEED_DISCOVERY", "Converse novamente com Vetor.");
                    return;
                }
                if (chapterProgress.hasCompletedQuiz(KnowledgeTopic.KNOW_FIELD)) {
                    startRewardOrRepeat((Merchant) interactable, "ION_FIELD_DONE", "ION_FIELD_REPEAT");
                    return;
                }
            }
            if ("VECTOR_FIELD".equals(interactable.getDialogueId())
                    && chapterProgress.hasLearned(KnowledgeTopic.KNOW_FIELD)) {
                if (chapterProgress.hasCompletedFieldDiscovery()) optionalDialogue("VECTOR_FIELD_REPEAT", "Procure Íon para continuar.");
                else if (chapterProgress.crossedPlateau()) startTrackedDialogue("VECTOR_FIELD_DONE");
                else dialogueController.startDialogue("VECTOR_FIELD_HINT_" + (chapterProgress.getFieldSectorsCompleted() + 1));
                return;
            }
        }


        if (zoneManager.getCurrentZone()
                == ExplorationZone.NEUTRAL_BORDER
                && interactable
                        instanceof SceneryInteractable) {

            try {

                neutralElectricShock.play();

            } catch (Exception exception) {

                // A interação continua mesmo se o áudio estiver indisponível.
            }
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.INSULATOR_TRAIL
                && interactable instanceof SceneryInteractable
                && "INSULATOR_MONOLITH_INTERACTION".equals(
                        interactable.getDialogueId()
                )
                && chapterProgress.isMonolithActivated()) {

            // Mantém o objeto associado ao diálogo para salvar novamente
            // somente quando o jogador concluir suas falas.
            dialogueController.startDialogue(new SceneryInteractable(
                    interactable.getInteractionName(),
                    "INSULATOR_MONOLITH_REPEAT",
                    interactable.getX(), interactable.getY(),
                    interactable.getWidth(), interactable.getHeight()
            ));
            return;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                && interactable instanceof SceneryInteractable
                && "COULOMB_MONOLITH_INTERACTION".equals(interactable.getDialogueId())) {
            dialogueController.startDialogue(coulombMonolithDialogue(chapterProgress), interactable);
            return;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                && "VECTOR_COULOMB".equals(interactable.getDialogueId())
                && chapterProgress.getCorridor().briefed()) {
            if (chapterProgress.hasCompletedCoulombDiscovery()) optionalDialogue("VECTOR_CORRIDOR_REPEAT", "A investigação continua no Planalto do Campo.");
            else if (chapterProgress.getCorridor().stabilized()) startTrackedDialogue("VECTOR_CORRIDOR_COMPLETE");
            else dialogueController.startDialogue("VECTOR_CORRIDOR_HINT");
            return;
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.INSULATOR_TRAIL
                && interactable instanceof NPC npc
                && "Élia".equalsIgnoreCase(npc.getName())
                && chapterProgress.hasLearned(
                        KnowledgeTopic.KNOW_ELECTRIZATION
                )) {

            String id = chapterProgress.isCeramicBridgeComplete()
                    && dialogueController.hasDialogue("ELIA_REPEAT_BRIDGE_COMPLETE")
                    ? "ELIA_REPEAT_BRIDGE_COMPLETE" : "ELIA_REPEAT";
            dialogueController.startDialogue(id);
            return;
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.FACTION_CROSSROADS
                && interactable instanceof NPC npc) {

            // Élia só tem um diálogo nesta região, após a conversa com Mara.
            if (shouldBlockCrossroadsElia(npc, chapterProgress)) {
                hud.showCeramicAction("Converse com Mara primeiro.");
                return;
            }

            String alternateDialogue =
                    factionCrossroadsAlternateDialogue(npc, chapterProgress);
            if (alternateDialogue != null) {
                if (dialogueController.hasDialogue(alternateDialogue)) {
                    if ("SOLDIER_CONFLICT_RESOLUTION".equals(alternateDialogue) || "SOLDIER_PEACEFUL".equals(alternateDialogue)) {
                        dialogueController.startDialogue(alternateDialogue, npc);
                    } else {
                        dialogueController.startDialogue(alternateDialogue);
                    }
                    return;
                } else if ("ELIA_CROSSROADS_RESOLVED".equals(alternateDialogue) || "ELIA_CROSSROADS_REMINDER".equals(alternateDialogue)) {
                    optionalDialogue(alternateDialogue, chapterProgress.isFactionConflictResolved() ? "Procure Vetor no Vale de Coulomb." : "Informe um soldado sobre os registros.");
                    return;
                }
            }
            if (npc instanceof Merchant merchant && merchant.isQuizCompleted(chapterProgress)) {
                startRewardOrRepeat(merchant, "ION_SUCCESS_I", "ION_CROSSROADS_REPEAT");
                return;
            }
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.NEUTRAL_BORDER
                && interactable
                        instanceof NPC npc) {

            String name =
                    npc.getName();

            if ("Nilo".equalsIgnoreCase(
                    name
            )
                    && chapterProgress
                            .hasLearned(
                                    KnowledgeTopic
                                            .KNOW_CHARGE_SIGNS
                            )) {

                dialogueController
                        .startDialogue(
                                "NILO_REPEAT"
                        );

                return;
            }

            if (("Íon".equalsIgnoreCase(
                    name
            )
                    || "Ion".equalsIgnoreCase(
                            name
                    ))
                    && chapterProgress
                            .hasMetNeutralIon()) {

                dialogueController
                        .startDialogue(
                                "ION_NEUTRAL_REPEAT"
                        );

                return;
            }
        }

        dialogueController
                .startDialogue(
                        interactable
                );
    }

    /** Élia só conversa depois de o jogador aprender com Mara. */
    static boolean shouldBlockCrossroadsElia(
            NPC npc, ChapterProgress progress) {
        return "Élia".equalsIgnoreCase(npc.getName())
                && !progress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT);
    }

    /** Seleciona a conversa de acordo com a conclusão do desafio da máquina. */
    static String factionCrossroadsAlternateDialogue(
            NPC npc, ChapterProgress progress) {
        boolean solved = progress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        if ("Élia".equalsIgnoreCase(npc.getName())) {
            if (progress.isFactionConflictResolved()) return "ELIA_CROSSROADS_RESOLVED";
            if (progress.hasConsultedCrossroadsElia()) return "ELIA_CROSSROADS_REMINDER";
        }
        if ("PROTON_SOLDIER".equals(npc.getDialogueId()) || "ELECTRON_SOLDIER".equals(npc.getDialogueId())) {
            if (progress.isFactionConflictResolved()) return "SOLDIER_PEACEFUL";
            if (progress.hasConsultedCrossroadsElia()) return "SOLDIER_CONFLICT_RESOLUTION";
        }
        if ("Mara".equalsIgnoreCase(npc.getName())
                && progress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT)) {
            return solved ? (progress.hasConsultedCrossroadsElia() ? "MARA_CROSSROADS_RESEARCH" : "MARA_CROSSROADS_COMPLETE") : "MARA_CROSSROADS_REPEAT";
        }
        if ("Élia".equalsIgnoreCase(npc.getName())
                && progress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT)
                && !solved) {
            return "ELIA_CROSSROADS_PENDING";
        }
        return null;
    }

    static String coulombMonolithDialogue(ChapterProgress progress) {
        if (progress.isCoulombMonolithActivated()) return "COULOMB_MONOLITH_REPEAT";
        return progress.isMonolithActivated() ? "COULOMB_MONOLITH_INTERACTION" : "COULOMB_MONOLITH_FIRST";
    }

    static String ruinsSeraDialogue(ChapterProgress progress) {
        if (!progress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL)) return "SERA_POTENTIAL";
        if (!progress.ruinsStabilized()) return "SERA_RUINS_HINT";
        return progress.hasCompletedRuinsDiscovery() ? "SERA_RUINS_REPEAT" : "SERA_RUINS_DONE";
    }

    static String ruinsIonDialogue(ChapterProgress progress) {
        if (!progress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL)) return "ION_RUINS_NEED_SERA";
        if (!progress.ruinsStabilized()) return "ION_RUINS_WAIT";
        if (!progress.hasCompletedRuinsDiscovery()) return "ION_RUINS_NEED_DISCOVERY";
        if (!progress.hasCompletedQuiz(KnowledgeTopic.KNOW_POTENTIAL)) return "ION_INTRO_III";
        return progress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL) ? "ION_RUINS_REPEAT" : "ION_RUINS_SUCCESS";
    }

    static String ruinsObeliskDialogue(ChapterProgress progress) {
        if (!progress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL)) return "RUINS_CENTRAL_OBELISK_UNBRIEFED";
        if (!progress.ruinsStabilized()) return "RUINS_CENTRAL_OBELISK_BEFORE";
        return progress.hasCompletedRuinsDiscovery() ? "RUINS_CENTRAL_OBELISK_RESOLVED" : "RUINS_CENTRAL_OBELISK_AFTER";
    }

    private void startTrackedDialogue(String id) {
        dialogueController.startDialogue(new SceneryInteractable("diálogo", id, 0, 0, 1, 1));
    }

    private void optionalDialogue(String id, String fallback) {
        if (dialogueController.hasDialogue(id)) dialogueController.startDialogue(id);
        else hud.showCeramicAction(fallback);
    }

    private void startRewardOrRepeat(Merchant merchant, String success, String repeat) {
        if (!chapterProgress.hasCompletedRewardDialogue(merchant.getQuizTopic())) startTrackedDialogue(success);
        else optionalDialogue(repeat, "Boa sorte na sua jornada.");
    }

    private void startMerchantQuiz(
            Merchant merchant) {

        List<PhysicsQuestion> questions =
                merchant.startQuiz(
                        chapterProgress,
                        4
                );

        if (questions.size() < 4) {

            return;
        }

        hud.hideInteractionPrompt();

        quizController.startQuiz(
                questions,
                correctAnswers ->
                        finishMerchantQuiz(
                                merchant,
                                correctAnswers
                        )
        );
    }

    private void finishMerchantQuiz(
            Merchant merchant,
            int correctAnswers) {

        boolean success =
                merchant.completeQuiz(
                        hero,
                        chapterProgress,
                        correctAnswers
                );

        if (success) {
            // A recompensa é persistida agora; o aviso ocorre ao concluir a orientação.

            onProgressChanged
                    .run();
        }

        String resultDialogueId =
                success
                        ? merchant
                                .getSuccessDialogueId()
                        : merchant
                                .getFailureDialogueId();

        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
            resultDialogueId = success ? "ION_RUINS_SUCCESS" : "ION_RUINS_RETRY";
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU) {
            resultDialogueId = success ? "ION_FIELD_DONE" : "ION_FIELD_RETRY";
        }
        if (resultDialogueId != null
                && !resultDialogueId.isBlank()) {

            if (success) startTrackedDialogue(resultDialogueId);
            else dialogueController.startDialogue(resultDialogueId);

            if (dialogueController
                    .isOpen()) {

                onDialogueStarted
                        .run();

                return;
            }
        }

        onQuizFinished
                .run();
    }

    private Interactable
            findNearestInteractable() {

        Interactable nearest =
                null;

        double nearestDistance =
                Double.MAX_VALUE;

        for (Interactable interactable
                : chamberInteractables()) {
            if (chapterProgress.hasFragmentObtained() && "CHAMBER_FRAGMENT".equals(interactable.getDialogueId())) continue;

            double distance =
                    distanceTo(
                            interactable
                    );

            if (distance
                    <= INTERACTION_RANGE
                    && distance
                    < nearestDistance) {

                nearest =
                        interactable;

                nearestDistance =
                        distance;
            }
        }

        return nearest;
    }

    private List<Interactable> chamberInteractables() {
        var objects = new java.util.ArrayList<Interactable>(zoneManager.getInteractables());
        if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU)
            objects.removeIf(i -> "PLATEAU_MONOLITH_INTERACTION".equals(i.getDialogueId()));
        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_CHAMBER) {
            // Fallback for the original map; the integrated scenario supplies these IDs.
            if (objects.stream().noneMatch(i -> "CHAMBER_MONOLITH_INTERACTION".equals(i.getDialogueId())))
                objects.add(new SceneryInteractable("o monólito", "CHAMBER_MONOLITH_INTERACTION", 180, 1500, 60, 60));
        }
        return objects;
    }

    private void startChamberDialogue(String id) {
        if (dialogueController.hasDialogue(id))
            dialogueController.startDialogue(new SceneryInteractable("a Câmara", id, 0, 0, 1, 1));
        else hud.showCeramicAction("Diálogo narrativo indisponível nesta versão.");
    }

    /** Nunca pula uma etapa obrigatória quando o conteúdo está ausente. */
    private void advanceSanctuaryEnding(String id) {
        startChamberDialogue(id);
    }

    private void resumeSanctuaryEnding() {
        switch (chapterProgress.getEndingDialoguesCompleted()) {
            case 0 -> advanceSanctuaryEnding("FINAL_WHITE_EXIT");
            case 1 -> advanceSanctuaryEnding("CHAPTER_EPILOGUE");
            case 2 -> advanceSanctuaryEnding("NEXT_CHAPTER_MESSAGE");
            default -> finishSanctuaryEnding();
        }
    }

    private void finishSanctuaryEnding() {
        if (chapterProgress.completeChapter()) {
            onProgressChanged.run();
            endingJustCompleted = true;
        }
    }

    private boolean startSanctuaryIntro() {
        if (zoneManager.getCurrentZone() != ExplorationZone.FRAGMENT_VAULT
                || chapterProgress.hasSeenSanctuaryIntro() || chapterProgress.hasFragmentObtained()) return false;
        startChamberDialogue("FRAGMENT_SANCTUARY_INTRO");
        if (dialogueController.isOpen()) {
            onDialogueStarted.run();
            return true;
        }
        // Se faltar o texto, não registra uma conversa que não aconteceu.
        return false;
    }

    private boolean handleFinalWhiteExit() {
        if (!chapterProgress.isBossDefeated() || !chapterProgress.hasFragmentObtained()) {
            hero.setPosition(FragmentVaultLayout.EXIT_RETURN_X, FragmentVaultLayout.EXIT_RETURN_Y);
            heroView.setPosition(hero.getX(), hero.getY());
            resetKeys();
            hud.showCeramicAction("Recupere o Fragmento antes de atravessar a saída.");
            updateCamera();
            startChamberDialogue("SANCTUARY_EXIT_NEED_FRAGMENT");
            if (dialogueController.isOpen()) onDialogueStarted.run();
            return true;
        }
        if (chapterProgress.isChapterCompleted()) return false;
        if (!chapterProgress.hasSeenFragmentRecovery()) {
            hero.setPosition(FragmentVaultLayout.EXIT_RETURN_X, FragmentVaultLayout.EXIT_RETURN_Y);
            heroView.setPosition(hero.getX(), hero.getY());
            resetKeys(); updateCamera();
            if (dialogueController.hasDialogue("FRAGMENT_RECOVERED")) {
                startChamberDialogue("FRAGMENT_RECOVERED");
                if (dialogueController.isOpen()) onDialogueStarted.run();
            }
            return true;
        }
        if (chapterProgress.crossFinalWhiteExit()) onProgressChanged.run();
        resetKeys();
        resumeSanctuaryEnding();
        if (dialogueController.isOpen()) onDialogueStarted.run();
        else if (chapterProgress.isChapterCompleted()) {
            endingJustCompleted = false;
            onChapterCompleted.run();
        }
        return true;
    }

    public void setOnChapterCompleted(Runnable callback) { onChapterCompleted = Objects.requireNonNull(callback); }

    public void showGuardianDefeated() {
        if (chapterProgress.hasSeenGuardianAftermath() || dialogueController.isOpen()) return;
        startChamberDialogue("GUARDIAN_DEFEATED");
        if (dialogueController.isOpen()) onDialogueStarted.run();
    }

    private double distanceTo(
            Interactable interactable) {

        double heroCenterX =
                hero.getX()
                + TILE_SIZE / 2.0;

        double heroCenterY =
                hero.getY()
                + TILE_SIZE / 2.0;

        if (zoneManager.getCurrentZone() == ExplorationZone.INSULATOR_TRAIL
                && interactable instanceof SceneryInteractable scenery) {
            String dialogueId = scenery.getDialogueId();
            if (InsulatorTrailLayout.CERAMIC_PILE_INTERACTION
                    .equals(dialogueId)) {
                // Sem indicação distante e sem "pegar" enquanto carrega.
                if (chapterProgress.isCeramicBridgeComplete()
                        || chapterProgress.isCarryingCeramicPlate()) {
                    return Double.POSITIVE_INFINITY;
                }
                int count = chapterProgress.getRemainingCeramicPlates();
                List<Rectangle2D> plates =
                        InsulatorTrailLayout.getCeramicPilePlates();
                double nearest = Double.POSITIVE_INFINITY;
                for (int i = 0; i < Math.min(count, plates.size()); i++) {
                    nearest = Math.min(nearest,
                            distanceToBounds(heroCenterX, heroCenterY,
                                    plates.get(i)));
                }
                return nearest;
            }

            if (InsulatorTrailLayout.CERAMIC_BRIDGE_INTERACTION
                    .equals(dialogueId)) {
                // A indicação acompanha o próximo ferro exposto, em vez
                // de surgir numa região fixa e grande da passarela.
                if (chapterProgress.isCeramicBridgeComplete()
                        || !chapterProgress.isCarryingCeramicPlate()) {
                    return Double.POSITIVE_INFINITY;
                }
                double nearest = Double.POSITIVE_INFINITY;
                for (Rectangle2D tile : InsulatorTrailLayout
                        .getBridgeSectionTiles(
                                chapterProgress.getBridgePlatesPlaced())) {
                    nearest = Math.min(nearest,
                            distanceToBounds(heroCenterX, heroCenterY, tile));
                }
                return nearest;
            }
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS
                && EquipotentialRuinsLayout.MONOLITH_INTERACTION.equals(interactable.getDialogueId())) {
            return distanceToBounds(heroCenterX, heroCenterY, ruinsMonolithBounds());
        }

        double targetLeft =
                interactable.getX();

        double targetTop =
                interactable.getY();

        double targetRight =
                targetLeft
                + interactable.getWidth();

        double targetBottom =
                targetTop
                + interactable.getHeight();

        double nearestX =
                Math.max(
                        targetLeft,
                        Math.min(
                                heroCenterX,
                                targetRight
                        )
                );

        double nearestY =
                Math.max(
                        targetTop,
                        Math.min(
                                heroCenterY,
                                targetBottom
                        )
                );

        return Math.hypot(
                heroCenterX
                        - nearestX,

                heroCenterY
                        - nearestY
        );
    }

    /**
     * Menor distância entre o centro do herói e o bloco físico.
     * O aviso de E só aparece dentro do alcance normal (30 px).
     */
    private static double distanceToBounds(
            double centerX, double centerY, Rectangle2D bounds) {
        double nearestX = Math.max(bounds.getMinX(),
                Math.min(centerX, bounds.getMaxX()));
        double nearestY = Math.max(bounds.getMinY(),
                Math.min(centerY, bounds.getMaxY()));
        return Math.hypot(centerX - nearestX, centerY - nearestY);
    }

    private void completeInteraction(
            Interactable interactable) {
        if (interactable instanceof EnemyIntroEncounter encounter) {
            if (encounter == pendingEnemyIntro && encounter.complete(chapterProgress)) onProgressChanged.run();
            return;
        }
        if (interactable != null) {
            String id = interactable.getDialogueId();
            boolean changed = switch (id) {
                case "VECTOR_CORRIDOR_COMPLETE" -> chapterProgress.completeCoulombDiscovery();
                case "VECTOR_FIELD_DONE" -> chapterProgress.completeFieldDiscovery();
                case "SERA_RUINS_DONE" -> chapterProgress.completeRuinsDiscovery();
                case "ION_SUCCESS_I" -> chapterProgress.completeRewardDialogue(KnowledgeTopic.KNOW_CHARGE_SIGNS);
                case "ION_FIELD_DONE" -> chapterProgress.completeRewardDialogue(KnowledgeTopic.KNOW_FIELD);
                case "ION_RUINS_SUCCESS" -> chapterProgress.completeRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL);
                default -> false;
            };
            if (changed) {
                if (id.startsWith("ION_")) {
                    hud.playCompletionSound();
                    hud.showCeramicAction(switch (id) {
                        case "ION_SUCCESS_I" -> "Habilidade desbloqueada: Pulso de Repulsão";
                        case "ION_FIELD_DONE" -> "Habilidade desbloqueada: Impulso de Campo";
                        default -> "Habilidade desbloqueada: Escudo Equipotencial";
                    });
                }
                onProgressChanged.run();
                if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
                    if ("ION_RUINS_SUCCESS".equals(id)) mapEnemySpawner.spawnRuinsPracticeEnemy(chapterProgress);
                    updateRuinsPanel();
                }
                return;
            }
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.FACTION_CROSSROADS && interactable != null
                && "SOLDIER_CONFLICT_RESOLUTION".equals(interactable.getDialogueId())) {
            if (chapterProgress.resolveFactionConflict()) onProgressChanged.run();
            return;
        }
        if ((zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_CHAMBER || zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT) && interactable != null) {
            switch (interactable.getDialogueId()) {
                case "GUARDIAN_INTRO" -> {
                    guardianIntroFinished = true;
                    if (chapterProgress.markGuardianIntroSeen()) onProgressChanged.run();
                    return;
                }
                case "GUARDIAN_DEFEATED" -> {
                    if (chapterProgress.markGuardianAftermathSeen()) onProgressChanged.run();
                    return;
                }
                case "FRAGMENT_RECOVERED" -> {
                    if (chapterProgress.markFragmentRecoverySeen()) onProgressChanged.run();
                    return;
                }
                case "FRAGMENT_SANCTUARY_INTRO" -> {
                    chapterProgress.markSanctuaryIntroSeen();
                    onProgressChanged.run();
                    return;
                }
                case "FINAL_WHITE_EXIT" -> {
                    if (chapterProgress.completeEndingDialogue(0)) onProgressChanged.run();
                    advanceSanctuaryEnding("CHAPTER_EPILOGUE"); return;
                }
                case "CHAPTER_EPILOGUE" -> {
                    if (chapterProgress.completeEndingDialogue(1)) onProgressChanged.run();
                    advanceSanctuaryEnding("NEXT_CHAPTER_MESSAGE"); return;
                }
                case "NEXT_CHAPTER_MESSAGE" -> {
                    if (chapterProgress.completeEndingDialogue(2)) onProgressChanged.run();
                    finishSanctuaryEnding(); return;
                }
                case "CHAMBER_MONOLITH_INTERACTION", "CHAMBER_MONOLITH_REPEAT" -> {
                    if (chapterProgress.activateChamberMonolith()) {
                        hero.restoreHealth();
                        hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
                        hud.playCompletionSound();
                        hud.showCeramicAction("Vida restaurada. Progresso salvo.");
                    } else {
                        hud.showCeramicAction("Monólito: progresso salvo.");
                    }
                    onProgressChanged.run();
                    return;
                }
                default -> { }
            }
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS
                && interactable != null && ("RUINS_MONOLITH_INTERACTION".equals(interactable.getDialogueId())
                || "RUINS_MONOLITH_REPEAT".equals(interactable.getDialogueId()))) {
            if (!chapterProgress.ruinsStabilized()) {
                hud.showCeramicAction("Estabilize os selos antes do monólito.");
                return;
            }
            if (chapterProgress.activateRuinsMonolith()) {
                int healed = Math.round(CombatBalance.healRegular(hero));
                hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
                hud.playCompletionSound();
                hud.showCeramicAction("Monólito ativado! +" + healed + " HP.");
            } else {
                hud.showCeramicAction("Monólito: progresso salvo.");
            }
            onProgressChanged.run();
            return;
        }

        if (interactable instanceof SceneryInteractable scenery
                && zoneManager.getCurrentZone()
                        == ExplorationZone.INSULATOR_TRAIL
                && ("INSULATOR_MONOLITH_INTERACTION".equals(
                        scenery.getDialogueId())
                    || "INSULATOR_MONOLITH_REPEAT".equals(
                        scenery.getDialogueId()))) {

            if (chapterProgress.activateMonolithCheckpoint()) {
                float before = hero.getHealth();
                CombatBalance.healRegular(hero);
                hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
                hud.playCompletionSound();

                int healed = Math.round(hero.getHealth() - before);
                hud.showCeramicAction(
                        "Monólito ativado! +" + healed
                        + " HP. Checkpoint e progresso salvos."
                );
            } else {
                hud.showCeramicAction("Monólito: progresso salvo.");
            }

            // A cada interação terminada o progresso é gravado,
            // mas a cura e o check só acontecem na primeira vez.
            onProgressChanged.run();
            return;
        }

        if (interactable instanceof SceneryInteractable scenery
                && zoneManager.getCurrentZone()
                        == ExplorationZone.COULOMB_VALLEY
                && ("COULOMB_MONOLITH_INTERACTION".equals(
                        scenery.getDialogueId())
                    || "COULOMB_MONOLITH_FIRST".equals(scenery.getDialogueId())
                    || "COULOMB_MONOLITH_REPEAT".equals(
                        scenery.getDialogueId()))) {

            boolean isNewCheckpoint = chapterProgress.activateCoulombMonolith();
            if (recordNewKnowledge(chapterProgress, KnowledgeTopic.KNOW_COULOMB)) {
                hud.showConceptLearned(KnowledgeTopic.KNOW_COULOMB);
            }

            if (isNewCheckpoint) {
                float before = hero.getHealth();
                CombatBalance.healRegular(hero);
                hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
                hud.playCompletionSound();

                int healed = Math.round(hero.getHealth() - before);
                hud.showCeramicAction(
                        "Monólito de Coulomb ativado! +" + healed
                        + " HP. Checkpoint e conceito de Coulomb salvos."
                );
            } else {
                hud.showCeramicAction("Monólito de Coulomb: progresso salvo.");
            }

            onProgressChanged.run();
            return;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                && interactable != null
                && CoulombValleyLayout.TORSION_BALANCE_INTERACTION.equals(interactable.getDialogueId())) {
            if (recordNewKnowledge(chapterProgress, KnowledgeTopic.KNOW_COULOMB)) {
                hud.showConceptLearned(KnowledgeTopic.KNOW_COULOMB);
                onProgressChanged.run();
            }
            return;
        }

        if (interactable
                instanceof Merchant merchant) {

            startMerchantQuiz(
                    merchant
            );

            return;
        }

        if (!(interactable
                instanceof NPC npc)) {

            return;
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.NEUTRAL_BORDER
                && ("Íon".equalsIgnoreCase(
                        npc.getName()
                )
                    || "Ion".equalsIgnoreCase(
                            npc.getName()
                    ))
                && !chapterProgress
                        .hasMetNeutralIon()) {

            chapterProgress
                    .markNeutralIonMet();

            // Conhecer Íon não concede habilidade; não tocar check.
            onProgressChanged
                    .run();
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                && "VECTOR_COULOMB".equals(npc.getDialogueId())) {
            boolean newConcept = !chapterProgress.hasLearned(KnowledgeTopic.KNOW_COULOMB);
            chapterProgress.meetCoulombVector();
            if (newConcept) hud.showConceptLearned(KnowledgeTopic.KNOW_COULOMB);
            hud.showCeramicAction("Trilhos liberados. Regule os obeliscos vermelho e azul.");
            onProgressChanged.run();
            return;
        }

        // Só o diálogo final completo (não a orientação provisória) libera o Vale.
        if (zoneManager.getCurrentZone() == ExplorationZone.FACTION_CROSSROADS
                && "ELIA_CROSSROADS".equals(npc.getDialogueId())
                && chapterProgress.markCrossroadsEliaConsulted()) {
            onProgressChanged.run();
        }

        KnowledgeTopic topic = npc.getKnowledgeTopic();

        // Só o primeiro diálogo concluído registra e notifica o conceito.
        if (recordNewKnowledge(chapterProgress, topic)) {

            if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU
                    && topic == KnowledgeTopic.KNOW_FIELD) {
                chapterProgress.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
            }
            hud.showConceptLearned(
                    topic
            );

            System.out.println(
                    "Topico aprendido: "
                    + topic
            );

            onProgressChanged
                    .run();
        }
    }

    /** Retorna true somente quando o conceito foi aprendido agora. */
    static boolean recordNewKnowledge(
            ChapterProgress progress, KnowledgeTopic topic) {
        if (topic == null || progress.hasLearned(topic)) {
            return false;
        }
        progress.learn(topic);
        return true;
    }

    private AnimationTimer
            createGameLoop() {

        return new AnimationTimer() {

            @Override
            public void handle(
                    long now) {

                if (lastTime == 0) {

                    lastTime = now;

                    return;
                }

                double deltaTime =
                        (now - lastTime)
                        / 1_000_000_000.0;

                lastTime = now;

                double directionX = 0;

                double directionY = 0;

                if (keys[0]) {

                    directionY -= 1;
                }

                if (keys[1]) {

                    directionY += 1;
                }

                if (keys[2]) {

                    directionX -= 1;
                }

                if (keys[3]) {

                    directionX += 1;
                }

                barrierContactX = barrierContactY = 0;
                if (zoneManager.getCurrentZone() == ExplorationZone.FIELD_PLATEAU) {
                    moveOnPlateau(directionX, directionY, Math.min(deltaTime, 0.05));
                } else {
                    // Evita atravessar obstáculos estreitos em um frame excepcionalmente longo.
                    moveHeroWithCollisions(directionX, directionY, Math.min(deltaTime, 0.05));
                }

                if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
                    ruinsAttempt.advance(hero.getX() + TILE_SIZE / 2.0, hero.getY() + TILE_SIZE / 2.0);
                    updateRuinsPanel();
                }
                heroView.update(
                        directionX,
                        directionY,
                        deltaTime,
                        hero.getX(),
                        hero.getY()
                );

                updateCarriedCeramicView();

                // Madeira encharcada e metal sem isolamento retiram vida.
                // Ao morrer o herói reaparece no checkpoint, então o
                // frame atual termina para não processar a zona antiga.
                if (handleEnvironmentalDamage(now)) {
                    return;
                }

                updateInteractionPrompt();

                handleCheckpoint();

                if (handleEnemyEncounter()) {

                    return;
                }

                if (handleZoneTransition()) {

                    return;
                }

                updateCamera();
            }
        };
    }

    /**
     * Movimento com colisao separada por eixo.
     *
     * Isso permite que o Hero deslize ao longo
     * de uma parede sem atravessa-la.
     */
    private void moveOnPlateau(double dx, double dy, double dt) {
        int index = chapterProgress.getFieldSectorsCompleted();
        boolean briefed = chapterProgress.hasLearned(KnowledgeTopic.KNOW_FIELD);
        var sector = index < PlanaltoSectors.ALL.size() ? PlanaltoSectors.ALL.get(index) : null;
        boolean alreadyKnewSuperposition = chapterProgress.hasLearned(KnowledgeTopic.KNOW_SUPERPOSITION);
        double x = hero.getX() + TILE_SIZE / 2, y = hero.getY() + TILE_SIZE / 2;
        var charge = hero.getChargeType();
        var local = PlanaltoFieldMechanics.localForce(PlanaltoSectors.ALL, charge, x, y);
        double walk = Math.max(1, Math.hypot(dx, dy));
        dx = dx / walk + local.x();
        dy = dy / walk + local.y();
        moveHeroWithCollisions(dx, dy, dt * Math.hypot(dx, dy));
        if (briefed && sector != null && fieldAttempt.advance(sector, charge, x, y,
                hero.getX() + TILE_SIZE / 2, hero.getY() + TILE_SIZE / 2)
                && chapterProgress.completeFieldSector(sector.id())) {
            fieldAttempt.reset();
            if (chapterProgress.crossedPlateau()) hud.showCeramicAction("Converse novamente com Vetor sobre as medições.");
            if (chapterProgress.crossedPlateau() && !alreadyKnewSuperposition) {
                hud.showConceptLearned(KnowledgeTopic.KNOW_SUPERPOSITION);
            } else {
                hud.playCompletionSound();
            }
            chapterProgress.reachCheckpoint(ExplorationZone.FIELD_PLATEAU);
            onProgressChanged.run();
        }
        updateFieldStatus();
    }

    private void updateFieldStatus() {
        int index = chapterProgress.getFieldSectorsCompleted();
        var charge = hero.getChargeType();
        fieldStatus.updateProgress(index, charge);
        double x = hero.getX() + TILE_SIZE / 2, y = hero.getY() + TILE_SIZE / 2;
        var active = PlanaltoSectors.ALL.stream().filter(s -> s.active().contains(x, y)).findFirst().orElse(null);
        fieldStatus.setVectors(active == null ? "Fora do campo · F = 0"
                : fieldDescription(active) + "   |   F " + arrow(active.force(charge)));
        if (!chapterProgress.hasLearned(KnowledgeTopic.KNOW_FIELD)) {
            fieldStatus.setGoal("Procure Vetor para liberar a seleção de carga");
        } else if (chapterProgress.crossedPlateau()) {
            fieldStatus.setGoal(chapterProgress.hasCompletedQuiz(KnowledgeTopic.KNOW_FIELD)
                    ? (chapterProgress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_FIELD) ? "Travessia concluída · siga para as Ruínas" : "Conclua a orientação de Íon") : (chapterProgress.hasCompletedFieldDiscovery() ? "Travessia concluída · procure Íon" : "Travessia concluída · procure Vetor"));
        } else {
            var targetSector = PlanaltoSectors.ALL.get(index);
            boolean entered = fieldAttempt.entered();
            var target = (entered ? targetSector.arrival() : targetSector.entry()).center();
            String direction = (target.x() > x + 20 ? "→" : target.x() < x - 20 ? "←" : "")
                    + (target.y() > y + 20 ? "↓" : target.y() < y - 20 ? "↑" : "");
            fieldStatus.setGoal("Setor " + (index + 1) + " · "
                    + (targetSector.arrival().contains(x, y) ? "Retorne à entrada e tente outra carga"
                    : (entered ? "Chegada " : "Entrada ") + direction));
        }
    }

    private static String fieldDescription(PlanaltoFieldMechanics.Sector sector) {
        var fields = sector.fields();
        String sum = fields.size() == 2 ? arrow(fields.get(0)) + " + " + arrow(fields.get(1)) + " = " : "";
        return "E " + sum + arrow(sector.force(ChargeType.POSITIVE));
    }

    private static String arrow(PlanaltoFieldMechanics.Vector v) {
        if (v.x() == 0 && v.y() == 0) return "= 0";
        if (v.x() != 0 && v.y() != 0) return v.x() > 0 ? (v.y() > 0 ? "↘" : "↗") : (v.y() > 0 ? "↙" : "↖");
        return (v.x() > 0 ? "→" : v.x() < 0 ? "←" : "")
                + (v.y() > 0 ? "↓" : v.y() < 0 ? "↑" : "");
    }

    private void moveHeroWithCollisions(
            double directionX,
            double directionY,
            double deltaTime) {

        double length =
                Math.hypot(
                        directionX,
                        directionY
                );

        if (length == 0) {

            return;
        }

        double normalizedX =
                directionX
                / length;

        double normalizedY =
                directionY
                / length;

        if (normalizedX != 0) {

            double previousX =
                    hero.getX();

            double previousY =
                    hero.getY();

            hero.updateMovement(
                normalizedX,
                0,
                deltaTime * Math.abs(
                    normalizedX
                ),
                zoneManager
                        .getCurrentWorldWidth()
                    - TILE_SIZE,
                zoneManager
                        .getCurrentWorldHeight()
                    - TILE_SIZE
            );

            if (collisionManager
                    .collides(
                            hero.getX(),
                            hero.getY(),
                            TILE_SIZE,
                            TILE_SIZE
                    )) {

                if (touchesActiveCoulombBarrier(hero.getX(), hero.getY())) barrierContactX = normalizedX;
                hero.setPosition(
                        previousX,
                        previousY
                );
            }
        }

        if (normalizedY != 0) {

            double previousX =
                    hero.getX();

            double previousY =
                    hero.getY();

            hero.updateMovement(
                    0,
                    normalizedY,
                    deltaTime
                    * Math.abs(
                            normalizedY
                    ),
                    zoneManager
                            .getCurrentWorldWidth()
                            - TILE_SIZE,
                    zoneManager
                            .getCurrentWorldHeight()
                            - TILE_SIZE
            );

            if (collisionManager
                    .collides(
                            hero.getX(),
                            hero.getY(),
                            TILE_SIZE,
                            TILE_SIZE
                    )) {

                if (touchesActiveCoulombBarrier(hero.getX(), hero.getY())) barrierContactY = normalizedY;
                hero.setPosition(
                        previousX,
                        previousY
                );
            }
        }
    }

    /**
     * Usa a posição dos pés, evitando dano quando o sprite do herói
     * apenas se sobrepõe visualmente à madeira ou à passarela.
     * Ferro já coberto por cerâmica e trilha cerâmica não causam dano.
     *
     * @return true quando ocorreu morte/reaparecimento neste frame.
     */
    private boolean touchesActiveCoulombBarrier(double x, double y) {
        return zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                && !chapterProgress.getCorridor().stabilized()
                && new Rectangle2D(x, y, TILE_SIZE, TILE_SIZE).intersects(
                    CoulombValleyLayout.BARRIER_X, CoulombValleyLayout.BARRIER_Y,
                    CoulombValleyLayout.BARRIER_WIDTH, CoulombValleyLayout.BARRIER_HEIGHT);
    }

    private boolean handleCoulombBarrierDamage(long now) {
        if (chapterProgress.getCorridor().stabilized() || (barrierContactX == 0 && barrierContactY == 0)) return false;
        if (lastEnvironmentalDamageTime != 0L && now - lastEnvironmentalDamageTime < ENVIRONMENTAL_DAMAGE_INTERVAL_NANOS) return false;
        lastEnvironmentalDamageTime = now;
        if (!neutralElectricShock.isPlaying()) neutralElectricShock.play();
        hero.takeDamage(WET_WOOD_DAMAGE);
        hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
        if (!hero.isAlive()) {
            respawnAtCheckpoint();
            onProgressChanged.run();
            return true;
        }
        double norm = Math.hypot(barrierContactX, barrierContactY);
        // Pequeno recuo em passos unitários, sem atravessar obstáculos.
        for (int i = 0; i < TILE_SIZE / 2; i++) {
            double x = hero.getX() - barrierContactX / norm;
            double y = hero.getY() - barrierContactY / norm;
            if (x < 0 || y < 0 || x + TILE_SIZE > zoneManager.getCurrentWorldWidth()
                    || y + TILE_SIZE > zoneManager.getCurrentWorldHeight()
                    || collisionManager.collides(x, y, TILE_SIZE, TILE_SIZE)) break;
            hero.setPosition(x, y);
        }
        heroView.setPosition(hero.getX(), hero.getY());
        hud.showCeramicAction("Descarga elétrica! -" + (int) WET_WOOD_DAMAGE + " HP");
        onProgressChanged.run();
        return false;
    }

    enum InsulatorSurface { SAFE, WET_WOOD, EXPOSED_METAL }

    /** Modelo do cenário energizado: a cerâmica cobre o metal; não calcula corrente real. */
    static InsulatorSurface insulatorSurface(int col, int row, int installedPlates) {
        int section = InsulatorTrailLayout.getBridgeSectionForTile(col, row);
        if (section >= 0) return section >= installedPlates ? InsulatorSurface.EXPOSED_METAL : InsulatorSurface.SAFE;
        return InsulatorTrailLayout.isCeramicTile(col, row) ? InsulatorSurface.SAFE : InsulatorSurface.WET_WOOD;
    }

    private boolean handleEnvironmentalDamage(long now) {
        if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY) return handleCoulombBarrierDamage(now);
        if (zoneManager.getCurrentZone() != ExplorationZone.INSULATOR_TRAIL) {
            return false;
        }

        int col = (int) Math.floor((hero.getX() + TILE_SIZE / 2.0)
                / InsulatorTrailLayout.TILE_SIZE);
        int row = (int) Math.floor((hero.getY() + TILE_SIZE - 6.0)
                / InsulatorTrailLayout.TILE_SIZE);

        int columns = (int) (ZoneManager.WORLD_WIDTH
                / InsulatorTrailLayout.TILE_SIZE);
        int rows = (int) (ZoneManager.WORLD_HEIGHT
                / InsulatorTrailLayout.TILE_SIZE);
        if (InsulatorTrailLayout.isWallTile(col, row, columns, rows)) {
            return false;
        }

        InsulatorSurface surface = insulatorSurface(col, row, chapterProgress.getBridgePlatesPlaced());
        boolean exposedMetal = surface == InsulatorSurface.EXPOSED_METAL;

        if (surface == InsulatorSurface.SAFE) {
            return false;
        }

        if (lastEnvironmentalDamageTime != 0L
                && now - lastEnvironmentalDamageTime
                        < ENVIRONMENTAL_DAMAGE_INTERVAL_NANOS) {
            return false;
        }

        lastEnvironmentalDamageTime = now;
        float damage = exposedMetal ? EXPOSED_METAL_DAMAGE : WET_WOOD_DAMAGE;

        // O mesmo choque já presente nos objetos da Fronteira Neutra.
        // Evita sobrepor múltiplas descargas quando o som ainda toca.
        if (!neutralElectricShock.isPlaying()) {
            neutralElectricShock.play();
        }

        hero.takeDamage(damage);
        hud.updateHealth(hero.getHealth(), hero.getMaxHealth());

        if (!hero.isAlive()) {
            // Mesmo fluxo de restauração usado após perder uma batalha.
            respawnAtCheckpoint();
            onProgressChanged.run();
            hud.showCeramicAction(
                    "Descarga elétrica! Você voltou ao último checkpoint."
            );
            return true;
        }

        hud.showCeramicAction(
                exposedMetal
                        ? "Ferro energizado! -" + (int) damage + " HP"
                        : "Madeira encharcada! -" + (int) damage + " HP"
        );
        onProgressChanged.run();
        return false;
    }

    private boolean
            handleEnemyEncounter() {

        Enemy enemy =
                mapEnemySpawner
                        .findNearbyEnemy(
                                hero,
                                TILE_SIZE,
                                ENEMY_RANGE
                        );

        if (enemy == null) {

            return false;
        }

        if (enemy instanceof BossEnemy && !canFaceBoss(chapterProgress, hero)) {
            return returnToRequiredZone(firstBlockedZoneBefore(
                    ExplorationZone.FRAGMENT_CHAMBER, chapterProgress, hero));
        }

        if (enemy instanceof BossEnemy) {
            if (chapterProgress.hasSeenGuardianIntro()) {
                onEnemyEncounter.accept(enemy);
                return true;
            }
            pendingGuardian = enemy;
            guardianIntroFinished = false;
            hud.hideInteractionPrompt();
            startChamberDialogue("GUARDIAN_INTRO");
            if (dialogueController.isOpen()) onDialogueStarted.run();
            else pendingGuardian = null;
            return true;
        }
        EnemyIntroEncounter intro = EnemyIntroEncounter.pending(enemy, chapterProgress);
        if (intro != null) {
            pendingEnemyIntro = intro;
            resetKeys();
            hud.hideInteractionPrompt();
            dialogueController.startDialogue(intro);
            if (dialogueController.isOpen()) onDialogueStarted.run();
            else pendingEnemyIntro = null;
            return true;
        }
        onEnemyEncounter.accept(
                enemy
        );

        return true;
    }

    private void handleCheckpoint() {

        if (!zoneManager
                .intersectsCheckpoint(
                        hero.getX(),
                        hero.getY(),
                        TILE_SIZE,
                        TILE_SIZE
                )) {

            return;
        }

        ExplorationZone zone =
                zoneManager
                        .getCurrentZone();

        if (chapterProgress
                .reachCheckpoint(
                        zone
                )) {

            hud.playCompletionSound();
            hero.restoreHealth();

            hud.updateHealth(
                    hero.getHealth(),
                    hero.getMaxHealth()
            );

            System.out.println(
                    "Checkpoint alcancado: "
                    + zone
            );

            onProgressChanged
                    .run();
        }
    }

    private boolean positionAtPassage(boolean returning) {
        Rectangle2D spawn = zoneManager.passageSpawn(returning, TILE_SIZE);
        if (spawn == null) return false;
        for (int inward = 0; inward <= 80; inward += 5) {
            double x = spawn.getMinX() + (returning ? -inward : inward);
            double y = spawn.getMinY();
            if (!collisionManager.collides(x, y, TILE_SIZE, TILE_SIZE)) {
                hero.setPosition(x, y);
                heroView.setPosition(x, y);
                return true;
            }
        }
        return false;
    }

    private void positionHeroAtReturnSpawn(
            ExplorationZone prevZone) {

        if (positionAtPassage(true)) return;
        switch (prevZone) {

            case NEUTRAL_BORDER ->
                hero.setPosition(1550, 680);

            case INSULATOR_TRAIL ->
                hero.setPosition(3130, 420);

            case FACTION_CROSSROADS ->
                hero.setPosition(2940, FactionCrossroadsLayout.HERO_SPAWN_Y);

            case COULOMB_VALLEY ->
                hero.setPosition(2940, 1560);

            case FIELD_PLATEAU ->
                hero.setPosition(2940, 1560);

            case EQUIPOTENTIAL_RUINS ->
                hero.setPosition(RuinsSealMechanics.RETURN_X, RuinsSealMechanics.RETURN_Y);

            case FRAGMENT_CHAMBER -> hero.setPosition(FragmentChamberLayout.EAST_RETURN_X, FragmentChamberLayout.EAST_RETURN_Y);
            default ->
                hero.setPosition(100, 1700);
        }

        heroView.setPosition(hero.getX(), hero.getY());
    }

    private boolean
            handleZoneTransition() {

        // Retorno pela abertura oeste de qualquer mapa conectado
        if (zoneManager.intersectsReturn(
                hero.getX(), hero.getY(),
                TILE_SIZE, TILE_SIZE
        )) {

            ExplorationZone prevZone =
                    zoneManager.getPreviousZone();

            if (prevZone != null) {

                loadZone(prevZone);
                positionHeroAtReturnSpawn(prevZone);
                updateCamera();
                updateZoneMusic(prevZone);
                return true;
            }
        }

        if (!zoneManager
                .intersectsExit(
                        hero.getX(),
                        hero.getY(),
                        TILE_SIZE,
                        TILE_SIZE
                )) {

            return false;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT) return handleFinalWhiteExit();

        if (zoneManager.getCurrentZone()
                == ExplorationZone.INSULATOR_TRAIL
                && !chapterProgress.hasLearned(
                        KnowledgeTopic.KNOW_ELECTRIZATION
                )) {
            return blockInsulatorTrailExit();
        }

        if (zoneManager.getCurrentZone()
                == ExplorationZone.NEUTRAL_BORDER) {

            if (!chapterProgress
                    .hasLearned(
                            KnowledgeTopic
                                    .KNOW_CHARGE_SIGNS
                    )) {

                return blockNeutralBorderExit(
                        "NEUTRAL_EXIT_NEED_NILO"
                );
            }

            if (!chapterProgress
                    .hasMetNeutralIon()) {

                return blockNeutralBorderExit(
                        "NEUTRAL_EXIT_NEED_ION"
                );
            }
        }

        String blocker = progressionExitBlocker(zoneManager.getCurrentZone(), chapterProgress, hero);
        if (blocker != null) {
            return blockProgressionExit(blocker);
        }

        // Também protege a progressão de partidas antigas, que podiam pular etapas.
        ExplorationZone missing = firstBlockedZoneBefore(zoneManager.getCurrentZone(),
                chapterProgress, hero);
        if (missing != null) {
            return returnToRequiredZone(missing);
        }

        ExplorationZone nextZone =
                zoneManager
                        .getNextZone();

        if (nextZone == null) {

            return false;
        }

        loadZone(
                nextZone
        );

        updateZoneMusic(
                nextZone
        );
        if (nextZone == ExplorationZone.FRAGMENT_VAULT) {
            chapterProgress.reachCheckpoint(nextZone);
            onProgressChanged.run();
            startSanctuaryIntro();
        }

        // A primeira entrada na Trilha dos Isolantes dispara o aviso
        // de Élia imediatamente, antes de liberar novos movimentos.
        if (shouldStartInsulatorTrailIntro()) {
            startInsulatorTrailIntro();
        }

        return true;
    }

    /** As três condições são obrigatórias, na ordem da história. */
    static String crossroadsExitBlocker(ChapterProgress progress) {
        if (!progress.hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT)) {
            return "CROSSROADS_EXIT_NEED_MARA";
        }
        if (!progress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION)) {
            return "CROSSROADS_EXIT_NEED_MACHINE";
        }
        if (!progress.hasConsultedCrossroadsElia()) {
            return "CROSSROADS_EXIT_NEED_ELIA";
        }
        return null;
    }

    /** Pré-requisitos locais; as três provas precisam conceder suas habilidades. */
    static String progressionExitBlocker(ExplorationZone zone, ChapterProgress progress, Hero hero) {
        return switch (zone) {
            case NEUTRAL_BORDER -> !progress.hasLearned(KnowledgeTopic.KNOW_CHARGE_SIGNS)
                    ? "NEUTRAL_EXIT_NEED_NILO" : !progress.hasMetNeutralIon()
                    ? "NEUTRAL_EXIT_NEED_ION" : null;
            case INSULATOR_TRAIL -> !progress.hasLearned(KnowledgeTopic.KNOW_ELECTRIZATION)
                    ? "INSULATOR_EXIT_NEED_ELIA" : null;
            case FACTION_CROSSROADS -> {
                String blocker = crossroadsExitBlocker(progress);
                yield blocker != null ? blocker : hasQuizAndReward(progress, hero,
                        KnowledgeTopic.KNOW_CHARGE_SIGNS, AbilityRegistry.REPULSION_PULSE_ID)
                        ? (progress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_CHARGE_SIGNS) ? null : "CROSSROADS_EXIT_NEED_REWARD_DIALOGUE") : "CROSSROADS_EXIT_NEED_ION";
            }
            case COULOMB_VALLEY -> {
                var corridor = progress.getCorridor();
                if (!corridor.briefed()) yield "COULOMB_EXIT_NEED_CONCEPT";
                yield !corridor.stabilized() ? "COULOMB_EXIT_NEED_CORRIDOR" : progress.hasCompletedCoulombDiscovery() ? null : "COULOMB_EXIT_NEED_DISCOVERY";
            }
            case FIELD_PLATEAU -> !progress.hasLearned(KnowledgeTopic.KNOW_FIELD)
                    ? "FIELD_EXIT_NEED_VETOR" : !progress.crossedPlateau()
                    ? "FIELD_EXIT_NEED_SECTORS" : !progress.hasCompletedFieldDiscovery() ? "FIELD_EXIT_NEED_DISCOVERY" : hasQuizAndReward(progress, hero,
                            KnowledgeTopic.KNOW_FIELD, AbilityRegistry.FIELD_IMPULSE_ID)
                    ? (progress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_FIELD) ? null : "FIELD_EXIT_NEED_REWARD_DIALOGUE") : "FIELD_EXIT_NEED_ION";
            case EQUIPOTENTIAL_RUINS -> !progress.hasLearned(KnowledgeTopic.KNOW_POTENTIAL)
                    ? "RUINS_EXIT_NEED_SERA" : !progress.ruinsStabilized()
                    ? "RUINS_EXIT_NEED_SEALS" : !progress.hasCompletedRuinsDiscovery() ? "RUINS_EXIT_NEED_DISCOVERY" : hasQuizAndReward(progress, hero,
                            KnowledgeTopic.KNOW_POTENTIAL, AbilityRegistry.EQUIPOTENTIAL_SHIELD_ID)
                    ? (progress.hasCompletedRewardDialogue(KnowledgeTopic.KNOW_POTENTIAL) ? null : "RUINS_EXIT_NEED_REWARD_DIALOGUE") : "RUINS_EXIT_NEED_ION";
            case FRAGMENT_CHAMBER -> !progress.isBossDefeated() ? "FRAGMENT_LOCKED"
                    : !progress.hasSeenGuardianAftermath() ? "GUARDIAN_DEFEATED" : null;
            case FRAGMENT_VAULT -> null;
        };
    }

    private static boolean hasQuizAndReward(ChapterProgress progress, Hero hero,
            KnowledgeTopic topic, String rewardId) {
        return progress.hasCompletedQuiz(topic) && hero.getAbilityBook().getAbilities().stream()
                .anyMatch(ability -> rewardId.equals(AbilityRegistry.getId(ability)));
    }

    /** Retorna a primeira região anterior cuja etapa ainda não foi cumprida. */
    static ExplorationZone firstBlockedZoneBefore(ExplorationZone target,
            ChapterProgress progress, Hero hero) {
        for (ExplorationZone zone = ExplorationZone.NEUTRAL_BORDER;
                zone != null && zone != target; zone = zone.next()) {
            if (progressionExitBlocker(zone, progress, hero) != null) {
                return zone;
            }
        }
        return null;
    }

    static boolean canFaceBoss(ChapterProgress progress, Hero hero) {
        return firstBlockedZoneBefore(ExplorationZone.FRAGMENT_CHAMBER, progress, hero) == null;
    }

    /** Compatibilidade com saves antigos: mantém conhecimentos, itens, vida e vitórias. */
    static ExplorationZone accessibleCheckpoint(ChapterProgress progress, Hero hero) {
        ExplorationZone checkpoint = progress.getCheckpoint();
        if (progress.isBossDefeated()) return checkpoint;
        ExplorationZone missing = firstBlockedZoneBefore(checkpoint, progress, hero);
        return missing == null ? checkpoint : missing;
    }

    private boolean returnToRequiredZone(ExplorationZone zone) {
        String blocker = progressionExitBlocker(zone, chapterProgress, hero);
        chapterProgress.reachCheckpoint(zone);
        loadZone(zone);
        updateZoneMusic(zone);
        onProgressChanged.run();
        return showProgressionBlocker(blocker);
    }

    private boolean blockProgressionExit(String dialogueId) {
        // Recuar além do gatilho leste evita reabrir a fala a cada frame.
        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
            hero.setPosition(RuinsSealMechanics.RETURN_X, RuinsSealMechanics.RETURN_Y);
        } else if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_CHAMBER) {
            hero.setPosition(FragmentChamberLayout.EAST_RETURN_X, FragmentChamberLayout.EAST_RETURN_Y);
        } else {
            hero.setPosition(ZoneManager.WORLD_WIDTH - 65, hero.getY());
        }
        heroView.setPosition(hero.getX(), hero.getY());
        updateCamera();
        return showProgressionBlocker(dialogueId);
    }

    private boolean showProgressionBlocker(String dialogueId) {
        resetKeys();
        hud.hideInteractionPrompt();
        if ("GUARDIAN_DEFEATED".equals(dialogueId) && dialogueController.hasDialogue(dialogueId)) startTrackedDialogue(dialogueId);
        else if (dialogueController.hasDialogue(dialogueId)) dialogueController.startDialogue(dialogueId);
        else hud.showCeramicAction("RUINS_EXIT_NEED_DISCOVERY".equals(dialogueId) ? "Converse novamente com Sera."
                : dialogueId.contains("DISCOVERY") ? "Converse novamente com Vetor." : "Conclua a orientação de Íon.");
        if (dialogueController.isOpen()) {
            onDialogueStarted.run();
        }
        return true;
    }

    /** A passagem exige Élia, mas não exige monólito ou ponte concluída. */
    private boolean blockInsulatorTrailExit() {
        // Impede a repetição do diálogo a cada frame no gatilho leste.
        hero.setPosition(3135, hero.getY());
        heroView.setPosition(hero.getX(), hero.getY());
        updateCamera();
        hud.hideInteractionPrompt();

        dialogueController.startDialogue("INSULATOR_EXIT_NEED_ELIA");
        if (dialogueController.isOpen()) {
            onDialogueStarted.run();
        }
        return true;
    }

    private boolean blockNeutralBorderExit(
            String dialogueId) {

        hero.setPosition(
                1550,
                hero.getY()
        );

        heroView.setPosition(
                hero.getX(),
                hero.getY()
        );

        hud.hideInteractionPrompt();

        dialogueController
                .startDialogue(
                        dialogueId
                );

        if (dialogueController
                .isOpen()) {

            onDialogueStarted
                    .run();
        }

        updateCamera();

        return true;
    }

    private void updateCamera() {
        zoneManager.updateBlueObeliskDepth(heroView.getNode(), hero.getX(), hero.getY());

        double targetX =
                hero.getX()
                + TILE_SIZE / 2.0
                - LOGICAL_WIDTH / 2.0;

        double targetY =
                hero.getY()
                + TILE_SIZE / 2.0
                - LOGICAL_HEIGHT / 2.0;

        cameraX =
                Math.max(
                        0,
                        Math.min(
                                targetX,
                                zoneManager
                                        .getCurrentWorldWidth()
                                        - LOGICAL_WIDTH
                        )
                );

        cameraY =
                Math.max(
                        0,
                        Math.min(
                                targetY,
                                zoneManager
                                        .getCurrentWorldHeight()
                                        - LOGICAL_HEIGHT
                        )
                );

        worldLayer.setTranslateX(
                -cameraX
        );

        worldLayer.setTranslateY(
                -cameraY
        );
    }

    private void resetKeys() {

        for (int i = 0;
                i < keys.length;
                i++) {

            keys[i] = false;
        }
    }

    private boolean showFactionInteractionPrompt(Interactable target) {
        switch (target.getDialogueId()) {
            case "PROTON_HOUSE", "ELECTRON_HOUSE" ->
                    hud.showInteractionPrompt("Examinar", "casa");
            case "PROTON_BARRACKS", "ELECTRON_BARRACKS" ->
                    hud.showInteractionPrompt("Examinar", "quartel");
            case ChargeBalancePuzzle.INTERACTION_ID ->
                    hud.showInteractionPrompt(
                            chapterProgress.hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION)
                                    ? "Inspecionar" : "Usar", "máquina");
            case "PROTON_SOLDIER", "ELECTRON_SOLDIER" ->
                    hud.showInteractionPrompt("Falar com", "soldado");
            default -> { return false; }
        }
        return true;
    }

    private void updateInteractionPrompt() {

        if (dialogueController
                .isOpen()
                || quizController
                        .isOpen()
                || chargeBalanceController.isOpen()) {

            hud.hideInteractionPrompt();

            return;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.EQUIPOTENTIAL_RUINS) {
            double x = hero.getX() + TILE_SIZE / 2.0, y = hero.getY() + TILE_SIZE / 2.0;
            for (int pair = 0; pair < 2; pair++) {
                if (RuinsSealMechanics.near(x,y,RuinsSealMechanics.startY(pair))
                        || RuinsSealMechanics.near(x,y,RuinsSealMechanics.endY(pair))) {
                    hud.showInteractionPrompt("Ativar", "selo " + (pair + 1));
                    return;
                }
            }
        }
        Interactable nearest =
                findNearestInteractable();

        if (nearest != null) {
            if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT && "CHAMBER_FRAGMENT".equals(nearest.getDialogueId())) {
                hud.showInteractionPrompt(chapterProgress.isBossDefeated() ? "Recuperar" : "Examinar", "o Fragmento");
                return;
            }
            if ("VECTOR_COULOMB".equals(nearest.getDialogueId()) && !chapterProgress.getCorridor().briefed()) {
                hud.showInteractionPrompt("o pesquisador");
                return;
            }
            if (zoneManager.getCurrentZone() == ExplorationZone.COULOMB_VALLEY
                    && coulombRail(nearest) != null && chapterProgress.getCorridor().briefed()
                    && !chapterProgress.getCorridor().stabilized()) {
                hud.showInteractionPrompt("Afastar", coulombRail(nearest) == CoulombCorridorPuzzle.Rail.POSITIVE
                        ? "obelisco vermelho" : "obelisco azul");
                return;
            }

            if (nearest instanceof SceneryInteractable
                    && zoneManager.getCurrentZone()
                            == ExplorationZone.INSULATOR_TRAIL
                    && InsulatorTrailLayout.CERAMIC_PILE_INTERACTION
                            .equals(nearest.getDialogueId())) {

                hud.showInteractionPrompt(
                        chapterProgress.isCarryingCeramicPlate()
                                ? "Verificar" : "Pegar",
                        nearest.getInteractionName()
                );

            } else if (nearest instanceof SceneryInteractable
                    && zoneManager.getCurrentZone()
                            == ExplorationZone.INSULATOR_TRAIL
                    && InsulatorTrailLayout.CERAMIC_BRIDGE_INTERACTION
                            .equals(nearest.getDialogueId())) {

                hud.showInteractionPrompt(
                        chapterProgress.isCeramicBridgeComplete()
                                ? "Examinar" : "Reparar",
                        nearest.getInteractionName()
                );

            } else if (zoneManager.getCurrentZone() == ExplorationZone.FACTION_CROSSROADS
                    && showFactionInteractionPrompt(nearest)) {
                // O aviso curto já foi exibido para esta construção ou soldado.
            } else if (nearest
                    instanceof SceneryInteractable) {

                hud.showInteractionPrompt(
                        "Examinar",
                        nearest
                                .getInteractionName()
                );

            } else {

                hud.showInteractionPrompt(
                        nearest
                                .getInteractionName()
                );
            }

        } else {

            hud.hideInteractionPrompt();
        }
    }
    
    private boolean
        shouldStartNeutralBorderIntro() {

        return !chapterProgress.hasSeenNeutralBorderIntro()
                && zoneManager.getCurrentZone()
                        == ExplorationZone
                                .NEUTRAL_BORDER
                && !chapterProgress.hasLearned(
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS
                );
    }

    private void startNeutralBorderIntro() {

        /*
        * Marcamos antes de mudar para DIALOGUE.
        *
        * Quando o diálogo terminar, o jogo volta
        * para EXPLORATION e start() será chamado
        * novamente. Assim a introdução não reinicia.
        */
        chapterProgress.markNeutralBorderIntroSeen();
        onProgressChanged.run();

        dialogueController
                .startDialogue(
                        "INTRO_NEUTRAL_BORDER"
                );

        if (dialogueController
                .isOpen()) {
            
                hud.hideInteractionPrompt();
                
                onDialogueStarted
                        .run();
        }
    }

    private boolean shouldStartInsulatorTrailIntro() {
        return zoneManager.getCurrentZone()
                == ExplorationZone.INSULATOR_TRAIL
                && !chapterProgress.hasSeenInsulatorTrailIntro()
                && !chapterProgress.hasLearned(
                        KnowledgeTopic.KNOW_ELECTRIZATION
                );
    }

    private void startInsulatorTrailIntro() {
        // Marca antes da transição para DIALOGUE: ao concluir a fala,
        // start() será chamado outra vez sem repetir a introdução.
        chapterProgress.markInsulatorTrailIntroSeen();
        onProgressChanged.run();

        dialogueController.startDialogue("INTRO_INSULATOR_TRAIL");

        if (dialogueController.isOpen()) {
            hud.hideInteractionPrompt();
            onDialogueStarted.run();
        }
    }

    public void start() {

        resetKeys();

        lastTime = 0;

        hud.updateHealth(
                hero.getHealth(),
                hero.getMaxHealth()
        );

        updateCamera();

        updateZoneMusic(
                zoneManager
                        .getCurrentZone()
        );

        /*
        * Na primeira chegada à Fronteira Neutra,
        * a cena inicial acontece antes de liberar
        * o movimento do jogador.
        */
        if (shouldStartNeutralBorderIntro()) {

            startNeutralBorderIntro();

            return;
        }

        // Também cobre carregamentos de save e reaparições na zona.
        if (shouldStartInsulatorTrailIntro()) {

            startInsulatorTrailIntro();

            return;
        }

        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_CHAMBER
                && chapterProgress.isBossDefeated() && !chapterProgress.hasSeenGuardianAftermath()) {
            showGuardianDefeated();
            if (dialogueController.isOpen()) return;
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT
                && chapterProgress.hasFragmentObtained() && !chapterProgress.hasSeenFragmentRecovery()) {
            startChamberDialogue("FRAGMENT_RECOVERED");
            if (dialogueController.isOpen()) { onDialogueStarted.run(); return; }
        }
        if (zoneManager.getCurrentZone() == ExplorationZone.FRAGMENT_VAULT
                && chapterProgress.hasCrossedFinalWhiteExit() && !chapterProgress.isChapterCompleted()) {
            resumeSanctuaryEnding();
            if (dialogueController.isOpen()) { onDialogueStarted.run(); return; }
            if (chapterProgress.isChapterCompleted()) {
                endingJustCompleted = false;
                onChapterCompleted.run();
                return;
            }
            // Sem o conteúdo obrigatório, mantém exploração disponível e a etapa pendente.
        }
        if (startSanctuaryIntro()) return;
        gameLoop.start();
    }

    public void stop() {

        gameLoop.stop();

        resetKeys();
    }

    public void closeDialogue() {

        pendingEnemyIntro = null;
        pendingGuardian = null;
        guardianIntroFinished = false;
        dialogueController
                .closeDialogue();

        updateInteractionPrompt();
    }

    public void closeQuiz() {

        quizController
                .closeQuiz();
        chargeBalanceController.close();

        updateInteractionPrompt();
    }

    public void removeDefeatedEnemy(
            Enemy enemy) {

        if (enemy == null) {
            return;
        }

        // GameController salva o resultado após cada vitória.
        chapterProgress.markEnemyDefeated(enemy.getEnemyId());
        mapEnemySpawner.removeEnemy(enemy);
    }

    static Rectangle2D ruinsMonolithBounds() {
        var relic = EquipotentialRuinsLayout.MONOLITH;
        return new Rectangle2D(relic.x(), relic.y(), relic.w(), relic.h());
    }

    /** Posição livre ao redor da estrutura, calculada a partir da geometria vigente. */
    static Rectangle2D ruinsCheckpointSpawn(CollisionManager collisions) {
        Rectangle2D body = ruinsMonolithBounds();
        double middleX = body.getMinX() + body.getWidth() / 2 - TILE_SIZE / 2.0;
        double middleY = body.getMinY() + body.getHeight() / 2 - TILE_SIZE / 2.0;
        for (int gap = 5; gap <= 80; gap += 5) {
            double[][] candidates = {{middleX, body.getMaxY() + gap},
                    {body.getMaxX() + gap, middleY}, {body.getMinX() - TILE_SIZE - gap, middleY},
                    {middleX, body.getMinY() - TILE_SIZE - gap}};
            for (double[] point : candidates) {
                double x = point[0], y = point[1];
                if (x < 0 || y < 0 || x + TILE_SIZE > EquipotentialRuinsLayout.SIZE || y + TILE_SIZE > EquipotentialRuinsLayout.SIZE) continue;
                if (!collisions.collides(x, y, TILE_SIZE, TILE_SIZE)) return new Rectangle2D(x,y,TILE_SIZE,TILE_SIZE);
            }
        }
        return null; // loadZone já posicionou o herói na entrada válida.
    }

    /** Reaparece ao lado do monólito ativado, não no início da zona. */
    private void positionHeroAtCheckpoint() {
        if (chapterProgress.getCheckpoint() == ExplorationZone.EQUIPOTENTIAL_RUINS
                && chapterProgress.isRuinsMonolithActivated()) {
            Rectangle2D spawn = ruinsCheckpointSpawn(collisionManager);
            if (spawn != null) hero.setPosition(spawn.getMinX(), spawn.getMinY());
            heroView.setPosition(hero.getX(), hero.getY());
            updateCamera();
            return;
        }
        if (chapterProgress.getCheckpoint() == ExplorationZone.FIELD_PLATEAU
                && chapterProgress.getFieldSectorsCompleted() > 0) {
            var last = PlanaltoSectors.ALL.get(chapterProgress.getFieldSectorsCompleted() - 1);
            hero.setPosition(last.safeCenter().x() - TILE_SIZE / 2, last.safeCenter().y() - TILE_SIZE / 2);
            heroView.setPosition(hero.getX(), hero.getY());
            updateCamera();
            return;
        }
        if (chapterProgress.getCheckpoint() == ExplorationZone.INSULATOR_TRAIL
                && chapterProgress.isMonolithActivated()) {
            hero.setPosition(
                    InsulatorTrailLayout.MONOLITH_CHECKPOINT_X,
                    InsulatorTrailLayout.MONOLITH_CHECKPOINT_Y
            );
            heroView.setPosition(hero.getX(), hero.getY());
            updateCarriedCeramicView();
            updateCamera();
        } else if (chapterProgress.getCheckpoint() == ExplorationZone.COULOMB_VALLEY
                && chapterProgress.getCorridor().stabilized()) {
            // Saves antigos podem ter checkpoint no Vale antes da estabilização.
            // Nesse caso, mantém o spawn de entrada, do lado acessível dos trilhos.
            hero.setPosition(
                    CoulombValleyLayout.MONOLITH_CHECKPOINT_X,
                    CoulombValleyLayout.MONOLITH_CHECKPOINT_Y
            );
            heroView.setPosition(hero.getX(), hero.getY());
            updateCarriedCeramicView();
            updateCamera();
        }
    }

    public void respawnAtCheckpoint() {

        chapterProgress.resetDefeatedEnemiesAfterDeath();
        hero.restoreHealth();
        hero.setChargeType(ChargeType.NEUTRAL);

        loadAccessibleCheckpoint();

        hud.updateHealth(
                hero.getHealth(),
                hero.getMaxHealth()
        );
    }

    /**
     * Utilizado apos carregar um save.
     */
    public void restoreAtCheckpoint() {

        // Recupera recompensas comprovadamente conquistadas por saves anteriores.
        Merchant.restoreEarnedRewards(hero, chapterProgress);
        loadAccessibleCheckpoint();

        hud.updateHealth(
                hero.getHealth(),
                hero.getMaxHealth()
        );
    }

    /** Reproduz a chegada pela Encruzilhada, antes da primeira conversa com Vetor. */
    public void prepareCoulombPreview() {
        chapterProgress.markNeutralBorderIntroSeen();
        chapterProgress.markNeutralIonMet();
        chapterProgress.markInsulatorTrailIntroSeen();
        chapterProgress.learn(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        chapterProgress.learn(KnowledgeTopic.KNOW_ELECTRIZATION);
        chapterProgress.learn(KnowledgeTopic.KNOW_FACTION_CONFLICT);
        chapterProgress.learn(KnowledgeTopic.KNOW_CHARGE_CONSERVATION);
        chapterProgress.markCrossroadsEliaConsulted();
        chapterProgress.completeQuiz(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        chapterProgress.completeRewardDialogue(KnowledgeTopic.KNOW_CHARGE_SIGNS);
        Merchant.restoreEarnedRewards(hero, chapterProgress);
        chapterProgress.reachCheckpoint(ExplorationZone.FACTION_CROSSROADS);
        loadZone(ExplorationZone.COULOMB_VALLEY);
    }

    /** Prepara uma partida isolada imediatamente antes da batalha final. */
    public void prepareBossPreview() {
        prepareBossPreviewProgress(chapterProgress, hero);
        loadZone(ExplorationZone.FRAGMENT_CHAMBER);
        hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
    }

    /** Prévia isolada do último nível: Guardião vencido, Fragmento ainda não recolhido. */
    public void prepareFinalLevelPreview() {
        prepareFinalLevelPreviewProgress(chapterProgress, hero);
        loadZone(ExplorationZone.FRAGMENT_VAULT);
        hud.updateHealth(hero.getHealth(), hero.getMaxHealth());
    }

    static void prepareFinalLevelPreviewProgress(ChapterProgress progress, Hero hero) {
        prepareBossPreviewProgress(progress, hero);
        progress.markBossDefeated();
        progress.markGuardianAftermathSeen();
        progress.markEnemyDefeated(701);
        progress.reachCheckpoint(ExplorationZone.FRAGMENT_VAULT);
    }

    static void prepareBossPreviewProgress(ChapterProgress progress, Hero hero) {
        progress.restoreFromSave(ExplorationZone.FRAGMENT_CHAMBER,
                java.util.EnumSet.allOf(KnowledgeTopic.class),
                java.util.EnumSet.of(KnowledgeTopic.KNOW_CHARGE_SIGNS,
                        KnowledgeTopic.KNOW_FIELD, KnowledgeTopic.KNOW_POTENTIAL),
                false, false, true, true, true,
                ChapterProgress.CERAMIC_BRIDGE_PLATES, false, true, java.util.Set.of());
        progress.markCrossroadsEliaConsulted();
        progress.restoreCorridor(new CoulombCorridorPuzzle(true, 2, 3));
        for (var sector : PlanaltoSectors.ALL) progress.completeFieldSector(sector.id());
        progress.restoreRuins(2, true);
        progress.completeRuinsDiscovery();
        progress.completeCoulombDiscovery();
        progress.completeFieldDiscovery();
        for (KnowledgeTopic topic : progress.getCompletedQuizzes()) progress.completeRewardDialogue(topic);
        progress.reachCheckpoint(ExplorationZone.FRAGMENT_CHAMBER);
        Merchant.restoreEarnedRewards(hero, progress);
        hero.restoreHealth();
    }

    private void loadAccessibleCheckpoint() {
        ExplorationZone requested = chapterProgress.getCheckpoint();
        ExplorationZone accessible = accessibleCheckpoint(chapterProgress, hero);
        if (accessible != requested) {
            chapterProgress.reachCheckpoint(accessible);
        }
        loadZone(accessible);
        // Ao retroceder para completar uma etapa antiga, reapareça na entrada.
        if (accessible == requested) {
            positionHeroAtCheckpoint();
        }
    }

    public Hero getHero() {

        return hero;
    }

    public ExplorationZone
            getCurrentZone() {

        return zoneManager
                .getCurrentZone();
    }
}
