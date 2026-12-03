package com.alemdoequilibrio.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.alemdoequilibrio.core.ResourceManager;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Gerencia o posicionamento e a renderização dos inimigos no mapa de exploração.
 *
 * Utiliza sprites pixel art dedicados e acessíveis com fallback visual robusto.
 *
 * POO 1.1 - Encapsulamento:
 * Lista de nós ativos e referências internas são privadas.
 *
 * POO 5 - Agregação:
 * Agrega ResourceManager e instâncias polimórficas de Enemy.
 *
 * POO 7.1 - Sobrecarga de construtores:
 * Permite inicialização padrão ou com injeção de ResourceManager.
 */
public class MapEnemySpawner {

    private static final double ENEMY_SIZE = 40;

    private final Pane worldLayer;
    private final ResourceManager resourceManager;
    private final List<MapEnemyNode> activeEnemies;

    private ExplorationZone currentZone;

    private Set<Integer> defeatedEnemyIds = Set.of();

    /**
     * Construtor padrão para compatibilidade com inicializações sem ResourceManager.
     */
    public MapEnemySpawner(Pane worldLayer) {
        this(worldLayer, new ResourceManager());
    }

    /**
     * Construtor com injeção do gerenciador central de recursos.
     */
    public MapEnemySpawner(Pane worldLayer, ResourceManager resourceManager) {
        this.worldLayer = Objects.requireNonNull(worldLayer, "worldLayer não pode ser nulo.");
        this.resourceManager = (resourceManager != null) ? resourceManager : new ResourceManager();
        this.activeEnemies = new ArrayList<>();
    }

    public void spawnForZone(ExplorationZone zone) {
        spawnForZone(zone, Set.of());
    }

    /** Ignora IDs registrados como derrotados, inclusive após carregar save. */
    public void spawnForZone(
            ExplorationZone zone, Set<Integer> defeatedEnemyIds) {
        clear();
        currentZone = Objects.requireNonNull(zone);
        this.defeatedEnemyIds =
                Set.copyOf(Objects.requireNonNull(defeatedEnemyIds));

        switch (zone) {
            /*
             * A Fronteira Neutra é a região
             * de introdução e não possui inimigos.
             */
            case NEUTRAL_BORDER -> {
            }

            /*
             * Quatro encontros distribuídos pela Trilha dos Isolantes:
             * ponte metálica, caminho central, entrada do depósito e
             * saída superior direita para a Encruzilhada das Facções.
             */
            case INSULATOR_TRAIL -> {
                // Centro da passarela metálica (centro do sprite: 1100, 1400).
                spawnEnemy(
                        new WanderingSpark(201),
                        1080,
                        1380
                );

                // Centro do caminho de cerâmica, após a passarela.
                spawnEnemy(
                        new UncontrolledCharge(202, ChargeType.NEGATIVE),
                        2180,
                        1140
                );

                // Próximo à porta do depósito de isolantes.
                spawnEnemy(
                        new WanderingSpark(203),
                        520,
                        500
                );

                // Último encontro antes da saída superior direita.
                spawnEnemy(
                        new UncontrolledCharge(204, ChargeType.POSITIVE),
                        3020,
                        420
                );
            }

            /*
             * A tensão entre as facções já acontece
             * em uma região afetada pela instabilidade.
             */
            case FACTION_CROSSROADS -> {
                // IDs existentes preservados para não invalidar saves.
                spawnEnemy(
                        new WanderingSpark(302),
                        FactionCrossroadsLayout.ENTRY_ENEMY_X,
                        FactionCrossroadsLayout.MAIN_ENEMY_Y
                );

                spawnEnemy(
                        new UncontrolledCharge(301, ChargeType.POSITIVE),
                        FactionCrossroadsLayout.CENTRAL_ENEMY_X,
                        FactionCrossroadsLayout.CENTRAL_ENEMY_Y
                );

                spawnEnemy(
                        new UncontrolledCharge(303, ChargeType.NEGATIVE),
                        FactionCrossroadsLayout.EXIT_ENEMY_X,
                        FactionCrossroadsLayout.MAIN_ENEMY_Y
                );
            }

            /*
             * C1-044: Encontros no Vale de Coulomb.
             */
            case COULOMB_VALLEY -> {
                spawnEnemy(
                        new CorruptedDipole(401, ChargeType.POSITIVE),
                        CoulombValleyLayout.DIPOLE_X,
                        CoulombValleyLayout.DIPOLE_Y
                );

                spawnEnemy(
                        new UnstableConductor(402),
                        CoulombValleyLayout.CONDUCTOR_X,
                        CoulombValleyLayout.CONDUCTOR_Y
                );
            }

            case FIELD_PLATEAU -> {
                spawnEnemy(new WanderingSpark(503), FieldPlateauLayout.SPARK_X, FieldPlateauLayout.SPARK_Y);
                spawnEnemy(
                        new CorruptedDipole(501, ChargeType.NEGATIVE),
                        FieldPlateauLayout.DIPOLE_X,
                        FieldPlateauLayout.DIPOLE_Y
                );

                spawnEnemy(
                        new UnstableConductor(502),
                        FieldPlateauLayout.CONDUCTOR_X,
                        FieldPlateauLayout.CONDUCTOR_Y
                );
                spawnEnemy(new UncontrolledCharge(504, ChargeType.POSITIVE),
                        FieldPlateauLayout.CHARGE_X, FieldPlateauLayout.CHARGE_Y);
            }

            case EQUIPOTENTIAL_RUINS -> {
                spawnEnemy(
                        new UnstableConductor(601),
                        EquipotentialRuinsLayout.CONDUCTOR_X,
                        EquipotentialRuinsLayout.CONDUCTOR_Y
                );

                spawnEnemy(
                        new CorruptedDipole(602, ChargeType.POSITIVE),
                        EquipotentialRuinsLayout.DIPOLE_X,
                        EquipotentialRuinsLayout.DIPOLE_Y
                );
            }

            /*
             * Na última região o confronto é com o Guardião da Ruptura.
             */
            case FRAGMENT_CHAMBER -> {
                spawnEnemy(
                        new BossEnemy(
                                701,
                                "Guardião da Ruptura",
                                5,
                                100.0f
                        ),
                        FragmentChamberLayout.GUARDIAN_X,
                        FragmentChamberLayout.GUARDIAN_Y
                );
            }
            case FRAGMENT_VAULT -> { /* Sala de recuperação, sem combate. */ }
        }
    }

