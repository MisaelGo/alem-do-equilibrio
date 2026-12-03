package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ResourceManager;
import javafx.scene.media.MediaPlayer;

/** Uma trilha por vez; arquivos opcionais não impedem a execução do jogo. */
public final class Soundtrack {
    public static final String NEUTRAL = "/audio/music_01_neutral.mp3";
    public static final String INSULATORS = "/audio/music_02_insulators.mp3";
    public static final String CROSSROADS = "/audio/music_03_crossroads.mp3";
    public static final String COULOMB = "/audio/music_04_coulomb.mp3";
    public static final String FIELD = "/audio/music_05_field.mp3";
    public static final String RUINS = "/audio/music_06_ruins.mp3";
    public static final String BOSS = "/audio/music_07_boss.mp3";
    public static final String ENDING = "/audio/music_08_ending.mp3";
    public static final String PROLOGUE = "/audio/music_prologue.mp3";
    public static final String MACHINE = "/audio/music_machine.mp3";
    public static final String BATTLE = "/audio/music_battle.mp3";
    public static final String CHAMBER = "/audio/music_chamber.mp3";
    public static final String VICTORY = "/audio/music_victory.mp3";
    public static final String OLD_NEUTRAL = "/audio/zone_neutral_suspense.mp3";
    public static final String OLD_INSULATORS = "/audio/trilha_isolantes_trilha.mp3";
    public static final String OLD_POSITIVE = "/audio/prologue_positive_theme.mp3";

    private final ResourceManager resources;
    private MediaPlayer player;
    private String current;

    public Soundtrack(ResourceManager resources) {
        this.resources = java.util.Objects.requireNonNull(resources);
    }

    public static String forZone(ExplorationZone zone) {
        return switch (zone) {
            case NEUTRAL_BORDER -> NEUTRAL;
            case INSULATOR_TRAIL -> INSULATORS;
            case FACTION_CROSSROADS -> CROSSROADS;
            case COULOMB_VALLEY -> COULOMB;
            case FIELD_PLATEAU -> FIELD;
            case EQUIPOTENTIAL_RUINS -> RUINS;
            case FRAGMENT_CHAMBER -> CHAMBER;
            case FRAGMENT_VAULT -> ENDING;
        };
    }

    public static String fallbackForZone(ExplorationZone zone) {
        return switch (zone) {
            case NEUTRAL_BORDER -> OLD_NEUTRAL;
            case INSULATOR_TRAIL -> OLD_INSULATORS;
            default -> null;
        };
    }

    public static MediaPlayer create(ResourceManager resources, String path,
            String fallback, double volume, boolean loop) {
        for (String candidate : new String[]{path, fallback}) {
            if (candidate == null) continue;
            MediaPlayer result = null;
            try {
                result = new MediaPlayer(resources.getMedia(candidate));
                result.setVolume(volume);
                result.setCycleCount(loop ? MediaPlayer.INDEFINITE : 1);
                return result;
            } catch (RuntimeException ex) {
                if (result != null) result.dispose();
                System.err.println("Trilha indisponível: " + candidate);
            }
        }
        return null;
    }

    public void play(String path, String fallback, double volume, boolean loop) {
        if (path.equals(current) && player != null) {
            player.play();
            return;
        }
        stop();
        current = path;
        player = create(resources, path, fallback, volume, loop);
        if (player != null) player.play();
    }

    public void pause() {
        if (player != null) player.pause();
    }

    public void stop() {
        if (player != null) {
            player.stop();
            player.dispose();
        }
        player = null;
        current = null;
    }
}
