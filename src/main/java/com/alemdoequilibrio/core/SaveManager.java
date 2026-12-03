package com.alemdoequilibrio.core;

import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

import com.alemdoequilibrio.game.Ability;
import com.alemdoequilibrio.game.AbilityRegistry;
import com.alemdoequilibrio.game.ChapterProgress;
import com.alemdoequilibrio.game.ChargeType;
import com.alemdoequilibrio.game.CoulombCorridorPuzzle;
import com.alemdoequilibrio.game.ExplorationZone;
import com.alemdoequilibrio.game.EnemyIntroType;
import com.alemdoequilibrio.game.Hero;
import com.alemdoequilibrio.game.KnowledgeTopic;
import com.alemdoequilibrio.game.PlanaltoFieldMechanics.Id;

/**
 * C1-054 - Gerenciador de persistencia.
 *
 * Grava e recupera o progresso essencial
 * do Capitulo 1 em um arquivo texto versionado.
 */
public class SaveManager {

    private static final int
            SAVE_VERSION = 5;

    private static final int
            CHAPTER = 1;

    private final Path savePath;

    public SaveManager() {

        this(
                Path.of(
                        "savegame.txt"
                )
        );
    }

    public SaveManager(
            Path savePath) {

        if (savePath == null) {

            throw new IllegalArgumentException(
                    "O caminho do save nao pode ser nulo."
            );
        }

        this.savePath =
                savePath;
    }

    public boolean exists() {

        return Files.exists(
                savePath
        );
    }

    /** Remove apenas o arquivo de progresso do jogo. */
    public void deleteSave() throws IOException {
        Files.deleteIfExists(savePath);
    }

