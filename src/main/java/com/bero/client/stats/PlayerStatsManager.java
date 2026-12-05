package com.bero.client.stats;

import com.bero.client.BeroClientMod;
import net.minecraft.client.MinecraftClient;

import java.time.LocalDate;
import java.util.*;

public final class PlayerStatsManager {
    public static class DailySnapshot {
        public String date;
        public int minutesPlayed;
        public int kills;
        public int deaths;
        public double donutEarned;
        public int avgFps;
        public int fpsSamples;

        public DailySnapshot() {}
        public DailySnapshot(String date) { this.date = date; }
    }

    public long totalPlaytimeSeconds = 0L;
    public int totalSessions = 0;
    public int lifetimeKills = 0;
    public int lifetimeDeaths = 0;
    public int lifetimeWins = 0;
    public int lifetimePacksInstalled = 0;
    public int peakFps = 0;
    public double lifetimeDonutEarned = 0.0;
    public List<DailySnapshot> dailyHistory = new ArrayList<>();

    private long lastTickMs = System.currentTimeMillis();
    private int secondAccumulator = 0;

    public void onSessionStart() {
        totalSessions++;
        getTodaySnapshot();
    }

    public DailySnapshot getTodaySnapshot() {
        String today = LocalDate.now().toString();
        for (DailySnapshot s : dailyHistory) {
            if (today.equals(s.date)) return s;
        }
        DailySnapshot fresh = new DailySnapshot(today);
        dailyHistory.add(fresh);
        while (dailyHistory.size() > 14) {
            dailyHistory.remove(0);
        }
        return fresh;
    }

    public void tick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (now - lastTickMs < 1000L) return;
        lastTickMs = now;

        if (client != null && client.player != null) {
            totalPlaytimeSeconds++;
            secondAccumulator++;
            int fps = client.getCurrentFps();
            if (fps > peakFps) peakFps = fps;

            DailySnapshot today = getTodaySnapshot();
            if (fps > 0) {
                today.avgFps = ((today.avgFps * today.fpsSamples) + fps) / (today.fpsSamples + 1);
                today.fpsSamples++;
            }
            if (secondAccumulator >= 60) {
                secondAccumulator = 0;
                today.minutesPlayed++;
                BeroClientMod.CONFIG.save();
            }
        }
    }

    public void recordKill() {
        lifetimeKills++;
        getTodaySnapshot().kills++;
    }

    public void recordDeath() {
        lifetimeDeaths++;
        getTodaySnapshot().deaths++;
    }

    public void recordWin() {
        lifetimeWins++;
    }

    public void recordDonutIncome(double amount) {
        lifetimeDonutEarned += amount;
        getTodaySnapshot().donutEarned += amount;
    }

    public void recordPackInstalled() {
        lifetimePacksInstalled++;
        BeroClientMod.CONFIG.save();
    }

    public double getLifetimeKd() {
        return lifetimeDeaths == 0 ? lifetimeKills : (double) lifetimeKills / lifetimeDeaths;
    }

    public String getFormattedPlaytime() {
        long hrs = totalPlaytimeSeconds / 3600L;
        long mins = (totalPlaytimeSeconds % 3600L) / 60L;
        return hrs + "h " + mins + "m";
    }
}
