package com.bero.client.hud;

import com.bero.client.BeroClientMod;
import com.bero.client.donut.DonutEconomyTracker;
import com.bero.client.pvp.PvpSessionStats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class BeroHudRenderer {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private final long sessionStartMs = System.currentTimeMillis();

    public void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options.hudHidden) return;
        TextRenderer font = client.textRenderer;
        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        // Always render top-screen animated notifications (DonutMC Money, PvP Coach, Alerts)
        BeroClientMod.NOTIFICATIONS.render(context, font, sw);

        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) return;

        boolean minimal = BeroClientMod.MODULES.isEnabled("hud_minimal_mode");
        int accent = BeroClientMod.MODULES.getActiveAccentColor();

        // Left HUD Stack (Performance, Coords, Server, Session)
        List<String> leftLines = new ArrayList<>();
        if (BeroClientMod.MODULES.isEnabled("hud_fps")) {
            leftLines.add("FPS: " + client.getCurrentFps());
        }
        if (BeroClientMod.MODULES.isEnabled("hud_ping") && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            int ping = entry != null ? entry.getLatency() : 0;
            leftLines.add("Ping: " + ping + " ms");
        }
        if (BeroClientMod.MODULES.isEnabled("hud_memory")) {
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
            long maxMb = rt.maxMemory() / (1024 * 1024);
            int pct = maxMb > 0 ? (int) ((usedMb * 100) / maxMb) : 0;
            leftLines.add("RAM: " + usedMb + "/" + maxMb + "MB (" + pct + "%)");
        }
        if (BeroClientMod.MODULES.isEnabled("hud_coords")) {
            leftLines.add(String.format("XYZ: %.0f / %.0f / %.0f", player.getX(), player.getY(), player.getZ()));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_nether_coords")) {
            leftLines.add(String.format("Nether: %.0f / %.0f", player.getX() / 8.0, player.getZ() / 8.0));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_direction")) {
            leftLines.add("Dir: " + getCardinal(player.getYaw()));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_chunk_coords")) {
            leftLines.add("Chunk: " + player.getChunkPos().x + ", " + player.getChunkPos().z);
        }
        if (BeroClientMod.MODULES.isEnabled("hud_bps_speed")) {
            double bps = player.getVelocity().horizontalLength() * 20.0;
            leftLines.add(String.format("Speed: %.1f b/s", bps));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_server_pill") && client.getCurrentServerEntry() != null) {
            leftLines.add("Server: " + client.getCurrentServerEntry().address);
        }
        if (BeroClientMod.MODULES.isEnabled("hud_real_clock")) {
            leftLines.add("Clock: " + LocalTime.now().format(CLOCK_FMT));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_session_timer")) {
            long sec = (System.currentTimeMillis() - sessionStartMs) / 1000L;
            leftLines.add(String.format("Session: %02d:%02d", sec / 60, sec % 60));
        }
        if (BeroClientMod.MODULES.isEnabled("hud_world_day")) {
            leftLines.add("Day: " + (client.world.getTimeOfDay() / 24000L));
        }

        drawCard(context, font, 6, 6, leftLines, accent, minimal);

        // Right HUD Stack (PvP Stats & DonutSMP Economy)
        List<String> rightLines = new ArrayList<>();
        PvpSessionStats pvp = BeroClientMod.PVP.getCurrentStats();
        if (BeroClientMod.MODULES.isEnabled("pvp_cps_tracker")) {
            rightLines.add("CPS: " + BeroClientMod.PVP.getLeftCps() + " | " + BeroClientMod.PVP.getRightCps());
        }
        if (BeroClientMod.MODULES.isEnabled("pvp_combo_counter")) {
            rightLines.add("Combo: " + BeroClientMod.PVP.getCurrentCombo() + " (Max " + pvp.maxCombo + ")");
        }
        if (BeroClientMod.MODULES.isEnabled("pvp_kd_session")) {
            rightLines.add(String.format("%s K/D: %d/%d (%.1f)",
                    BeroClientMod.PVP.getActiveMode().getDisplayName(), pvp.kills, pvp.deaths, pvp.getKdRatio()));
        }
        if (BeroClientMod.MODULES.isEnabled("pvp_crit_analyzer") && pvp.totalHits > 0) {
            rightLines.add(String.format("Crit: %.0f%% | Timing: %.0f%%", pvp.getCritRate(), pvp.getCooldownEfficiency()));
        }
        if (BeroClientMod.MODULES.isEnabled("pvp_combat_tag") && BeroClientMod.PVP.getCombatTagSecondsRemaining() > 0) {
            rightLines.add("Combat Tag: " + BeroClientMod.PVP.getCombatTagSecondsRemaining() + "s");
        }
        if (BeroClientMod.MODULES.isEnabled("pvp_totem_alert")) {
            rightLines.add("Totems: " + BeroClientMod.PVP.countTotems(player));
        }
        if (BeroClientMod.MODULES.isEnabled("donut_session_income") && BeroClientMod.DONUT.getSessionIncome() > 0) {
            rightLines.add("DonutMC: " + DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getSessionIncome()));
        }
        if (BeroClientMod.MODULES.isEnabled("donut_hourly_rate") && BeroClientMod.DONUT.getSessionIncome() > 0) {
            rightLines.add("Rate: " + DonutEconomyTracker.formatMoney(BeroClientMod.DONUT.getHourlyRate()) + "/hr");
        }
        if (BeroClientMod.MODULES.isEnabled("donut_spawner_timer") && BeroClientMod.DONUT.getSpawnerTimerSecondsLeft() > 0) {
            int rem = BeroClientMod.DONUT.getSpawnerTimerSecondsLeft();
            rightLines.add(String.format("Spawner: %02d:%02d", rem / 60, rem % 60));
        }

        if (!rightLines.isEmpty()) {
            int maxW = 0;
            for (String s : rightLines) maxW = Math.max(maxW, font.getWidth(s));
            drawCard(context, font, sw - maxW - 18, 6, rightLines, accent, minimal);
        }

        // Bottom-Left Armor, Held Item & Potions
        List<String> gearLines = new ArrayList<>();
        if (BeroClientMod.MODULES.isEnabled("hud_armor_status")) {
            String armorLine = buildArmorSummary(player);
            if (!armorLine.isEmpty()) gearLines.add(armorLine);
        }
        if (BeroClientMod.MODULES.isEnabled("hud_held_durability")) {
            ItemStack main = player.getMainHandStack();
            if (!main.isEmpty() && main.isDamageable()) {
                int rem = main.getMaxDamage() - main.getDamage();
                gearLines.add("Hand: " + rem + "/" + main.getMaxDamage());
            }
        }
        if (BeroClientMod.MODULES.isEnabled("hud_consumables")) {
            int gapples = countItem(player, Items.GOLDEN_APPLE);
            int pearls = countItem(player, Items.ENDER_PEARL);
            gearLines.add("Gapples: " + gapples + " | Pearls: " + pearls);
        }
        if (BeroClientMod.MODULES.isEnabled("hud_potions")) {
            for (StatusEffectInstance eff : player.getStatusEffects()) {
                int sec = eff.getDuration() / 20;
                String name = eff.getEffectType().value().getName().getString();
                gearLines.add(name + " " + String.format("%d:%02d", sec / 60, sec % 60));
            }
        }
        if (!gearLines.isEmpty()) {
            int cardH = gearLines.size() * 11 + 8;
            drawCard(context, font, 6, sh - cardH - 6, gearLines, accent, minimal);
        }

        // Optional Compact Keystrokes (bottom-right)
        if (BeroClientMod.MODULES.isEnabled("hud_keystrokes")) {
            drawKeystrokes(context, font, client, sw - 74, sh - 54, accent);
        }
    }

    private void drawCard(DrawContext context, TextRenderer font, int x, int y, List<String> lines, int accent, boolean minimal) {
        if (lines.isEmpty()) return;
        int maxW = 0;
        for (String line : lines) {
            maxW = Math.max(maxW, font.getWidth(line));
        }
        int pad = minimal ? 3 : 5;
        int w = maxW + pad * 2 + 3;
        int h = lines.size() * 11 + pad * 2 - 2;
        if (!minimal) {
            context.fill(x, y, x + w, y + h, 0x990B1120);
            context.fill(x, y, x + 2, y + h, accent);
        }
        int ty = y + pad;
        for (String line : lines) {
            int color = 0xFFF1F5F9;
            if (line.startsWith("FPS:") && BeroClientMod.MODULES.isEnabled("vis_fps_color")) {
                int fps = MinecraftClient.getInstance().getCurrentFps();
                color = fps >= 60 ? 0xFF4ADE80 : (fps >= 30 ? 0xFFFACC15 : 0xFFF87171);
            } else if (line.startsWith("DonutMC:") || line.startsWith("Rate:")) {
                color = 0xFF4ADE80;
            } else if (line.startsWith("Combat Tag:")) {
                color = 0xFFF87171;
            }
            context.drawTextWithShadow(font, Text.literal(line), x + pad + 2, ty, color);
            ty += 11;
        }
    }

    private void drawKeystrokes(DrawContext context, TextRenderer font, MinecraftClient client, int x, int y, int accent) {
        drawKeyBox(context, font, x + 22, y, 20, 18, "W", client.options.forwardKey.isPressed(), accent);
        drawKeyBox(context, font, x, y + 20, 20, 18, "A", client.options.leftKey.isPressed(), accent);
        drawKeyBox(context, font, x + 22, y + 20, 20, 18, "S", client.options.backKey.isPressed(), accent);
        drawKeyBox(context, font, x + 44, y + 20, 20, 18, "D", client.options.rightKey.isPressed(), accent);
        drawKeyBox(context, font, x, y + 40, 64, 12, "SPACE", client.options.jumpKey.isPressed(), accent);
    }

    private void drawKeyBox(DrawContext ctx, TextRenderer font, int x, int y, int w, int h, String label, boolean pressed, int accent) {
        ctx.fill(x, y, x + w, y + h, pressed ? accent : 0x880B1120);
        int textColor = pressed ? 0xFF0B1120 : 0xFFE2E8F0;
        ctx.drawCenteredTextWithShadow(font, Text.literal(label), x + w / 2, y + (h - 8) / 2, textColor);
    }

    private String buildArmorSummary(ClientPlayerEntity player) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] tags = {"H", "C", "L", "B"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < slots.length; i++) {
            ItemStack st = player.getEquippedStack(slots[i]);
            if (!st.isEmpty() && st.isDamageable() && st.getMaxDamage() > 0) {
                int pct = ((st.getMaxDamage() - st.getDamage()) * 100) / st.getMaxDamage();
                if (!sb.isEmpty()) sb.append(" ");
                sb.append(tags[i]).append(":").append(pct).append("%");
            }
        }
        return sb.toString();
    }

    private int countItem(ClientPlayerEntity player, net.minecraft.item.Item item) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isOf(item)) count += st.getCount();
        }
        return count;
    }

    private static String getCardinal(float yaw) {
        float rot = ((yaw % 360) + 360) % 360;
        String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        return dirs[Math.round(rot / 45f) % 8];
    }
}
