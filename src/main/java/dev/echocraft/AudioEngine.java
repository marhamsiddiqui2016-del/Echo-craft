package dev.echocraft;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.nio.file.Path;

public final class AudioEngine {
    private static Clip clip;
    private static String status = "No audio imported";

    private AudioEngine() {}

    public static synchronized void load(Path path) {
        stop();
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(path.toFile())) {
            Clip next = AudioSystem.getClip();
            next.open(stream);
            clip = next;
            status = path.getFileName().toString();
        } catch (Exception exception) {
            status = "Could not open WAV: " + exception.getClass().getSimpleName();
        }
    }

    public static synchronized void play() {
        if (clip == null) return;
        if (clip.getMicrosecondPosition() >= clip.getMicrosecondLength()) {
            clip.setMicrosecondPosition(0);
        }
        clip.start();
    }

    public static synchronized void toggle() {
        if (clip == null) return;
        if (clip.isRunning()) clip.stop(); else play();
    }

    public static synchronized void stop() {
        if (clip != null) {
            clip.stop();
            clip.setMicrosecondPosition(0);
            clip.close();
            clip = null;
        }
    }

    public static synchronized String status() {
        return status;
    }
}
