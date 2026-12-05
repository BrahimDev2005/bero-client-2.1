package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.donut.DonutEconomyTracker;
import com.bero.client.stats.PlayerStatsManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class PlayerStatsScreen extends Screen {
    private final Screen parent;
    private int chartMode = 0; // 0 = Playtime (min), 1 = Kills, 2 = DonutMC ($), 3 = Avg FPS

    public PlayerStatsScreen(Screen parent) {
        super(Text.literal("Player Statistics Over Time"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(540, this.width - 20);
        int panelX = (this.width - panelW) / 2;

        int tabY = 102;
        int w = (panelW - 15) / 4;
        this.addDrawableChild(ButtonWidget.builder(Text.literal(chartMode == 0 ? "[Playtime]" : "Playtime"), b -> { chartMode = 0; init(); })
                .dimensions(panelX, tabY, w, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal(chartMode == 1 ? "[PvP Kills]" : "PvP Kills"), b -> { chartMode = 1; init(); })
                .dimensions(panelX + w + 5, tabY, w, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal(chartMode == 2 ? "[DonutMC $]" : "DonutMC $"), b -> { chartMode = 2; init(); })
                .dimensions(panelX + (w + 5) * 2, tabY, w, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal(chartMode == 3 ? "[Avg FPS]" : "Avg FPS"), b -> { chartMode = 3; init(); })
                .dimensions(panelX + (w + 5) * 3, tabY, w, 18).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, this.height - 28, 95, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xD4070D19);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFF60A5FA;
        int panelW = Math.min(540, this.width - 20);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xEE0F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("PLAYER LIFETIME STATISTICS & PROGRESSION OVER TIME"), panelX + 8, 17, accent);

        // Lifetime KPI Summary Grid
        PlayerStatsManager st = BeroClientMod.STATS;
        context.fill(panelX, 38, panelX + panelW, 96, 0xCC0F172A);
        context.fill(panelX, 38, panelX + 3, 96, accent);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.format("Playtime: %s   |   Sessions: %d   |   Peak FPS: %d   |   Packs Installed: %d",
                        st.getFormattedPlaytime(), st.totalSessions, st.peakFps, st.lifetimePacksInstalled)),
                panelX + 10, 48, 0xFFF8FAFC);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.format("Lifetime Kills: %d   |   Deaths: %d   |   K/D: %.2f   |   Wins: %d",
                        st.lifetimeKills, st.lifetimeDeaths, st.getLifetimeKd(), st.lifetimeWins)),
                panelX + 10, 64, 0xFF38BDF8);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Lifetime DonutMC Earned: " + DonutEconomyTracker.formatMoney(st.lifetimeDonutEarned)
                        + "   |   Peak 777 Coins: " + BeroClientMod.SLOTS.getBestCoins()),
                panelX + 10, 80, 0xFF4ADE80);

        // Time-Series Progression Bar Chart
        int chartX = panelX;
        int chartY = 126;
        int chartH = Math.max(80, this.height - 166);
        context.fill(chartX, chartY, chartX + panelW, chartY + chartH, 0xCC0F172A);

        List<PlayerStatsManager.DailySnapshot> hist = st.dailyHistory;
        if (hist.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Play to build your daily progression chart!"),
                    chartX + panelW / 2, chartY + chartH / 2, 0xFF94A3B8);
        } else {
            int count = Math.min(7, hist.size());
            int startIdx = hist.size() - count;
            double maxVal = 1.0;
            for (int i = startIdx; i < hist.size(); i++) {
                maxVal = Math.max(maxVal, getMetric(hist.get(i)));
            }

            int barSlotW = (panelW - 24) / count;
            int barW = Math.min(46, barSlotW - 10);
            int maxBarH = chartH - 34;

            for (int i = 0; i < count; i++) {
                PlayerStatsManager.DailySnapshot snap = hist.get(startIdx + i);
                double val = getMetric(snap);
                int bh = Math.max(4, (int) ((val / maxVal) * maxBarH));
                int bx = chartX + 14 + i * barSlotW + (barSlotW - barW) / 2;
                int by = chartY + chartH - 18 - bh;

                int barColor = switch (chartMode) {
                    case 1 -> 0xFFFF5555;
                    case 2 -> 0xFFFFD166;
                    case 3 -> 0xFF4ADE80;
                    default -> 0xFF38BDF8;
                };

                context.fill(bx, by, bx + barW, chartY + chartH - 18, barColor);
                String valLabel = chartMode == 2 ? DonutEconomyTracker.formatMoney(val) : String.valueOf((long) val);
                context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(valLabel), bx + barW / 2, by - 11, 0xFFF8FAFC);

                String shortDate = snap.date != null && snap.date.length() >= 10 ? snap.date.substring(5) : "Day";
                context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(shortDate), bx + barW / 2, chartY + chartH - 13, 0xFF94A3B8);
            }
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    private double getMetric(PlayerStatsManager.DailySnapshot s) {
        return switch (chartMode) {
            case 1 -> s.kills;
            case 2 -> s.donutEarned;
            case 3 -> s.avgFps;
            default -> s.minutesPlayed;
        };
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
