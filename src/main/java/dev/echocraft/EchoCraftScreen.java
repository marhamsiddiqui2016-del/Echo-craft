package dev.echocraft;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class EchoCraftScreen extends Screen {
    private static final int PANEL = 0xF0141A24;
    private static final int MUTED = 0xFF9BA9BC;
    private static final int ACCENT = 0xFF66D9EF;
    private String activeTab = "Library";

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
            addDrawableChild(ButtonWidget.builder(Text.literal("Import WAV"), b -> importAudio())
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Play / Pause"), b -> AudioEngine.toggle())
                    .dimensions(contentX, top + 148, 170, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), b -> AudioEngine.stop())
                    .dimensions(contentX + 180, top + 148, 170, 28).build());
        } else if (activeTab.equals("Soundboard")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Import a WAV cue"), b -> importAudio())
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Play selected cue"), b -> AudioEngine.play())
                    .dimensions(contentX, top + 148, contentWidth, 28).build());
        } else if (activeTab.equals("Beat Prints")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Beat-print tools coming next"), b -> {})
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
        } else {
            addDrawableChild(ButtonWidget.builder(Text.literal("Stop audio on close: enabled"), b -> AudioEngine.stop())
                    .dimensions(contentX, top + 112, contentWidth, 28).build());
        }
    }

    private void setTab(String tab) {
        activeTab = tab;
        clearAndInit();
    }

    private void importAudio() {
        java.awt.EventQueue.invokeLater(() -> {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Import a WAV audio file");
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("WAV audio (*.wav)", "wav"));
            if (chooser.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                AudioEngine.load(chooser.getSelectedFile().toPath());
            }
        });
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
        context.fill(left + 148, top + 54, left + 149, top + 306, 0xFF344052);
        context.drawText(textRenderer, activeTab.toUpperCase(), left + 164, top + 72, ACCENT, false);
        context.drawText(textRenderer, AudioEngine.status(), left + 164, top + 92, MUTED, false);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        AudioEngine.stop();
        super.close();
    }
}
