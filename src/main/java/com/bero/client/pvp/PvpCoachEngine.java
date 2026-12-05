package com.bero.client.pvp;

import com.bero.client.BeroClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class PvpCoachEngine {
    private PvpGamemode activeMode = PvpGamemode.SWORD;
    private final Map<PvpGamemode, PvpSessionStats> statsByMode = new EnumMap<>(PvpGamemode.class);
    private final Deque<Long> leftClicks = new ConcurrentLinkedDeque<>();
    private final Deque<Long> rightClicks = new ConcurrentLinkedDeque<>();
    private final List<String> recentFeedback = new ArrayList<>();

    private int currentCombo = 0;
    private long lastHitMs = 0L;
    private long combatTagEndMs = 0L;
    private long lastLowHpAlertMs = 0L;
    private long lastLowArmorAlertMs = 0L;
    private long lastCoachTipMs = 0L;
    private float lastKnownHealth = 20f;

    public PvpCoachEngine() {
        for (PvpGamemode mode : PvpGamemode.values()) {
            statsByMode.put(mode, new PvpSessionStats());
        }
        recentFeedback.add("Select your active gamemode and start fighting to receive live coaching.");
    }

    public PvpGamemode getActiveMode() { return activeMode; }

    public void setActiveMode(PvpGamemode mode) {
        this.activeMode = mode;
        addFeedback("Switched active mode to " + mode.getDisplayName() + ". Tip: " + mode.getCoreTip());
    }

    public PvpSessionStats getStats(PvpGamemode mode) {
        return statsByMode.computeIfAbsent(mode, k -> new PvpSessionStats());
    }

    public PvpSessionStats getCurrentStats() {
        return getStats(activeMode);
    }

    public Map<PvpGamemode, PvpSessionStats> getAllStats() {
        return statsByMode;
    }

    public void recordLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    public void recordRightClick() {
        rightClicks.addLast(System.currentTimeMillis());
    }

    public int getLeftCps() {
        pruneClicks(leftClicks);
        return leftClicks.size();
    }

    public int getRightCps() {
        pruneClicks(rightClicks);
        return rightClicks.size();
    }

    private void pruneClicks(Deque<Long> deque) {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!deque.isEmpty() && deque.peekFirst() < cutoff) {
            deque.pollFirst();
        }
    }

    public void onPlayerAttack(ClientPlayerEntity player) {
        long now = System.currentTimeMillis();
        recordLeftClick();
        PvpSessionStats s = getCurrentStats();
        s.totalHits++;

        float cooldown = player.getAttackCooldownProgress(0.5f);
        if (cooldown >= 0.88f) {
            s.optimalCooldownHits++;
        } else if (BeroClientMod.MODULES.isEnabled("pvp_swing_efficiency") && (now - lastCoachTipMs) > 12000L) {
            lastCoachTipMs = now;
            String tip = "Wait for 100% attack cooldown! Spamming lowers damage in 1.21 PvP.";
            addFeedback(tip);
            if (BeroClientMod.MODULES.isEnabled("pvp_live_coach")) {
                BeroClientMod.NOTIFICATIONS.pushCoachTip("COACH: TIMING", tip);
            }
        }

        boolean isCrit = player.fallDistance > 0.0F && !player.isOnGround() && !player.isClimbing() && !player.isTouchingWater();
        if (isCrit) {
            s.critHits++;
        }

        if (now - lastHitMs <= 3500L) {
            currentCombo++;
        } else {
            currentCombo = 1;
        }
        lastHitMs = now;
        if (currentCombo > s.maxCombo) {
            s.maxCombo = currentCombo;
        }
        combatTagEndMs = now + 15000L;

        if (currentCombo == 5 && BeroClientMod.MODULES.isEnabled("pvp_live_coach")) {
            BeroClientMod.NOTIFICATIONS.pushCoachTip("5-HIT COMBO!", "Great spacing! Keep W-tapping to hold knockback.");
        }
    }

    public void onChatMessage(String cleanText, String playerName) {
        if (cleanText == null || cleanText.isEmpty() || playerName == null) return;
        String lower = cleanText.toLowerCase(Locale.ROOT);
        String me = playerName.toLowerCase(Locale.ROOT);

        if ((lower.contains("killed by " + me) || lower.contains("was slain by " + me) || lower.contains(me + " eliminated"))
                && !lower.startsWith(me + " was")) {
            recordKill();
        } else if (lower.startsWith(me + " was ") || lower.contains(me + " died")) {
            recordDeath();
        } else if ((lower.contains("victory") || lower.contains("you won") || lower.contains("winner: " + me))
                && lower.length() < 90) {
            recordWin();
        } else if ((lower.contains("defeat") || lower.contains("you lost")) && lower.length() < 90) {
            recordLoss();
        }
    }

    public void recordKill() {
        PvpSessionStats s = getCurrentStats();
        s.kills++;
        BeroClientMod.STATS.recordKill();
        String summary = String.format("Kill #%d in %s | Crit %.0f%% | Timing %.0f%%",
                s.kills, activeMode.getDisplayName(), s.getCritRate(), s.getCooldownEfficiency());
        addFeedback(summary);
        if (BeroClientMod.MODULES.isEnabled("pvp_post_fight_card")) {
            BeroClientMod.NOTIFICATIONS.pushCoachTip("KILL RECORDED", summary);
        }
    }

    public void recordDeath() {
        PvpSessionStats s = getCurrentStats();
        s.deaths++;
        BeroClientMod.STATS.recordDeath();
        currentCombo = 0;
        String correction = buildCorrectionTip(s);
        addFeedback("Death Correction: " + correction);
        if (BeroClientMod.MODULES.isEnabled("pvp_post_fight_card")) {
            BeroClientMod.NOTIFICATIONS.pushCoachTip("COACH CORRECTION", correction);
        }
    }

    public void recordWin() {
        PvpSessionStats s = getCurrentStats();
        s.wins++;
        BeroClientMod.STATS.recordWin();
        s.currentStreak++;
        if (s.currentStreak > s.bestStreak) s.bestStreak = s.currentStreak;
        if (BeroClientMod.MODULES.isEnabled("qol_auto_gg_hint")) {
            BeroClientMod.NOTIFICATIONS.pushCoachTip("VICTORY! (Streak: " + s.currentStreak + ")", "Don't forget to drop a 'gg' in chat!");
        }
    }

    public void recordLoss() {
        PvpSessionStats s = getCurrentStats();
        s.losses++;
        s.currentStreak = 0;
    }

    public String buildCorrectionTip(PvpSessionStats s) {
        if (s.totalHits >= 10 && s.getCooldownEfficiency() < 70.0) {
            return "Slow your clicks slightly — aim for 90%+ swing cooldown charge.";
        }
        if (s.totalHits >= 10 && s.getCritRate() < 15.0 && (activeMode == PvpGamemode.SWORD || activeMode == PvpGamemode.AXE)) {
            return "Mix in jump-crits when the enemy is knocked back or recovering.";
        }
        if (s.maxCombo <= 2 && s.totalHits >= 8) {
            return "Practice quick W-taps right after each hit to reset sprint KB.";
        }
        return activeMode.getCoreTip();
    }

    public void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        long now = System.currentTimeMillis();

        if (now - lastHitMs > 4000L) {
            currentCombo = 0;
        }

        float hp = player.getHealth();
        if (hp < lastKnownHealth) {
            currentCombo = 0;
            combatTagEndMs = now + 15000L;
        }
        lastKnownHealth = hp;

        if (BeroClientMod.MODULES.isEnabled("pvp_low_hp_alert") && hp > 0 && hp <= 6.0f && (now - lastLowHpAlertMs) > 8000L) {
            lastLowHpAlertMs = now;
            BeroClientMod.NOTIFICATIONS.pushWarning("LOW HEALTH (" + String.format("%.1f", hp / 2f) + " Hearts)", "Eat a Golden Apple, splash, or disengage!");
        }

        if (BeroClientMod.MODULES.isEnabled("pvp_low_armor_alert") && (now - lastLowArmorAlertMs) > 15000L) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getEquippedStack(slot);
                if (!stack.isEmpty() && stack.isDamageable()) {
                    int max = stack.getMaxDamage();
                    int rem = max - stack.getDamage();
                    if (max > 0 && (rem * 100 / max) <= 18) {
                        lastLowArmorAlertMs = now;
                        BeroClientMod.NOTIFICATIONS.pushWarning("LOW ARMOR: " + slot.getName().toUpperCase(Locale.ROOT),
                                "Only " + (rem * 100 / max) + "% durability left — swap or mend!");
                        break;
                    }
                }
            }
        }
    }

    public int countTotems(ClientPlayerEntity player) {
        if (player == null) return 0;
        int total = 0;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) total++;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isOf(Items.TOTEM_OF_UNDYING)) total += st.getCount();
        }
        return total;
    }

    public int getCurrentCombo() { return currentCombo; }

    public int getCombatTagSecondsRemaining() {
        long rem = combatTagEndMs - System.currentTimeMillis();
        return rem > 0 ? (int) Math.ceil(rem / 1000.0) : 0;
    }

    public List<String> getRecentFeedback() {
        return Collections.unmodifiableList(recentFeedback);
    }

    public void addFeedback(String line) {
        recentFeedback.add(0, line);
        while (recentFeedback.size() > 12) {
            recentFeedback.remove(recentFeedback.size() - 1);
        }
    }

    public void resetSession() {
        for (PvpGamemode m : PvpGamemode.values()) {
            statsByMode.put(m, new PvpSessionStats());
        }
        currentCombo = 0;
        addFeedback("Session PvP stats reset.");
    }
}
