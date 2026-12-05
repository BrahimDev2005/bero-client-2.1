package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.animation.UIAnimator;
import com.bero.client.pvp.PvpGamemode;
import com.bero.client.pvp.PvpSessionStats;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class PvpCoachScreen extends Screen {
    private final Screen parent;
    private final long openTimeMs = System.currentTimeMillis();

    public PvpCoachScreen(Screen parent) {
        super(Text.literal("BeroClient PvP Coach"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(520, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        // Gamemode Selector Grid (2 rows of 4)
        PvpGamemode[] modes = PvpGamemode.values();
        int btnW = (panelW - 18) / 4;
        for (int i = 0; i < modes.length; i++) {
            PvpGamemode mode = modes[i];
            int row = i / 4;
            int col = i % 4;
            String label = (BeroClientMod.PVP.getActiveMode() == mode ? "> " : "") + mode.getDisplayName();
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                BeroClientMod.PVP.setActiveMode(mode);
                init();
            }).dimensions(panelX + col * (btnW + 6), 40 + row * 24, btnW, 20).build());
        }

        // Quick manual logging + Reset buttons
        int actionY = this.height - 54;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("+1 Win"), b -> BeroClientMod.PVP.recordWin())
                .dimensions(panelX, actionY, 75, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("+1 Loss"), b -> BeroClientMod.PVP.recordLoss())
                .dimensions(panelX + 80, actionY, 75, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Stats"), b -> BeroClientMod.PVP.resetSession())
                .dimensions(panelX + 160, actionY, 90, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, actionY, 95, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xCC090F1E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        float p = UIAnimator.easeOutCubic(UIAnimator.progressSince(openTimeMs, 250L));
        int accent = 0xFFFF5555;
        int panelW = Math.min(520, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xE60F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("PVP PROGRESS & FAIR-PLAY COACH  |  Mode: " + BeroClientMod.PVP.getActiveMode().getDisplayName()),
                panelX + 8, 17, accent);

        PvpSessionStats s = BeroClientMod.PVP.getCurrentStats();
        int cardY = 94 + (int) ((1f - p) * 10);
        context.fill(panelX, cardY, panelX + panelW, cardY + 76, 0xD90F172A);
        context.fill(panelX, cardY, panelX + 3, cardY + 76, accent);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.format("Kills: %d   Deaths: %d   K/D: %.2f   Wins: %d   Losses: %d (%.0f%%)",
                        s.kills, s.deaths, s.getKdRatio(), s.wins, s.losses, s.getWinRate())),
                panelX + 10, cardY + 10, 0xFFF8FAFC);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.format("Streak: %d (Best: %d)   Max Combo: %d   Crit Rate: %.1f%%   Timing: %.1f%%",
                        s.currentStreak, s.bestStreak, s.maxCombo, s.getCritRate(), s.getCooldownEfficiency())),
                panelX + 10, cardY + 28, 0xFF38BDF8);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Live Correction: " + BeroClientMod.PVP.buildCorrectionTip(s)),
                panelX + 10, cardY + 48, 0xFF4ADE80);

        // Coaching Feed
        int feedY = cardY + 84;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Recent Coach Feedback:"), panelX, feedY, 0xFFFACC15);
        List<String> feed = BeroClientMod.PVP.getRecentFeedback();
        for (int i = 0; i < Math.min(5, feed.size()); i++) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("- " + feed.get(i)), panelX + 6, feedY + 14 + i * 12, 0xFFCBD5E1);
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
