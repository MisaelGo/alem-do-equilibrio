package com.alemdoequilibrio.game;

import java.util.Objects;
import java.util.Random;

import com.alemdoequilibrio.core.ResourceManager;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

/**
 * Renderizador de mapas baseado em tiles e imagens.
 *
 * Constrói o cenário da exploração desenhando os tiles de terreno, trilha e
 * rochas sobre um Canvas de alto desempenho, eliminando a grade temporária de
 * debug e consumindo as texturas cacheadas pelo ResourceManager.
 */
public final class TileMapRenderer {

    private static final String TILE_GROUND_01 = "/images/tile_neutral_ground_01.png";
    private static final String TILE_GROUND_02 = "/images/tile_neutral_ground_02.png";
    private static final String TILE_PATH = "/images/tile_neutral_path.png";
    private static final String TILE_ROCK = "/images/tile_neutral_rock.png";

    // Zona 2: Trilha dos Isolantes
    private static final String TILE_INSULATOR_GROUND = "/images/tile_insulator_ground.png";
    private static final String TILE_INSULATOR_CERAMIC = "/images/tile_insulator_ceramic.png";
    private static final String TILE_INSULATOR_ROCK = "/images/tile_insulator_rock.png";

    // Zona 3: Encruzilhada das Facções
    private static final String TILE_CROSSROADS_DIRT = "/images/tile_crossroads_dirt.png";
    private static final String TILE_CROSSROADS_BRICK = "/images/tile_crossroads_brick.png";
    private static final String TILE_CROSSROADS_METAL = "/images/tile_crossroads_metal.png";

    // Zona 4: Vale de Coulomb
    private static final String TILE_COULOMB_GROUND = "/images/tile_coulomb_ground.png";
    private static final String TILE_COULOMB_PATH = "/images/tile_coulomb_path.png";
    private static final String TILE_COULOMB_CLIFF = "/images/tile_coulomb_cliff.png";

    // Zona 5: Planalto do Campo
    private static final String TILE_PLATEAU_GROUND = "/images/tile_field_plateau_ground.png";
    private static final String TILE_PLATEAU_ROCK = "/images/tile_field_plateau_rock.png";

    // Zona 6: Ruínas Equipotenciais
    private static final String TILE_RUINS_SLAB = "/images/tile_ruins_slab.png";
    private static final String TILE_RUINS_GOLD = "/images/tile_ruins_gold_rune.png";
    private static final String TILE_RUINS_WALL = "/images/tile_ruins_wall.png";

    // Zona 7: Câmara do Fragmento
    private static final String TILE_CHAMBER_OBSIDIAN = "/images/tile_chamber_obsidian.png";
    private static final String TILE_CHAMBER_CORE = "/images/tile_chamber_core_floor.png";
    private static final String TILE_CHAMBER_WALL = "/images/tile_chamber_wall.png";

    /*
     * Classe utilitária: construtor privado para impedir instanciação.
     */
    private TileMapRenderer() {
    }