    public void save(
            ChapterProgress progress,
            Hero hero)
            throws IOException,
            SaveFormatException {

        if (progress == null
                || hero == null) {

            throw new IllegalArgumentException(
                    "O estado salvo nao pode ser nulo."
            );
        }

        List<String> lines =
                new ArrayList<>();

        lines.add(
                "saveVersion="
                + SAVE_VERSION
        );

        lines.add(
                "chapter="
                + CHAPTER
        );

        lines.add(
                "checkpoint="
                + progress
                        .getCheckpoint()
                        .name()
        );

        lines.add(
                "health="
                + Float.toString(
                        hero.getHealth()
                )
        );

        lines.add(
                "learnedTopics="
                + joinTopics(
                        progress
                                .getLearnedTopics()
                )
        );

        lines.add(
                "abilities="
                + joinAbilities(
                        hero
                                .getAbilityBook()
                                .getAbilities()
                )
        );

        lines.add(
                "completedQuizzes="
                + joinTopics(
                        progress
                                .getCompletedQuizzes()
                )
        );

        lines.add(
                "bossDefeated="
                + progress
                        .isBossDefeated()
        );

        lines.add(
                "fragmentObtained="
                + progress
                        .hasFragmentObtained()
        );

        lines.add(
                "neutralIonMet="
                + progress
                        .hasMetNeutralIon()
        );

        lines.add(
                "neutralBorderIntroSeen="
                + progress.hasSeenNeutralBorderIntro()
        );

        lines.add(
                "insulatorTrailIntroSeen="
                + progress.hasSeenInsulatorTrailIntro()
        );

        lines.add("chapterCompleted=" + progress.isChapterCompleted());
        lines.add("finalWhiteExitCrossed=" + progress.hasCrossedFinalWhiteExit());
        lines.add("sanctuaryIntroSeen=" + progress.hasSeenSanctuaryIntro());
        lines.add("guardianIntroSeen=" + progress.hasSeenGuardianIntro());
        lines.add("seenEnemyIntros=" + progress.getSeenEnemyIntros().stream()
                .map(Enum::name).sorted().collect(java.util.stream.Collectors.joining(",")));
        lines.add("guardianAftermathSeen=" + progress.hasSeenGuardianAftermath());
        lines.add("fragmentRecoverySeen=" + progress.hasSeenFragmentRecovery());
        lines.add("endingDialoguesCompleted=" + progress.getEndingDialoguesCompleted());
        lines.add("chamberMonolithActivated=" + progress.isChamberMonolithActivated());
        lines.add("ruinsSealsCompleted=" + progress.getRuinsSealsCompleted());
        lines.add("ruinsDiscoveryCompleted=" + progress.hasCompletedRuinsDiscovery());
        lines.add("heroCharge=" + hero.getChargeType().name());
        lines.add("coulombMonolithActivated=" + progress.isCoulombMonolithActivated());
        lines.add("ruinsMonolithActivated=" + progress.isRuinsMonolithActivated());
        int crossed = progress.getFieldSectorsCompleted();
        lines.add("plateauLastSector=" + (crossed == 0 ? "NONE" : Id.values()[crossed - 1].name()));
        CoulombCorridorPuzzle corridor = progress.getCorridor();
        lines.add("coulombVectorMet=" + corridor.briefed());
        lines.add("coulombPositiveDistance=" + corridor.positiveDistance());
        lines.add("coulombNegativeDistance=" + corridor.negativeDistance());

        lines.add(
                "crossroadsEliaConsulted="
                + progress.hasConsultedCrossroadsElia()
        );
        lines.add("factionConflictResolved=" + progress.isFactionConflictResolved());
        lines.add("coulombDiscoveryCompleted=" + progress.hasCompletedCoulombDiscovery());
        lines.add("fieldDiscoveryCompleted=" + progress.hasCompletedFieldDiscovery());
        for (KnowledgeTopic topic : new KnowledgeTopic[]{KnowledgeTopic.KNOW_CHARGE_SIGNS, KnowledgeTopic.KNOW_FIELD, KnowledgeTopic.KNOW_POTENTIAL})
            lines.add("rewardDialogue_" + topic.name() + "=" + progress.hasCompletedRewardDialogue(topic));

        lines.add(
                "ceramicBridgePlatesPlaced="
                + progress.getBridgePlatesPlaced()
        );

        lines.add(
                "carryingCeramicPlate="
                + progress.isCarryingCeramicPlate()
        );

        lines.add(
                "monolithActivated="
                + progress.isMonolithActivated()
        );

        lines.add(
                "defeatedEnemyIds="
                + joinEnemyIds(progress.getDefeatedEnemyIds())
        );

        Path absolutePath =
                savePath
                        .toAbsolutePath();

        Path parent =
                absolutePath
                        .getParent();

        if (parent != null) {

            Files.createDirectories(
                    parent
            );
        }

        Files.write(
                savePath,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public void load(
            ChapterProgress progress,
            Hero hero)
            throws IOException,
            SaveFormatException {

        if (progress == null
                || hero == null) {

            throw new IllegalArgumentException(
                    "O estado restaurado nao pode ser nulo."
            );
        }

        if (!exists()) {

            throw new IOException(
                    "Arquivo de save nao encontrado."
            );
        }

        Map<String, String> values =
                readValues();

        int saveVersion =
                parseInteger(
                        required(
                                values,
                                "saveVersion"
                        ),
                        "saveVersion"
                );

        if (saveVersion < 1 || saveVersion > SAVE_VERSION) {

            throw new SaveFormatException(
                    "Versao de save incompatível: "
                    + saveVersion
            );
        }

        int chapter =
                parseInteger(
                        required(
                                values,
                                "chapter"
                        ),
                        "chapter"
                );

        if (chapter != CHAPTER) {

            throw new SaveFormatException(
                    "Capitulo de save incompatível: "
                    + chapter
            );
        }

        ExplorationZone checkpoint =
                parseCheckpoint(
                        required(
                                values,
                                "checkpoint"
                        )
                );

        float health =
                parseHealth(
                        required(
                                values,
                                "health"
                        ),
                        hero.getMaxHealth()
                );

        EnumSet<KnowledgeTopic>
                learnedTopics =
                parseTopics(
                        required(
                                values,
                                "learnedTopics"
                        ),
                        "learnedTopics"
                );

        List<String> abilityIds =
                parseAbilityIds(
                        required(
                                values,
                                "abilities"
                        )
                );

        EnumSet<KnowledgeTopic>
                completedQuizzes =
                parseTopics(
                        required(
                                values,
                                "completedQuizzes"
                        ),
                        "completedQuizzes"
                );

        if (!learnedTopics
                .containsAll(
                        completedQuizzes
                )) {

            throw new SaveFormatException(
                    "O save possui prova concluida "
                    + "sem o respectivo conhecimento."
            );
        }

        boolean bossDefeated =
                parseBoolean(
                        required(
                                values,
                                "bossDefeated"
                        ),
                        "bossDefeated"
                );

        boolean fragmentObtained =
                parseBoolean(
                        required(
                                values,
                                "fragmentObtained"
                        ),
                        "fragmentObtained"
                );

        String neutralIonMetValue =
                values.get(
                        "neutralIonMet"
                );

        boolean neutralIonMet =
                neutralIonMetValue != null
                        ? parseBoolean(
                                neutralIonMetValue,
                                "neutralIonMet"
                        )
                        : false;

        String introValue = values.get("neutralBorderIntroSeen");
        boolean neutralBorderIntroSeen = introValue != null
                ? parseBoolean(introValue, "neutralBorderIntroSeen")
                : false;

        // Em saves antigos, quem já aprendeu com Élia não vê
        // novamente o aviso automático da entrada da trilha.
        String trailIntroValue = values.get("insulatorTrailIntroSeen");
        boolean insulatorTrailIntroSeen = trailIntroValue != null
                ? parseBoolean(trailIntroValue, "insulatorTrailIntroSeen")
                : learnedTopics.contains(KnowledgeTopic.KNOW_ELECTRIZATION);

        // Saves anteriores não registravam a conversa final desta região.
        String crossroadsEliaValue = values.get("crossroadsEliaConsulted");
        boolean crossroadsEliaConsulted = crossroadsEliaValue != null
                && parseBoolean(crossroadsEliaValue, "crossroadsEliaConsulted");
        if (crossroadsEliaConsulted
                && (!learnedTopics.contains(KnowledgeTopic.KNOW_FACTION_CONFLICT)
                    || !learnedTopics.contains(KnowledgeTopic.KNOW_CHARGE_CONSERVATION))) {
            throw new SaveFormatException(
                    "A conversa final com Élia exige Mara e a máquina estabilizada.");
        }

        boolean factionConflictResolved = parseBoolean(values.getOrDefault("factionConflictResolved", "false"), "factionConflictResolved");
        if (factionConflictResolved && !crossroadsEliaConsulted) {
            throw new SaveFormatException("Conflito resolvido sem a conversa final com Élia.");
        }

        // Ausentes em versões anteriores do save: nenhuma placa instalada.
        String placedValue = values.get("ceramicBridgePlatesPlaced");
        int ceramicBridgePlatesPlaced = placedValue == null
                ? 0 : parseInteger(placedValue, "ceramicBridgePlatesPlaced");

        String carryingValue = values.get("carryingCeramicPlate");
        boolean carryingCeramicPlate = carryingValue != null
                && parseBoolean(carryingValue, "carryingCeramicPlate");

        if (ceramicBridgePlatesPlaced < 0
                || ceramicBridgePlatesPlaced > ChapterProgress.CERAMIC_BRIDGE_PLATES
                || ceramicBridgePlatesPlaced + (carryingCeramicPlate ? 1 : 0)
                        > ChapterProgress.CERAMIC_BRIDGE_PLATES) {
            throw new SaveFormatException(
                    "Quantidade de placas de cerâmica inválida no save."
            );
        }

        // Campos opcionais para manter saves anteriores compatíveis.
        String monolithValue = values.get("monolithActivated");
        boolean monolithActivated = monolithValue != null
                && parseBoolean(monolithValue, "monolithActivated");

        Set<EnemyIntroType> seenEnemyIntros = parseEnemyIntros(values.getOrDefault("seenEnemyIntros", ""));
        Set<Integer> defeatedEnemyIds = parseEnemyIds(
                values.getOrDefault("defeatedEnemyIds", "")
        );

        if (fragmentObtained
                && !bossDefeated) {

            throw new SaveFormatException(
                    "O fragmento nao pode ter sido "
                    + "obtido antes da derrota do boss."
            );
        }

        /*
         * Somente depois de validar o arquivo inteiro
         * alteramos o estado real do jogo.
         */
        CoulombCorridorPuzzle corridor;
        if (saveVersion == 1) {
            boolean beyondValley = checkpoint.compareTo(ExplorationZone.COULOMB_VALLEY) > 0 || bossDefeated;
            corridor = beyondValley ? new CoulombCorridorPuzzle(true, 2, 3) : CoulombCorridorPuzzle.initial();
            if (beyondValley) learnedTopics.add(KnowledgeTopic.KNOW_COULOMB);
        } else {
            boolean briefed = parseBoolean(required(values, "coulombVectorMet"), "coulombVectorMet");
            int positive = parseInteger(required(values, "coulombPositiveDistance"), "coulombPositiveDistance");
            int negative = parseInteger(required(values, "coulombNegativeDistance"), "coulombNegativeDistance");
            if (briefed && !learnedTopics.contains(KnowledgeTopic.KNOW_COULOMB)) {
                throw new SaveFormatException("A conversa com Vetor exige o conceito de Coulomb.");
            }
            try {
                corridor = new CoulombCorridorPuzzle(briefed, positive, negative);
            } catch (IllegalArgumentException invalid) {
                throw new SaveFormatException(invalid.getMessage(), invalid);
            }
        }
        int crossed = 0;
        if (saveVersion >= 3) {
            String last = required(values, "plateauLastSector");
            if (!"NONE".equals(last)) {
                try {
                    crossed = Id.valueOf(last).ordinal() + 1;
                } catch (IllegalArgumentException invalid) {
                    throw new SaveFormatException("Setor do Planalto desconhecido: " + last, invalid);
                }
                if (!learnedTopics.contains(KnowledgeTopic.KNOW_FIELD)) {
                    throw new SaveFormatException("A travessia exige a orientação de Vetor.");
                }
            }
        } else if (checkpoint.compareTo(ExplorationZone.FIELD_PLATEAU) > 0 || bossDefeated
                || completedQuizzes.contains(KnowledgeTopic.KNOW_FIELD)) {
            learnedTopics.add(KnowledgeTopic.KNOW_FIELD);
            crossed = Id.values().length;
        }
        // Saves antigos já avançados não perdem a progressão; saves na própria região retomam a fala.
        boolean coulombDiscovery = parseBoolean(values.getOrDefault("coulombDiscoveryCompleted", Boolean.toString(corridor.stabilized() && (checkpoint.compareTo(ExplorationZone.COULOMB_VALLEY) > 0 || bossDefeated))), "coulombDiscoveryCompleted");
        boolean fieldDiscovery = parseBoolean(values.getOrDefault("fieldDiscoveryCompleted", Boolean.toString(crossed == Id.values().length && (checkpoint.compareTo(ExplorationZone.FIELD_PLATEAU) > 0 || bossDefeated))), "fieldDiscoveryCompleted");
        if ((coulombDiscovery && !corridor.stabilized()) || (fieldDiscovery && crossed != Id.values().length)) throw new SaveFormatException("Descoberta narrativa sem desafio concluído.");
        java.util.EnumSet<KnowledgeTopic> rewardDialogues = java.util.EnumSet.noneOf(KnowledgeTopic.class);
        KnowledgeTopic[] rewardTopics = {KnowledgeTopic.KNOW_CHARGE_SIGNS, KnowledgeTopic.KNOW_FIELD, KnowledgeTopic.KNOW_POTENTIAL};
        ExplorationZone[] rewardZones = {ExplorationZone.FACTION_CROSSROADS, ExplorationZone.FIELD_PLATEAU, ExplorationZone.EQUIPOTENTIAL_RUINS};
        for (int i = 0; i < rewardTopics.length; i++) {
            KnowledgeTopic topic = rewardTopics[i];
            String key = "rewardDialogue_" + topic.name();
            boolean done = parseBoolean(values.getOrDefault(key, Boolean.toString(completedQuizzes.contains(topic) && (checkpoint.compareTo(rewardZones[i]) > 0 || bossDefeated))), key);
            if (done && !completedQuizzes.contains(topic)) throw new SaveFormatException("Orientação de habilidade sem aprovação.");
            if (done) rewardDialogues.add(topic);
        }
        // Campos opcionais mantêm a compatibilidade com saves anteriores da versão 3.
        int seals = values.containsKey("ruinsSealsCompleted")
                ? parseInteger(values.get("ruinsSealsCompleted"), "ruinsSealsCompleted")
                : (completedQuizzes.contains(KnowledgeTopic.KNOW_POTENTIAL) ? 2 : 0);
        ChargeType savedCharge;
        try { savedCharge = ChargeType.valueOf(values.getOrDefault("heroCharge", "NEUTRAL")); }
        catch (IllegalArgumentException ex) { throw new SaveFormatException("Carga inválida do herói."); }
        boolean coulombMonolith = parseBoolean(values.getOrDefault("coulombMonolithActivated", "false"), "coulombMonolithActivated");
        boolean ruinsMonolith = parseBoolean(values.getOrDefault("ruinsMonolithActivated", "false"), "ruinsMonolithActivated");
        if (seals < 0 || seals > 2 || (seals > 0 && !learnedTopics.contains(KnowledgeTopic.KNOW_POTENTIAL))
                || (ruinsMonolith && seals != 2)
                || (completedQuizzes.contains(KnowledgeTopic.KNOW_POTENTIAL) && seals != 2)) {
            throw new SaveFormatException("Progresso inválido dos selos das Ruínas.");
        }
        // Saves antigos que já seguiram para a Câmara não precisam voltar para Sera.
        boolean ruinsDiscovery = parseBoolean(values.getOrDefault("ruinsDiscoveryCompleted", Boolean.toString(seals == 2 && (checkpoint.compareTo(ExplorationZone.EQUIPOTENTIAL_RUINS) > 0 || bossDefeated || fragmentObtained))), "ruinsDiscoveryCompleted");
        if (ruinsDiscovery && (seals != 2 || !learnedTopics.contains(KnowledgeTopic.KNOW_POTENTIAL))) throw new SaveFormatException("Descoberta de Sera sem selos restaurados.");
        boolean chapterCompleted = saveVersion < 4 ? fragmentObtained
                : parseBoolean(required(values, "chapterCompleted"), "chapterCompleted");
        boolean chamberMonolith = saveVersion >= 4
                && parseBoolean(required(values, "chamberMonolithActivated"), "chamberMonolithActivated");
        boolean finalExit = saveVersion >= 5
                ? parseBoolean(required(values, "finalWhiteExitCrossed"), "finalWhiteExitCrossed") : chapterCompleted;
        boolean sanctuaryIntro = saveVersion >= 5
                && parseBoolean(required(values, "sanctuaryIntroSeen"), "sanctuaryIntroSeen");
        boolean guardianIntro = parseBoolean(values.getOrDefault("guardianIntroSeen", Boolean.toString(bossDefeated)), "guardianIntroSeen");
        boolean guardianAftermath = parseBoolean(values.getOrDefault("guardianAftermathSeen", Boolean.toString(bossDefeated && (fragmentObtained || checkpoint == ExplorationZone.FRAGMENT_VAULT))), "guardianAftermathSeen");
        boolean fragmentRecovery = parseBoolean(values.getOrDefault("fragmentRecoverySeen", Boolean.toString(finalExit)), "fragmentRecoverySeen");
        int endingDialogues = parseInteger(values.getOrDefault("endingDialoguesCompleted", chapterCompleted ? "3" : "0"), "endingDialoguesCompleted");
        if ((guardianAftermath && !bossDefeated) || (fragmentRecovery && !fragmentObtained) || endingDialogues < 0 || endingDialogues > 3 || (endingDialogues > 0 && !finalExit)) throw new SaveFormatException("Progresso narrativo final inválido.");
        if ((finalExit && !fragmentObtained) || (chapterCompleted && !finalExit))
            throw new SaveFormatException("Saída final incompatível com progresso do capítulo.");
        if (chapterCompleted && !fragmentObtained) {
            throw new SaveFormatException("Capítulo concluído sem Fragmento.");
        }
        if (bossDefeated && !fragmentObtained && checkpoint != ExplorationZone.FRAGMENT_VAULT)
            checkpoint = ExplorationZone.FRAGMENT_CHAMBER;
        if (fragmentObtained) checkpoint = ExplorationZone.FRAGMENT_VAULT;
        if (!bossDefeated && checkpoint == ExplorationZone.FRAGMENT_VAULT)
            checkpoint = ExplorationZone.FRAGMENT_CHAMBER;
        progress.restoreFromSave(
                checkpoint,
                learnedTopics,
                completedQuizzes,
                bossDefeated,
                fragmentObtained,
                neutralIonMet,
                neutralBorderIntroSeen,
                insulatorTrailIntroSeen,
                ceramicBridgePlatesPlaced,
                carryingCeramicPlate,
                monolithActivated,
                defeatedEnemyIds
        );

        progress.restoreSeenEnemyIntros(seenEnemyIntros);
        progress.restoreChamber(chapterCompleted, chamberMonolith);
        progress.restoreSanctuary(finalExit, chapterCompleted, sanctuaryIntro);
        // A conclusão histórica do capítulo é preservada mesmo se o contador antigo era incompleto.
        progress.restoreEndingNarrative(guardianAftermath, fragmentRecovery, chapterCompleted ? 3 : endingDialogues);
        if (guardianIntro || bossDefeated) progress.markGuardianIntroSeen();
        progress.restoreRuins(seals, ruinsMonolith);
        progress.restoreCoulombMonolith(coulombMonolith);
        if (ruinsDiscovery) progress.completeRuinsDiscovery();
        progress.restoreCorridor(corridor);
        for (int i = 0; i < crossed; i++) progress.completeFieldSector(Id.values()[i]);
        if (crossroadsEliaConsulted) {
            progress.markCrossroadsEliaConsulted();
        }
        if (factionConflictResolved) progress.resolveFactionConflict();
        if (coulombDiscovery) progress.completeCoulombDiscovery();
        if (fieldDiscovery) progress.completeFieldDiscovery();
        for (KnowledgeTopic topic : rewardDialogues) progress.completeRewardDialogue(topic);

        hero.clearAbilities();

        boolean equipFirst =
                true;

        for (String abilityId
                : abilityIds) {

            Ability ability =
                    AbilityRegistry.get(
                            abilityId
                    );

            hero.learnAbility(
                    ability,
                    equipFirst
            );

            equipFirst = false;
        }

        hero.setHealth(
                health
        );
        hero.setChargeType(savedCharge);
    }

    private Map<String, String>
            readValues()
            throws IOException,
            SaveFormatException {

        Map<String, String> values =
                new LinkedHashMap<>();

        List<String> lines =
                Files.readAllLines(
                        savePath,
                        StandardCharsets.UTF_8
                );

        for (String rawLine
                : lines) {

            String line =
                    rawLine.trim();

            if (line.isEmpty()
                    || line.startsWith("#")) {

                continue;
            }

            int separator =
                    line.indexOf('=');

            if (separator <= 0) {

                throw new SaveFormatException(
                        "Linha de save invalida: "
                        + line
                );
            }

            String key =
                    line.substring(
                            0,
                            separator
                    ).trim();

            String value =
                    line.substring(
                            separator + 1
                    ).trim();

            if (values.containsKey(
                    key
            )) {

                throw new SaveFormatException(
                        "Chave duplicada no save: "
                        + key
                );
            }

            values.put(
                    key,
                    value
            );
        }

        return values;
    }

    private String required(
            Map<String, String> values,
            String key)
            throws SaveFormatException {

        if (!values.containsKey(
                key
        )) {

            throw new SaveFormatException(
                    "Campo obrigatorio ausente: "
                    + key
            );
        }

        return values.get(
                key
        );
    }

    private int parseInteger(
            String value,
            String field)
            throws SaveFormatException {

        try {

            return Integer.parseInt(
                    value
            );

        } catch (NumberFormatException exception) {

            throw new SaveFormatException(
                    "Valor inteiro invalido em "
                    + field
                    + ": "
                    + value,
                    exception
            );
        }
    }

    private float parseHealth(
            String value,
            float maxHealth)
            throws SaveFormatException {

        try {

            float health =
                    Float.parseFloat(
                            value
                    );

            if (!Float.isFinite(health)
                    || health <= 0.0f
                    || health > maxHealth) {

                throw new SaveFormatException(
                        "Vida invalida no save: "
                        + value
                );
            }

            return health;

        } catch (NumberFormatException exception) {

            throw new SaveFormatException(
                    "Vida invalida no save: "
                    + value,
                    exception
            );
        }
    }

    private ExplorationZone
            parseCheckpoint(
                    String value)
            throws SaveFormatException {

        try {

            return ExplorationZone
                    .valueOf(value);

        } catch (IllegalArgumentException exception) {

            throw new SaveFormatException(
                    "Checkpoint desconhecido: "
                    + value,
                    exception
            );
        }
    }

    private EnumSet<KnowledgeTopic>
            parseTopics(
                    String value,
                    String field)
            throws SaveFormatException {

        EnumSet<KnowledgeTopic> topics =
                EnumSet.noneOf(
                        KnowledgeTopic.class
                );

        if (value.isBlank()) {

            return topics;
        }

        String[] parts =
                value.split(",");

        for (String part
                : parts) {

            String topicName =
                    part.trim();

            if (topicName.isEmpty()) {

                continue;
            }

            try {

                topics.add(
                        KnowledgeTopic
                                .valueOf(
                                        topicName
                                )
                );

            } catch (IllegalArgumentException exception) {

                throw new SaveFormatException(
                        "Topico desconhecido em "
                        + field
                        + ": "
                        + topicName,
                        exception
                );
            }
        }

        return topics;
    }

    private List<String>
            parseAbilityIds(
                    String value)
            throws SaveFormatException {

        List<String> abilityIds =
                new ArrayList<>();

        Set<String> foundIds =
                new HashSet<>();

        if (value.isBlank()) {

            return abilityIds;
        }

        String[] parts =
                value.split(",");

        for (String part
                : parts) {

            String id =
                    part.trim();

            if (id.isEmpty()) {

                continue;
            }

            if (!AbilityRegistry.contains(
                    id
            )) {

                throw new SaveFormatException(
                        "Habilidade desconhecida: "
                        + id
                );
            }

            if (!foundIds.add(
                    id
            )) {

                throw new SaveFormatException(
                        "Habilidade duplicada no save: "
                        + id
                );
            }

            abilityIds.add(
                    id
            );
        }

        return abilityIds;
    }

    private boolean parseBoolean(
            String value,
            String field)
            throws SaveFormatException {

        if ("true".equalsIgnoreCase(
                value
        )) {

            return true;
        }

        if ("false".equalsIgnoreCase(
                value
        )) {

            return false;
        }

        throw new SaveFormatException(
                "Valor booleano invalido em "
                + field
                + ": "
                + value
        );
    }

    private Set<EnemyIntroType> parseEnemyIntros(String value) throws SaveFormatException {
        EnumSet<EnemyIntroType> types = EnumSet.noneOf(EnemyIntroType.class);
        if (value.isBlank()) return types;
        for (String part : value.split(",", -1)) {
            try {
                if (!types.add(EnemyIntroType.valueOf(part.trim())))
                    throw new IllegalArgumentException("Tipo repetido");
            } catch (IllegalArgumentException ex) {
                throw new SaveFormatException("Tipo de encontro introdutório inválido: " + part);
            }
        }
        return types;
    }

    private Set<Integer> parseEnemyIds(String value)
            throws SaveFormatException {
        Set<Integer> ids = new HashSet<>();
        if (value.isBlank()) {
            return ids;
        }
        for (String part : value.split(",")) {
            int id = parseInteger(part.trim(), "defeatedEnemyIds");
            if (id <= 0 || !ids.add(id)) {
                throw new SaveFormatException(
                        "ID duplicado ou inválido em defeatedEnemyIds: " + id);
            }
        }
        return ids;
    }

    private String joinEnemyIds(Set<Integer> ids) {
        StringJoiner joiner = new StringJoiner(",");
        for (Integer id : new java.util.TreeSet<>(ids)) {
            joiner.add(Integer.toString(id));
        }
        return joiner.toString();
    }

    private String joinTopics(
            Set<KnowledgeTopic> topics) {

        StringJoiner joiner =
                new StringJoiner(",");

        for (KnowledgeTopic topic
                : topics) {

            joiner.add(
                    topic.name()
            );
        }

        return joiner.toString();
    }

    private String joinAbilities(
            List<Ability> abilities)
            throws SaveFormatException {

        StringJoiner joiner =
                new StringJoiner(",");

        for (Ability ability
                : abilities) {

            try {

                joiner.add(
                        AbilityRegistry
                                .getId(
                                        ability
                                )
                );

            } catch (IllegalArgumentException exception) {

                throw new SaveFormatException(
                        "Existe uma habilidade "
                        + "nao registrada no Hero.",
                        exception
                );
            }
        }

        return joiner.toString();
    }
}