package com.bero.client.config;

import com.bero.client.BeroClientMod;
import com.bero.client.core.FeatureModule;
import com.bero.client.stats.PlayerStatsManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class BeroConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;

    public static class Data {
        public Map<String, Boolean> modules = new LinkedHashMap<>();
        public long slotCoins = 1000L;
        public long slotBestCoins = 1000L;
        public String lastBonusDate = "";
        public double donutSavingsGoal = 1_000_000.0;
        public String scratchpadNote = "DonutMC Goal: Flip spawners & hit $1M!";
        public List<String> savedWaypoints = new ArrayList<>();

        // v2.0 Cosmetics
        public String wingStyle = "CYBER";
        public String headStyle = "HALO";
        public String trailStyle = "NONE";
        public String cosmeticColor = "CYAN";

        // v2.0 Lifetime Player Statistics
        public long totalPlaytimeSeconds = 0L;
        public int totalSessions = 0;
        public int lifetimeKills = 0;
        public int lifetimeDeaths = 0;
        public int lifetimeWins = 0;
        public int lifetimePacksInstalled = 0;
        public int peakFps = 0;
        public double lifetimeDonutEarned = 0.0;
        public List<PlayerStatsManager.DailySnapshot> dailyHistory = new ArrayList<>();
    }

    private Data data = new Data();

    public BeroConfig() {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("beroclient.json");
    }

    public void load() {
        if (!Files.exists(configPath)) {
            BeroClientMod.STATS.onSessionStart();
            save();
            return;
        }
        try {
            String json = Files.readString(configPath, StandardCharsets.UTF_8);
            Data loaded = GSON.fromJson(json, Data.class);
            if (loaded != null) {
                this.data = loaded;
                if (data.modules != null) {
                    for (Map.Entry<String, Boolean> e : data.modules.entrySet()) {
                        BeroClientMod.MODULES.setEnabled(e.getKey(), Boolean.TRUE.equals(e.getValue()));
                    }
                }
                BeroClientMod.SLOTS.setCoins(data.slotCoins);
                BeroClientMod.SLOTS.setBestCoins(data.slotBestCoins);
                BeroClientMod.SLOTS.setLastBonusDate(data.lastBonusDate);
                BeroClientMod.DONUT.setSavingsGoal(data.donutSavingsGoal);

                BeroClientMod.COSMETICS.setWingStyleByName(data.wingStyle);
                BeroClientMod.COSMETICS.setHeadStyleByName(data.headStyle);
                BeroClientMod.COSMETICS.setTrailStyleByName(data.trailStyle);
                BeroClientMod.COSMETICS.setColorPresetByName(data.cosmeticColor);

                BeroClientMod.STATS.totalPlaytimeSeconds = data.totalPlaytimeSeconds;
                BeroClientMod.STATS.totalSessions = data.totalSessions;
                BeroClientMod.STATS.lifetimeKills = data.lifetimeKills;
                BeroClientMod.STATS.lifetimeDeaths = data.lifetimeDeaths;
                BeroClientMod.STATS.lifetimeWins = data.lifetimeWins;
                BeroClientMod.STATS.lifetimePacksInstalled = data.lifetimePacksInstalled;
                BeroClientMod.STATS.peakFps = data.peakFps;
                BeroClientMod.STATS.lifetimeDonutEarned = data.lifetimeDonutEarned;
                if (data.dailyHistory != null) {
                    BeroClientMod.STATS.dailyHistory = new ArrayList<>(data.dailyHistory);
                }
            }
        } catch (Exception ignored) {
        }
        BeroClientMod.STATS.onSessionStart();
        save();
    }

    public void save() {
        data.modules.clear();
        for (FeatureModule m : BeroClientMod.MODULES.getAll()) {
            data.modules.put(m.getId(), m.isEnabled());
        }
        data.slotCoins = BeroClientMod.SLOTS.getCoins();
        data.slotBestCoins = BeroClientMod.SLOTS.getBestCoins();
        data.lastBonusDate = BeroClientMod.SLOTS.getLastBonusDate();
        data.donutSavingsGoal = BeroClientMod.DONUT.getSavingsGoal();

        data.wingStyle = BeroClientMod.COSMETICS.getWingStyle().name();
        data.headStyle = BeroClientMod.COSMETICS.getHeadStyle().name();
        data.trailStyle = BeroClientMod.COSMETICS.getTrailStyle().name();
        data.cosmeticColor = BeroClientMod.COSMETICS.getColorPreset().name();

        data.totalPlaytimeSeconds = BeroClientMod.STATS.totalPlaytimeSeconds;
        data.totalSessions = BeroClientMod.STATS.totalSessions;
        data.lifetimeKills = BeroClientMod.STATS.lifetimeKills;
        data.lifetimeDeaths = BeroClientMod.STATS.lifetimeDeaths;
        data.lifetimeWins = BeroClientMod.STATS.lifetimeWins;
        data.lifetimePacksInstalled = BeroClientMod.STATS.lifetimePacksInstalled;
        data.peakFps = BeroClientMod.STATS.peakFps;
        data.lifetimeDonutEarned = BeroClientMod.STATS.lifetimeDonutEarned;
        data.dailyHistory = new ArrayList<>(BeroClientMod.STATS.dailyHistory);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public String getScratchpadNote() {
        return data.scratchpadNote == null ? "" : data.scratchpadNote;
    }

    public void setScratchpadNote(String note) {
        data.scratchpadNote = note;
        save();
    }

    public List<String> getSavedWaypoints() {
        if (data.savedWaypoints == null) data.savedWaypoints = new ArrayList<>();
        return data.savedWaypoints;
    }

    public void addWaypoint(String wp) {
        getSavedWaypoints().add(0, wp);
        while (data.savedWaypoints.size() > 15) {
            data.savedWaypoints.remove(data.savedWaypoints.size() - 1);
        }
        save();
    }
}
