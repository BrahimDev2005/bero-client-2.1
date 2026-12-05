package com.bero.client.animation;

import com.bero.client.BeroClientMod;

public final class UIAnimator {
    private UIAnimator() {}

    public static float easeOutCubic(float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        float inv = 1f - clamped;
        return 1f - (inv * inv * inv);
    }

    public static float easeInOutQuad(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        return c < 0.5f ? 2f * c * c : 1f - (float) Math.pow(-2f * c + 2f, 2) / 2f;
    }

    public static float progressSince(long startMs, long durationMs) {
        if (BeroClientMod.MODULES.isEnabled("vis_ultra_fps") || !BeroClientMod.MODULES.isEnabled("vis_menu_anim")) {
            return 1f;
        }
        if (durationMs <= 0) return 1f;
        return Math.max(0f, Math.min(1f, (System.currentTimeMillis() - startMs) / (float) durationMs));
    }

    public static int withAlpha(int argb, float alphaMultiplier) {
        int a = (argb >>> 24) & 0xFF;
        int newA = Math.max(0, Math.min(255, Math.round(a * alphaMultiplier)));
        return (newA << 24) | (argb & 0x00FFFFFF);
    }

    public static int pulseColor(int baseArgb, float speed) {
        if (BeroClientMod.MODULES.isEnabled("vis_ultra_fps") || !BeroClientMod.MODULES.isEnabled("vis_accent_pulse")) {
            return baseArgb;
        }
        double wave = (Math.sin(System.currentTimeMillis() * 0.003 * speed) + 1.0) * 0.5;
        float factor = 0.78f + (float) (wave * 0.22);
        int a = (baseArgb >>> 24) & 0xFF;
        int r = Math.min(255, Math.round(((baseArgb >>> 16) & 0xFF) * factor));
        int g = Math.min(255, Math.round(((baseArgb >>> 8) & 0xFF) * factor));
        int b = Math.min(255, Math.round((baseArgb & 0xFF) * factor));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
