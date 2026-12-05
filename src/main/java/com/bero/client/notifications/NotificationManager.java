package com.bero.client.notifications;

import com.bero.client.BeroClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class NotificationManager {
    private final ConcurrentLinkedDeque<ToastNotification> active = new ConcurrentLinkedDeque<>();

    public void push(ToastNotification.Type type, String title, String subtitle, long durationMs, boolean playSound) {
        while (active.size() >= 4) {
            active.pollLast();
        }
        active.addFirst(new ToastNotification(type, title, subtitle, durationMs));
        if (playSound) {
            playToastSound(type);
        }
    }

    public void pushMoney(String sender, String formattedAmount) {
        push(ToastNotification.Type.MONEY,
                "MONEY RECEIVED: +" + formattedAmount,
                "From: " + sender + " (DonutMC)",
                5200L,
                BeroClientMod.MODULES.isEnabled("donut_money_sound"));
    }

    public void pushCoachTip(String title, String tip) {
        push(ToastNotification.Type.PVP_COACH, title, tip, 4800L, false);
    }

    public void pushWarning(String title, String detail) {
        push(ToastNotification.Type.WARNING, title, detail, 3500L, true);
    }

    public void pushJackpot(String title, String detail) {
        push(ToastNotification.Type.JACKPOT, title, detail, 5000L,
                BeroClientMod.MODULES.isEnabled("game_slot_sfx"));
    }

    private void playToastSound(ToastNotification.Type type) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        SoundEvent sound = switch (type) {
            case MONEY -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case JACKPOT -> SoundEvents.ENTITY_PLAYER_LEVELUP;
            case WARNING -> SoundEvents.ENTITY_VILLAGER_NO;
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
        float pitch = type == ToastNotification.Type.MONEY ? 1.35f : 1.0f;
        client.execute(() -> client.getSoundManager().play(PositionedSoundInstance.ui(sound, pitch)));
    }

    public void render(DrawContext context, TextRenderer font, int screenWidth) {
        if (active.isEmpty()) return;
        long now = System.currentTimeMillis();
        boolean compact = BeroClientMod.MODULES.isEnabled("vis_compact_toasts");
        boolean animate = BeroClientMod.MODULES.isEnabled("vis_toast_slide")
                && !BeroClientMod.MODULES.isEnabled("vis_ultra_fps");

        int toastHeight = compact ? 28 : 36;
        int gap = 5;
        int yOffset = 8;

        Iterator<ToastNotification> it = active.iterator();
        while (it.hasNext()) {
            ToastNotification t = it.next();
            if (t.isExpired(now)) {
                it.remove();
                continue;
            }
            float slide = animate ? t.getSlideProgress(now) : 1f;
            int titleW = font.getWidth(t.getTitle());
            int subW = font.getWidth(t.getSubtitle());
            int width = Math.max(190, Math.min(340, Math.max(titleW, subW) + 52));
            int x = (screenWidth - width) / 2;
            int y = (int) (yOffset - (1f - slide) * (toastHeight + 16));

            int accent = t.getType().color;
            // Background panel
            context.fill(x, y, x + width, y + toastHeight, 0xDF0F172A);
            // Left accent stripe
            context.fill(x, y, x + 4, y + toastHeight, accent);
            // Top & bottom subtle borders
            context.fill(x, y, x + width, y + 1, 0x66FFFFFF);
            context.fill(x, y + toastHeight - 1, x + width, y + toastHeight, 0x44000000);

            // Badge pill
            int badgeW = 28;
            context.fill(x + 8, y + (toastHeight - 14) / 2, x + 8 + badgeW, y + (toastHeight + 14) / 2, accent);
            context.drawCenteredTextWithShadow(font, Text.literal(t.getType().badge), x + 8 + badgeW / 2, y + (toastHeight - 8) / 2, 0xFF0B1120);

            // Text
            int textX = x + 42;
            if (compact) {
                context.drawTextWithShadow(font, Text.literal(t.getTitle()), textX, y + 5, accent);
                context.drawTextWithShadow(font, Text.literal(t.getSubtitle()), textX, y + 15, 0xFFE2E8F0);
            } else {
                context.drawTextWithShadow(font, Text.literal(t.getTitle()), textX, y + 7, accent);
                context.drawTextWithShadow(font, Text.literal(t.getSubtitle()), textX, y + 20, 0xFFE2E8F0);
            }

            // Progress bar
            float rem = Math.max(0f, 1f - (now - t.getCreatedAt()) / (float) t.getDurationMs());
            int barW = Math.round((width - 4) * rem);
            context.fill(x + 4, y + toastHeight - 2, x + 4 + barW, y + toastHeight, accent);

            yOffset += toastHeight + gap;
        }
    }
}
