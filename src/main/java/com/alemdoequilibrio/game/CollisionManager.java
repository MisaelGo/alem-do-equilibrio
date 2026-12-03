package com.alemdoequilibrio.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javafx.geometry.Rectangle2D;

/**
 * Gerencia as areas solidas da zona atual.
 *
 * A logica de movimento nao precisa conhecer
 * individualmente pedras, paredes, NPCs ou construcoes.
 * Todos sao tratados como retangulos de colisao.
 */
public class CollisionManager {

    private final List<Rectangle2D>
            obstacles;

    private final ChapterProgress progress;
    private boolean inCoulombValley;

    public CollisionManager() {
        this(new ChapterProgress());
    }

    CollisionManager(ChapterProgress progress) {
        this.progress = Objects.requireNonNull(progress);

        obstacles =
                new ArrayList<>();
    }

    /**
     * Reconstroi as colisoes ao entrar em uma nova zona.
     */
    public void loadZone(
            ExplorationZone zone,
            List<Interactable> interactables) {

        loadZone(zone, interactables,
                ChapterProgress.CERAMIC_BRIDGE_PLATES, 0);
    }

    /** Reconstrói colisões para o estoque e as etapas atuais da ponte. */
    public void loadZone(
            ExplorationZone zone,
            List<Interactable> interactables,
            int remainingPlates,
            int installedPlates) {

        Objects.requireNonNull(
                zone
        );

        Objects.requireNonNull(
                interactables
        );

        obstacles.clear();
        inCoulombValley = zone == ExplorationZone.COULOMB_VALLEY;

        /*
         * Todos os elementos interagíveis da zona
         * passam a possuir colisão automaticamente.
         */
        for (Interactable interactable
                : interactables) {

            if (zone == ExplorationZone.EQUIPOTENTIAL_RUINS && (EquipotentialRuinsLayout.SEALS.stream()
                    .anyMatch(seal -> seal.id().equals(interactable.getDialogueId()))
                    || "RUINS_CENTRAL_OBELISK".equals(interactable.getDialogueId())
                    || EquipotentialRuinsLayout.MONOLITH_INTERACTION.equals(interactable.getDialogueId()))) continue;
            // A geometria física dessas estruturas é registrada abaixo, não pela área de interação.

            // Áreas de pegar/instalar são marcadores, não objetos sólidos.
            if (zone == ExplorationZone.INSULATOR_TRAIL
                    && (InsulatorTrailLayout.CERAMIC_PILE_INTERACTION
                                .equals(interactable.getDialogueId())
                        || InsulatorTrailLayout.CERAMIC_BRIDGE_INTERACTION
                                .equals(interactable.getDialogueId()))) {
                continue;
            }

            if (zone == ExplorationZone.COULOMB_VALLEY &&
                    (CoulombValleyLayout.MARKER_D_INTERACTION.equals(interactable.getDialogueId())
                    || CoulombValleyLayout.MARKER_2D_INTERACTION.equals(interactable.getDialogueId())
                    || CoulombValleyLayout.MARKER_3D_INTERACTION.equals(interactable.getDialogueId()))) {
                continue; // Placas embutidas no chão.
            }
            addObstacle(
                    interactable.getX(),
                    interactable.getY(),
                    interactable.getWidth(),
                    interactable.getHeight()
            );
        }

        /*
         * Obstaculos fisicos ja existentes
         * nos mapas atuais.
         *
         * Conforme cada mapa for polido,
         * novas areas serao adicionadas aqui.
         */
        switch (zone) {

            case NEUTRAL_BORDER -> {
                addNeutralBorderWallCollisions();
                addNeutralBushCollisions();
            }

            case INSULATOR_TRAIL -> {
                addInsulatorTrailWallCollisions();
                // O metal fica transitável, mas causa dano enquanto descoberto.
                // As áreas já cobertas por cerâmica passam a ser seguras.
                addObstacle(
                        InsulatorTrailLayout.HOUSE_X,
                        InsulatorTrailLayout.HOUSE_Y,
                        InsulatorTrailLayout.HOUSE_WIDTH,
                        InsulatorTrailLayout.HOUSE_HEIGHT
                );
                // Colisão em cada uma das placas: o herói pode
                // chegar até o contorno real da pilha.
                List<Rectangle2D> plates =
                        InsulatorTrailLayout.getCeramicPilePlates();
                for (int i = 0; i < Math.min(remainingPlates, plates.size()); i++) {
                    Rectangle2D plate = plates.get(i);
                    addObstacle(
                            plate.getMinX(),
                            plate.getMinY(),
                            plate.getWidth(),
                            plate.getHeight()
                    );
                }
                addObstacle(
                        InsulatorTrailLayout.MONOLITH_X,
                        InsulatorTrailLayout.MONOLITH_Y,
                        InsulatorTrailLayout.MONOLITH_WIDTH,
                        InsulatorTrailLayout.MONOLITH_HEIGHT
                );
            }

            case COULOMB_VALLEY -> addTerraceWallCollisions(zone);
            case FIELD_PLATEAU -> {
                addTerraceWallCollisions(zone);
                for (var decoration : FieldPlateauLayout.DECORATIONS) {
                    obstacles.add(decoration.base());
                }
                for (var sector : PlanaltoSectors.ALL) {
                    for (var pylon : FieldPlateauLayout.pylons(sector)) {
                        obstacles.add(pylon.base());
                    }
                }
            }

            case EQUIPOTENTIAL_RUINS -> {
                int count = EquipotentialRuinsLayout.SIZE / EquipotentialRuinsLayout.TILE;
                for (int r = 0; r < count; r++) {
                    for (int c = 0; c < count; c++) {
                        if (EquipotentialRuinsLayout.wall(c, r)) addObstacle(c * 40, r * 40, 40, 40);
                    }
                }
                obstacles.addAll(EquipotentialRuinsLayout.WEST_JAMBS);
                for (var relic : EquipotentialRuinsLayout.RELICS) {
                    if (relic == EquipotentialRuinsLayout.MONOLITH)
                        addObstacle(relic.x(), relic.y(), relic.w(), relic.h());
                    else obstacles.add(relic.base());
                }
            }
            case FRAGMENT_CHAMBER -> {
                int tiles = FragmentChamberLayout.COUNT;
                int size = FragmentChamberLayout.TILE;
                for (int row = 0; row < tiles; row++) {
                    // Um retângulo por trecho contínuo, inclusive no maciço exterior.
                    int begin = 0;
                    for (int col = 0; col <= tiles; col++) {
                        if (col < tiles && FragmentChamberLayout.wall(col, row)) continue;
                        if (col > begin) addObstacle(begin * size, row * size, (col - begin) * size, size);
                        begin = col + 1;
                    }
                }
                for (var fixture : FragmentChamberLayout.FIXTURES) {
                    if (fixture != FragmentChamberLayout.SAVE_STONE)
                        obstacles.add(fixture.base());
                }
            }
            case FRAGMENT_VAULT -> {
                for (int r = 0; r < FragmentVaultLayout.HEIGHT / 40; r++)
                    for (int col = 0; col < FragmentVaultLayout.WIDTH / 40; col++)
                        if (FragmentVaultLayout.wall(col, r)) addObstacle(col * 40, r * 40, 40, 40);
            }
            case FACTION_CROSSROADS -> {
                addStandardZoneWallCollisions(zone);
            }
        }
    }

