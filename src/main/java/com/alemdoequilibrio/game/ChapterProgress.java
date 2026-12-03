package com.alemdoequilibrio.game;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class ChapterProgress {

    public static final int CERAMIC_BRIDGE_PLATES = 9;

    private int ceramicBridgePlatesPlaced;

    private boolean carryingCeramicPlate;

    private boolean monolithActivated;

    private final Set<Integer> defeatedEnemyIds;
    private final EnumSet<EnemyIntroType> seenEnemyIntros = EnumSet.noneOf(EnemyIntroType.class);

    public boolean hasSeenEnemyIntro(EnemyIntroType type) { return seenEnemyIntros.contains(type); }
    public boolean markEnemyIntroSeen(EnemyIntroType type) { return seenEnemyIntros.add(type); }
    public Set<EnemyIntroType> getSeenEnemyIntros() { return Set.copyOf(seenEnemyIntros); }
    public void restoreSeenEnemyIntros(Set<EnemyIntroType> types) {
        seenEnemyIntros.clear();
        seenEnemyIntros.addAll(types);
    }

    private final EnumSet<KnowledgeTopic>
            learnedTopics;

    private final EnumSet<KnowledgeTopic>
            completedQuizzes;

    private ExplorationZone checkpoint;

    private boolean bossDefeated;

    private boolean fragmentObtained;
    private boolean chapterCompleted;
    private boolean finalWhiteExitCrossed;
    private boolean sanctuaryIntroSeen;
    private boolean chamberMonolithActivated;

    private boolean neutralIonMet;

    private boolean neutralBorderIntroSeen;

    private boolean insulatorTrailIntroSeen;
    private boolean crossroadsEliaConsulted;
    private boolean factionConflictResolved;
    private boolean coulombDiscoveryCompleted, fieldDiscoveryCompleted;
    private boolean guardianIntroSeen, guardianAftermathSeen, fragmentRecoverySeen;
    public boolean hasSeenGuardianIntro() { return guardianIntroSeen; }
    public boolean markGuardianIntroSeen() {
        if (guardianIntroSeen) return false;
        guardianIntroSeen = true;
        return true;
    }
    private int endingDialoguesCompleted;

    public boolean hasSeenGuardianAftermath() { return guardianAftermathSeen; }
    public boolean markGuardianAftermathSeen() {
        if (!bossDefeated || guardianAftermathSeen) return false;
        guardianAftermathSeen = true; return true;
    }
    public boolean hasSeenFragmentRecovery() { return fragmentRecoverySeen; }
    public boolean markFragmentRecoverySeen() {
        if (!fragmentObtained || fragmentRecoverySeen) return false;
        fragmentRecoverySeen = true; return true;
    }
    public int getEndingDialoguesCompleted() { return endingDialoguesCompleted; }
    public boolean completeEndingDialogue(int index) {
        if (!finalWhiteExitCrossed || index != endingDialoguesCompleted || index >= 3) return false;
        endingDialoguesCompleted++; return true;
    }
    public void restoreEndingNarrative(boolean guardian, boolean fragment, int ending) {
        if ((guardian && !bossDefeated) || (fragment && !fragmentObtained) || ending < 0 || ending > 3
                || (ending > 0 && !finalWhiteExitCrossed)) throw new IllegalArgumentException("Progresso narrativo final inválido");
        guardianAftermathSeen = guardian; fragmentRecoverySeen = fragment; endingDialoguesCompleted = ending;
    }
    private final java.util.EnumSet<KnowledgeTopic> rewardDialoguesCompleted = java.util.EnumSet.noneOf(KnowledgeTopic.class);

    public boolean hasCompletedCoulombDiscovery() { return coulombDiscoveryCompleted; }
    public boolean completeCoulombDiscovery() {
        if (!corridor.stabilized() || coulombDiscoveryCompleted) return false;
        coulombDiscoveryCompleted = true; return true;
    }
    public boolean hasCompletedFieldDiscovery() { return fieldDiscoveryCompleted; }
    public boolean completeFieldDiscovery() {
        if (!crossedPlateau() || fieldDiscoveryCompleted) return false;
        fieldDiscoveryCompleted = true; return true;
    }
    public boolean hasCompletedRewardDialogue(KnowledgeTopic topic) { return rewardDialoguesCompleted.contains(topic); }
    public boolean completeRewardDialogue(KnowledgeTopic topic) {
        return hasCompletedQuiz(topic) && rewardDialoguesCompleted.add(topic);
    }


    public boolean isFactionConflictResolved() { return factionConflictResolved; }
    public boolean resolveFactionConflict() {
        if (!crossroadsEliaConsulted || factionConflictResolved) return false;
        factionConflictResolved = true;
        return true;
    }

    /** Reinicia apenas os inimigos; a vitória do chefe tem estado próprio. */
    public void resetDefeatedEnemiesAfterDeath() {
        defeatedEnemyIds.clear();
    }

    private CoulombCorridorPuzzle corridor = CoulombCorridorPuzzle.initial();

    private boolean ruinsDiscoveryCompleted;
    public boolean hasCompletedRuinsDiscovery() { return ruinsDiscoveryCompleted; }
    /** Chamado após a última fala de Sera, nunca pela ativação dos selos. */
    public boolean completeRuinsDiscovery() {
        if (!ruinsStabilized() || !hasLearned(KnowledgeTopic.KNOW_POTENTIAL) || ruinsDiscoveryCompleted) return false;
        ruinsDiscoveryCompleted = true;
        return true;
    }

    private int ruinsSealsCompleted;
    private boolean ruinsMonolithActivated;
    public int getRuinsSealsCompleted() { return ruinsSealsCompleted; }
    public boolean ruinsStabilized() { return ruinsSealsCompleted == 2; }
    public boolean completeRuinsSeal(int pair) {
        if (!hasLearned(KnowledgeTopic.KNOW_POTENTIAL) || pair != ruinsSealsCompleted || pair >= 2) return false;
        ruinsSealsCompleted++;
        reachCheckpoint(ExplorationZone.EQUIPOTENTIAL_RUINS);
        return true;
    }
    public boolean isRuinsMonolithActivated() { return ruinsMonolithActivated; }
    public boolean activateRuinsMonolith() {
        if (!ruinsStabilized()) return false;
        reachCheckpoint(ExplorationZone.EQUIPOTENTIAL_RUINS);
        if (ruinsMonolithActivated) return false;
        ruinsMonolithActivated = true;
        return true;
    }
    public void restoreRuins(int completed, boolean monolith) {
        if (completed < 0 || completed > 2 || (completed > 0 && !hasLearned(KnowledgeTopic.KNOW_POTENTIAL))
                || (monolith && completed != 2)) throw new IllegalArgumentException("Progresso inválido das Ruínas");
        ruinsSealsCompleted = completed;
        ruinsMonolithActivated = monolith;
    }

    private boolean coulombMonolithActivated;
    public boolean isCoulombMonolithActivated() { return coulombMonolithActivated; }
    public boolean activateCoulombMonolith() {
        reachCheckpoint(ExplorationZone.COULOMB_VALLEY);
        if (coulombMonolithActivated) return false;
        coulombMonolithActivated = true;
        return true;
    }
    public void restoreCoulombMonolith(boolean activated) { coulombMonolithActivated = activated; }

    private int fieldSectorsCompleted;

    public int getFieldSectorsCompleted() { return fieldSectorsCompleted; }

    public boolean completeFieldSector(PlanaltoFieldMechanics.Id id) {
        if (!hasLearned(KnowledgeTopic.KNOW_FIELD) || id.ordinal() != fieldSectorsCompleted) return false;
        fieldSectorsCompleted++;
        if (crossedPlateau()) learn(KnowledgeTopic.KNOW_SUPERPOSITION);
        return true;
    }

    public boolean crossedPlateau() {
        return fieldSectorsCompleted == PlanaltoSectors.ALL.size();
    }

    public CoulombCorridorPuzzle getCorridor() {
        return corridor;
    }

    public void restoreCorridor(CoulombCorridorPuzzle restored) {
        corridor = java.util.Objects.requireNonNull(restored);
    }

    void meetCoulombVector() {
        if (!corridor.briefed()) corridor = new CoulombCorridorPuzzle(true, 1, 1);
        learn(KnowledgeTopic.KNOW_COULOMB);
    }

    void moveCoulombPylon(CoulombCorridorPuzzle.Rail rail, int step) {
        // A interação do jogo é unidirecional; pares já seguros permanecem fixos.
        if (step == 1 && !corridor.isSafe(rail)) corridor = corridor.move(rail, 1);
    }

    public ChapterProgress() {

        learnedTopics =
                EnumSet.noneOf(
                        KnowledgeTopic.class
                );

        completedQuizzes =
                EnumSet.noneOf(
                        KnowledgeTopic.class
                );

        checkpoint =
                ExplorationZone
                        .NEUTRAL_BORDER;

        bossDefeated = false;

        fragmentObtained = false;

        neutralIonMet = false;

        neutralBorderIntroSeen = false;

        insulatorTrailIntroSeen = false;

        ceramicBridgePlatesPlaced = 0;
        carryingCeramicPlate = false;

        monolithActivated = false;
        defeatedEnemyIds = new HashSet<>();
    }

    /** A conversa final com Élia só conta depois de Mara e da máquina. */
    public boolean markCrossroadsEliaConsulted() {
        if (crossroadsEliaConsulted
                || !hasLearned(KnowledgeTopic.KNOW_FACTION_CONFLICT)
                || !hasLearned(KnowledgeTopic.KNOW_CHARGE_CONSERVATION)) {
            return false;
        }
        crossroadsEliaConsulted = true;
        return true;
    }

    public boolean hasConsultedCrossroadsElia() {
        return crossroadsEliaConsulted;
    }

    /** Ativa apenas uma vez a recuperação e o checkpoint do monólito. */
    public boolean activateMonolithCheckpoint() {
        if (monolithActivated) {
            return false;
        }
        monolithActivated = true;
        checkpoint = ExplorationZone.INSULATOR_TRAIL;
        return true;
    }

    public boolean isMonolithActivated() {
        return monolithActivated;
    }

    public boolean markEnemyDefeated(int enemyId) {
        if (enemyId <= 0) {
            throw new IllegalArgumentException("ID de inimigo inválido.");
        }
        return defeatedEnemyIds.add(enemyId);
    }

    public Set<Integer> getDefeatedEnemyIds() {
        return Set.copyOf(defeatedEnemyIds);
    }

    /** Coleta uma placa por viagem, respeitando o estoque finito. */
    public boolean pickUpCeramicPlate() {
        if (carryingCeramicPlate || getRemainingCeramicPlates() == 0) {
            return false;
        }

        carryingCeramicPlate = true;
        return true;
    }

    /** Consome a placa carregada e conclui mais uma parte da ponte. */
    public boolean installCeramicPlate() {
        if (!carryingCeramicPlate
                || ceramicBridgePlatesPlaced >= CERAMIC_BRIDGE_PLATES) {
            return false;
        }

        ceramicBridgePlatesPlaced++;
        carryingCeramicPlate = false;
        return true;
    }

    public int getBridgePlatesPlaced() {
        return ceramicBridgePlatesPlaced;
    }

    public boolean isCarryingCeramicPlate() {
        return carryingCeramicPlate;
    }

    public boolean isCeramicBridgeComplete() {
        return ceramicBridgePlatesPlaced == CERAMIC_BRIDGE_PLATES;
    }

    public int getRemainingCeramicPlates() {
        return CERAMIC_BRIDGE_PLATES - ceramicBridgePlatesPlaced
                - (carryingCeramicPlate ? 1 : 0);
    }

    public void learn(
            KnowledgeTopic topic) {

        if (topic == null) {

            throw new IllegalArgumentException(
                    "O topico nao pode ser nulo."
            );
        }

        learnedTopics.add(topic);
    }

    public boolean hasLearned(
            KnowledgeTopic topic) {

        return learnedTopics
                .contains(topic);
    }

    public Set<KnowledgeTopic>
            getLearnedTopics() {

        return Set.copyOf(
                learnedTopics
        );
    }

    public void completeQuiz(
            KnowledgeTopic topic) {

        if (topic == null) {

            throw new IllegalArgumentException(
                    "O topico do quiz nao pode ser nulo."
            );
        }

        completedQuizzes.add(topic);
    }

    public boolean hasCompletedQuiz(
            KnowledgeTopic topic) {

        return completedQuizzes
                .contains(topic);
    }

    public Set<KnowledgeTopic>
            getCompletedQuizzes() {

        return Set.copyOf(
                completedQuizzes
        );
    }

    public boolean reachCheckpoint(
            ExplorationZone zone) {

        if (zone == null) {

            throw new IllegalArgumentException(
                    "O checkpoint nao pode ser nulo."
            );
        }

        if (checkpoint == zone) {

            return false;
        }

        checkpoint = zone;

        return true;
    }

    public ExplorationZone
            getCheckpoint() {

        return checkpoint;
    }

    public void markBossDefeated() {

        bossDefeated = true;
    }

    public boolean isBossDefeated() {

        return bossDefeated;
    }

    public void markFragmentObtained() {
        recoverFragment();
    }

    public boolean recoverFragment() {
        if (!bossDefeated || fragmentObtained) return false;
        fragmentObtained = true;
        reachCheckpoint(ExplorationZone.FRAGMENT_VAULT);
        return true;
    }

    public boolean hasCrossedFinalWhiteExit() { return finalWhiteExitCrossed; }
    public boolean hasSeenSanctuaryIntro() { return sanctuaryIntroSeen; }
    public void markSanctuaryIntroSeen() { sanctuaryIntroSeen = true; }

    public boolean crossFinalWhiteExit() {
        if (!bossDefeated || !fragmentObtained || finalWhiteExitCrossed) return false;
        finalWhiteExitCrossed = true;
        reachCheckpoint(ExplorationZone.FRAGMENT_VAULT);
        return true;
    }

    public boolean completeChapter() {
        if (!bossDefeated || !fragmentObtained || !finalWhiteExitCrossed || endingDialoguesCompleted != 3 || chapterCompleted) return false;
        chapterCompleted = true;
        return true;
    }

    public boolean isChapterCompleted() { return chapterCompleted; }
    public boolean isChamberMonolithActivated() { return chamberMonolithActivated; }
    public boolean activateChamberMonolith() {
        if (chamberMonolithActivated) return false;
        if (!fragmentObtained) reachCheckpoint(ExplorationZone.FRAGMENT_CHAMBER);
        chamberMonolithActivated = true;
        return true;
    }
    public void restoreChamber(boolean completed, boolean monolith) {
        if (completed && !fragmentObtained) throw new IllegalArgumentException("Capítulo sem Fragmento");
        restoreSanctuary(completed, completed, false);
        chamberMonolithActivated = monolith;
    }

    public void restoreSanctuary(boolean exitCrossed, boolean completed, boolean introSeen) {
        if ((exitCrossed && (!bossDefeated || !fragmentObtained)) || (completed && !exitCrossed))
            throw new IllegalArgumentException("Progresso inválido do santuário");
        finalWhiteExitCrossed = exitCrossed;
        chapterCompleted = completed;
        sanctuaryIntroSeen = introSeen;
    }

    public boolean hasFragmentObtained() {

        return fragmentObtained;
    }

    public void markNeutralIonMet() {

        neutralIonMet = true;
    }

    public boolean hasMetNeutralIon() {

        return neutralIonMet;
    }

    public void markNeutralBorderIntroSeen() {
        neutralBorderIntroSeen = true;
    }

    public boolean hasSeenNeutralBorderIntro() {
        return neutralBorderIntroSeen;
    }

    public void markInsulatorTrailIntroSeen() {
        insulatorTrailIntroSeen = true;
    }

    public boolean hasSeenInsulatorTrailIntro() {
        return insulatorTrailIntroSeen;
    }

    /**
     * Mantém compatibilidade com chamadas antigas que não
     * armazenavam o encontro com Íon.
     */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained) {

        restoreFromSave(
                checkpoint,
                learnedTopics,
                completedQuizzes,
                bossDefeated,
                fragmentObtained,
                false
        );
    }

    /**
     * Restaura o progresso validado pelo SaveManager.
     */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained,
            boolean neutralIonMet) {

        restoreFromSave(
                checkpoint,
                learnedTopics,
                completedQuizzes,
                bossDefeated,
                fragmentObtained,
                neutralIonMet,
                false
        );
    }

    /** Inclui a introdução da Fronteira Neutra no progresso persistido. */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained,
            boolean neutralIonMet,
            boolean neutralBorderIntroSeen) {

        restoreFromSave(
                checkpoint,
                learnedTopics,
                completedQuizzes,
                bossDefeated,
                fragmentObtained,
                neutralIonMet,
                neutralBorderIntroSeen,
                false
        );
    }

    /** Restaura as duas introduções, mantendo os saves antigos válidos. */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained,
            boolean neutralIonMet,
            boolean neutralBorderIntroSeen,
            boolean insulatorTrailIntroSeen) {

        restoreFromSave(
                checkpoint,
                learnedTopics,
                completedQuizzes,
                bossDefeated,
                fragmentObtained,
                neutralIonMet,
                neutralBorderIntroSeen,
                insulatorTrailIntroSeen,
                0,
                false
        );
    }

    /** Mantém compatibilidade com o estado anterior. */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained,
            boolean neutralIonMet,
            boolean neutralBorderIntroSeen,
            boolean insulatorTrailIntroSeen,
            int ceramicBridgePlatesPlaced,
            boolean carryingCeramicPlate) {

        restoreFromSave(
                checkpoint, learnedTopics, completedQuizzes,
                bossDefeated, fragmentObtained, neutralIonMet,
                neutralBorderIntroSeen, insulatorTrailIntroSeen,
                ceramicBridgePlatesPlaced, carryingCeramicPlate,
                false, Set.of()
        );
    }

    /** Restaura monólito, combate e construção no mesmo save. */
    public void restoreFromSave(
            ExplorationZone checkpoint,
            Set<KnowledgeTopic> learnedTopics,
            Set<KnowledgeTopic> completedQuizzes,
            boolean bossDefeated,
            boolean fragmentObtained,
            boolean neutralIonMet,
            boolean neutralBorderIntroSeen,
            boolean insulatorTrailIntroSeen,
            int ceramicBridgePlatesPlaced,
            boolean carryingCeramicPlate,
            boolean monolithActivated,
            Set<Integer> defeatedEnemyIds) {

        if (defeatedEnemyIds == null
                || defeatedEnemyIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("IDs de inimigos inválidos.");
        }

        if (ceramicBridgePlatesPlaced < 0
                || ceramicBridgePlatesPlaced > CERAMIC_BRIDGE_PLATES
                || ceramicBridgePlatesPlaced + (carryingCeramicPlate ? 1 : 0)
                        > CERAMIC_BRIDGE_PLATES) {
            throw new IllegalArgumentException(
                    "Quantidade inválida de cerâmica no save."
            );
        }

        if (checkpoint == null
                || learnedTopics == null
                || completedQuizzes == null) {

            throw new IllegalArgumentException(
                    "Os dados restaurados nao podem ser nulos."
            );
        }

        ruinsDiscoveryCompleted = false;
        ruinsSealsCompleted = 0;
        ruinsMonolithActivated = false;
        fieldSectorsCompleted = 0;
        corridor = CoulombCorridorPuzzle.initial();
        this.crossroadsEliaConsulted = false;
        this.factionConflictResolved = false;
        coulombDiscoveryCompleted = false;
        fieldDiscoveryCompleted = false;
        guardianIntroSeen = false;
        guardianAftermathSeen = false;
        fragmentRecoverySeen = false;
        endingDialoguesCompleted = 0;
        rewardDialoguesCompleted.clear();
        this.learnedTopics.clear();

        this.learnedTopics.addAll(
                learnedTopics
        );

        this.completedQuizzes.clear();

        this.completedQuizzes.addAll(
                completedQuizzes
        );

        this.checkpoint =
                checkpoint;

        this.bossDefeated =
                bossDefeated;

        this.fragmentObtained =
                fragmentObtained;
        chapterCompleted = false;
        finalWhiteExitCrossed = false;
        sanctuaryIntroSeen = false;
        chamberMonolithActivated = false;

        this.neutralIonMet =
                neutralIonMet;

        this.neutralBorderIntroSeen =
                neutralBorderIntroSeen;

        this.insulatorTrailIntroSeen =
                insulatorTrailIntroSeen;

        this.ceramicBridgePlatesPlaced = ceramicBridgePlatesPlaced;
        this.carryingCeramicPlate = carryingCeramicPlate;

        this.monolithActivated = monolithActivated;
        this.defeatedEnemyIds.clear();
        this.defeatedEnemyIds.addAll(defeatedEnemyIds);
        seenEnemyIntros.clear();
    }
}
