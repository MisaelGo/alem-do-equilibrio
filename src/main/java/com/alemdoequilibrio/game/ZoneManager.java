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

    private Group coulombPositive, coulombNegative, coulombArc;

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

        coulombPositive = null;
        coulombNegative = null;
        coulombArc = null;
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

        addCoulombEquipment();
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

        refreshCoulombCorridor();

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
        useCoulombSprite(balanceVisual, "coulomb_torsion_balance.png", w, h);
        balanceVisual.setLayoutX(x);
        balanceVisual.setLayoutY(y);

        worldLayer.getChildren().add(balanceVisual);

        interactables.add(
                new SceneryInteractable(
                        "a Balança de Torção de Coulomb",
                        CoulombValleyLayout.TORSION_BALANCE_INTERACTION,
                        x, y + h - 25, w, 25
                )
        );
    }

    /** Arte final de peça única, ancorada na mesma base da composição provisória. */
    private void useCoulombSprite(Group visual, String filename, double width, double height) {
        String path = "/images/" + filename;
        if (ZoneManager.class.getResource(path) != null) {
            ImageView sprite = new ImageView(resourceManager.getImage(path));
            sprite.setFitWidth(width);
            sprite.setFitHeight(height);
            sprite.setSmooth(false);
            visual.getChildren().setAll(sprite);
        }
    }

    private static Rectangle metal(double x, double y, double w, double h, String color) {
        Rectangle plate = new Rectangle(x, y, w, h);
        plate.setFill(Color.web(color));
        return plate;
    }

    /** Lajes na face dos penhascos; a borda interna coincide com o limite sólido. */
    private void addCoulombCliffFaces(Group floor) {
        int tile = CoulombValleyLayout.TILE_SIZE;
        int columns = (int) WORLD_WIDTH / tile;
        int rows = (int) WORLD_HEIGHT / tile;
        for (int col = 0; col < columns; col++) {
            for (int row = 1; row < rows - 1; row++) {
                if (!CoulombValleyLayout.isWallTile(col, row, columns, rows)) {
                    continue;
                }
                int x = col * tile, y = row * tile;
                if (!CoulombValleyLayout.isWallTile(col, row + 1, columns, rows)) {
                    int seam = 6 + (col * 13 % 23);
                    Polygon face = new Polygon(x, y+13, x+seam, y+13, x+seam+4, y+9,
                            x+tile, y+9, x+tile, y+tile, x, y+tile);
                    face.setFill(Color.web(col % 3 == 0 ? "#705240" : "#795841"));
                    floor.getChildren().addAll(face, metal(x, y+36, tile, 4, "#3d3331"),
                            metal(x+seam, y+16, 4, 12, "#594237"),
                            metal(x+3, y+29, seam, 3, "#9a7657"));
                } else if (!CoulombValleyLayout.isWallTile(col, row - 1, columns, rows)) {
                    floor.getChildren().addAll(metal(x, y, tile, 5, "#a28260"),
                            metal(x, y+5, tile, 8, "#725645"),
                            metal(x+4+(col%4)*4, y+8, 16, 3, "#523f37"));
                }
            }
        }
    }

    private void addCoulombEquipment() {
        int gateX = CoulombValleyLayout.BARRIER_X;
        int gateY = CoulombValleyLayout.BARRIER_Y;
        int gateEnd = gateY + CoulombValleyLayout.BARRIER_HEIGHT;
        int left = CoulombValleyLayout.RAIL_LEFT;
        int right = CoulombValleyLayout.RAIL_RIGHT;
        Group floor = new Group();
        addCoulombCliffFaces(floor);
        for (boolean positive : new boolean[]{true, false}) {
            double railY = positive
                    ? CoulombValleyLayout.PYLON_POS_Y + CoulombValleyLayout.PYLON_POS_HEIGHT - 8
                    : CoulombValleyLayout.PYLON_NEG_Y + CoulombValleyLayout.PYLON_NEG_HEIGHT - 8;
            String copper = positive ? "#e59658" : "#72cccc";
            double initial = positive ? CoulombValleyLayout.PYLON_POS_X : CoulombValleyLayout.PYLON_NEG_X;
            int direction = positive ? -1 : 1;
            double fixed = initial + 40 - direction * CoulombValleyLayout.NOTCH;
            int terminal = positive ? gateY - 8 : gateEnd + 8;
            floor.getChildren().addAll(
                    metal(right, railY - 3, gateX + 9 - right, 6, "#273136"),
                    metal(right, railY - 1, gateX + 9 - right, 2, copper),
                    metal(gateX + 5, Math.min(terminal, railY), 6,
                            Math.abs(terminal - railY), copper));
            for (int x = left; x <= right; x += 20) {
                floor.getChildren().add(metal(x, railY - 10, 8, 22, "#493e39"));
            }
            for (int offset : new int[]{-7, 6}) {
                floor.getChildren().addAll(metal(left, railY + offset, right - left, 5, "#29353b"),
                        metal(left, railY + offset, right - left, 2, "#a6a79a"));
            }
            for (int x : new int[]{left, right}) {
                floor.getChildren().addAll(metal(x - 5, railY - 14, 10, 29, "#39434a"),
                        metal(x - 3, railY - 10, 6, 6, copper));
            }
            floor.getChildren().addAll(metal(fixed-12, railY-26, 24, 24, "#e6a16d"),
                    metal(fixed-7, railY-16, 14, 4, "#35414b"),
                    metal(fixed-2, railY-21, 4, 14, "#35414b"));
            for (int i = 1; i <= 3; i++) {
                double slot = fixed + direction * i * CoulombValleyLayout.NOTCH;
                floor.getChildren().add(metal(slot-3, railY+11, 6, 8, copper));
                if (!positive) {
                    Label distance = new Label(i == 1 ? "d" : i + "d");
                    distance.setStyle("-fx-font-weight: bold; -fx-text-fill: #fff0ca; -fx-background-color: #35414b;");
                    distance.relocate(slot-7, railY+22);
                    floor.getChildren().add(distance);
                }
            }
            floor.getChildren().addAll(metal(gateX - 16, terminal - 9, 48, 18, "#29343e"),
                    metal(gateX - 9, terminal - 5, 34, 10, "#848e8d"),
                    metal(gateX + 2, terminal - 5, 12, 10, copper));
        }
        for (double stationX : new double[]{CoulombValleyLayout.MARKER_D_X,
                CoulombValleyLayout.MARKER_2D_X, CoulombValleyLayout.MARKER_3D_X}) {
            double center = stationX + CoulombValleyLayout.MARKER_WIDTH / 2;
            double rail = CoulombValleyLayout.PYLON_POS_Y + CoulombValleyLayout.PYLON_POS_HEIGHT - 8;
            for (double y = CoulombValleyLayout.MARKER_D_Y + CoulombValleyLayout.MARKER_HEIGHT;
                    y < rail - 12; y += 16) {
                floor.getChildren().add(metal(center - 1, y, 3, 7, "#b8a580"));
            }
        }
        // Bancada com osciloscópio e bobina no recuo do posto de medição.
        double x = CoulombValleyLayout.BENCH_X, y = CoulombValleyLayout.BENCH_Y;
        floor.getChildren().addAll(metal(x, y, 108, 22, "#43474a"),
                metal(x, y, 108, 4, "#ac9673"), metal(x+6, y+22, 8, 12, "#393238"),
                metal(x+94, y+22, 8, 12, "#393238"), metal(x+10, y-18, 32, 22, "#303941"),
                metal(x+14, y-14, 20, 12, "#72b5a2"), metal(x+72, y-24, 8, 24, "#454c53"));
        for (int i = 0; i < 4; i++) {
            floor.getChildren().add(metal(x+66, y-24+i*6, 20, 3, "#ce9664"));
        }
        worldLayer.getChildren().add(floor);

        coulombArc = new Group();
        int width = CoulombValleyLayout.BARRIER_WIDTH;
        for (int dy = 0; dy < CoulombValleyLayout.BARRIER_HEIGHT; dy += 8) {
            int bend = ((dy / 8) % 2) * (width - 8);
            coulombArc.getChildren().addAll(metal(gateX + bend, gateY + dy, 8, 8, "#73c8ef"),
                    metal(gateX + bend + 2, gateY + dy, 4, 8, "#e6ffff"),
                    metal(gateX + 4, gateY + dy + 6, width - 8, 2, "#b1eeff"));
        }
        coulombArc.setVisible(false);
        worldLayer.getChildren().add(coulombArc);
    }

    private void addCoulombPylons() {
        coulombPositive = addCoulombPylon(true, CoulombValleyLayout.PYLON_POS_X);
        coulombNegative = addCoulombPylon(false, CoulombValleyLayout.PYLON_NEG_X);
    }

    private Group addCoulombPylon(boolean positive, double x) {
        double y = positive ? CoulombValleyLayout.PYLON_POS_Y : CoulombValleyLayout.PYLON_NEG_Y;
        String accent = positive ? "#ff9b65" : "#76d9ee";
        Group trolley = new Group(
                metal(0, 100, 80, 16, "#313c42"), metal(4, 100, 72, 4, "#a3a7a1"),
                metal(8, 116, 12, 4, "#273036"), metal(60, 116, 12, 4, "#273036"));
        Group stone = new Group(
                metal(16, 92, 48, 10, "#63564b"), metal(23, 40, 34, 52, "#384650"),
                metal(25, 40, 7, 52, "#657985"), metal(38, 42, 4, 50, accent));
        Polygon crown = positive ? new Polygon(40,0, 60,22, 60,34, 46,44, 34,44, 20,34, 20,22)
                : new Polygon(20,6, 32,6, 32,16, 48,16, 48,6, 60,6, 60,32, 50,44, 30,44, 20,32);
        crown.setFill(Color.web(accent));
        stone.getChildren().addAll(crown, metal(32, 25, 16, 4, "#263541"));
        if (positive) {
            stone.getChildren().add(metal(38, 19, 4, 16, "#263541"));
        }
        useCoulombSprite(stone, positive ? "coulomb_obelisk_pos.png" : "coulomb_obelisk_neg.png",
                80, 102);
        Group pylon = new Group(trolley, stone);
        pylon.setLayoutX(x);
        pylon.setLayoutY(y);
        worldLayer.getChildren().add(pylon);
        registerPylon(positive, y);
        return pylon;
    }

    /** A borda de operação é fixa, inclusive enquanto o carro se desloca. */
    private void registerPylon(boolean positive, double y) {
        String id = positive ? CoulombValleyLayout.PYLON_POS_INTERACTION
                : CoulombValleyLayout.PYLON_NEG_INTERACTION;
        interactables.add(new SceneryInteractable(positive ? "o trilho (+)" : "o trilho (−)",
                id, CoulombValleyLayout.RAIL_LEFT, y + 100,
                CoulombValleyLayout.RAIL_RIGHT - CoulombValleyLayout.RAIL_LEFT, 20));
    }

    void refreshCoulombCorridor() {
        CoulombCorridorPuzzle state = chapterProgress.getCorridor();
        coulombPositive.setLayoutX(CoulombValleyLayout.PYLON_POS_X
                - (state.positiveDistance() - 1) * CoulombValleyLayout.NOTCH);
        coulombNegative.setLayoutX(CoulombValleyLayout.PYLON_NEG_X
                + (state.negativeDistance() - 1) * CoulombValleyLayout.NOTCH);
        coulombArc.setVisible(!state.stabilized());
    }

    private void addCoulombDistanceStations() {
        addDistanceStation(CoulombValleyLayout.MARKER_D_X, CoulombValleyLayout.MARKER_D_Y,
                "d", CoulombValleyLayout.MARKER_D_INTERACTION);
        addDistanceStation(CoulombValleyLayout.MARKER_2D_X, CoulombValleyLayout.MARKER_2D_Y,
                "2d", CoulombValleyLayout.MARKER_2D_INTERACTION);
        addDistanceStation(CoulombValleyLayout.MARKER_3D_X, CoulombValleyLayout.MARKER_3D_Y,
                "3d", CoulombValleyLayout.MARKER_3D_INTERACTION);
    }

    private void addDistanceStation(double x, double y, String mark, String id) {
        double w = CoulombValleyLayout.MARKER_WIDTH, h = CoulombValleyLayout.MARKER_HEIGHT;
        Label label = new Label(mark);
        label.setStyle("-fx-font-family: monospace; -fx-font-weight: bold; -fx-text-fill: #ffe2a1;");
        label.relocate(x + 23, y + 4);
        worldLayer.getChildren().addAll(metal(x, y, w, h, "#35414b"),
                metal(x + 4, y + 2, w - 8, 3, "#bc9261"), label);
        interactables.add(new SceneryInteractable("o Marco " + mark, id, x, y, w, h));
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

        worldLayer.getChildren().addAll(metal(x - 16, y + h - 18, w + 32, 24, "#45454a"),
                metal(x - 12, y + h - 14, w + 24, 4, "#a49776"));
        String path = ZoneManager.class.getResource("/images/coulomb_monolith.png") == null
                ? "/images/monolito_isolante.png" : "/images/coulomb_monolith.png";
        Image image = resourceManager.getImage(path);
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
                        x + 20, y + h - 28, w - 40, 28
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
