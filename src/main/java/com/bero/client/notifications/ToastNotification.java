package com.bero.client.notifications;

public class ToastNotification {
    public enum Type {
        MONEY(0xFF22C55E, "$"),
        PVP_COACH(0xFF38BDF8, "PVP"),
        WARNING(0xFFEF4444, "!"),
        JACKPOT(0xFFFACC15, "777"),
        INFO(0xFFA855F7, "i");

        public final int color;
        public final String badge;

        Type(int color, String badge) {
            this.color = color;
            this.badge = badge;
        }
    }

    private final Type type;
    private final String title;
    private final String subtitle;
    private final long createdAt;
    private final long durationMs;

    public ToastNotification(Type type, String title, String subtitle, long durationMs) {
        this.type = type;
        this.title = title;
        this.subtitle = subtitle;
        this.createdAt = System.currentTimeMillis();
        this.durationMs = durationMs;
    }

    public Type getType() { return type; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public long getCreatedAt() { return createdAt; }
    public long getDurationMs() { return durationMs; }

    public boolean isExpired(long now) {
        return (now - createdAt) >= durationMs;
    }

    public float getSlideProgress(long now) {
        long elapsed = now - createdAt;
        long animMs = 320L;
        if (elapsed < animMs) {
            float t = elapsed / (float) animMs;
            float inv = 1f - t;
            return 1f - inv * inv * inv;
        }
        long remaining = durationMs - elapsed;
        if (remaining < animMs) {
            float t = Math.max(0f, remaining / (float) animMs);
            return t * t;
        }
        return 1f;
    }
}
