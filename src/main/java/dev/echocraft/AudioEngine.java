package dev.echocraft;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;\nimport javax.sound.sampled.FloatControl;
import java.nio.file.Path;

public final class AudioEngine {
    private static final Clip[] clips = new Clip[5];
    private static final String[] names = new String[5];
    private static String status = "No audio imported";\n    private static float volume = 0.8f;

    private AudioEngine() {}

    public static synchronized void load(int slot, Path path) {
        if (slot < 0 || slot >= clips.length) return;
        closeSlot(slot);
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(path.toFile())) {
            Clip next = AudioSystem.getClip();
            next.open(stream);
            clips[slot] = next;
            names[slot] = path.getFileName().toString();
            status = "Loaded " + names[slot];
        } catch (Exception exception) {
            names[slot] = null;
            status = "Could not open WAV: " + exception.getClass().getSimpleName();
        }
    }

    public static synchronized void play(int slot) {
        if (slot < 0 || slot >= clips.length || clips[slot] == null) return;
        Clip clip = clips[slot];
        if (clip.getMicrosecondPosition() >= clip.getMicrosecondLength()) {
            clip.setMicrosecondPosition(0);
        }
        clip.start();
    }

    public static synchronized void toggle(int slot) {
        if (slot < 0 || slot >= clips.length || clips[slot] == null) return;
        if (clips[slot].isRunning()) clips[slot].stop(); else play(slot);
    }

    public static synchronized void stop(int slot) {
        if (slot < 0 || slot >= clips.length) return;
        Clip clip = clips[slot];
        if (clip != null) {
            clip.stop();
            clip.setMicrosecondPosition(0);
        }
    }

    public static synchronized void stopAll() {
        for (int i = 0; i < clips.length; i++) stop(i);
    }

    private static void closeSlot(int slot) {
        if (clips[slot] != null) {
            clips[slot].stop();
            clips[slot].close();
            clips[slot] = null;
        }
    }

    public static synchronized String slotStatus(int slot) {
        if (slot < 0 || slot >= names.length) return "Unavailable";
        return names[slot] == null ? "Empty" : names[slot];
    }

    public static synchronized String status(int slot) {
        if (slot >= 0 && slot < names.length && names[slot] != null) return names[slot];
        return status;
    }

    public static synchronized void setStatus(String value) {
        status = value;
    }
}
