package com.bero.client.games;

import java.util.Random;

public final class MiniGamesEngine {
    private final Random random = new Random();

    // Blackjack state
    private int playerHand = 0;
    private int dealerHand = 0;
    private boolean bjActive = false;
    private String bjStatus = "Press Deal to play Blackjack (21)!";

    // High-Low Dice state
    private String diceStatus = "Guess High (8-12) or Low (2-6) on 2d6!";

    // PvP Reflex Trainer state
    private boolean reflexWaiting = false;
    private boolean reflexReady = false;
    private long reflexGoTimeMs = 0L;
    private long lastReflexMs = -1L;
    private long bestReflexMs = -1L;

    public void dealBlackjack() {
        playerHand = drawCard() + drawCard();
        dealerHand = drawCard();
        bjActive = true;
        bjStatus = "Your hand: " + playerHand + " | Dealer shows: " + dealerHand;
    }

    public void hitBlackjack(SlotMachineEngine bank) {
        if (!bjActive) return;
        playerHand += drawCard();
        if (playerHand > 21) {
            bjActive = false;
            bjStatus = "BUST (" + playerHand + ")! Dealer wins.";
        } else if (playerHand == 21) {
            standBlackjack(bank);
        } else {
            bjStatus = "Your hand: " + playerHand + " | Dealer shows: " + dealerHand;
        }
    }

    public void standBlackjack(SlotMachineEngine bank) {
        if (!bjActive) return;
        bjActive = false;
        while (dealerHand < 17) {
            dealerHand += drawCard();
        }
        if (dealerHand > 21 || playerHand > dealerHand) {
            bank.setCoins(bank.getCoins() + 100);
            bjStatus = "YOU WIN! (" + playerHand + " vs " + dealerHand + ") +100 Coins";
        } else if (playerHand == dealerHand) {
            bjStatus = "PUSH (Tie at " + playerHand + ")";
        } else {
            bjStatus = "DEALER WINS (" + dealerHand + " vs " + playerHand + ")";
        }
    }

    private int drawCard() {
        return Math.min(10, random.nextInt(13) + 1);
    }

    public void rollDice(boolean guessHigh, SlotMachineEngine bank) {
        int d1 = random.nextInt(6) + 1;
        int d2 = random.nextInt(6) + 1;
        int sum = d1 + d2;
        boolean won = (guessHigh && sum >= 8) || (!guessHigh && sum <= 6);
        if (won) {
            bank.setCoins(bank.getCoins() + 40);
            diceStatus = "Rolled " + d1 + "+" + d2 + "=" + sum + " -> WIN! (+40 Coins)";
        } else {
            diceStatus = "Rolled " + d1 + "+" + d2 + "=" + sum + " -> Miss! Try again.";
        }
    }

    public void startReflexTest() {
        reflexWaiting = true;
        reflexReady = false;
        reflexGoTimeMs = System.currentTimeMillis() + 1400L + random.nextInt(2200);
    }

    public void tickReflex() {
        if (reflexWaiting && System.currentTimeMillis() >= reflexGoTimeMs) {
            reflexWaiting = false;
            reflexReady = true;
        }
    }

    public String clickReflex() {
        if (reflexWaiting) {
            reflexWaiting = false;
            return "Too early! Wait for GREEN.";
        }
        if (reflexReady) {
            reflexReady = false;
            lastReflexMs = System.currentTimeMillis() - reflexGoTimeMs;
            if (bestReflexMs < 0 || lastReflexMs < bestReflexMs) {
                bestReflexMs = lastReflexMs;
            }
            return "Reaction: " + lastReflexMs + " ms (Best: " + bestReflexMs + " ms)";
        }
        startReflexTest();
        return "Wait for GREEN...";
    }

    public String getBjStatus() { return bjStatus; }
    public boolean isBjActive() { return bjActive; }
    public String getDiceStatus() { return diceStatus; }
    public boolean isReflexWaiting() { return reflexWaiting; }
    public boolean isReflexReady() { return reflexReady; }
    public long getLastReflexMs() { return lastReflexMs; }
    public long getBestReflexMs() { return bestReflexMs; }
}
