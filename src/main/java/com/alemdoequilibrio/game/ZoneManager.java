package com.alemdoequilibrio.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.alemdoequilibrio.core.ResourceManager;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class ZoneManager {

    public static final double WORLD_WIDTH =
            3200;

    public static final double WORLD_HEIGHT =
            1800;

    public static final double NEUTRAL_BORDER_WIDTH =
            1600;

    public static final double NEUTRAL_BORDER_HEIGHT =
            960;

    private static final double TILE_SIZE =
            40;

    static final double NEUTRAL_HOUSE_X =
            450;

    static final double NEUTRAL_HOUSE_Y =
            420;

    static final double NEUTRAL_HOUSE_WIDTH =
            280;

    static final double NEUTRAL_HOUSE_HEIGHT =
            280;

    private static final String NEUTRAL_HOUSE_IMAGE =
            "/images/house.png";

    static final double NEUTRAL_TREE_X =
            1250;

    static final double NEUTRAL_TREE_Y =
            150;

    static final double NEUTRAL_TREE_WIDTH =
            240;

    static final double NEUTRAL_TREE_HEIGHT =
            240;

    private static final String NEUTRAL_TREE_IMAGE =
            "/images/tree.png";

    private static final String NEUTRAL_BUSH_IMAGE =
            "/images/arbusto.png";

    static final double NEUTRAL_BUSH_WIDTH =
            80;

    static final double NEUTRAL_BUSH_HEIGHT =
            120;

    static final double NEUTRAL_BUSH_1_X =
            210;

    static final double NEUTRAL_BUSH_1_Y =
            170;

    static final double NEUTRAL_BUSH_2_X =
            900;

    static final double NEUTRAL_BUSH_2_Y =
            350;

    private final Pane worldLayer;

    private final ResourceManager
            resourceManager;

    private final QuestionBank questionBank;

    private final ChapterProgress chapterProgress;

    private Group positivePylon;
    private Group negativePylon;
    private static final double COULOMB_NOTCH = 2 * CoulombValleyLayout.TILE_SIZE;

    private Group ceramicPileVisual;

    private Group ceramicBridgeVisual;

    private final List<Interactable>
            interactables;

    private ExplorationZone currentZone;

    private double currentWorldWidth;

    private double currentWorldHeight;

    private Rectangle exitArea;

    private Rectangle returnArea;

    private Rectangle checkpointArea;

    public ZoneManager(
            Pane worldLayer,
            ResourceManager resourceManager,
            QuestionBank questionBank) {
        this(worldLayer, resourceManager, questionBank, new ChapterProgress());
    }

    public ZoneManager(
            Pane worldLayer,
            ResourceManager resourceManager,
            QuestionBank questionBank,
            ChapterProgress chapterProgress) {

        this.chapterProgress = Objects.requireNonNull(chapterProgress);

        this.worldLayer =
                Objects.requireNonNull(
                        worldLayer
                );

        this.resourceManager =
                Objects.requireNonNull(
                        resourceManager
                );

        this.questionBank = Objects.requireNonNull(questionBank);

        this.interactables =
                new ArrayList<>();

        currentWorldWidth =
                WORLD_WIDTH;

        currentWorldHeight =
                WORLD_HEIGHT;
    }

    public void loadZone(
            ExplorationZone zone) {

        if (zone == null) {

            throw new IllegalArgumentException(
                    "A região não pode ser nula."
            );
        }

        currentZone = zone;

        interactables.clear();

        exitArea = null;
        returnArea = null;
        checkpointArea = null;

        ceramicPileVisual = null;
        ceramicBridgeVisual = null;
        worldLayer
                .getChildren()
                .clear();

        currentWorldWidth =
                zone == ExplorationZone.NEUTRAL_BORDER
                        ? NEUTRAL_BORDER_WIDTH
                        : WORLD_WIDTH;

        currentWorldHeight =
                zone == ExplorationZone.NEUTRAL_BORDER
                        ? NEUTRAL_BORDER_HEIGHT
                        : WORLD_HEIGHT;

        worldLayer.setPrefSize(
                currentWorldWidth,
                currentWorldHeight
        );

        TileMapRenderer.renderZone(
                worldLayer,
                zone,
                resourceManager,
                currentWorldWidth,
                currentWorldHeight,
                TILE_SIZE
        );

        switch (zone) {

            case NEUTRAL_BORDER ->
                buildNeutralBorder();

            case INSULATOR_TRAIL ->
                buildInsulatorTrail();

            case FACTION_CROSSROADS ->
                buildFactionCrossroads();

            case COULOMB_VALLEY ->
                buildCoulombValley();

            case FIELD_PLATEAU ->
                buildFieldPlateau();

            case EQUIPOTENTIAL_RUINS ->
                buildEquipotentialRuins();

            case FRAGMENT_CHAMBER ->
                buildFragmentChamber();
        }

    }

    private void buildNeutralBorder() {

        addZoneTitle(
                "FRONTEIRA NEUTRA"
        );

        addNeutralHouse();

        addNeutralTree();

        addNeutralBush(
                NEUTRAL_BUSH_1_X,
                NEUTRAL_BUSH_1_Y
        );

        addNeutralBush(
                NEUTRAL_BUSH_2_X,
                NEUTRAL_BUSH_2_Y
        );

        NPC nilo =
                new NPC(
                        "Nilo",
                        400,
                        824,
                        40,
                        50,
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS,
                        "NILO_CHARGE_SIGNS"
                );

        addNpc(
                nilo,
                Color.GOLD
        );

        NPC ion =
                new NPC(
                        "Íon",
                        1024,
                        720,
                        40,
                        50,
                        "ION_FIRST_MEETING"
                );

        addNpc(
                ion,
                Color.GOLDENROD
        );

        /*addDecoration(
                "Entrada da Fronteira",
                350,
                1650
        );*/

        /*
         * Gatilho invisível de transição.
         * Cobre toda a abertura de quatro tiles na borda leste.
         */
        createExitArea(
                "Trilha dos Isolantes",
                1595,
                600,
                5,
                160
        );
    }

    private void buildInsulatorTrail() {
        addZoneTitle("TRILHA DOS ISOLANTES");

        // Elementos da etapa visual: paredes e cerâmica estão no tilemap.
        addInsulatorHouse();
        addCeramicPile();
        addMetalBridge();
        addInsulatorMonolith();
        refreshCeramicConstruction();

        NPC elia = new NPC(
                "Élia",
                500,
                1580,
                40,
                50,
                KnowledgeTopic.KNOW_ELECTRIZATION,
                "ELIA_ELECTRIZATION"
        );
        addNpc(elia, Color.LIGHTBLUE);

        // Passagem oeste sem colisão: permite retornar à Fronteira Neutra.
        createReturnArea(
                0,
                InsulatorTrailLayout.WEST_GATE_FIRST_ROW
                        * InsulatorTrailLayout.TILE_SIZE,
                5,
                (InsulatorTrailLayout.WEST_GATE_LAST_ROW
                        - InsulatorTrailLayout.WEST_GATE_FIRST_ROW + 1)
                        * InsulatorTrailLayout.TILE_SIZE
        );

        // Saída na abertura superior direita, alinhada à cerâmica.
        // Mantém o gatilho estreito, como na Fronteira Neutra.
        createExitArea(
                "Encruzilhada das Facções",
                WORLD_WIDTH - 5,
                InsulatorTrailLayout.EAST_GATE_FIRST_ROW
                        * InsulatorTrailLayout.TILE_SIZE,
                5,
                (InsulatorTrailLayout.EAST_GATE_LAST_ROW
                        - InsulatorTrailLayout.EAST_GATE_FIRST_ROW + 1)
                        * InsulatorTrailLayout.TILE_SIZE
        );
    }

    /** Depósito de madeira e cerâmica, com imagem pixel art própria. */
    private void addInsulatorHouse() {
        double x = InsulatorTrailLayout.HOUSE_X;
        double y = InsulatorTrailLayout.HOUSE_Y;

        Image image = resourceManager.getImage(
                "/images/deposito_isolantes.png"
        );
        ImageView house = new ImageView(image);
        house.setFitWidth(InsulatorTrailLayout.HOUSE_WIDTH);
        house.setFitHeight(InsulatorTrailLayout.HOUSE_HEIGHT);
        house.setPreserveRatio(false);
        house.setSmooth(false);
        house.relocate(x, y);

        worldLayer.getChildren().add(house);

        interactables.add(
                new SceneryInteractable(
                        "o depósito",
                        "INSULATOR_DEPOT_INTERACTION",
                        x,
                        y,
                        InsulatorTrailLayout.HOUSE_WIDTH,
                        InsulatorTrailLayout.HOUSE_HEIGHT
                )
        );
    }

    /** Pilha coletável: as placas somem de cima para baixo a cada viagem. */
    private void addCeramicPile() {
        ceramicPileVisual = new Group();
        worldLayer.getChildren().add(ceramicPileVisual);

        double x = InsulatorTrailLayout.CERAMIC_PILE_X;
        double y = InsulatorTrailLayout.CERAMIC_PILE_Y;

        // A distância é calculada nas placas remanescentes (não neste marcador).
        interactables.add(new SceneryInteractable(
                "uma placa de cerâmica",
                InsulatorTrailLayout.CERAMIC_PILE_INTERACTION,
                x, y,
                InsulatorTrailLayout.CERAMIC_PILE_WIDTH,
                InsulatorTrailLayout.CERAMIC_PILE_HEIGHT
        ));
    }

    /** Instalação interativa no próximo trecho de metal, sem legenda fixa. */
    private void addMetalBridge() {
        ceramicBridgeVisual = new Group();
        worldLayer.getChildren().add(ceramicBridgeVisual);

        // Este marcador não determina a proximidade: o controlador mede
        // a distância até os blocos metálicos da próxima etapa.
        interactables.add(new SceneryInteractable(
                "a passarela",
                InsulatorTrailLayout.CERAMIC_BRIDGE_INTERACTION,
                760, 1320, 40, 40
        ));
    }

    /**
     * Redesenha a pilha restante e todas as faixas instaladas,
     * sem recarregar a zona, NPCs ou inimigos.
     */
    public void refreshCeramicConstruction() {
        if (currentZone != ExplorationZone.INSULATOR_TRAIL
                || ceramicPileVisual == null || ceramicBridgeVisual == null) {
            return;
        }

        Image ceramic = resourceManager.getImage(
                "/images/tile_insulator_ceramic.png"
        );
        ceramicPileVisual.getChildren().clear();
        ceramicBridgeVisual.getChildren().clear();

        List<javafx.geometry.Rectangle2D> plates =
                InsulatorTrailLayout.getCeramicPilePlates();
        int remaining = Math.min(plates.size(),
                chapterProgress.getRemainingCeramicPlates());

        for (int i = 0; i < remaining; i++) {
            javafx.geometry.Rectangle2D bounds = plates.get(i);
            ImageView tile = new ImageView(ceramic);
            tile.setX(bounds.getMinX());
            tile.setY(bounds.getMinY());
            tile.setFitWidth(bounds.getWidth());
            tile.setFitHeight(bounds.getHeight());
            tile.setSmooth(false);
            ceramicPileVisual.getChildren().add(tile);
        }

        int placed = chapterProgress.getBridgePlatesPlaced();
        int cols = (int) (WORLD_WIDTH / InsulatorTrailLayout.TILE_SIZE);
        int rows = (int) (WORLD_HEIGHT / InsulatorTrailLayout.TILE_SIZE);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int section = InsulatorTrailLayout.getBridgeSectionForTile(col, row);
                if (section < 0 || section >= placed) {
                    continue;
                }
                ImageView tile = new ImageView(ceramic);
                tile.setX(col * InsulatorTrailLayout.TILE_SIZE);
                tile.setY(row * InsulatorTrailLayout.TILE_SIZE);
                tile.setFitWidth(InsulatorTrailLayout.TILE_SIZE);
                tile.setFitHeight(InsulatorTrailLayout.TILE_SIZE);
                tile.setSmooth(false);
                ceramicBridgeVisual.getChildren().add(tile);
            }
        }


    }

    /** Monólito isolante: primeira ativação cura e registra um checkpoint. */
    private void addInsulatorMonolith() {
        double x = InsulatorTrailLayout.MONOLITH_X;
        double y = InsulatorTrailLayout.MONOLITH_Y;

        Image image = resourceManager.getImage(
                "/images/monolito_isolante.png"
        );
        ImageView monolith = new ImageView(image);
        monolith.setFitWidth(InsulatorTrailLayout.MONOLITH_WIDTH);
        monolith.setFitHeight(InsulatorTrailLayout.MONOLITH_HEIGHT);
        monolith.setPreserveRatio(true);
        monolith.setSmooth(false);
        monolith.relocate(x, y);

        worldLayer.getChildren().add(monolith);

        interactables.add(
                new SceneryInteractable(
                        "o monólito",
                        "INSULATOR_MONOLITH_INTERACTION",
                        x,
                        y,
                        InsulatorTrailLayout.MONOLITH_WIDTH,
                        InsulatorTrailLayout.MONOLITH_HEIGHT
                )
        );
    }

    /** Associa a conversa de Mara ao conhecimento desta região. */
    static NPC createFactionCrossroadsMara() {
        return new NPC(
                "Mara",
                FactionCrossroadsLayout.MARA_X,
                FactionCrossroadsLayout.NPC_Y,
                40,
                50,
                KnowledgeTopic.KNOW_FACTION_CONFLICT,
                "MARA_CROSSROADS"
        );
    }

    private void buildFactionCrossroads() {

        addZoneTitle(
                "ENCRUZILHADA DAS FACÇÕES"
        );

        NPC mara = createFactionCrossroadsMara();

        NPC elia =
                new NPC(
                        "Élia",
                        FactionCrossroadsLayout.ELIA_X,
                        FactionCrossroadsLayout.NPC_Y,
                        40,
                        50,
                        "ELIA_CROSSROADS"
                );

        addNpc(
                mara,
                Color.LIGHTCORAL
        );

        addFactionVillages();
        addChargeBalanceMachine();
        addFactionSoldiers();

        addNpc(
                elia,
                Color.LIGHTBLUE
        );

        Merchant ion =
                new Merchant(
                        "Íon",
                        FactionCrossroadsLayout.ION_X,
                        FactionCrossroadsLayout.ION_Y,
                        40,
                        50,
                        "ION_QUIZ_I",
                        questionBank,
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS,
                        AbilityRegistry
                                .REPULSION_PULSE_ID,
                        "ION_SUCCESS_I",
                        "ION_FAILURE_I",
                        KnowledgeTopic
                                .KNOW_CHARGE_SIGNS,
                        KnowledgeTopic
                                .KNOW_ELECTRIZATION
                );

        addNpc(
                ion,
                Color.GOLDENROD
        );

        createReturnArea(
                0,
                FactionCrossroadsLayout.GATE_Y,
                15,
                FactionCrossroadsLayout.GATE_HEIGHT
        );

        createExitArea(
                "Vale de Coulomb",
                WORLD_WIDTH - 15,
                FactionCrossroadsLayout.GATE_Y,
                15,
                FactionCrossroadsLayout.GATE_HEIGHT
        );
    }

    /** Casas e quartéis sólidos, com diálogos de inspeção. */
    static List<SceneryInteractable> createFactionBuildings() {
        List<SceneryInteractable> buildings = new ArrayList<>();
        for (boolean proton : new boolean[]{true, false}) {
            String faction = proton ? "Prótons" : "Elétrons";
            String prefix = proton ? "PROTON" : "ELECTRON";
            for (int i = 0; i < FactionCrossroadsLayout.HOUSE_COUNT; i++) {
                double x = FactionCrossroadsLayout.houseX(i);
                double y = FactionCrossroadsLayout.houseY(i);
                if (!proton) {
                    x = WORLD_WIDTH - x - FactionCrossroadsLayout.HOUSE_SIZE;
                }
                buildings.add(new SceneryInteractable("a casa dos " + faction,
                        prefix + "_HOUSE", x, y,
                        FactionCrossroadsLayout.HOUSE_SIZE,
                        FactionCrossroadsLayout.HOUSE_SIZE));
            }
            double x = FactionCrossroadsLayout.BARRACKS_X;
            if (!proton) {
                x = WORLD_WIDTH - x - FactionCrossroadsLayout.BARRACKS_WIDTH;
            }
            buildings.add(new SceneryInteractable("o quartel dos " + faction,
                    prefix + "_BARRACKS", x, FactionCrossroadsLayout.BARRACKS_Y,
                    FactionCrossroadsLayout.BARRACKS_WIDTH,
                    FactionCrossroadsLayout.BARRACKS_HEIGHT));
        }
        return List.copyOf(buildings);
    }

    private void addFactionVillages() {
        for (SceneryInteractable building : createFactionBuildings()) {
            String path = switch (building.getDialogueId()) {
                case "PROTON_HOUSE" -> "/images/proton_house.png";
                case "ELECTRON_HOUSE" -> "/images/electron_house.png";
                case "PROTON_BARRACKS" -> "/images/proton_barracks.png";
                case "ELECTRON_BARRACKS" -> "/images/electron_barracks.png";
                default -> throw new IllegalArgumentException("Construção desconhecida.");
            };
            ImageView image = new ImageView(resourceManager.getImage(path));
            image.setFitWidth(building.getWidth());
            image.setFitHeight(building.getHeight());
            image.setPreserveRatio(true);
            image.setSmooth(false);
            // Centraliza a imagem no retângulo sólido, sem deformar a arte.
            double scale = Math.min(building.getWidth() / image.getImage().getWidth(),
                    building.getHeight() / image.getImage().getHeight());
            double renderedWidth = image.getImage().getWidth() * scale;
            double renderedHeight = image.getImage().getHeight() * scale;
            image.setX(building.getX() + (building.getWidth() - renderedWidth) / 2);
            image.setY(building.getY() + building.getHeight() - renderedHeight);
            image.setMouseTransparent(true);
            worldLayer.getChildren().add(image);
            // CollisionManager registra automaticamente a área de cada interagível.
            interactables.add(building);
        }
    }

    /** Guardas estáticos, sólidos e interagíveis, sem iniciar combate. */
    private void addFactionSoldiers() {
        Image protonSprite = resourceManager.getImage("/images/npc_proton_warrior.png");
        Image electronSprite = resourceManager.getImage("/images/npc_electron_warrior.png");
        for (int i = 0; i < FactionCrossroadsLayout.SOLDIER_COUNT; i++) {
            double y = FactionCrossroadsLayout.soldierY(i);
            addFactionSoldier(protonSprite, true, y);
            addFactionSoldier(electronSprite, false, y);
        }
    }

    static NPC createFactionSoldier(boolean proton, double y, double width) {
        double x = proton ? FactionCrossroadsLayout.PROTON_SOLDIER_X
                : FactionCrossroadsLayout.ELECTRON_SOLDIER_X;
        double height = FactionCrossroadsLayout.SOLDIER_SIZE;
        return new NPC(proton ? "Soldado Próton" : "Soldado Elétron",
                x + (height - width) / 2.0, y, width, height,
                proton ? "PROTON_SOLDIER" : "ELECTRON_SOLDIER");
    }

    private void addFactionSoldier(Image sprite, boolean proton, double y) {
        double height = FactionCrossroadsLayout.SOLDIER_SIZE;
        double width = height * sprite.getWidth() / sprite.getHeight();
        NPC npc = createFactionSoldier(proton, y, width);
        ImageView soldier = new ImageView(sprite);
        soldier.setFitHeight(height);
        soldier.setPreserveRatio(true);
        soldier.setSmooth(false);
        soldier.setX(npc.getX());
        soldier.setY(npc.getY());
        soldier.setMouseTransparent(true);
        worldLayer.getChildren().add(soldier);
        // Sem nomes sobre as fileiras; a identificação aparece no diálogo.
        interactables.add(npc);
    }

    /** Uma única máquina interagível, na área dos Elétrons. */
    static SceneryInteractable createChargeBalanceMachine() {
        return new SceneryInteractable("máquina", ChargeBalancePuzzle.INTERACTION_ID,
                FactionCrossroadsLayout.MACHINE_X, FactionCrossroadsLayout.MACHINE_Y,
                FactionCrossroadsLayout.MACHINE_WIDTH, FactionCrossroadsLayout.MACHINE_HEIGHT);
    }

    private void addChargeBalanceMachine() {
        SceneryInteractable machine = createChargeBalanceMachine();
        ImageView image = new ImageView(resourceManager.getImage("/images/maquina_encruzilhada.png"));
        image.setFitWidth(machine.getWidth());
        image.setFitHeight(machine.getHeight());
        image.setPreserveRatio(true);
        image.setSmooth(true);
        image.setX(machine.getX());
        image.setY(machine.getY());
        image.setMouseTransparent(true);
        worldLayer.getChildren().add(image);
        // CollisionManager registra a colisão automaticamente.
        interactables.add(machine);
    }

    /*
     * C1-044 - Vale de Coulomb.
     * Desfiladeiro monumental de testes da Lei de Coulomb.
     */
    private void buildCoulombValley() {

        addZoneTitle(
                "VALE DE COULOMB"
        );

        // 1. Acampamento de medição do sábio Vetor
        NPC vector =
                new NPC(
                        "Vetor",
                        CoulombValleyLayout.VETOR_X,
                        CoulombValleyLayout.VETOR_Y,
                        40,
                        50,
                        KnowledgeTopic
                                .KNOW_COULOMB,
                        "VECTOR_COULOMB"
                );

        addNpc(
                vector,
                Color.LIGHTGREEN
        );

        // 2. Balança de Torção de Coulomb (instrumento histórico)
        addCoulombTorsionBalance();

        // 3. Obeliscos de Carga Gêmeos (+ e -)
        addCoulombPylons();

        // 4. Estações de Calibração de Distância (d, 2d, 3d)
        addCoulombDistanceStations();

        // 5. Monólito Eletrostático de Coulomb (Checkpoint e restauração)
        addCoulombMonolith();

        // 6. Retorno oeste para a Encruzilhada das Facções
        createReturnArea(
                0,
                CoulombValleyLayout.WEST_GATE_FIRST_ROW
                        * CoulombValleyLayout.TILE_SIZE,
                15,
                (CoulombValleyLayout.WEST_GATE_LAST_ROW
                        - CoulombValleyLayout.WEST_GATE_FIRST_ROW + 1)
                        * CoulombValleyLayout.TILE_SIZE
        );

        // 7. Saída leste para o Planalto do Campo
        createExitArea(
                "Planalto do Campo",
                WORLD_WIDTH - 15,
                CoulombValleyLayout.EAST_GATE_FIRST_ROW
                        * CoulombValleyLayout.TILE_SIZE,
                15,
                (CoulombValleyLayout.EAST_GATE_LAST_ROW
                        - CoulombValleyLayout.EAST_GATE_FIRST_ROW + 1)
                        * CoulombValleyLayout.TILE_SIZE
        );
        refreshCoulombCorridor();
    }

    void refreshCoulombCorridor() {
        CoulombCorridorPuzzle corridor = chapterProgress.getCorridor();
        positivePylon.setTranslateX(-(corridor.positiveDistance() - 1) * COULOMB_NOTCH);
        negativePylon.setTranslateX((corridor.negativeDistance() - 1) * COULOMB_NOTCH);
        exitArea.setFill(corridor.stabilized() ? Color.TRANSPARENT : Color.web("#75cfff", 0.85));
    }

    /** A plataforma inteira é sólida e pode ser operada de qualquer borda. */
    private void addCoulombRail(double x, double y, double width, double height,
            int direction, String id, String name) {
        double anchor = x + width / 2 - direction * COULOMB_NOTCH;
        double centerY = y + height / 2;
        double end = anchor + direction * 3 * COULOMB_NOTCH;
        double left = Math.min(anchor, end) - width / 2;
        Rectangle platform = new Rectangle(left, y, Math.abs(end - anchor) + width, height);
        platform.setFill(Color.web("#514a40", 0.65));
        Line track = new Line(anchor, centerY, end, centerY);
        track.setStroke(Color.SILVER);
        track.setStrokeWidth(4);
        Circle fixedCharge = new Circle(anchor, centerY, 12, Color.INDIANRED);
        Label fixedLabel = new Label("+ fixo");
        fixedLabel.setTextFill(Color.WHITE);
        fixedLabel.relocate(anchor - 16, centerY + 14);
        worldLayer.getChildren().addAll(platform, track, fixedCharge, fixedLabel);
        for (int notch = 1; notch <= 3; notch++) {
            double at = anchor + direction * notch * COULOMB_NOTCH;
            worldLayer.getChildren().add(new Circle(at, centerY, 5, Color.SILVER));
        }
        interactables.add(new SceneryInteractable(name, id, left, y, platform.getWidth(), height));
    }

    private void addCoulombTorsionBalance() {
        double x = CoulombValleyLayout.TORSION_BALANCE_X;
        double y = CoulombValleyLayout.TORSION_BALANCE_Y;
        double w = CoulombValleyLayout.TORSION_BALANCE_WIDTH;
        double h = CoulombValleyLayout.TORSION_BALANCE_HEIGHT;

        Group balanceVisual = new Group();

        // Pedestal de pedra
        Rectangle base = new Rectangle(w, 25);
        base.setFill(Color.web("#5C4033"));
        base.setStroke(Color.web("#2A1A0E"));
        base.setStrokeWidth(2);
        base.relocate(0, h - 25);

        // Cúpula cilíndrica de vidro
        Rectangle glass = new Rectangle(w - 20, h - 30);
        glass.setFill(Color.web("#7FE8F0", 0.25));
        glass.setStroke(Color.web("#D9A441"));
        glass.setStrokeWidth(2);
        glass.setArcWidth(10);
        glass.setArcHeight(10);
        glass.relocate(10, 5);

        // Fio de torção e haste
        Line wire = new Line(w / 2.0, 5, w / 2.0, h - 35);
        wire.setStroke(Color.SILVER);
        wire.setStrokeWidth(1.5);

        Line rod = new Line(15, h - 35, w - 15, h - 35);
        rod.setStroke(Color.web("#D9A441"));
        rod.setStrokeWidth(2);

        // Esferas carregadas suspensas
        Circle spherePos = new Circle(15, h - 35, 6);
        spherePos.setFill(Color.web("#FF6B6B"));
        spherePos.setStroke(Color.web("#B22222"));

        Circle sphereNeg = new Circle(w - 15, h - 35, 6);
        sphereNeg.setFill(Color.web("#4D96FF"));
        sphereNeg.setStroke(Color.web("#1E3F66"));

        Label label = new Label("Balança de Torção");
        label.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 10px; -fx-text-fill: #E8D9B0; -fx-background-color: rgba(0,0,0,0.6); -fx-padding: 2px;");
        label.relocate(0, h + 2);

        balanceVisual.getChildren().addAll(base, glass, wire, rod, spherePos, sphereNeg, label);
        balanceVisual.relocate(x, y);

        worldLayer.getChildren().add(balanceVisual);

        interactables.add(
                new SceneryInteractable(
                        "a Balança de Torção de Coulomb",
                        CoulombValleyLayout.TORSION_BALANCE_INTERACTION,
                        x, y, w, h
                )
        );
    }

    private void addCoulombPylons() {
        double posX = CoulombValleyLayout.PYLON_POS_X;
        double posY = CoulombValleyLayout.PYLON_POS_Y;
        double w = CoulombValleyLayout.PYLON_POS_WIDTH;
        double h = CoulombValleyLayout.PYLON_POS_HEIGHT;

        addCoulombRail(posX, posY, w, h, -1, CoulombValleyLayout.PYLON_POS_INTERACTION, "trilho (+)");
        addCoulombRail(CoulombValleyLayout.PYLON_NEG_X, CoulombValleyLayout.PYLON_NEG_Y,
                w, h, 1, CoulombValleyLayout.PYLON_NEG_INTERACTION, "trilho (−)");

        Group pylonPosVisual = new Group();
        Rectangle colPos = new Rectangle(w - 20, h - 30);
        colPos.setFill(Color.web("#8B4513"));
        colPos.setStroke(Color.web("#D9A441"));
        colPos.setStrokeWidth(2);
        colPos.relocate(10, 30);

        Circle orbPos = new Circle(w / 2.0, 20, 18);
        orbPos.setFill(Color.web("#FF4D4D"));
        orbPos.setStroke(Color.web("#FFD700"));
        orbPos.setStrokeWidth(2);

        Label labelPos = new Label("[ + ]");
        labelPos.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        labelPos.relocate(w / 2.0 - 18, 10);

        Label titlePos = new Label("Pilar Positivo (+)");
        titlePos.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 10px; -fx-text-fill: #FF8888; -fx-background-color: rgba(0,0,0,0.6); -fx-padding: 2px;");
        titlePos.relocate(-6, h + 2);

        pylonPosVisual.getChildren().addAll(colPos, orbPos, labelPos, titlePos);
        pylonPosVisual.relocate(posX, posY);
        worldLayer.getChildren().add(pylonPosVisual);

        double negX = CoulombValleyLayout.PYLON_NEG_X;
        double negY = CoulombValleyLayout.PYLON_NEG_Y;

        Group pylonNegVisual = new Group();
        Rectangle colNeg = new Rectangle(w - 20, h - 30);
        colNeg.setFill(Color.web("#8B4513"));
        colNeg.setStroke(Color.web("#4D96FF"));
        colNeg.setStrokeWidth(2);
        colNeg.relocate(10, 30);

        Circle orbNeg = new Circle(w / 2.0, 20, 18);
        orbNeg.setFill(Color.web("#1E90FF"));
        orbNeg.setStroke(Color.web("#00FFFF"));
        orbNeg.setStrokeWidth(2);

        Label labelNeg = new Label("[ − ]");
        labelNeg.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        labelNeg.relocate(w / 2.0 - 18, 10);

        Label titleNeg = new Label("Pilar Negativo (−)");
        titleNeg.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 10px; -fx-text-fill: #7FE8F0; -fx-background-color: rgba(0,0,0,0.6); -fx-padding: 2px;");
        titleNeg.relocate(-6, h + 2);

        pylonNegVisual.getChildren().addAll(colNeg, orbNeg, labelNeg, titleNeg);
        pylonNegVisual.relocate(negX, negY);
        worldLayer.getChildren().add(pylonNegVisual);

        positivePylon = pylonPosVisual;
        negativePylon = pylonNegVisual;
    }

    private void addCoulombDistanceStations() {
        addDistanceStation(
                CoulombValleyLayout.MARKER_D_X,
                CoulombValleyLayout.MARKER_D_Y,
                "Marco d (F = F₀)",
                "Intensidade: 100%",
                CoulombValleyLayout.MARKER_D_INTERACTION,
                Color.web("#FF4D4D")
        );

        addDistanceStation(
                CoulombValleyLayout.MARKER_2D_X,
                CoulombValleyLayout.MARKER_2D_Y,
                "Marco 2d (F = F₀/4)",
                "Intensidade: 25%",
                CoulombValleyLayout.MARKER_2D_INTERACTION,
                Color.web("#FFD700")
        );

        addDistanceStation(
                CoulombValleyLayout.MARKER_3D_X,
                CoulombValleyLayout.MARKER_3D_Y,
                "Marco 3d (F = F₀/9)",
                "Intensidade: ~11%",
                CoulombValleyLayout.MARKER_3D_INTERACTION,
                Color.web("#4D96FF")
        );
    }

    private void addDistanceStation(
            double x,
            double y,
            String title,
            String sub,
            String interactionId,
            Color glowColor) {

        double w = CoulombValleyLayout.MARKER_WIDTH;
        double h = CoulombValleyLayout.MARKER_HEIGHT;

        Group station = new Group();

        Rectangle pillar = new Rectangle(w - 20, h - 25);
        pillar.setFill(Color.web("#5C4033"));
        pillar.setStroke(glowColor);
        pillar.setStrokeWidth(2);
        pillar.relocate(10, 15);

        Circle crystal = new Circle(w / 2.0, 15, 12);
        crystal.setFill(glowColor);
        crystal.setStroke(Color.WHITE);
        crystal.setStrokeWidth(1.5);

        Label label = new Label(title + "\n" + sub);
        label.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 10px; -fx-text-fill: #E8D9B0; -fx-background-color: rgba(0,0,0,0.7); -fx-padding: 3px; -fx-alignment: center;");
        label.relocate(-20, h + 2);

        station.getChildren().addAll(pillar, crystal, label);
        station.relocate(x, y);
        worldLayer.getChildren().add(station);

        interactables.add(
                new SceneryInteractable(
                        title,
                        interactionId,
                        x, y, w, h
                )
        );
    }

    private void addCoulombMonolith() {
        double x = CoulombValleyLayout.MONOLITH_X;
        double y = CoulombValleyLayout.MONOLITH_Y;
        double w = CoulombValleyLayout.MONOLITH_WIDTH;
        double h = CoulombValleyLayout.MONOLITH_HEIGHT;

        Circle aura = new Circle(x + w / 2.0, y + h - 20, 60);
        aura.setFill(Color.web("#D9A441", 0.25));
        aura.setStroke(Color.web("#F8D878", 0.7));
        aura.setStrokeWidth(2);
        worldLayer.getChildren().add(aura);

        Image image = resourceManager.getImage("/images/monolito_isolante.png");
        ImageView monolith = new ImageView(image);
        monolith.setFitWidth(w);
        monolith.setFitHeight(h);
        monolith.setPreserveRatio(true);
        monolith.setSmooth(false);
        monolith.relocate(x, y);
        worldLayer.getChildren().add(monolith);

        Label label = new Label("Monólito de Coulomb");
        label.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #FFD700; -fx-background-color: rgba(0,0,0,0.7); -fx-padding: 3px;");
        label.relocate(x + 5, y + h + 2);
        worldLayer.getChildren().add(label);

        interactables.add(
                new SceneryInteractable(
                        "o Monólito de Coulomb",
                        CoulombValleyLayout.MONOLITH_INTERACTION,
                        x, y, w, h
                )
        );
    }

    /*
     * C1-046 - Planalto do Campo.
     */
    private void buildFieldPlateau() {

        addZoneTitle(
                "PLANALTO DO CAMPO"
        );

        NPC vector =
                new NPC(
                        "Vetor",
                        600,
                        1650,
                        40,
                        50,
                        KnowledgeTopic
                                .KNOW_FIELD,
                        "VECTOR_FIELD"
                );

        addNpc(
                vector,
                Color.LIGHTGREEN
        );

        Merchant ion =
                new Merchant(
                        "Íon",
                        1250,
                        1650,
                        40,
                        50,
                        "ION_INTRO_II",
                        questionBank,
                        KnowledgeTopic
                                .KNOW_FIELD,
                        AbilityRegistry
                                .FIELD_IMPULSE_ID,
                        "",
                        "",
                        KnowledgeTopic
                                .KNOW_COULOMB,
                        KnowledgeTopic
                                .KNOW_FIELD
                );

        addNpc(
                ion,
                Color.GOLDENROD
        );

        /*
         * A direção é indicada pela própria
         * geometria das setas e pelo símbolo E,
         * não apenas por cor.
         */
        addFieldArrow(
                1200,
                1400,
                180,
                -100
        );

        addFieldArrow(
                1550,
                1200,
                220,
                0
        );

        addFieldArrow(
                1950,
                1000,
                160,
                130
        );

        addFieldArrow(
                2350,
                1350,
                -180,
                80
        );

        createReturnArea(
                0,
                1450,
                15,
                300
        );

        createExitArea(
                "Ruínas Equipotenciais",
                WORLD_WIDTH - 15,
                1450,
                15,
                300
        );
    }

    /*
     * C1-049 - Ruínas Equipotenciais.
     */
    private void buildEquipotentialRuins() {

        addZoneTitle(
                "RUÍNAS EQUIPOTENCIAIS"
        );

        NPC sera =
                new NPC(
                        "Sera",
                        650,
                        1650,
                        40,
                        50,
                        KnowledgeTopic
                                .KNOW_POTENTIAL,
                        "SERA_POTENTIAL"
                );

        addNpc(
                sera,
                Color.PLUM
        );

        Merchant ion =
                new Merchant(
                        "Íon",
                        1250,
                        1650,
                        40,
                        50,
                        "ION_INTRO_III",
                        questionBank,
                        KnowledgeTopic
                                .KNOW_POTENTIAL,
                        AbilityRegistry
                                .EQUIPOTENTIAL_SHIELD_ID,
                        "",
                        "",
                        KnowledgeTopic
                                .KNOW_POTENTIAL
                );

        addNpc(
                ion,
                Color.GOLDENROD
        );

        addEquipotentialRing(
                1700,
                1050,
                140
        );

        addEquipotentialRing(
                1700,
                1050,
                260
        );

        addEquipotentialRing(
                1700,
                1050,
                380
        );

        Label ringLabel =
                new Label(
                        "Linhas equipotenciais"
                );

        ringLabel.relocate(
                1550,
                600
        );

        worldLayer
                .getChildren()
                .add(ringLabel);

        createCheckpointArea(
                2450,
                1300,
                220,
                220
        );

        createReturnArea(
                0,
                1450,
                15,
                300
        );

        createExitArea(
                "Câmara do Fragmento",
                WORLD_WIDTH - 15,
                1450,
                15,
                300
        );
    }

    private void buildFragmentChamber() {

        addZoneTitle(
                "CÂMARA DO FRAGMENTO"
        );

        createReturnArea(
                0,
                1450,
                15,
                300
        );

        Label label =
                new Label(
                        "O Guardião da Ruptura aguarda no centro da câmara."
                );

        label.relocate(
                500,
                1500
        );

        worldLayer
                .getChildren()
                .add(label);
    }

    private void addZoneTitle(
            String text) {

        Label title =
                new Label(text);

        title.setStyle(
                "-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
        );

        title.relocate(
                80,
                currentZone == ExplorationZone.NEUTRAL_BORDER
                        ? 400
                        : 1200
        );

        worldLayer
                .getChildren()
                .add(title);
    }

    private void addNeutralHouse() {

        Image houseImage =
                resourceManager.getImage(
                        NEUTRAL_HOUSE_IMAGE
                );

        ImageView houseView =
                new ImageView(
                        houseImage
                );

        houseView.setFitWidth(
                NEUTRAL_HOUSE_WIDTH
        );

        houseView.setFitHeight(
                NEUTRAL_HOUSE_HEIGHT
        );

        houseView.setPreserveRatio(
                true
        );

        houseView.setSmooth(
                false
        );

        houseView.relocate(
                NEUTRAL_HOUSE_X,
                NEUTRAL_HOUSE_Y
        );

        worldLayer
                .getChildren()
                .add(
                        houseView
                );

        interactables.add(
                new SceneryInteractable(
                        "a casa",
                        "HOUSE_NEUTRAL_INTERACTION",
                        NEUTRAL_HOUSE_X,
                        NEUTRAL_HOUSE_Y,
                        NEUTRAL_HOUSE_WIDTH,
                        NEUTRAL_HOUSE_HEIGHT
                )
        );
    }

    private void addNeutralTree() {

        Image treeImage =
                resourceManager.getImage(
                        NEUTRAL_TREE_IMAGE
                );

        ImageView treeView =
                new ImageView(
                        treeImage
                );

        treeView.setFitWidth(
                NEUTRAL_TREE_WIDTH
        );

        treeView.setFitHeight(
                NEUTRAL_TREE_HEIGHT
        );

        treeView.setPreserveRatio(
                true
        );

        treeView.setSmooth(
                false
        );

        treeView.relocate(
                NEUTRAL_TREE_X,
                NEUTRAL_TREE_Y
        );

        worldLayer
                .getChildren()
                .add(
                        treeView
                );

        interactables.add(
                new SceneryInteractable(
                        "a árvore",
                        "TREE_NEUTRAL_INTERACTION",
                        NEUTRAL_TREE_X,
                        NEUTRAL_TREE_Y,
                        NEUTRAL_TREE_WIDTH,
                        NEUTRAL_TREE_HEIGHT
                )
        );
    }

    private void addNeutralBush(
            double x,
            double y) {

        Image bushImage =
                resourceManager.getImage(
                        NEUTRAL_BUSH_IMAGE
                );

        ImageView bushView =
                new ImageView(
                        bushImage
                );

        bushView.setFitWidth(
                NEUTRAL_BUSH_WIDTH
        );

        bushView.setFitHeight(
                NEUTRAL_BUSH_HEIGHT
        );

        bushView.setPreserveRatio(
                true
        );

        bushView.setSmooth(
                false
        );

        bushView.relocate(
                x,
                y
        );

        worldLayer
                .getChildren()
                .add(
                        bushView
                );
    }

    private void addNpc(
            NPC npc,
            Color color) {

        interactables.add(
                npc
        );

        Node visualNode;
        String spritePath = getNpcSpritePath(npc.getName());
        try {
            Image sprite = resourceManager.getImage(spritePath);
            ImageView imageView = new ImageView(sprite);
            imageView.setFitWidth(npc.getWidth());
            imageView.setFitHeight(npc.getHeight());
            imageView.setPreserveRatio(true);
            imageView.setSmooth(false);
            imageView.relocate(
                    npc.getX(),
                    npc.getY()
            );
            visualNode = imageView;
        } catch (Exception e) {
            Rectangle body =
                    new Rectangle(
                            npc.getWidth(),
                            npc.getHeight()
                    );
            body.setFill(color);
            body.relocate(
                    npc.getX(),
                    npc.getY()
            );
            visualNode = body;
        }

        if (shouldShowNpcName(
                npc.getName()
        )) {

            Label name =
                    new Label(
                            npc.getName()
                    );

            name.relocate(
                    npc.getX(),
                    npc.getY() - 25
            );

            worldLayer
                    .getChildren()
                    .addAll(
                            visualNode,
                            name
                    );

            return;
        }

        worldLayer
                .getChildren()
                .add(
                        visualNode
                );
    }

    private boolean shouldShowNpcName(
            String name) {

        if (name == null) {

            return true;
        }

        String normalized =
                name
                        .trim()
                        .toLowerCase();

        return !normalized.equals(
                "nilo"
        )
                && !normalized.equals(
                        "íon"
                )
                && !normalized.equals(
                        "ion"
                );
    }

    private String getNpcSpritePath(String name) {
        if (name == null) {
            return "/images/npc_scholar.png";
        }
        return switch (name.trim().toLowerCase()) {
            case "nilo" -> "/images/npc_nilo.png";
            case "élia", "elia" -> "/images/npc_elia.png";
            case "mara" -> "/images/npc_mara.png";
            case "vetor" -> "/images/npc_vetor.png";
            case "sera" -> "/images/npc_sera.png";
            case "íon", "ion" -> "/images/npc_merchant_ion.png";
            default -> "/images/npc_scholar.png";
        };
    }

    private void addDecoration(
            String text,
            double x,
            double y) {

        Rectangle body =
                new Rectangle(
                        70,
                        70
                );

        body.setFill(
                Color.LIGHTGRAY
        );

        body.setStroke(
                Color.DARKGRAY
        );

        body.relocate(
                x,
                y
        );

        Label label =
                new Label(text);

        label.relocate(
                x - 20,
                y - 25
        );

        worldLayer
                .getChildren()
                .addAll(
                        body,
                        label
                );
    }

    private void addDistanceMarker(
            String labelText,
            double x,
            double y) {

        Line marker =
                new Line(
                        x,
                        y - 120,
                        x,
                        y + 120
                );

        marker.setStrokeWidth(
                5
        );

        marker.setStroke(
                Color.DARKORANGE
        );

        Label label =
                new Label(
                        labelText
                );

        label.setStyle(
                "-fx-font-size: 24px;"
                + "-fx-font-weight: bold;"
        );

        label.relocate(
                x - 10,
                y - 160
        );

        worldLayer
                .getChildren()
                .addAll(
                        marker,
                        label
                );
    }

    private void addFieldArrow(
            double x,
            double y,
            double dx,
            double dy) {

        double endX =
                x + dx;

        double endY =
                y + dy;

        Line line =
                new Line(
                        x,
                        y,
                        endX,
                        endY
                );

        line.setStroke(
                Color.DARKBLUE
        );

        line.setStrokeWidth(
                6
        );

        double angle =
                Math.atan2(
                        dy,
                        dx
                );

        double length =
                20;

        double spread =
                Math.toRadians(
                        28
                );

        double x1 =
                endX
                - length
                * Math.cos(
                        angle - spread
                );

        double y1 =
                endY
                - length
                * Math.sin(
                        angle - spread
                );

        double x2 =
                endX
                - length
                * Math.cos(
                        angle + spread
                );

        double y2 =
                endY
                - length
                * Math.sin(
                        angle + spread
                );

        Polygon arrowHead =
                new Polygon(
                        endX,
                        endY,
                        x1,
                        y1,
                        x2,
                        y2
                );

        arrowHead.setFill(
                Color.DARKBLUE
        );

        Label label =
                new Label("E");

        label.setStyle(
                "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
        );

        label.relocate(
                x + dx / 2.0,
                y + dy / 2.0
        );

        worldLayer
                .getChildren()
                .addAll(
                        line,
                        arrowHead,
                        label
                );
    }

    private void addEquipotentialRing(
            double centerX,
            double centerY,
            double radius) {

        Circle ring =
                new Circle(
                        centerX,
                        centerY,
                        radius
                );

        ring.setFill(
                Color.TRANSPARENT
        );

        ring.setStroke(
                Color.DARKVIOLET
        );

        ring.setStrokeWidth(
                5
        );

        worldLayer
                .getChildren()
                .add(ring);
    }

    private void createCheckpointArea(
            double x,
            double y,
            double width,
            double height) {

        checkpointArea =
                new Rectangle(
                        x,
                        y,
                        width,
                        height
                );

        checkpointArea.setFill(
                Color.rgb(
                        70,
                        130,
                        220,
                        0.25
                )
        );

        checkpointArea.setStroke(
                Color.DODGERBLUE
        );

        Label label =
                new Label(
                        "CHECKPOINT"
                );

        label.relocate(
                x + 45,
                y - 30
        );

        worldLayer
                .getChildren()
                .addAll(
                        checkpointArea,
                        label
                );
    }

    private void createExitArea(
            String destination,
            double x,
            double y,
            double width,
            double height) {

        exitArea =
                new Rectangle(
                        x,
                        y,
                        width,
                        height
                );

        exitArea.setFill(
                Color.TRANSPARENT
        );

        Label exitLabel =
                new Label(
                        "→ " + destination
                );

        exitLabel.relocate(
                currentZone == ExplorationZone.INSULATOR_TRAIL
                        ? x - 270 : x - 40,
                y - 35
        );

        if (currentZone == ExplorationZone.NEUTRAL_BORDER
                || currentZone == ExplorationZone.INSULATOR_TRAIL) {

            worldLayer
                    .getChildren()
                    .add(
                            exitArea
                    );

            return;
        }

        worldLayer
                .getChildren()
                .addAll(
                        exitArea,
                        exitLabel
                );
    }

    /** Gatilho exclusivo da passagem oeste da Trilha dos Isolantes. */
    private void createReturnArea(
            double x, double y, double width, double height) {

        returnArea = new Rectangle(x, y, width, height);
        returnArea.setFill(Color.TRANSPARENT);

        worldLayer.getChildren().add(returnArea);
    }

    public boolean intersectsReturn(
            double x, double y, double width, double height) {
        return intersects(returnArea, x, y, width, height);
    }

    public boolean intersectsExit(
            double x,
            double y,
            double width,
            double height) {

        return intersects(
                exitArea,
                x,
                y,
                width,
                height
        );
    }

    public boolean intersectsCheckpoint(
            double x,
            double y,
            double width,
            double height) {

        return intersects(
                checkpointArea,
                x,
                y,
                width,
                height
        );
    }

    private boolean intersects(
            Rectangle area,
            double x,
            double y,
            double width,
            double height) {

        if (area == null) {
            return false;
        }

        double right =
                x + width;

        double bottom =
                y + height;

        double areaRight =
                area.getX()
                + area.getWidth();

        double areaBottom =
                area.getY()
                + area.getHeight();

        return right >= area.getX()
                && x <= areaRight
                && bottom >= area.getY()
                && y <= areaBottom;
    }

    public ExplorationZone getNextZone() {

        return currentZone.next();
    }

    public ExplorationZone getPreviousZone() {

        return currentZone.previous();
    }

    public ExplorationZone getCurrentZone() {

        return currentZone;
    }

    public double getCurrentWorldWidth() {

        return currentWorldWidth;
    }

    public double getCurrentWorldHeight() {

        return currentWorldHeight;
    }

    public List<Interactable>
            getInteractables() {

        return List.copyOf(
                interactables
        );
    }
}
