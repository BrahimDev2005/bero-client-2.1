package com.bero.client.games;

import com.bero.client.BeroClientMod;

import java.time.LocalDate;
import java.util.Random;

public final class SlotMachineEngine {
    public enum Symbol {
        SEVEN("7", 0xFFFFD700, 50),
        DIAMOND("DIA", 0xFF38BDF8, 20),
        EMERALD("EMR", 0xFF22C55E, 12),
        GOLD("GLD", 0xFFF59E0B, 8),
        BELL("BEL", 0xFFA855F7, 5),
        CHERRY("CHR", 0xFFFF4D6D, 3);

        public final String label;
        public final int color;
        public final int tripleMultiplier;

        Symbol(String label, int color, int tripleMultiplier) {
            this.label = label;
            this.color = color;
            this.tripleMultiplier = tripleMultiplier;
        }
    }

    private final Random random = new Random();
    private final Symbol[] reels = {Symbol.SEVEN, Symbol.SEVEN, Symbol.SEVEN};
    private long coins = 1000;
    private long bestCoins = 1000;
    private int currentBet = 50;
    private int winStreak = 0;
    private int totalSpins = 0;
    private String lastBonusDate = "";
    private String statusMessage = "Ready! Spin the 777 Slot Machine (Virtual Fun Coins).";

    private boolean spinning = false;
    private long spinEndMs = 0L;
    private long lastReelTickMs = 0L;

    public boolean startSpin() {
        if (spinning) return false;
        if (coins < currentBet) {
            statusMessage = "Not enough BeroCoins! Claim Daily Bonus or lower bet.";
            return false;
        }
        coins -= currentBet;
        totalSpins++;
        spinning = true;
        spinEndMs = System.currentTimeMillis() + 1150L;
        lastReelTickMs = 0L;
        statusMessage = "Spinning...";
        return true;
    }

    public void tick() {
        if (!spinning) return;
        long now = System.currentTimeMillis();
        if (now - lastReelTickMs >= 75L) {
            lastReelTickMs = now;
            Symbol[] all = Symbol.values();
            for (int i = 0; i < 3; i++) {
                reels[i] = all[random.nextInt(all.length)];
            }
        }
        if (now >= spinEndMs) {
            spinning = false;
            finalizeSpin();
        }
    }

    private void finalizeSpin() {
        // Slightly weighted fun odds
        for (int i = 0; i < 3; i++) {
            reels[i] = rollWeighted();
        }

        if (reels[0] == reels[1] && reels[1] == reels[2]) {
            winStreak++;
            int streakMult = BeroClientMod.MODULES.isEnabled("game_streak_mult") ? Math.min(3, 1 + (winStreak / 2)) : 1;
            long payout = (long) currentBet * reels[0].tripleMultiplier * streakMult;
            coins += payout;
            if (coins > bestCoins) bestCoins = coins;
            if (reels[0] == Symbol.SEVEN) {
                statusMessage = "MEGA 777 JACKPOT!! +" + payout + " BeroCoins!";
                BeroClientMod.NOTIFICATIONS.pushJackpot("777 MEGA JACKPOT!", "Won +" + payout + " virtual BeroCoins!");
            } else {
                statusMessage = "TRIPLE " + reels[0].label + "! Won +" + payout + " coins (x" + streakMult + ")";
                BeroClientMod.NOTIFICATIONS.pushJackpot("SLOT WIN!", "+" + payout + " BeroCoins!");
            }
        } else if (reels[0] == reels[1] || reels[1] == reels[2] || reels[0] == reels[2]) {
            winStreak++;
            long payout = currentBet * 2L;
            coins += payout;
            if (coins > bestCoins) bestCoins = coins;
            statusMessage = "PAIR MATCH! Won +" + payout + " coins (Streak: " + winStreak + ")";
        } else {
            winStreak = 0;
            statusMessage = "No match — try again! (-" + currentBet + " coins)";
        }
        BeroClientMod.CONFIG.save();
    }

    private Symbol rollWeighted() {
        int r = random.nextInt(100);
        if (r < 9) return Symbol.SEVEN;
        if (r < 21) return Symbol.DIAMOND;
        if (r < 37) return Symbol.EMERALD;
        if (r < 55) return Symbol.GOLD;
        if (r < 76) return Symbol.BELL;
        return Symbol.CHERRY;
    }

    public boolean claimDailyBonus() {
        String today = LocalDate.now().toString();
        if (today.equals(lastBonusDate)) {
            statusMessage = "Daily bonus already claimed today! Come back tomorrow.";
            return false;
        }
        lastBonusDate = today;
        coins += 500;
        if (coins > bestCoins) bestCoins = coins;
        statusMessage = "Claimed +500 Daily BeroCoins!";
        BeroClientMod.CONFIG.save();
        return true;
    }

    public Symbol[] getReels() { return reels; }
    public long getCoins() { return coins; }
    public void setCoins(long coins) { this.coins = Math.max(0, coins); }
    public long getBestCoins() { return bestCoins; }
    public void setBestCoins(long bestCoins) { this.bestCoins = Math.max(this.coins, bestCoins); }
    public int getCurrentBet() { return currentBet; }
    public void cycleBet() {
        currentBet = switch (currentBet) {
            case 25 -> 50;
            case 50 -> 100;
            case 100 -> 250;
            case 250 -> 500;
            default -> 25;
        };
    }
    public int getWinStreak() { return winStreak; }
    public int getTotalSpins() { return totalSpins; }
    public boolean isSpinning() { return spinning; }
    public String getStatusMessage() { return statusMessage; }
    public String getLastBonusDate() { return lastBonusDate; }
    public void setLastBonusDate(String date) { this.lastBonusDate = date == null ? "" : date; }
}