    /**
     * Colisões idênticas às paredes desenhadas pelo TileMapRenderer.
     * Evita permitir que o herói atravesse as divisórias escuras.
     */
    private void addInsulatorTrailWallCollisions() {
        int columns = (int) (ZoneManager.WORLD_WIDTH
                / InsulatorTrailLayout.TILE_SIZE);
        int rows = (int) (ZoneManager.WORLD_HEIGHT
                / InsulatorTrailLayout.TILE_SIZE);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                if (InsulatorTrailLayout.isWallTile(col, row,
                        columns, rows)) {
                    addObstacle(
                            col * InsulatorTrailLayout.TILE_SIZE,
                            row * InsulatorTrailLayout.TILE_SIZE,
                            InsulatorTrailLayout.TILE_SIZE,
                            InsulatorTrailLayout.TILE_SIZE
                    );
                }
            }
        }
    }

    private void addTerraceWallCollisions(ExplorationZone zone) {
        int columns = (int) (ZoneManager.WORLD_WIDTH
                / CoulombValleyLayout.TILE_SIZE);
        int rows = (int) (ZoneManager.WORLD_HEIGHT
                / CoulombValleyLayout.TILE_SIZE);

        for (int row = 0; row < rows; row++) {
            // Um retângulo por trecho contínuo mantém o custo de movimento baixo.
            int start = -1;
            for (int col = 0; col <= columns; col++) {
                boolean solid = col < columns && (zone == ExplorationZone.FIELD_PLATEAU
                        ? FieldPlateauLayout.isWallTile(col, row, columns, rows)
                        : CoulombValleyLayout.isWallTile(col, row, columns, rows));
                if (solid && start < 0) {
                    start = col;
                } else if (!solid && start >= 0) {
                    int tile = CoulombValleyLayout.TILE_SIZE;
                    addObstacle(start * tile, row * tile, (col - start) * tile, tile);
                    start = -1;
                }
            }
        }
    }

    private void addStandardZoneWallCollisions(ExplorationZone zone) {
        int columns = (int) (ZoneManager.WORLD_WIDTH / 40);
        int rows = (int) (ZoneManager.WORLD_HEIGHT / 40);
        boolean hasEastExit = (zone != ExplorationZone.FRAGMENT_CHAMBER);
        boolean hasWestReturn = (zone != ExplorationZone.NEUTRAL_BORDER);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                boolean isNorthWall = row <= 2;
                boolean isSouthWall = row >= rows - 2;
                boolean isEastWall = (col >= columns - 2) && (!hasEastExit || (row < 36 || row > 41));
                boolean isWestWall = (col <= 1) && (!hasWestReturn || (row < 36 || row > 41));

                boolean isWall = zone == ExplorationZone.FACTION_CROSSROADS
                        ? FactionCrossroadsLayout.isWallTile(col, row, columns, rows)
                        : isNorthWall || isSouthWall || isEastWall || isWestWall;
                if (isWall) {
                    addObstacle(
                            col * 40,
                            row * 40,
                            40,
                            40
                    );
                }
            }
        }
    }

    private void addNeutralBushCollisions() {

        addObstacle(
                ZoneManager.NEUTRAL_BUSH_1_X,
                ZoneManager.NEUTRAL_BUSH_1_Y,
                ZoneManager.NEUTRAL_BUSH_WIDTH,
                ZoneManager.NEUTRAL_BUSH_HEIGHT
        );

        addObstacle(
                ZoneManager.NEUTRAL_BUSH_2_X,
                ZoneManager.NEUTRAL_BUSH_2_Y,
                ZoneManager.NEUTRAL_BUSH_WIDTH,
                ZoneManager.NEUTRAL_BUSH_HEIGHT
        );
    }

    /**
     * Adiciona colisão a todos os tiles de parede
     * da Fronteira Neutra.
     *
     * A mesma regra usada para desenhar as bordas
     * é reutilizada aqui para manter visual e física
     * sempre sincronizados.
     */
    private void addNeutralBorderWallCollisions() {

        double tileSize =
                40;

        int columns =
                (int) (
                        ZoneManager.NEUTRAL_BORDER_WIDTH
                        / tileSize
                );

        int rows =
                (int) (
                        ZoneManager.NEUTRAL_BORDER_HEIGHT
                        / tileSize
                );

        for (int row = 0;
                row < rows;
                row++) {

            for (int col = 0;
                    col < columns;
                    col++) {

                boolean isWall =
                        TileMapRenderer
                                .isNeutralBorderWallTile(
                                        col,
                                        row,
                                        columns,
                                        rows
                                );

                if (!isWall) {

                    continue;
                }

                addObstacle(
                        col * tileSize,
                        row * tileSize,
                        tileSize,
                        tileSize
                );
            }
        }
    }

    public void addObstacle(
            double x,
            double y,
            double width,
            double height) {

        if (!Double.isFinite(x)
                || !Double.isFinite(y)
                || !Double.isFinite(width)
                || !Double.isFinite(height)
                || width <= 0
                || height <= 0) {

            throw new IllegalArgumentException(
                    "Area de colisao invalida."
            );
        }

        obstacles.add(
                new Rectangle2D(
                        x,
                        y,
                        width,
                        height
                )
        );
    }

    public boolean collides(
            double x,
            double y,
            double width,
            double height) {

        Rectangle2D heroArea =
                new Rectangle2D(
                        x,
                        y,
                        width,
                        height
                );

        if (inCoulombValley && !progress.getCorridor().stabilized() && heroArea.intersects(CoulombValleyLayout.BARRIER_X,
                CoulombValleyLayout.BARRIER_Y, CoulombValleyLayout.BARRIER_WIDTH,
                CoulombValleyLayout.BARRIER_HEIGHT)) {
            return true;
        }

        for (Rectangle2D obstacle
                : obstacles) {

            if (heroArea.intersects(
                    obstacle
            )) {

                return true;
            }
        }

        return false;
    }

    public int getObstacleCount() {

        return obstacles.size();
    }
}
