package manager;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class EffectAudioPlayer {

    private static final ExecutorService AUDIO_THREADS =
            Executors.newCachedThreadPool(runnable -> {
                Thread thread = new Thread(runnable, "Game-SFX");
                thread.setDaemon(true);
                return thread;
            });

    private EffectAudioPlayer() {}

    public static void play(String resourcePath, double gain) {
        if (resourcePath == null || resourcePath.isBlank()) return;
        double safeGain = Math.max(0.0, Math.min(8.0, gain));
        if (safeGain <= 0) return;

        AUDIO_THREADS.execute(() -> playInternal(resourcePath, safeGain));
    }

    private static void playInternal(String resourcePath, double gain) {

        URL resource = EffectAudioPlayer.class.getResource(resourcePath);

        if (resource == null) {
            System.err.println("SFX resource not found: " + resourcePath);
            return;
        }

        try (AudioInputStream original = AudioSystem.getAudioInputStream(resource)) {
            AudioFormat sourceFormat = original.getFormat();
            AudioFormat targetFormat = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sourceFormat.getSampleRate(), 16, sourceFormat.getChannels(), sourceFormat.getChannels() * 2, sourceFormat.getSampleRate(), false);

            if (!AudioSystem.isConversionSupported(targetFormat, sourceFormat)) {
                System.err.println("Unsupported audio format: " + resourcePath);
                return;
            }

            try (AudioInputStream pcm = AudioSystem.getAudioInputStream(targetFormat, original)) {
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, targetFormat);
                try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {

                    line.open(targetFormat);
                    line.start();

                    byte[] buffer = new byte[8192];
                    int bytesRead;

                    while ((bytesRead = pcm.read(buffer, 0, buffer.length)) != -1) {
                        amplify(buffer, bytesRead, gain);
                        line.write(buffer, 0, bytesRead);
                    }
                    line.drain();
                    line.stop();
                }
            }

        } catch (Exception ex) {
            System.err.println("Unable to play SFX: " + resourcePath);
            ex.printStackTrace();
        }
    }

    private static void amplify(byte[] buffer, int length, double gain) {
        double normalization = Math.tanh(gain);
        for (int i = 0; i + 1 < length; i += 2) {

            int low = buffer[i] & 0xFF;
            int high = buffer[i + 1];

            short original = (short) ((high << 8) | low);
            double sample = original / 32768.0;
            double amplified = Math.tanh(sample * gain) / normalization;

            amplified = Math.max(-1.0, Math.min(1.0, amplified));

            int result = (int) Math.round(amplified * 32767.0);
            result = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, result));

            buffer[i] = (byte) (result & 0xFF);
            buffer[i + 1] = (byte) ((result >> 8) & 0xFF);
        }
    }
}
