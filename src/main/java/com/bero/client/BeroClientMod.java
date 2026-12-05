package com.bero.client;

import com.bero.client.api.McTiersClient;
import com.bero.client.api.MojangLookupClient;
import com.bero.client.config.BeroConfig;
import com.bero.client.core.ModuleRegistry;
import com.bero.client.cosmetics.CosmeticsManager;
import com.bero.client.donut.DonutEconomyTracker;
import com.bero.client.games.MiniGamesEngine;
import com.bero.client.games.SlotMachineEngine;
import com.bero.client.hud.BeroHudRenderer;
import com.bero.client.notifications.NotificationManager;
import com.bero.client.notifications.ToastNotification;
import com.bero.client.packs.ResourcePackBrowser;
import com.bero.client.pvp.PvpCoachEngine;
import com.bero.client.stats.PlayerStatsManager;
import com.bero.client.ui.*;
import com.bero.client.ui.widgets.GlassButton;
import net.minecraft.item.Items;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class BeroClientMod implements ClientModInitializer {
    public static final String MOD_ID = "beroclient";

    public static final ModuleRegistry MODULES = new ModuleRegistry();
    public static final NotificationManager NOTIFICATIONS = new NotificationManager();
    public static final PvpCoachEngine PVP = new PvpCoachEngine();
    public static final DonutEconomyTracker DONUT = new DonutEconomyTracker();
    public static final McTiersClient MCTIERS = new McTiersClient();
    public static final MojangLookupClient MOJANG = new MojangLookupClient();
    public static final SlotMachineEngine SLOTS = new SlotMachineEngine();
    public static final MiniGamesEngine GAMES = new MiniGamesEngine();
    public static final CosmeticsManager COSMETICS = new CosmeticsManager();
    public static final ResourcePackBrowser PACKS = new ResourcePackBrowser();
    public static final PlayerStatsManager STATS = new PlayerStatsManager();
    public static final BeroHudRenderer HUD = new BeroHudRenderer();
    public static BeroConfig CONFIG;

    private static KeyBinding openHubKey;
    private static KeyBinding openPvpKey;
    private static KeyBinding openDonutKey;
    private static KeyBinding openSlotsKey;
    private static KeyBinding openMcTiersKey;
    private static KeyBinding openCosmeticsKey;
    private static KeyBinding openPacksKey;
    private static KeyBinding openStatsKey;
    private static KeyBinding quickZoomKey;

    private boolean zoomActive = false;
    private int savedFov = 80;
    private long lastRamAlertMs = 0L;
    private long lastBreakAlertMs = System.currentTimeMillis();

    @Override
    public void onInitializeClient() {
        CONFIG = new BeroConfig();
        CONFIG.load();

        registerKeyBindings();
        registerHud();
        registerMainMenuButton();
        registerChatListeners();
        registerCombatTelemetry();
        registerTickLoop();
    }

    private void registerKeyBindings() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openHubKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_hub", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        openPvpKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_pvp", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, category));
        openDonutKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_donut", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
        openSlotsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_slots", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        openMcTiersKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_mctiers", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, category));
        openCosmeticsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_cosmetics", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_U, category));
        openPacksKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_packs", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, category));
        openStatsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.open_stats", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_I, category));
        quickZoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beroclient.quick_zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
    }

    private void registerHud() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "hud"),
                HUD::render
        );
    }

    private void registerMainMenuButton() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen && MODULES.isEnabled("qol_main_menu_btn")) {
                Screens.getButtons(screen).add(
                        new GlassButton(10, 10, 162, 22, "BeroClient v2.1", Items.DIAMOND_SWORD, btn -> client.setScreen(new BeroHubScreen(screen))).setHighlighted(true)
                );
            } else if (screen instanceof GameMenuScreen && MODULES.isEnabled("qol_pause_menu_btn")) {
                Screens.getButtons(screen).add(
                        new GlassButton(10, 10, 138, 22, "BeroClient v2.1", Items.DIAMOND_SWORD, btn -> client.setScreen(new BeroHubScreen(screen))).setHighlighted(true)
                );
            }
        });
    }

    private void registerChatListeners() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleIncomingText(message.getString()));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> handleIncomingText(message.getString()));
    }

    private void handleIncomingText(String text) {
        if (text == null || text.isBlank()) return;
        DONUT.onChatMessage(text);
        MinecraftClient client = MinecraftClient.getInstance();
        String playerName = (client != null && client.getSession() != null) ? client.getSession().getUsername() : "";
        PVP.onChatMessage(DonutEconomyTracker.stripFormatting(text), playerName);

        if (MODULES.isEnabled("tool_chat_highlight") && !playerName.isEmpty()
                && text.toLowerCase().contains(playerName.toLowerCase())
                && !text.toLowerCase().contains("received") && !text.toLowerCase().contains("paid")) {
            NOTIFICATIONS.push(ToastNotification.Type.INFO, "MENTION IN CHAT",
                    text.length() > 48 ? text.substring(0, 45) + "..." : text, 3200L, false);
        }
    }

    private void registerCombatTelemetry() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && MinecraftClient.getInstance().player == player) {
                PVP.onPlayerAttack(MinecraftClient.getInstance().player);
            }
            return ActionResult.PASS;
        });
    }

    private void registerTickLoop() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHubKey.wasPressed()) client.setScreen(new BeroHubScreen(client.currentScreen));
            while (openPvpKey.wasPressed()) client.setScreen(new PvpCoachScreen(client.currentScreen));
            while (openDonutKey.wasPressed()) client.setScreen(new DonutHelperScreen(client.currentScreen));
            while (openSlotsKey.wasPressed()) client.setScreen(new SlotMachineScreen(client.currentScreen));
            while (openMcTiersKey.wasPressed()) client.setScreen(new McTiersSearchScreen(client.currentScreen));
            while (openCosmeticsKey.wasPressed()) client.setScreen(new CosmeticsScreen(client.currentScreen));
            while (openPacksKey.wasPressed()) client.setScreen(new ResourcePackScreen(client.currentScreen));
            while (openStatsKey.wasPressed()) client.setScreen(new PlayerStatsScreen(client.currentScreen));

            if (MODULES.isEnabled("vis_smooth_zoom")) {
                if (quickZoomKey.isPressed() && !zoomActive && client.currentScreen == null) {
                    savedFov = client.options.getFov().getValue();
                    client.options.getFov().setValue(30);
                    zoomActive = true;
                } else if (!quickZoomKey.isPressed() && zoomActive) {
                    client.options.getFov().setValue(savedFov);
                    zoomActive = false;
                }
            }

            if (MODULES.isEnabled("qol_toggle_sprint") && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true);
                }
            }

            if (MODULES.isEnabled("vis_safe_bright") && client.options.getGamma().getValue() < 1.0) {
                client.options.getGamma().setValue(1.0);
            }

            PVP.tick(client);
            DONUT.tick();
            SLOTS.tick();
            COSMETICS.tick(client);
            STATS.tick(client);

            long now = System.currentTimeMillis();
            if (MODULES.isEnabled("vis_ram_guard") && (now - lastRamAlertMs) > 60_000L) {
                Runtime rt = Runtime.getRuntime();
                long used = rt.totalMemory() - rt.freeMemory();
                long max = rt.maxMemory();
                if (max > 0 && (used * 100 / max) >= 88) {
                    lastRamAlertMs = now;
                    NOTIFICATIONS.pushWarning("HIGH RAM USAGE (" + (used * 100 / max) + "%)",
                            "Consider enabling 'FPS' preset in BeroClient Hub.");
                }
            }

            if (MODULES.isEnabled("qol_break_reminder") && (now - lastBreakAlertMs) > 45 * 60_000L) {
                lastBreakAlertMs = now;
                NOTIFICATIONS.push(ToastNotification.Type.INFO, "BREAK REMINDER",
                        "Drink water & rest your eyes for 30 seconds!", 5000L, false);
            }
        });
    }
}
