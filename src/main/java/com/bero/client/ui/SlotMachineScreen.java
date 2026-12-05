package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.games.SlotMachineEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SlotMachineScreen extends Screen {
    private final Screen parent;
    private String reflexMsg = "Click 'Reflex Test' to train your PvP reaction time!";

    public SlotMachineScreen(Screen parent) {
        super(Text.literal("777 Slot Machine & Mini-Games"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int cx = this.width / 2;

        // 777 Slot Controls
        this.addDrawableChild(ButtonWidget.builder(Text.literal("SPIN 777!"), b -> BeroClientMod.SLOTS.startSpin())
                .dimensions(cx - 125, 134, 80, 22).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Bet: " + BeroClientMod.SLOTS.getCurrentBet()), b -> {
            BeroClientMod.SLOTS.cycleBet();
            b.setMessage(Text.literal("Bet: " + BeroClientMod.SLOTS.getCurrentBet()));
        }).dimensions(cx - 40, 134, 80, 22).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Daily +500"), b -> BeroClientMod.SLOTS.claimDailyBonus())
                .dimensions(cx + 45, 134, 80, 22).build());

        // Blackjack + Dice + PvP Reflex Row
        int miniY = 186;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("BJ Deal"), b -> BeroClientMod.GAMES.dealBlackjack())
                .dimensions(cx - 180, miniY, 64, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Hit"), b -> BeroClientMod.GAMES.hitBlackjack(BeroClientMod.SLOTS))
                .dimensions(cx - 112, miniY, 44, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Stand"), b -> BeroClientMod.GAMES.standBlackjack(BeroClientMod.SLOTS))
                .dimensions(cx - 64, miniY, 52, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Dice High"), b -> BeroClientMod.GAMES.rollDice(true, BeroClientMod.SLOTS))
                .dimensions(cx - 4, miniY, 68, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Dice Low"), b -> BeroClientMod.GAMES.rollDice(false, BeroClientMod.SLOTS))
                .dimensions(cx + 68, miniY, 64, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reflex Test"), b -> reflexMsg = BeroClientMod.GAMES.clickReflex())
                .dimensions(cx + 136, miniY, 76, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(cx - 50, this.height - 28, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xCC090F1E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        BeroClientMod.SLOTS.tick();
        BeroClientMod.GAMES.tickReflex();
        this.renderBackground(context, mouseX, mouseY, deltaTicks);

        int cx = this.width / 2;
        int accent = 0xFFFFD700;

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("777 SLOT MACHINE & ARCADE  |  BeroCoins: " + BeroClientMod.SLOTS.getCoins()
                        + "  |  Streak: " + BeroClientMod.SLOTS.getWinStreak()),
                cx, 16, accent);

        // 3 Animated Slot Reels
        SlotMachineEngine.Symbol[] reels = BeroClientMod.SLOTS.getReels();
        int reelW = 74;
        int reelH = 74;
        int startX = cx - (reelW * 3 + 20) / 2;
        int reelY = 44;

        context.fill(startX - 10, reelY - 8, startX + reelW * 3 + 30, reelY + reelH + 8, 0xE60F172A);
        context.fill(startX - 10, reelY - 8, startX + reelW * 3 + 30, reelY - 6, accent);

        for (int i = 0; i < 3; i++) {
            int rx = startX + i * (reelW + 10);
            context.fill(rx, reelY, rx + reelW, reelY + reelH, 0xFF1E293B);
            context.fill(rx, reelY, rx + reelW, reelY + 2, reels[i].color);
            context.fill(rx, reelY + reelH - 2, rx + reelW, reelY + reelH, reels[i].color);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("[ " + reels[i].label + " ]"),
                    rx + reelW / 2, reelY + reelH / 2 - 4, reels[i].color);
        }

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(BeroClientMod.SLOTS.getStatusMessage()), cx, 164, 0xFFF8FAFC);

        // Mini-Games Status Box
        int boxY = 212;
        context.fill(cx - 210, boxY, cx + 210, boxY + 52, 0xCC0F172A);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Blackjack: " + BeroClientMod.GAMES.getBjStatus()), cx - 202, boxY + 6, 0xFF38BDF8);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Dice: " + BeroClientMod.GAMES.getDiceStatus()), cx - 202, boxY + 20, 0xFFFF79C6);
        int reflexColor = BeroClientMod.GAMES.isReflexReady() ? 0xFF4ADE80 : (BeroClientMod.GAMES.isReflexWaiting() ? 0xFFFACC15 : 0xFFE2E8F0);
        String reflexLine = BeroClientMod.GAMES.isReflexReady() ? "CLICK 'REFLEX TEST' NOW!! (GREEN)" : reflexMsg;
        context.drawTextWithShadow(this.textRenderer, Text.literal("PvP Reflex: " + reflexLine), cx - 202, boxY + 34, reflexColor);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
