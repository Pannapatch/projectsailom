package manager;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public final class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();

    private static final String MENU_MUSIC = "/sounds/music/main_menu.mp3";
    private static final String TACTICAL_MUSIC = "/sounds/music/tactical_map.mp3";
    private static final String BUTTON_CLICK = "/sounds/sfx/button_click.wav";
    private static final String ROOM_BREACH = "/sounds/sfx/room_breach.wav";
    private static final String PASSWORD_FAILED = "/sounds/sfx/password_failed.wav";
    private static final String PASSWORD_SUCCESS = "/sounds/sfx/password_success.wav";
    private static final String MISSION_COMPLETE = "/sounds/sfx/mission_complete.wav";

    private final Map<String, AudioClip> soundCache = new HashMap<>();

    private MediaPlayer currentPlayer;
    private MediaPlayer outgoingPlayer;
    private Timeline musicTransition;

    private String currentMusicPath;

    private double musicVolume = 0.28;
    private double sfxVolume = 3;

    private AudioManager() {}

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    public void playMainMenuMusic() {
        playMusic(MENU_MUSIC, 2.0);
    }

    public void playTacticalMapMusic() {
        playMusic(TACTICAL_MUSIC, 2.0);
    }

    public void playMusic(String resourcePath, double fadeSeconds) {
        if (resourcePath == null || resourcePath.isBlank()) return;
        if (resourcePath.equals(currentMusicPath) && currentPlayer != null && currentPlayer.getStatus() != MediaPlayer.Status.DISPOSED) return;

        URL resource = getClass().getResource(resourcePath);

        if (resource == null) {
            System.err.println("Audio resource not found: " + resourcePath);
            return;
        }

        stopTransition();

        if (outgoingPlayer != null) {
            stopAndDispose(outgoingPlayer);
            outgoingPlayer = null;
        }

        MediaPlayer previousPlayer = currentPlayer;
        MediaPlayer nextPlayer;

        try {
            Media media = new Media(resource.toExternalForm());
            nextPlayer = new MediaPlayer(media);
        } catch (RuntimeException ex) {
            System.err.println("Unable to load music: " + resourcePath);
            ex.printStackTrace();
            return;
        }

        nextPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        nextPlayer.setVolume(0);

        currentPlayer = nextPlayer;
        currentMusicPath = resourcePath;
        outgoingPlayer = previousPlayer;

        nextPlayer.setOnError(() -> {System.err.println("Music playback error: " + nextPlayer.getError());});
        nextPlayer.play();

        double duration = Math.max(0.05, fadeSeconds);

        if (previousPlayer == null) {
            musicTransition = new Timeline(
                    new KeyFrame(Duration.seconds(duration), new KeyValue(nextPlayer.volumeProperty(), musicVolume))
            );

            musicTransition.setOnFinished(event -> {musicTransition = null;});

        } else {
            musicTransition = new Timeline(
                    new KeyFrame(
                            Duration.ZERO,
                            new KeyValue(previousPlayer.volumeProperty(), previousPlayer.getVolume()),
                            new KeyValue(nextPlayer.volumeProperty(), 0)),
                    new KeyFrame(
                            Duration.seconds(duration),
                            new KeyValue(previousPlayer.volumeProperty(), 0),
                            new KeyValue(nextPlayer.volumeProperty(), musicVolume))
            );

            musicTransition.setOnFinished(event -> {
                stopAndDispose(previousPlayer);
                if (outgoingPlayer == previousPlayer) outgoingPlayer = null;
                musicTransition = null;
            });
        }
        musicTransition.play();
    }

    public void fadeOutMusic(double seconds) {
        stopTransition();

        double duration = Math.max(0.05, seconds);

        MediaPlayer player = currentPlayer;
        MediaPlayer oldPlayer = outgoingPlayer;

        currentPlayer = null;
        outgoingPlayer = null;
        currentMusicPath = null;

        if (player == null && oldPlayer == null) return;

        if (oldPlayer != null && oldPlayer != player) stopAndDispose(oldPlayer);

        if (player == null) return;

        musicTransition = new Timeline(new KeyFrame(Duration.seconds(duration), new KeyValue(player.volumeProperty(), 0)));
        musicTransition.setOnFinished(event -> {
            stopAndDispose(player);
            musicTransition = null;
        });
        musicTransition.play();
    }

    public void stopMusic() {
        stopTransition();

        if (currentPlayer != null) {
            stopAndDispose(currentPlayer);
            currentPlayer = null;
        }

        if (outgoingPlayer != null) {
            stopAndDispose(outgoingPlayer);
            outgoingPlayer = null;
        }

        currentMusicPath = null;
    }

    public void setMusicVolume(double volume) {
        musicVolume = clamp(volume);

        if (currentPlayer != null && musicTransition == null) currentPlayer.setVolume(musicVolume);
    }

    public double getMusicVolume() {
        return musicVolume;
    }

    public void setSfxVolume(double volume) {
        sfxVolume = clamp(volume);
    }

    public double getSfxVolume() {
        return sfxVolume;
    }

    public void playButtonClick() {
        playSound(BUTTON_CLICK, 3.0);
    }

    public void playRoomBreach() {
        playSound(ROOM_BREACH, 3.5);
    }

    public void playPasswordFailed() {
        playSound(PASSWORD_FAILED, 4.0);
    }

    public void playPasswordSuccess() {
        playSound(PASSWORD_SUCCESS, 5.0);
    }

    public void playMissionComplete() {
        playSound(MISSION_COMPLETE, 4.5);
    }

    private void playSound(String resourcePath, double gain) {
        EffectAudioPlayer.play(resourcePath, sfxVolume * gain);
    }

    private void stopTransition() {
        if (musicTransition != null) {
            musicTransition.stop();
            musicTransition = null;
        }
    }

    private void stopAndDispose(MediaPlayer player) {
        if (player == null) return;

        try {
            player.stop();
        } catch (RuntimeException ignored) {
        }

        try {
            player.dispose();
        } catch (RuntimeException ignored) {
        }
    }

    private double clamp(double value) {
        if (Double.isNaN(value)) return 0;
        return Math.max(0, Math.min(1, value));
    }

    public void dispose() {
        stopMusic();
        for (AudioClip clip : soundCache.values()) clip.stop();
        soundCache.clear();
    }
}