    private MapEnemyNode spawnEnemy(Enemy enemy, double x, double y) {
        if (defeatedEnemyIds.contains(enemy.getEnemyId())) {
            return null;
        }

        double width = getEnemyWidth(enemy);
        double height = getEnemyHeight(enemy);

        Node visualBody;
        try {
            String spritePath = getEnemySpritePath(enemy);
            Image sprite = resourceManager.getImage(spritePath);
            ImageView imageView = new ImageView(sprite);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(false);
            if (enemy instanceof BossEnemy) {
                imageView.setViewport(DialogueController.opaqueBounds(sprite));
                // Mantém a área de encontro e ancora o sprite novo pelos pés.
                var bounds = imageView.getBoundsInLocal();
                imageView.setLayoutX((width - bounds.getWidth()) / 2.0);
                imageView.setLayoutY(height - bounds.getHeight());
            }
            visualBody = imageView;

            // Animação de flutuação / hovering suave
            TranslateTransition hover = new TranslateTransition(
                    Duration.seconds(1.2 + (enemy.getEnemyId() % 4) * 0.2),
                    imageView
            );
            hover.setFromY(-3);
            hover.setToY(3);
            hover.setAutoReverse(true);
            hover.setCycleCount(TranslateTransition.INDEFINITE);
            hover.setInterpolator(Interpolator.EASE_BOTH);
            hover.play();
        } catch (Exception e) {
            Rectangle body = new Rectangle(width, height);
            body.setFill(getEnemyColor(enemy));
            body.setStroke(Color.BLACK);
            body.setStrokeWidth(2);
            visualBody = body;
        }

        Label name = new Label(enemy.getName());
        name.setStyle(
                "-fx-text-fill: #F5DA93;"
                + "-fx-font-family: 'Consolas', monospace;"
                + "-fx-font-size: 11px;"
                + "-fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 3, 0, 0, 1);"
        );
        name.setPrefWidth(120);
        name.setAlignment(Pos.CENTER);
        name.relocate((width - 120) / 2.0, -22);

        // Na Trilha dos Isolantes não há nomes sobre os inimigos.
        Pane visual = currentZone == ExplorationZone.INSULATOR_TRAIL
                ? new Pane(visualBody)
                : new Pane(visualBody, name);
        visual.setPrefSize(width, height);
        visual.relocate(x, y);

        worldLayer.getChildren().add(visual);

        MapEnemyNode node = new MapEnemyNode(
                enemy,
                visual,
                x,
                y,
                width,
                height
        );

        activeEnemies.add(node);
        return node;
    }