    /**
     * Renderiza o mapa completo correspondente à zona de exploração ativa.
     *
     * @param root contêiner do mundo onde o mapa é inserido
     * @param zone zona do capítulo atual
     * @param resourceManager gerenciador central para cache de imagens
     * @param width largura total do mundo em pixels
     * @param height altura total do mundo em pixels
     * @param tileSize tamanho de cada tile
     */
    public static void renderZone(
            Pane root,
            ExplorationZone zone,
            ResourceManager resourceManager,
            double width,
            double height,
            double tileSize) {

        Objects.requireNonNull(root, "O Pane root não pode ser nulo.");
        Objects.requireNonNull(zone, "A zona não pode ser nula.");
        Objects.requireNonNull(resourceManager, "O ResourceManager não pode ser nulo.");

        if (zone == ExplorationZone.NEUTRAL_BORDER) {
            renderNeutralBorder(root, resourceManager, width, height, tileSize);
            return;
        }

        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        int columns = (int) (width / tileSize);
        int rows = (int) (height / tileSize);

        ZoneTheme theme = getThemeForZone(zone, resourceManager);
        if (zone == ExplorationZone.FIELD_PLATEAU) {
            PlateauTerrain.draw(gc, columns, rows, tileSize, theme.ground, theme.path, theme.wall,
                    resourceManager.getImage(TILE_GROUND_01));
            root.getChildren().add(0, canvas);
            return;
        }

        boolean ruins = zone == ExplorationZone.EQUIPOTENTIAL_RUINS;
        Image obsidian = ruins ? resourceManager.getImage(TILE_CHAMBER_OBSIDIAN) : null;
        Image paving = ruins ? resourceManager.getImage(TILE_PATH) : null;
        if (ruins || zone == ExplorationZone.FRAGMENT_CHAMBER || zone == ExplorationZone.FRAGMENT_VAULT) gc.setImageSmoothing(false);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                double x = col * tileSize;
                double y = row * tileSize;

                // 1. Limites e obstáculos do cenário
                boolean isWall;
                if (zone == ExplorationZone.FRAGMENT_CHAMBER) {
                    isWall = FragmentChamberLayout.wall(col, row);
                } else if (zone == ExplorationZone.FRAGMENT_VAULT) {
                    isWall = FragmentVaultLayout.wall(col, row);
                } else if (zone == ExplorationZone.EQUIPOTENTIAL_RUINS) {
                    isWall = EquipotentialRuinsLayout.wall(col, row);
                } else if (zone == ExplorationZone.INSULATOR_TRAIL) {
                    isWall = InsulatorTrailLayout.isWallTile(col, row, columns, rows);
                } else if (zone == ExplorationZone.COULOMB_VALLEY) {
                    isWall = CoulombValleyLayout.isWallTile(col, row, columns, rows);
                } else if (zone == ExplorationZone.FACTION_CROSSROADS) {
                    isWall = FactionCrossroadsLayout.isWallTile(col, row, columns, rows);
                } else {
                    boolean isNorthWall = row <= 2;
                    boolean isSouthWall = row >= rows - 2;
                    boolean hasEastExit = (zone != ExplorationZone.FRAGMENT_CHAMBER);
                    boolean isEastWall = (col >= columns - 2) && (!hasEastExit || (row < 36 || row > 41));
                    boolean hasWestReturn = (zone != ExplorationZone.NEUTRAL_BORDER);
                    boolean isWestWall = (col <= 1) && (!hasWestReturn || (row < 36 || row > 41));
                    isWall = isNorthWall || isSouthWall || isWestWall || isEastWall;
                }
                if (zone == ExplorationZone.FRAGMENT_VAULT) {
                    if (isWall) {
                        boolean rim = !FragmentVaultLayout.wall(col - 1, row)
                                || !FragmentVaultLayout.wall(col + 1, row)
                                || !FragmentVaultLayout.wall(col, row - 1)
                                || !FragmentVaultLayout.wall(col, row + 1);
                        if (rim) {
                            gc.drawImage(theme.wall, x, y, tileSize, tileSize);
                            gc.setFill(javafx.scene.paint.Color.web("#857e71", .40));
                        } else {
                            gc.setFill(javafx.scene.paint.Color.web("#181a21"));
                        }
                    } else {
                        gc.drawImage(FragmentVaultLayout.inlay(col, row) ? theme.path : theme.ground,
                                x, y, tileSize, tileSize);
                        gc.setFill(javafx.scene.paint.Color.web("#e4d9bb", .27));
                    }
                    gc.fillRect(x, y, tileSize, tileSize);
                    continue;
                }
                if (isWall) {
                    gc.drawImage(theme.wall, x, y, tileSize, tileSize);
                    if (zone == ExplorationZone.FRAGMENT_CHAMBER) {
                        boolean rim = !FragmentChamberLayout.wall(col, row + 1)
                                || !FragmentChamberLayout.wall(col, row - 1)
                                || !FragmentChamberLayout.wall(col - 1, row)
                                || !FragmentChamberLayout.wall(col + 1, row);
                        gc.setFill(rim ? javafx.scene.paint.Color.rgb(36, 19, 49, .18)
                                : javafx.scene.paint.Color.rgb(12, 10, 20, .84));
                        gc.fillRect(x, y, tileSize, tileSize);
                    }
                    continue;
                }

                // 2. Trecho da passarela: metal substitui completamente
                // a cerâmica, sem camada sobreposta ao caminho.
                if (zone == ExplorationZone.INSULATOR_TRAIL
                        && InsulatorTrailLayout.isMetalBridgeTile(col, row)) {
                    gc.drawImage(theme.wall, x, y, tileSize, tileSize);
                    continue;
                }

                // 3. Trilhas e estruturas específicas da zona
                if (isZonePathTile(zone, col, row)) {
                    gc.drawImage(theme.path, x, y, tileSize, tileSize);
                    continue;
                }

                if (ruins && EquipotentialRuinsLayout.sanctuaryFloor(col, row)) {
                    gc.drawImage(obsidian, x, y, tileSize, tileSize);
                    continue;
                }
                if (ruins && EquipotentialRuinsLayout.galleryFloor(col, row)) {
                    gc.drawImage(paving, x, y, tileSize, tileSize);
                    gc.setFill(javafx.scene.paint.Color.rgb(48, 32, 70, .48));
                    gc.fillRect(x, y, tileSize, tileSize);
                    continue;
                }
                if (ruins) {
                    // Quatro lajes formam um medalhão de pedra em vez de repetir o mesmo arco.
                    gc.save();
                    gc.translate(x + tileSize / 2, y + tileSize / 2);
                    gc.scale(col % 2 == 0 ? 1 : -1, row % 2 == 0 ? 1 : -1);
                    gc.drawImage(theme.ground, -tileSize / 2, -tileSize / 2, tileSize, tileSize);
                    gc.restore();
                    continue;
                }

                // 4. Solo padrão da zona
                gc.drawImage(theme.ground, x, y, tileSize, tileSize);
            }
        }

        if (zone == ExplorationZone.EQUIPOTENTIAL_RUINS) {
            for (var jamb : EquipotentialRuinsLayout.WEST_JAMBS) {
                gc.drawImage(theme.wall, jamb.getMinX(), jamb.getMinY(), jamb.getWidth(), jamb.getHeight());
            }
        }
        root.getChildren().add(0, canvas);
    }

    /**
     * Renderiza o mapa da Zona 1 (Fronteira Neutra).
     *
     * Constrói as montanhas de borda, o chão neutro de musgo/terra verde-acinzentado (#607D72)
     * e a trilha de terra batida que conduz o jogador do início até a saída para a Zona 2.
     *
     * @param root contêiner do mundo onde o mapa é inserido
     * @param resourceManager gerenciador central para cache de imagens
     * @param width largura total do mundo em pixels
     * @param height altura total do mundo em pixels
     * @param tileSize tamanho de cada tile (40px)
     */
    public static void renderNeutralBorder(
            Pane root,
            ResourceManager resourceManager,
            double width,
            double height,
            double tileSize) {

        Objects.requireNonNull(root, "O Pane root não pode ser nulo.");
        Objects.requireNonNull(resourceManager, "O ResourceManager não pode ser nulo.");

        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Image ground01 = resourceManager.getImage(TILE_GROUND_01);
        Image ground02 = resourceManager.getImage(TILE_GROUND_02);
        Image pathImg = resourceManager.getImage(TILE_PATH);
        Image rockImg = resourceManager.getImage(TILE_ROCK);

        int columns = (int) (width / tileSize);
        int rows = (int) (height / tileSize);

        // Semente fixa para que a distribuição de variações de terreno seja determinística
        Random rand = new Random(101);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                double x = col * tileSize;
                double y = row * tileSize;

                /*
                 * Calcula primeiro se o tile faz parte da estrada.
                 * A borda leste usa essa informação para deixar
                 * aberta somente a passagem exata do caminho.
                 */
                boolean isPath =
                        isNeutralBorderPathTile(
                                col,
                                row,
                                columns,
                                rows
                        );

                // 1. Paredes e montanhas rochosas de limite do cenário
                if (isNeutralBorderWallTile(
                        col,
                        row,
                        columns,
                        rows
                )) {
                    gc.drawImage(rockImg, x, y, tileSize, tileSize);
                    continue;
                }

                // 2. Trilha original, comprimida para o novo tamanho do mapa
                if (isPath) {
                    gc.drawImage(pathImg, x, y, tileSize, tileSize);
                    continue;
                }

                // 3. Solo neutro com variação natural de musgo e cascalho
                Image groundTile = (rand.nextInt(10) < 3) ? ground02 : ground01;
                gc.drawImage(groundTile, x, y, tileSize, tileSize);
            }
        }

        // Insere o canvas no fundo da camada do mundo (índice 0)
        root.getChildren().add(0, canvas);
    }

    /**
     * Define se a célula atual faz parte do percurso ou destaque temático da zona.
     */
    private static boolean isZonePathTile(ExplorationZone zone, int col, int row) {
        return switch (zone) {
            case NEUTRAL_BORDER -> false;

            case INSULATOR_TRAIL ->
                InsulatorTrailLayout.isCeramicTile(col, row);

            case FACTION_CROSSROADS ->
                FactionCrossroadsLayout.isPathTile(col, row);

            case COULOMB_VALLEY ->
                CoulombValleyLayout.isPathTile(col, row);

            case FIELD_PLATEAU ->
                FieldPlateauLayout.isPathTile(col, row);

            case EQUIPOTENTIAL_RUINS -> EquipotentialRuinsLayout.rune(col, row);

            case FRAGMENT_CHAMBER -> FragmentChamberLayout.inlay(col, row);
            case FRAGMENT_VAULT -> FragmentVaultLayout.inlay(col, row);
        };
    }

    /**
     * Define se o tile pertence às paredes da Fronteira Neutra.
     *
     * A borda superior possui duas fileiras, a inferior duas,
     * a esquerda uma coluna e a direita uma coluna. Na borda
     * direita, os tiles da estrada permanecem livres.
     */
    static boolean isNeutralBorderWallTile(
            int col,
            int row,
            int columns,
            int rows) {

        boolean isPath =
                isNeutralBorderPathTile(
                        col,
                        row,
                        columns,
                        rows
                );

        boolean isNorthWall =
                row <= 1;

        boolean isSouthWall =
                row >= rows - 2;

        boolean isWestWall =
                col == 0;

        boolean isEastWall =
                col == columns - 1
                && !isPath;

        return isNorthWall
                || isSouthWall
                || isWestWall
                || isEastWall;
    }

    /**
     * Define o traçado da trilha de terra batida da Fronteira Neutra.
     *
     * O desenho preserva a sequência visual do mapa anterior:
     * começa junto à borda inferior, sobe suavemente depois do Nilo
     * e termina alinhado à abertura leste.
     */
    static boolean isNeutralBorderPathTile(
            int col,
            int row,
            int columns,
            int rows) {

        int startCenterRow =
                rows - 4;

        int firstSectionEnd =
                Math.max(
                        12,
                        (int) Math.round(
                                columns * 0.26
                        )
                );

        int middleSectionEnd =
                Math.max(
                        firstSectionEnd + 1,
                        (int) Math.round(
                                columns * 0.64
                        )
                );

        int lastPathColumn =
                columns - 1;

        /*
         * Trecho inicial:
         * faixa horizontal próxima ao ponto de chegada.
         */
        if (col >= 2
                && col <= firstSectionEnd
                && row >= startCenterRow - 1
                && row <= startCenterRow + 1) {

            return true;
        }

        /*
         * Trecho central:
         * mantém a subida suave da estrada original.
         */
        if (col > firstSectionEnd
                && col <= middleSectionEnd) {

            double progress =
                    (col - firstSectionEnd)
                    / (double) (
                            middleSectionEnd
                            - firstSectionEnd
                    );

            int targetRow =
                    (int) Math.round(
                            startCenterRow
                            - 4 * progress
                    );

            return row >= targetRow - 1
                    && row <= targetRow + 1;
        }

        /*
         * Trecho final:
         * atravessa a passagem da parede leste até o fim do mapa.
         */
        if (col > middleSectionEnd
                && col <= lastPathColumn) {

            int finalCenterRow =
                    rows - 8;

            return row >= finalCenterRow - 1
                    && row <= finalCenterRow + 2;
        }

        return false;
    }

    /**
     * Mapeia os conjuntos de texturas visuais para cada zona.
     */
    private static ZoneTheme getThemeForZone(ExplorationZone zone, ResourceManager rm) {
        return switch (zone) {
            case NEUTRAL_BORDER -> new ZoneTheme(
                    rm.getImage(TILE_GROUND_01),
                    rm.getImage(TILE_PATH),
                    rm.getImage(TILE_ROCK)
            );
            case INSULATOR_TRAIL -> new ZoneTheme(
                    rm.getImage(TILE_INSULATOR_GROUND),
                    rm.getImage(TILE_INSULATOR_CERAMIC),
                    rm.getImage(TILE_INSULATOR_ROCK)
            );
            case FACTION_CROSSROADS -> new ZoneTheme(
                    rm.getImage(TILE_CROSSROADS_DIRT),
                    rm.getImage(TILE_CROSSROADS_BRICK),
                    rm.getImage(TILE_CROSSROADS_METAL)
            );
            case COULOMB_VALLEY -> new ZoneTheme(
                    rm.getImage(TILE_COULOMB_GROUND),
                    rm.getImage(TILE_COULOMB_PATH),
                    rm.getImage(TILE_COULOMB_CLIFF)
            );
            case FIELD_PLATEAU -> new ZoneTheme(
                    rm.getImage(TILE_PLATEAU_GROUND),
                    rm.getImage(TILE_PATH),
                    rm.getImage(TILE_PLATEAU_ROCK)
            );
            case EQUIPOTENTIAL_RUINS -> new ZoneTheme(
                    rm.getImage(TILE_RUINS_SLAB),
                    rm.getImage(TILE_RUINS_GOLD),
                    rm.getImage(TILE_RUINS_WALL)
            );
            case FRAGMENT_VAULT -> new ZoneTheme(
                    rm.getImage(TILE_RUINS_SLAB),
                    rm.getImage(TILE_RUINS_GOLD),
                    rm.getImage(TILE_RUINS_WALL)
            );
            case FRAGMENT_CHAMBER -> new ZoneTheme(
                    rm.getImage(TILE_CHAMBER_OBSIDIAN),
                    rm.getImage(TILE_CHAMBER_CORE),
                    rm.getImage(TILE_CHAMBER_WALL)
            );
        };
    }

    private record ZoneTheme(Image ground, Image path, Image wall) {
    }
}
