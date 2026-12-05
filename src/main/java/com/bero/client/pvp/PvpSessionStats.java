package com.bero.client.pvp;

public class PvpSessionStats {
    public int kills = 0;
    public int deaths = 0;
    public int wins = 0;
    public int losses = 0;
    public int currentStreak = 0;
    public int bestStreak = 0;
    public int totalHits = 0;
    public int critHits = 0;
    public int maxCombo = 0;
    public int optimalCooldownHits = 0;

    public double getKdRatio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }

    public double getWinRate() {
        int total = wins + losses;
        return total == 0 ? 0.0 : (wins * 100.0) / total;
    }

    public double getCritRate() {
        return totalHits == 0 ? 0.0 : (critHits * 100.0) / totalHits;
    }

    public double getCooldownEfficiency() {
        return totalHits == 0 ? 100.0 : (optimalCooldownHits * 100.0) / totalHits;
    }
}
