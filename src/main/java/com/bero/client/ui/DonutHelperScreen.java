package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.donut.DonutEconomyTracker;
import com.bero.client.donut.DonutMoneyGuide;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class DonutHelperScreen extends Screen {
    private final Screen parent;
    private boolean showGuideTab = true;

    public DonutHelperScreen(Screen parent) {
        super(Text.literal("DonutMC Economy Helper"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(540, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Money-Making Guide"), b -> {
            showGuideTab = true;
            init();
        }).dimensions(panelX, 38, 130, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Payment History"), b -> {
            showGuideTab = false;
            init();
        }).dimensions(panelX + 136, 38, 120, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Test Money Alert"), b ->
                BeroClientMod.DONUT.simulateTestPayment("DonutFriend", 250_000)
        ).dimensions(panelX + 262, 38, 120, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("15m Spawner Timer"), b ->
                BeroClientMod.DONUT.startSpawnerTimer(15)
        ).dimensions(panelX + 388, 38, 130, 20).build());

        int footerY = this.height - 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Income"), b -> BeroClientMod.DONUT.resetSession())
                .dimensions(panelX, footerY, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, footerY, 95, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xCC090F1E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFFFFD166;
        int panelW = Math.min(540, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xE60F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("DONUTMC (DONUTSMP) ECONOMY & FAST MONEY HUB"), panelX + 8, 17, accent);

        // Live Income Summary Card
        int sumY = 64;
        context.fill(panelX, sumY, panelX + panelW, sumY + 34, 0xD90F172A);
        String summary = String.format("Session: %s   |   Rate: %s/hr   |   Biggest: %s   |   Goal: %.0f%% of %s",
                DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getSessionIncome()),
                DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getHourlyRate()),
                DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getBiggestPayment()),
                BeroClientMod.DONUT.getGoalProgressPercent(),
                DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getSavingsGoal()));
        context.drawTextWithShadow(this.textRenderer, Text.literal(summary), panelX + 8, sumY + 12, 0xFF4ADE80);

        int bodyY = 104;
        if (showGuideTab) {
            List<DonutMoneyGuide.Strategy> list = DonutMoneyGuide.getStrategies();
            for (int i = 0; i < list.size(); i++) {
                DonutMoneyGuide.Strategy st = list.get(i);
                int y = bodyY + i * 28;
                if (y > this.height - 56) break;
                context.fill(panelX, y, panelX + panelW, y + 25, 0xB00F172A);
                context.drawTextWithShadow(this.textRenderer,
                        Text.literal(st.title() + "  [" + st.difficulty() + "]  " + st.estProfit()),
                        panelX + 6, y + 3, 0xFFFFD166);
                String shortSteps = st.steps().length() > 95 ? st.steps().substring(0, 92) + "..." : st.steps();
                context.drawTextWithShadow(this.textRenderer, Text.literal(shortSteps), panelX + 6, y + 14, 0xFFCBD5E1);
            }
        } else {
            List<DonutEconomyTracker.PaymentRecord> logs = BeroClientMod.DONUT.getPaymentHistory();
            if (logs.isEmpty()) {
                context.drawTextWithShadow(this.textRenderer,
                        Text.literal("No payments detected yet. Click 'Test Money Alert' or receive a /pay on DonutMC!"),
                        panelX + 8, bodyY + 10, 0xFF94A3B8);
            } else {
                for (int i = 0; i < Math.min(10, logs.size()); i++) {
                    DonutEconomyTracker.PaymentRecord r = logs.get(i);
                    String line = "[" + r.time() + "] [" + r.source() + "] +" + r.formatted() + " from " + r.sender();
                    context.drawTextWithShadow(this.textRenderer, Text.literal(line), panelX + 8, bodyY + i * 14, 0xFF4ADE80);
                }
            }
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