    private String getEnemySpritePath(Enemy enemy) {
        if (enemy instanceof BossEnemy) {
            return "/images/boss_capitulo1.png";
        }
        if (enemy instanceof UnstableConductor) {
            return "/images/enemy_map_conductor.png";
        }
        if (enemy instanceof CorruptedDipole) {
            return "/images/enemy_map_dipole.png";
        }
        if (enemy instanceof UncontrolledCharge charge) {
            return charge.getChargeType() == ChargeType.POSITIVE
                    ? "/images/enemy_map_charge_pos.png"
                    : "/images/enemy_map_charge_neg.png";
        }
        if (enemy instanceof ChargedEnemy charged) {
            return charged.getChargeType() == ChargeType.POSITIVE
                    ? "/images/enemy_map_charge_pos.png"
                    : "/images/enemy_map_charge_neg.png";
        }
        return "/images/enemy_map_wandering_spark.png";
    }

    private double getEnemyWidth(Enemy enemy) {
        if (enemy instanceof BossEnemy) {
            return 72.0;
        }
        if (enemy instanceof CorruptedDipole) {
            return 48.0;
        }
        return ENEMY_SIZE;
    }

    private double getEnemyHeight(Enemy enemy) {
        if (enemy instanceof BossEnemy) {
            return 72.0;
        }
        return ENEMY_SIZE;
    }

    private Color getEnemyColor(Enemy enemy) {
        if (enemy instanceof BossEnemy) {
            return Color.DARKVIOLET;
        }
        if (enemy instanceof UnstableConductor) {
            return Color.DARKORANGE;
        }
        if (enemy instanceof CorruptedDipole) {
            return Color.MEDIUMPURPLE;
        }
        if (enemy instanceof UncontrolledCharge) {
            return Color.CRIMSON;
        }
        return Color.ORANGERED;
    }

    public Enemy findNearbyEnemy(Hero hero, double heroSize, double distanceThreshold) {
        for (MapEnemyNode node : activeEnemies) {
            if (!node.getEnemy().isAlive()) {
                continue;
            }

            if (node.isCloseTo(hero, heroSize, distanceThreshold)) {
                return node.getEnemy();
            }
        }

        return null;
    }

    public void removeEnemy(Enemy enemy) {
        MapEnemyNode target = null;
        for (MapEnemyNode node : activeEnemies) {
            if (node.getEnemy() == enemy) {
                target = node;
                break;
            }
        }

        if (target == null) {
            return;
        }

        worldLayer.getChildren().remove(target.getVisualNode());
        activeEnemies.remove(target);
    }

    public void clear() {
        for (MapEnemyNode node : activeEnemies) {
            worldLayer.getChildren().remove(node.getVisualNode());
        }
        activeEnemies.clear();
    }

    public List<MapEnemyNode> getActiveEnemies() {
        return List.copyOf(activeEnemies);
    }

    public static class MapEnemyNode {

        private final Enemy enemy;
        private final Pane visualNode;
        private final double x;
        private final double y;
        private final double width;
        private final double height;

        public MapEnemyNode(
                Enemy enemy,
                Pane visualNode,
                double x,
                double y,
                double width,
                double height) {

            this.enemy = enemy;
            this.visualNode = visualNode;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public MapEnemyNode(
                Enemy enemy,
                Pane visualNode,
                double x,
                double y) {
            this(enemy, visualNode, x, y, ENEMY_SIZE, ENEMY_SIZE);
        }

        public boolean isCloseTo(
                Hero hero,
                double heroSize,
                double distanceThreshold) {

            double heroCenterX = hero.getX() + heroSize / 2.0;
            double heroCenterY = hero.getY() + heroSize / 2.0;
            double enemyCenterX = x + width / 2.0;
            double enemyCenterY = y + height / 2.0;

            return Math.hypot(
                    heroCenterX - enemyCenterX,
                    heroCenterY - enemyCenterY
            ) <= distanceThreshold;
        }

        public Enemy getEnemy() {
            return enemy;
        }

        public Pane getVisualNode() {
            return visualNode;
        }

        public double getWidth() {
            return width;
        }

        public double getHeight() {
            return height;
        }
    }
}
