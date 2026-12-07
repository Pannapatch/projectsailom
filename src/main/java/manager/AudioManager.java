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

/**
 * ตัวจัดการเสียงของเกมแบบ Singleton
 * เล่นเพลงประกอบแบบวนซ้ำพร้อมเฟดข้ามเพลง และเล่นเสียงเอฟเฟกต์ผ่าน {@link EffectAudioPlayer}
 * ถ้าไม่พบไฟล์เสียง จะพิมพ์ข้อความทาง {@code System.err} แล้วเล่นเกมต่อโดยไม่มีเสียง
 */
public final class AudioManager {

    /** อินสแตนซ์เดียวของคลาส */
    private static final AudioManager INSTANCE = new AudioManager();

    /** พาธเพลงหน้าเมนู */
    private static final String MENU_MUSIC = "/sounds/music/main_menu.mp3";
    /** พาธเพลงหน้าแผนที่ */
    private static final String TACTICAL_MUSIC = "/sounds/music/tactical_map.mp3";
    private static final String BUTTON_CLICK = "/sounds/sfx/button_click.wav";
    private static final String ROOM_BREACH = "/sounds/sfx/room_breach.wav";
    private static final String PASSWORD_FAILED = "/sounds/sfx/password_failed.wav";
    private static final String PASSWORD_SUCCESS = "/sounds/sfx/password_success.wav";
    private static final String MISSION_COMPLETE = "/sounds/sfx/mission_complete.wav";

    private final Map<String, AudioClip> soundCache = new HashMap<>();

    /** ตัวเล่นเพลงที่กำลังเล่นอยู่ */
    private MediaPlayer currentPlayer;
    /** ตัวเล่นเพลงเดิมที่กำลังเฟดออก */
    private MediaPlayer outgoingPlayer;
    /** แอนิเมชันเฟดเสียงที่กำลังทำงาน */
    private Timeline musicTransition;

    private String currentMusicPath;

    /** ระดับเสียงเพลง */
    private double musicVolume = 0.28;
    /** ตัวคูณระดับเสียงเอฟเฟกต์ */
    private double sfxVolume = 3;

    /** ป้องกันการสร้างอ็อบเจกต์จากภายนอก */
    private AudioManager() {}

    /**
     * คืนอินสแตนซ์เดียวของ {@code AudioManager}
     *
     * @return อินสแตนซ์เดียวของ {@code AudioManager}
     */
    public static AudioManager getInstance() {
        return INSTANCE;
    }

    /** เล่นเพลงหน้าเมนูพร้อมเฟดเข้า 2 วินาที */
    public void playMainMenuMusic() {
        playMusic(MENU_MUSIC, 2.0);
    }

    /** เล่นเพลงหน้าแผนที่พร้อมเฟดข้าม 2 วินาที */
    public void playTacticalMapMusic() {
        playMusic(TACTICAL_MUSIC, 2.0);
    }

    /**
     * เล่นเพลงแบบวนซ้ำและเฟดข้ามจากเพลงเดิม ไม่ทำอะไรถ้าเพลงเดียวกันกำลังเล่นอยู่
     *
     * @param resourcePath พาธไฟล์เพลงใน resources
     * @param fadeSeconds ระยะเวลาเฟด (วินาที) ค่าต่ำสุดคือ 0.05
     */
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

    /**
     * เฟดเพลงปัจจุบันออกแล้วหยุดเล่น
     *
     * @param seconds ระยะเวลาเฟด (วินาที)
     */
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

    /** หยุดและคืนทรัพยากรของเพลงทั้งหมดทันที */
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

    /**
     * กำหนดระดับเสียงเพลง ถูกจำกัดให้อยู่ในช่วง 0 ถึง 1
     *
     * @param volume ระดับเสียงเพลง ถูกจำกัดให้อยู่ในช่วง 0 ถึง 1
     */
    public void setMusicVolume(double volume) {
        musicVolume = clamp(volume);

        if (currentPlayer != null && musicTransition == null) currentPlayer.setVolume(musicVolume);
    }

    /**
     * คืนระดับเสียงเพลงปัจจุบัน
     *
     * @return ระดับเสียงเพลงปัจจุบัน
     */
    public double getMusicVolume() {
        return musicVolume;
    }

    /**
     * กำหนดระดับเสียงเอฟเฟกต์ ถูกจำกัดให้อยู่ในช่วง 0 ถึง 1
     *
     * @param volume ระดับเสียงเอฟเฟกต์ ถูกจำกัดให้อยู่ในช่วง 0 ถึง 1
     */
    public void setSfxVolume(double volume) {
        sfxVolume = clamp(volume);
    }

    /**
     * คืนตัวคูณระดับเสียงเอฟเฟกต์ปัจจุบัน
     *
     * @return ตัวคูณระดับเสียงเอฟเฟกต์ปัจจุบัน
     */
    public double getSfxVolume() {
        return sfxVolume;
    }

    /** เล่นเสียงคลิกปุ่ม */
    public void playButtonClick() { playSound(BUTTON_CLICK, 3.0); }

    /** เล่นเสียงเมื่อห้องถูกบุกรุก */
    public void playRoomBreach() {
        playSound(ROOM_BREACH, 3.0);
    }

    /** เล่นเสียงเมื่อรหัสผ่านไม่ผ่าน */
    public void playPasswordFailed() {
        playSound(PASSWORD_FAILED, 4.0);
    }

    /** เล่นเสียงเมื่อรหัสผ่านผ่าน */
    public void playPasswordSuccess() {
        playSound(PASSWORD_SUCCESS, 5.0);
    }

    /** เล่นเสียงเมื่อภารกิจจบ */
    public void playMissionComplete() {
        playSound(MISSION_COMPLETE, 4.5);
    }

    /**
     * กำหนดพาธไฟล์เสียงเอฟเฟกต์
     *
     * @param resourcePath พาธไฟล์เสียงเอฟเฟกต์
     * @param gain ตัวคูณความดังเฉพาะเสียงนั้น
     */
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

    /**
     * คืนค่าในช่วง 0 ถึง 1 (คืน 0 เมื่อเป็น NaN)
     *
     * @param value ค่าที่ต้องการจำกัด
     * @return ค่าในช่วง 0 ถึง 1 (คืน 0 เมื่อเป็น NaN)
     */
    private double clamp(double value) {
        if (Double.isNaN(value)) return 0;
        return Math.max(0, Math.min(1, value));
    }

    /** หยุดเพลงและเสียงทั้งหมดเมื่อปิดโปรแกรม */
    public void dispose() {
        stopMusic();
        for (AudioClip clip : soundCache.values()) clip.stop();
        soundCache.clear();
    }
}
