package dev.echocraft;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

public final class EchoCraftScreen extends Screen {
    private static final int PANEL = 0xF0141A24;
    private static final int MUTED = 0xFF9BA9BC;
    private static final int ACCENT = 0xFF66D9EF;
    private String activeTab = "Library";
    private boolean stopOnClose = true;
    private double tempoBpm = 120.0;
    private long lastTapNanos;
    private final long[] tapIntervals = new long[4];
    private int tapCount;

    public EchoCraftScreen() {
        super(Text.literal("Echo-Craft"));
    }

    @Override
    protected void init() {
        clearChildren();
        int left = Math.max(18, (width - 520) / 2);
        int top = Math.max(18, (height - 330) / 2);
        int contentX = left + 150;
        int contentWidth = 350;

        addDrawableChild(ButtonWidget.builder(Text.literal("Library"), b -> setTab("Library"))
                .dimensions(left + 12, top + 62, 126, 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Soundboard"), b -> setTab("Soundboard"))
                .dimensions(left + 12, top + 94, 126, 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Beat Prints"), b -> setTab("Beat Prints"))
                .dimensions(left + 12, top + 126, 126, 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Settings"), b -> setTab("Settings"))
                .dimensions(left + 12, top + 158, 126, 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(left + 12, top + 278, 126, 26).build());

        if (activeTab.equals("Library")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Import WAV to Library"), b -> importAudio(0))
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Play / Pause"), b -> AudioEngine.toggle(0))
                    .dimensions(contentX, top + 148, 170, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), b -> AudioEngine.stop(0))
                    .dimensions(contentX + 180, top + 148, 170, 28).build());
        } else if (activeTab.equals("Soundboard")) {
            for (int slot = 0; slot < 4; slot++) {
                final int cue = slot;
                int y = top + 108 + slot * 42;
                addDrawableChild(ButtonWidget.builder(Text.literal("Load Cue " + (slot + 1)),
                        b -> importAudio(cue + 1)).dimensions(contentX, y, 170, 28).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Play Cue " + (slot + 1)),
                        b -> AudioEngine.play(cue + 1)).dimensions(contentX + 180, y, 170, 28).build());
            }
        } else if (activeTab.equals("Beat Prints")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Tap beat"), b -> tapTempo())
                    .dimensions(contentX, top + 112, 170, 30).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Reset taps"), b -> resetTempo())
                    .dimensions(contentX + 180, top + 112, 170, 30).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Export Beat Print JSON"), b -> exportBeatPrint())
                    .dimensions(contentX, top + 154, contentWidth, 30).build());
        } else {
            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Stop audio on close: " + (stopOnClose ? "ON" : "OFF")),
                    b -> { stopOnClose = !stopOnClose; clearAndInit(); })
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Stop all audio now"), b -> AudioEngine.stopAll())
                    .dimensions(contentX, top + 148, contentWidth, 28).build());
        }
    }

    private void setTab(String tab) {
        activeTab = tab;
        clearAndInit();
    }

    private void importAudio(int slot) {
        java.awt.EventQueue.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Import WAV audio");
            chooser.setFileFilter(new FileNameExtensionFilter("WAV audio (*.wav)", "wav"));
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                AudioEngine.load(slot, chooser.getSelectedFile().toPath());
            }
        });
    }

    private void tapTempo() {
        long now = System.nanoTime();
        if (lastTapNanos != 0) {
            long interval = now - lastTapNanos;
            if (interval > 250_000_000L && interval < 2_000_000_000L) {
                tapIntervals[tapCount % tapIntervals.length] = interval;
                tapCount++;
                int samples = Math.min(tapCount, tapIntervals.length);
                long total = 0;
                for (int i = 0; i < samples; i++) total += tapIntervals[i];
                tempoBpm = 60_000_000_000.0 / (total / (double) samples);
            } else {
                tapCount = 0;
            }
        }
        lastTapNanos = now;
    }

    private void resetTempo() {
        tempoBpm = 120.0;
        lastTapNanos = 0;
        tapCount = 0;
        for (int i = 0; i < tapIntervals.length; i++) tapIntervals[i] = 0;
    }

    private void exportBeatPrint() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Beat Print");
        chooser.setSelectedFile(new java.io.File("beat-print.json"));
        chooser.setFileFilter(new FileNameExtensionFilter("JSON profile (*.json)", "json"));
        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            java.io.File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase(Locale.ROOT).endsWith(".json")) {
                target = new java.io.File(target.getParentFile(), target.getName() + ".json");
            }
            String json = String.format(Locale.ROOT,
                    "{\n  \"format\": \"echocraft-beatprint-v1\",\n  \"bpm\": %.2f,\n  \"beatsPerBar\": 4\n}\n",
                    tempoBpm);
            try {
                Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
            } catch (Exception exception) {
                AudioEngine.setStatus("Beat Print export failed: " + exception.getClass().getSimpleName());
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = Math.max(18, (width - 520) / 2);
        int top = Math.max(18, (height - 330) / 2);
        context.fill(left, top, left + 520, top + 330, PANEL);
        context.fill(left, top, left + 520, top + 3, ACCENT);
        context.drawText(textRenderer, "ECHO-CRAFT", left + 18, top + 18, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "IN-GAME AUDIO WORKSPACE", left + 18, top + 34, MUTED, false);
        context.fill(left + 148, top + 54, left + 149, top + 252, 0xFF344052);
        context.drawText(textRenderer, activeTab.toUpperCase(Locale.ROOT), left + 164, top + 72, ACCENT, false);
        context.drawText(textRenderer, AudioEngine.status(activeTab.equals("Soundboard") ? 1 : 0),
                left + 164, top + 92, MUTED, false);
        if (activeTab.equals("Soundboard")) {
            for (int slot = 1; slot <= 4; slot++) {
                context.drawText(textRenderer, "Cue " + slot + ": " + AudioEngine.slotStatus(slot),
                        left + 164, top + 96 + slot * 42, MUTED, false);
            }
        } else if (activeTab.equals("Beat Prints")) {
            context.drawText(textRenderer, String.format(Locale.ROOT, "TEMPO  %.1f BPM", tempoBpm),
                    left + 164, top + 94, 0xFFFFFFFF, false);
            context.drawText(textRenderer, "Tap steadily to calculate the average tempo.",
                    left + 164, top + 202, MUTED, false);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (stopOnClose) AudioEngine.stopAll();
        super.close();
    }
}
