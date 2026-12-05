package com.bero.client.donut;

import com.bero.client.BeroClientMod;
import com.bero.client.notifications.ToastNotification;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DonutEconomyTracker {
    public record PaymentRecord(String time, String source, String sender, double amount, String formatted) {}

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Matches common DonutSMP / Essentials / Vault / DonutPay chat formats:
    // "You received $50,000 from PlayerName" | "PlayerName paid you $2.5M" | "Sold item on Auction for $150k"
    private static final Pattern RECEIVED_FROM = Pattern.compile(
            "(?:you\\s+(?:have\\s+)?received|received)\\s+\\$?([0-9][0-9.,]*\\s*[kKmMbBtT]?)\\s+from\\s+([A-Za-z0-9_.]{2,20})",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PAID_YOU = Pattern.compile(
            "([A-Za-z0-9_.]{2,20})\\s+(?:paid|sent|gave)\\s+you\\s+\\$?([0-9][0-9.,]*\\s*[kKmMbBtT]?)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern AH_SOLD = Pattern.compile(
            "(?:sold|bought\\s+your|auction|order).*?\\$([0-9][0-9.,]*\\s*[kKmMbBtT]?)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SHARDS_GAIN = Pattern.compile(
            "\\+?([0-9][0-9,]*)\\s+shards?",
            Pattern.CASE_INSENSITIVE);

    private double sessionIncome = 0.0;
    private double biggestPayment = 0.0;
    private double savingsGoal = 1_000_000.0;
    private int totalPaymentsCount = 0;
    private int lastMilestoneMillions = 0;
    private long sessionStartMs = System.currentTimeMillis();
    private long spawnerTimerEndMs = 0L;
    private final List<PaymentRecord> paymentHistory = new ArrayList<>();

    public void onChatMessage(String rawText) {
        if (rawText == null || rawText.isBlank()) return;
        String clean = stripFormatting(rawText).trim();

        Matcher m1 = RECEIVED_FROM.matcher(clean);
        if (m1.find()) {
            double amount = parseAmount(m1.group(1));
            String sender = m1.group(2);
            if (amount > 0) {
                registerIncome("PAY", sender, amount);
                return;
            }
        }

        Matcher m2 = PAID_YOU.matcher(clean);
        if (m2.find()) {
            String sender = m2.group(1);
            double amount = parseAmount(m2.group(2));
            if (amount > 0) {
                registerIncome("PAY", sender, amount);
                return;
            }
        }

        if (BeroClientMod.MODULES.isEnabled("donut_auction_detect") || BeroClientMod.MODULES.isEnabled("donut_orders_detect")) {
            Matcher m3 = AH_SOLD.matcher(clean);
            if (m3.find()) {
                double amount = parseAmount(m3.group(1));
                if (amount > 0) {
                    String src = clean.toLowerCase(Locale.ROOT).contains("order") ? "ORDER" : "AUCTION";
                    registerIncome(src, src + " Market", amount);
                    return;
                }
            }
        }

        if (BeroClientMod.MODULES.isEnabled("donut_shards_detect")) {
            Matcher ms = SHARDS_GAIN.matcher(clean);
            if (ms.find() && clean.toLowerCase(Locale.ROOT).contains("received")) {
                BeroClientMod.NOTIFICATIONS.push(ToastNotification.Type.INFO,
                        "SHARDS EARNED: +" + ms.group(1),
                        "DonutSMP Shards Tracker",
                        3500L, false);
            }
        }
    }

    public void simulateTestPayment(String sender, double amount) {
        registerIncome("TEST", sender, amount);
    }

    private void registerIncome(String source, String sender, double amount) {
        sessionIncome += amount;
        BeroClientMod.STATS.recordDonutIncome(amount);
        totalPaymentsCount++;
        if (amount > biggestPayment) biggestPayment = amount;
        String formatted = formatMoney(amount);
        String time = LocalTime.now().format(TIME_FMT);

        paymentHistory.add(0, new PaymentRecord(time, source, sender, amount, formatted));
        while (paymentHistory.size() > 25) {
            paymentHistory.remove(paymentHistory.size() - 1);
        }

        if (BeroClientMod.MODULES.isEnabled("donut_money_banner")) {
            BeroClientMod.NOTIFICATIONS.pushMoney(sender, formatted);
        }

        if (BeroClientMod.MODULES.isEnabled("donut_milestones")) {
            int millions = (int) (sessionIncome / 1_000_000.0);
            if (millions > lastMilestoneMillions) {
                lastMilestoneMillions = millions;
                BeroClientMod.NOTIFICATIONS.pushJackpot(
                        "MILESTONE: $" + millions + "M EARNED!",
                        "Amazing DonutSMP grind this session!");
            }
        }
    }

    public static String stripFormatting(String s) {
        return s.replaceAll("§[0-9a-fk-orA-FK-OR]", "");
    }

    public static double parseAmount(String raw) {
        if (raw == null) return 0;
        String s = raw.replace(",", "").replace("$", "").trim().toLowerCase(Locale.ROOT);
        double mult = 1.0;
        if (s.endsWith("k")) { mult = 1_000.0; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("m")) { mult = 1_000_000.0; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("b")) { mult = 1_000_000_000.0; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("t")) { mult = 1_000_000_000_000.0; s = s.substring(0, s.length() - 1); }
        try {
            return Double.parseDouble(s.trim()) * mult;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static String formatMoney(double amount) {
        if (amount >= 1_000_000_000.0) return String.format("$%.2fB", amount / 1_000_000_000.0);
        if (amount >= 1_000_000.0) return String.format("$%.2fM", amount / 1_000_000.0);
        if (amount >= 1_000.0) return String.format("$%.1fK", amount / 1_000.0);
        return String.format("$%.0f", amount);
    }

    public double getSessionIncome() { return sessionIncome; }
    public double getBiggestPayment() { return biggestPayment; }
    public int getTotalPaymentsCount() { return totalPaymentsCount; }
    public double getSavingsGoal() { return savingsGoal; }
    public void setSavingsGoal(double goal) { this.savingsGoal = Math.max(1000.0, goal); }

    public double getHourlyRate() {
        double hours = Math.max(1.0 / 60.0, (System.currentTimeMillis() - sessionStartMs) / 3_600_000.0);
        return sessionIncome / hours;
    }

    public double getGoalProgressPercent() {
        return Math.min(100.0, (sessionIncome / savingsGoal) * 100.0);
    }

    public List<PaymentRecord> getPaymentHistory() {
        return Collections.unmodifiableList(paymentHistory);
    }

    public void startSpawnerTimer(int minutes) {
        spawnerTimerEndMs = System.currentTimeMillis() + minutes * 60_000L;
    }

    public int getSpawnerTimerSecondsLeft() {
        long rem = spawnerTimerEndMs - System.currentTimeMillis();
        return rem > 0 ? (int) (rem / 1000L) : 0;
    }

    public void tick() {
        if (spawnerTimerEndMs > 0 && System.currentTimeMillis() >= spawnerTimerEndMs) {
            spawnerTimerEndMs = 0L;
            if (BeroClientMod.MODULES.isEnabled("donut_spawner_timer")) {
                BeroClientMod.NOTIFICATIONS.push(ToastNotification.Type.MONEY,
                        "SPAWNER TIMER DONE!",
                        "Time to harvest & sell your DonutSMP drops!",
                        5000L, true);
            }
        }
    }

    public void resetSession() {
        sessionIncome = 0.0;
        biggestPayment = 0.0;
        totalPaymentsCount = 0;
        lastMilestoneMillions = 0;
        sessionStartMs = System.currentTimeMillis();
        paymentHistory.clear();
    }
}
