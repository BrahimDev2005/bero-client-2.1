package com.bero.client.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class BeroDraw {
    private BeroDraw() {}

    public static void fillRounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        // Main body
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        // Left & right inner columns
        ctx.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        // Far left & right edges (2px corner cut)
        ctx.fill(x, y + 2, x + 1, y + h - 2, color);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    public static void drawRoundedBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) return;
        // Top & bottom
        ctx.fill(x + 2, y, x + w - 2, y + 1, color);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        // Left & right
        ctx.fill(x, y + 2, x + 1, y + h - 2, color);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        // Corner pixels
        ctx.fill(x + 1, y + 1, x + 2, y + 2, color);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        ctx.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        ctx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    public static void drawGlassCard(DrawContext ctx, int x, int y, int w, int h, int fillColor, int borderColor) {
        fillRounded(ctx, x, y, w, h, fillColor);
        drawRoundedBorder(ctx, x, y, w, h, borderColor);
    }

    public static void drawNeonFrame(DrawContext ctx, int x, int y, int w, int h, int accentColor) {
        // Outer subtle glow
        int softGlow = (0x33 << 24) | (accentColor & 0x00FFFFFF);
        drawRoundedBorder(ctx, x - 2, y - 2, w + 4, h + 4, softGlow);
        // Glass interior
        fillRounded(ctx, x, y, w, h, 0xE2091122);
        // Crisp neon border
        drawRoundedBorder(ctx, x, y, w, h, accentColor);
        // Top-left and bottom-right corner accent highlights
        ctx.fill(x + 6, y, x + Math.min(w - 6, 68), y + 2, accentColor);
        ctx.fill(x + Math.max(6, w - 68), y + h - 2, x + w - 6, y + h, accentColor);
    }

    public static void drawTogglePill(DrawContext ctx, TextRenderer font, int x, int y, boolean enabled, float progress, int accentColor) {
        int w = 36;
        int h = 14;
        int trackColor = enabled ? accentColor : 0xFF1E293B;
        int borderColor = enabled ? 0xFFFFFFFF : 0xFF475569;

        fillRounded(ctx, x, y, w, h, trackColor);
        drawRoundedBorder(ctx, x, y, w, h, borderColor);

        // Sliding white circular knob
        int knobSize = 10;
        int knobX = x + 2 + Math.round(progress * (w - knobSize - 4));
        int knobY = y + 2;
        fillRounded(ctx, knobX, knobY, knobSize, knobSize, 0xFFF8FAFC);

        // Micro ON/OFF text inside track
        if (enabled) {
            ctx.drawText(font, Text.literal("ON"), x + 5, y + 3, 0xFF071120, false);
        } else {
            ctx.drawText(font, Text.literal("OFF"), x + 15, y + 3, 0xFF94A3B8, false);
        }
    }
}
