package com.bero.client.core;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.*;

public final class ModuleRegistry {
    private final List<FeatureModule> modules = new ArrayList<>(280);
    private final Map<String, FeatureModule> byId = new HashMap<>(360);

    public ModuleRegistry() {
        // PVP_COACH (32 modules)
        add("pvp_gamemode_tracker", "Gamemode Progress Tracker", ModuleCategory.PVP_COACH, "Tracks wins, losses, kills, and streaks per PvP gamemode.", Items.DIAMOND_SWORD, true);
        add("pvp_live_coach", "Live PvP Coach Tips", ModuleCategory.PVP_COACH, "Shows real-time fair-play combat tips and corrections.", Items.ENCHANTED_BOOK, true);
        add("pvp_crit_analyzer", "Crit-Hit Rate Analyzer", ModuleCategory.PVP_COACH, "Measures jump-crit ratio during melee fights.", Items.NETHERITE_SWORD, true);
        add("pvp_combo_counter", "Combo Streak Counter", ModuleCategory.PVP_COACH, "Tracks consecutive landed hits before taking damage.", Items.BLAZE_POWDER, true);
        add("pvp_cps_tracker", "CPS Left & Right Counter", ModuleCategory.PVP_COACH, "Monitors left and right click speed per second.", Items.FEATHER, true);
        add("pvp_wtap_rhythm", "W-Tap Rhythm Coach", ModuleCategory.PVP_COACH, "Gives spacing and sprint-reset timing suggestions.", Items.SUGAR, true);
        add("pvp_strafe_hint", "Strafe Balance Hint", ModuleCategory.PVP_COACH, "Reminds you to vary A/D strafe patterns in duels.", Items.LEATHER_BOOTS, false);
        add("pvp_swing_efficiency", "Swing Efficiency Metric", ModuleCategory.PVP_COACH, "Tracks 100% cooldown-timed hits vs spam clicks.", Items.CLOCK, true);
        add("pvp_kd_session", "Session K/D Tracker", ModuleCategory.PVP_COACH, "Tracks kills, deaths, and K/D ratio this session.", Items.IRON_SWORD, true);
        add("pvp_win_streak", "Win-Streak Tracker", ModuleCategory.PVP_COACH, "Records current and best win streaks per gamemode.", Items.GOLDEN_SWORD, true);
        add("pvp_low_hp_alert", "Low-HP Warning Banner", ModuleCategory.PVP_COACH, "Flashes a clean top alert when health drops below 6 HP.", Items.GLISTERING_MELON_SLICE, true);
        add("pvp_low_armor_alert", "Low-Armor Durability Alert", ModuleCategory.PVP_COACH, "Alerts when any equipped armor piece drops under 18%.", Items.DIAMOND_CHESTPLATE, true);
        add("pvp_totem_alert", "Totem Count & Pop Alert", ModuleCategory.PVP_COACH, "Tracks totems in inventory and alerts when low.", Items.TOTEM_OF_UNDYING, true);
        add("pvp_pearl_timer", "Ender Pearl Cooldown HUD", ModuleCategory.PVP_COACH, "Shows ender pearl throw cooldown cleanly.", Items.ENDER_PEARL, false);
        add("pvp_shield_timer", "Shield Disable Tracker", ModuleCategory.PVP_COACH, "Tracks shield cooldown state during Axe/SMP fights.", Items.SHIELD, false);
        add("pvp_post_fight_card", "Post-Fight Summary Toast", ModuleCategory.PVP_COACH, "Displays a quick coaching summary after kills or deaths.", Items.PAPER, true);
        add("pvp_combat_tag", "Combat Timer (15s)", ModuleCategory.PVP_COACH, "Shows local 15-second combat engagement countdown.", Items.REDSTONE, true);
        add("pvp_warmup_reminder", "Warmup Routine Hint", ModuleCategory.PVP_COACH, "Suggests a 2-minute reflex/CPS warmup on first launch.", Items.EXPERIENCE_BOTTLE, false);
        add("pvp_axe_switch_tip", "Axe-to-Sword Switch Coach", ModuleCategory.PVP_COACH, "Coaches clean shield-break follow-ups in Axe PvP.", Items.DIAMOND_AXE, false);
        add("pvp_mace_timing", "Mace Wind-Charge Coach", ModuleCategory.PVP_COACH, "Provides smash-height & wind-charge timing tips.", Items.MACE, false);
        add("pvp_crystal_safety", "Crystal Safety Checklist", ModuleCategory.PVP_COACH, "Reminds you to check offhand totem & blast protection.", Items.END_CRYSTAL, false);
        add("pvp_pot_count", "Splash Healing Counter", ModuleCategory.PVP_COACH, "Counts remaining Instant Health splash potions.", Items.SPLASH_POTION, false);
        add("pvp_gapple_alert", "Low Golden Apple Alert", ModuleCategory.PVP_COACH, "Warns when Golden Apples drop below 3 in hotbar.", Items.GOLDEN_APPLE, false);
        add("pvp_egap_counter", "Enchanted Gapple Counter", ModuleCategory.PVP_COACH, "Tracks Enchanted Golden Apples in your inventory.", Items.ENCHANTED_GOLDEN_APPLE, false);
        add("pvp_bow_tension", "Bow Draw Coach Hint", ModuleCategory.PVP_COACH, "Reminds you to fully draw shots for crit arrow damage.", Items.BOW, false);
        add("pvp_crossbow_ready", "Crossbow Load Indicator", ModuleCategory.PVP_COACH, "Highlights when offhand/mainhand crossbow is charged.", Items.CROSSBOW, false);
        add("pvp_cobweb_count", "Cobweb & Lava Counter", ModuleCategory.PVP_COACH, "Tracks UHC utility cobwebs and lava buckets.", Items.COBWEB, false);
        add("pvp_water_clutch", "Water Bucket Check", ModuleCategory.PVP_COACH, "Verifies a water bucket is in your hotbar before fights.", Items.WATER_BUCKET, false);
        add("pvp_kill_sound", "Elimination Chime Sound", ModuleCategory.PVP_COACH, "Plays a crisp sound when a kill is detected in chat.", Items.NOTE_BLOCK, true);
        add("pvp_streak_banner", "Killstreak Milestone Banner", ModuleCategory.PVP_COACH, "Celebrates 3, 5, and 10 killstreaks with a top banner.", Items.NETHER_STAR, true);
        add("pvp_duel_timer", "Duel Round Duration", ModuleCategory.PVP_COACH, "Measures length of each PvP engagement.", Items.RECOVERY_COMPASS, false);
        add("pvp_match_grade", "Post-Match Performance Grade", ModuleCategory.PVP_COACH, "Grades your fight (S/A/B/C) from crit & timing metrics.", Items.GOLD_INGOT, true);
        // HUD_WIDGETS (34 modules)
        add("hud_fps", "FPS Counter", ModuleCategory.HUD_WIDGETS, "Displays live frames per second with color coding.", Items.REDSTONE_LAMP, true);
        add("hud_ping", "Ping / Latency Pill", ModuleCategory.HUD_WIDGETS, "Displays current server ping in milliseconds.", Items.REPEATER, true);
        add("hud_coords", "Coordinates (X / Y / Z)", ModuleCategory.HUD_WIDGETS, "Displays compact player coordinates.", Items.COMPASS, true);
        add("hud_nether_coords", "Nether/Overworld Converter", ModuleCategory.HUD_WIDGETS, "Auto-converts Overworld coords to Nether (÷8).", Items.OBSIDIAN, true);
        add("hud_biome", "Biome Indicator", ModuleCategory.HUD_WIDGETS, "Displays current biome name cleanly.", Items.GRASS_BLOCK, false);
        add("hud_direction", "Compass Direction", ModuleCategory.HUD_WIDGETS, "Shows cardinal facing direction (N/NE/E/SE/S/SW/W/NW).", Items.MAP, true);
        add("hud_server_pill", "Server Address Pill", ModuleCategory.HUD_WIDGETS, "Displays current multiplayer server address.", Items.BEACON, true);
        add("hud_real_clock", "Real-World Clock", ModuleCategory.HUD_WIDGETS, "Displays your local PC clock (HH:mm).", Items.CLOCK, true);
        add("hud_session_timer", "Session Playtime Timer", ModuleCategory.HUD_WIDGETS, "Tracks how long you have played this session.", Items.SAND, true);
        add("hud_armor_status", "Armor Durability HUD", ModuleCategory.HUD_WIDGETS, "Displays percentage durability for Helm/Chest/Legs/Boots.", Items.DIAMOND_HELMET, true);
        add("hud_potions", "Active Potions HUD", ModuleCategory.HUD_WIDGETS, "Lists active status effects and remaining durations.", Items.POTION, true);
        add("hud_held_durability", "Held Item Durability", ModuleCategory.HUD_WIDGETS, "Displays remaining durability of main-hand item.", Items.ANVIL, true);
        add("hud_bps_speed", "Speedometer (Blocks/Sec)", ModuleCategory.HUD_WIDGETS, "Shows movement speed in blocks per second.", Items.MINECART, false);
        add("hud_consumables", "Arrows & Golden Apples", ModuleCategory.HUD_WIDGETS, "Counts arrows, golden apples, and pearls in inventory.", Items.ARROW, false);
        add("hud_keystrokes", "Compact Keystrokes", ModuleCategory.HUD_WIDGETS, "Shows live W/A/S/D and Space key press states.", Items.STONE_BUTTON, false);
        add("hud_memory", "RAM / Heap Monitor", ModuleCategory.HUD_WIDGETS, "Shows JVM memory usage % (great for 3GB heap).", Items.AMETHYST_SHARD, true);
        add("hud_food_sat", "Hunger & Saturation Pill", ModuleCategory.HUD_WIDGETS, "Shows hunger and saturation levels numerically.", Items.COOKED_BEEF, false);
        add("hud_world_day", "World Day Counter", ModuleCategory.HUD_WIDGETS, "Shows current Minecraft world day count.", Items.SUNFLOWER, false);
        add("hud_chunk_coords", "Chunk Coordinates", ModuleCategory.HUD_WIDGETS, "Displays current chunk X/Z coordinates.", Items.BRICKS, false);
        add("hud_minimal_mode", "Compact Minimal HUD", ModuleCategory.HUD_WIDGETS, "Shrinks padding and hides backgrounds for max view.", Items.GLASS_PANE, false);
        add("hud_xp_level", "XP Level & Progress Pill", ModuleCategory.HUD_WIDGETS, "Displays exact XP level in the HUD card.", Items.EXPERIENCE_BOTTLE, false);
        add("hud_inv_slots", "Free Inventory Slots", ModuleCategory.HUD_WIDGETS, "Shows how many empty inventory slots remain.", Items.CHEST, false);
        add("hud_offhand_pill", "Offhand Item Indicator", ModuleCategory.HUD_WIDGETS, "Shows offhand item name and stack count.", Items.TOTEM_OF_UNDYING, false);
        add("hud_pitch_yaw", "Exact Yaw & Pitch Angles", ModuleCategory.HUD_WIDGETS, "Displays precise look angles for building & farms.", Items.SPYGLASS, false);
        add("hud_light_level", "Block Light Level", ModuleCategory.HUD_WIDGETS, "Shows light level at feet to prevent mob spawns.", Items.TORCH, false);
        add("hud_player_count", "Online Players Counter", ModuleCategory.HUD_WIDGETS, "Shows how many players are currently on the server.", Items.PLAYER_HEAD, false);
        add("hud_elytra_dur", "Elytra Durability Pill", ModuleCategory.HUD_WIDGETS, "Highlights remaining Elytra flight durability.", Items.ELYTRA, false);
        add("hud_firework_count", "Firework Rocket Counter", ModuleCategory.HUD_WIDGETS, "Counts firework rockets in your inventory.", Items.FIREWORK_ROCKET, false);
        add("hud_shulker_count", "Shulker Box Counter", ModuleCategory.HUD_WIDGETS, "Counts shulker boxes carried in inventory.", Items.SHULKER_BOX, false);
        add("hud_tnt_count", "Obsidian & Anchor Counter", ModuleCategory.HUD_WIDGETS, "Counts obsidian and respawn anchors for CPvP.", Items.RESPAWN_ANCHOR, false);
        add("hud_sprint_state", "Sprint Status Badge", ModuleCategory.HUD_WIDGETS, "Displays [Sprinting] indicator cleanly on HUD.", Items.FEATHER, false);
        add("hud_sneak_state", "Sneak Status Badge", ModuleCategory.HUD_WIDGETS, "Displays [Sneaking] indicator cleanly on HUD.", Items.LEATHER_LEGGINGS, false);
        add("hud_weather_badge", "Weather Indicator", ModuleCategory.HUD_WIDGETS, "Shows Clear / Rain / Thunder world status.", Items.WATER_BUCKET, false);
        add("hud_fps_min_max", "FPS Stability Range", ModuleCategory.HUD_WIDGETS, "Tracks peak session FPS alongside live FPS.", Items.LIGHTNING_ROD, false);
        // COSMETICS (26 modules)
        add("cos_master_enable", "Cosmetics Engine Master", ModuleCategory.COSMETICS, "Enables client-side 3D particle wings, hats & trails.", Items.ELYTRA, true);
        add("cos_wings_enable", "3D Player Wings", ModuleCategory.COSMETICS, "Renders glowing client-side wings behind your player.", Items.PHANTOM_MEMBRANE, true);
        add("cos_head_enable", "Player Headwear & Halo", ModuleCategory.COSMETICS, "Renders Halo, Royal Crown, Devil Horns, or Cyber Visor.", Items.GOLDEN_HELMET, true);
        add("cos_trail_enable", "Footstep & Aura Trails", ModuleCategory.COSMETICS, "Adds Flame, Frost, Ender, Heart, or Cyber trails.", Items.BLAZE_ROD, false);
        add("cos_hide_first_person", "Hide in First-Person", ModuleCategory.COSMETICS, "Auto-hides cosmetics in 1st person so PvP aim stays clean.", Items.GLASS, true);
        add("cos_wing_flap", "Dynamic Wing Flap", ModuleCategory.COSMETICS, "Smoothly animates wing flapping rhythm.", Items.FEATHER, true);
        add("cos_rainbow_cycle", "Rainbow RGB Cosmetic Pulse", ModuleCategory.COSMETICS, "Cycles smooth rainbow hues across wings & aura.", Items.PRISMARINE_CRYSTALS, false);
        add("cos_dragon_preset", "Style: Dragon Wings", ModuleCategory.COSMETICS, "Sharp wide dragon-rib wing silhouette.", Items.DRAGON_HEAD, false);
        add("cos_angel_preset", "Style: Angel Wings", ModuleCategory.COSMETICS, "High-arc radiant angel wing silhouette.", Items.QUARTZ, false);
        add("cos_cyber_preset", "Style: Cyber Neon Wings", ModuleCategory.COSMETICS, "Sleek geometric cyan esports wings.", Items.DIAMOND, true);
        add("cos_phoenix_preset", "Style: Phoenix Flame Wings", ModuleCategory.COSMETICS, "Tall blazing phoenix wing silhouette.", Items.FIRE_CHARGE, false);
        add("cos_crystal_preset", "Style: Crystal Prism Wings", ModuleCategory.COSMETICS, "Faceted glowing crystal wing silhouette.", Items.AMETHYST_CLUSTER, false);
        add("cos_butterfly_preset", "Style: Butterfly Wings", ModuleCategory.COSMETICS, "Symmetric curved butterfly wing silhouette.", Items.POPPY, false);
        add("cos_halo_preset", "Head: Golden Halo", ModuleCategory.COSMETICS, "Floating rotating golden halo above your head.", Items.GOLD_NUGGET, true);
        add("cos_crown_preset", "Head: Royal Crown", ModuleCategory.COSMETICS, "Spiked golden crown ring above your head.", Items.GOLD_BLOCK, false);
        add("cos_horns_preset", "Head: Devil Horns", ModuleCategory.COSMETICS, "Crimson twin horns floating above your head.", Items.NETHER_WART, false);
        add("cos_visor_preset", "Head: Cyber Visor", ModuleCategory.COSMETICS, "Glowing neon visor line across eye level.", Items.LIGHT_BLUE_STAINED_GLASS, false);
        add("cos_orbit_preset", "Head: Emerald Orbit", ModuleCategory.COSMETICS, "Twin orbiting emerald & cyan spheres around head.", Items.EMERALD, false);
        add("cos_trail_flame", "Trail: Flame Sparks", ModuleCategory.COSMETICS, "Leaves warm flame particles while sprinting.", Items.TORCH, false);
        add("cos_trail_frost", "Trail: Frost Snowflakes", ModuleCategory.COSMETICS, "Leaves icy snowflake particles while moving.", Items.SNOWBALL, false);
        add("cos_trail_ender", "Trail: Ender Dust", ModuleCategory.COSMETICS, "Leaves mysterious purple ender particles.", Items.ENDER_EYE, false);
        add("cos_trail_heart", "Trail: Heart Aura", ModuleCategory.COSMETICS, "Emits floating heart particles periodically.", Items.RED_TULIP, false);
        add("cos_trail_cyber", "Trail: Cyber Ground Ring", ModuleCategory.COSMETICS, "Draws a glowing neon ring around your feet.", Items.SEA_LANTERN, false);
        add("cos_low_density", "FPS-Friendly Particle Cap", ModuleCategory.COSMETICS, "Limits cosmetic particles to keep FPS rock-solid.", Items.SLIME_BALL, true);
        add("cos_wardrobe_shortcut", "Wardrobe Quick Hotkey", ModuleCategory.COSMETICS, "Open Cosmetics Wardrobe anytime with U key.", Items.ARMOR_STAND, true);
        add("cos_save_outfit", "Auto-Save Outfit Preset", ModuleCategory.COSMETICS, "Persists selected wings, head, and trail across restarts.", Items.NAME_TAG, true);
        // RESOURCE_PACKS (22 modules)
        add("pack_store_enable", "In-Game Modrinth Pack Store", ModuleCategory.RESOURCE_PACKS, "Browse and download resource packs inside Minecraft.", Items.PAINTING, true);
        add("pack_oneclick_dl", "1-Click Resource Pack Install", ModuleCategory.RESOURCE_PACKS, "Downloads .zip directly into .minecraft/resourcepacks.", Items.HOPPER, true);
        add("pack_auto_scan", "Auto-Scan New Packs", ModuleCategory.RESOURCE_PACKS, "Scans newly downloaded packs immediately without restart.", Items.SPYGLASS, true);
        add("pack_quick_reload", "1-Click Resource Reload", ModuleCategory.RESOURCE_PACKS, "Triggers instant resource reload from Pack Store.", Items.CLOCK, true);
        add("pack_pvp_filter", "Quick Filter: PvP 16x Packs", ModuleCategory.RESOURCE_PACKS, "Instant search preset for clean 16x PvP packs.", Items.DIAMOND_SWORD, true);
        add("pack_fps_filter", "Quick Filter: 8x8/4x4 FPS", ModuleCategory.RESOURCE_PACKS, "Instant search preset for ultra-lightweight FPS packs.", Items.FEATHER, true);
        add("pack_sky_filter", "Quick Filter: Custom Skies", ModuleCategory.RESOURCE_PACKS, "Instant search preset for starry & sunset sky overlays.", Items.NETHER_STAR, true);
        add("pack_ui_filter", "Quick Filter: Dark Mode UI", ModuleCategory.RESOURCE_PACKS, "Instant search preset for clean dark GUI packs.", Items.BLACK_STAINED_GLASS, true);
        add("pack_sword_filter", "Quick Filter: Short Swords", ModuleCategory.RESOURCE_PACKS, "Search preset for low-fire & short-sword PvP packs.", Items.IRON_SWORD, true);
        add("pack_sound_filter", "Quick Filter: Crisp Sounds", ModuleCategory.RESOURCE_PACKS, "Search preset for custom hit/click sound packs.", Items.JUKEBOX, true);
        add("pack_dl_toast", "Download Complete Banner", ModuleCategory.RESOURCE_PACKS, "Shows animated top banner when pack install finishes.", Items.BELL, true);
        add("pack_ver_prefer", "Prefer 1.21.11 Compatible", ModuleCategory.RESOURCE_PACKS, "Automatically prioritizes 1.21.11 pack releases.", Items.EMERALD, true);
        add("pack_safe_names", "Safe Filename Sanitizer", ModuleCategory.RESOURCE_PACKS, "Cleans special characters from downloaded pack names.", Items.SHEARS, true);
        add("pack_install_count", "Installed Packs Counter", ModuleCategory.RESOURCE_PACKS, "Tracks total packs installed via BeroClient.", Items.BOOK, true);
        add("pack_local_list", "Local Pack Folder Summary", ModuleCategory.RESOURCE_PACKS, "Shows how many packs exist in your resourcepacks folder.", Items.CHEST, true);
        add("pack_retry_guard", "Network Timeout Guard", ModuleCategory.RESOURCE_PACKS, "Safely catches slow connections without freezing game.", Items.SHIELD, true);
        add("pack_author_badge", "Creator Attribution Display", ModuleCategory.RESOURCE_PACKS, "Displays Modrinth pack author & download count.", Items.PLAYER_HEAD, true);
        add("pack_desc_preview", "Pack Description Preview", ModuleCategory.RESOURCE_PACKS, "Shows concise pack summary before downloading.", Items.PAPER, true);
        add("pack_no_alttab", "Zero-Browser Pack Workflow", ModuleCategory.RESOURCE_PACKS, "Never leave Minecraft to grab a fresh PvP pack.", Items.ENDER_CHEST, true);
        add("pack_totem_filter", "Quick Filter: Small Totems", ModuleCategory.RESOURCE_PACKS, "Search preset for compact pop-up totem overlays.", Items.TOTEM_OF_UNDYING, true);
        add("pack_ore_filter", "Quick Filter: Outlined Ores", ModuleCategory.RESOURCE_PACKS, "Search preset for clean bordered ore textures.", Items.DIAMOND_ORE, true);
        add("pack_crosshair_filter", "Quick Filter: Crosshairs", ModuleCategory.RESOURCE_PACKS, "Search preset for crisp PvP crosshair packs.", Items.TARGET, true);
        // STATISTICS (24 modules)
        add("stat_screen_enable", "Player Statistics Dashboard", ModuleCategory.STATISTICS, "Dedicated screen tracking your progress over time.", Items.WRITABLE_BOOK, true);
        add("stat_playtime", "Lifetime Playtime Tracker", ModuleCategory.STATISTICS, "Tracks total hours & minutes played across sessions.", Items.CLOCK, true);
        add("stat_daily_chart", "Daily Playtime Trend Chart", ModuleCategory.STATISTICS, "Visual bar chart of your activity over recent days.", Items.MAP, true);
        add("stat_kd_chart", "K/D Progression Chart", ModuleCategory.STATISTICS, "Tracks your combat kills & deaths trend over time.", Items.DIAMOND_SWORD, true);
        add("stat_donut_chart", "DonutMC Earnings Chart", ModuleCategory.STATISTICS, "Visualizes your DonutSMP earnings across days.", Items.EMERALD, true);
        add("stat_fps_chart", "Average FPS Trend Tracker", ModuleCategory.STATISTICS, "Monitors average and peak FPS per day.", Items.REDSTONE_LAMP, true);
        add("stat_sessions_count", "Total Sessions Counter", ModuleCategory.STATISTICS, "Counts how many sessions you have played.", Items.COMPASS, true);
        add("stat_lifetime_kills", "Lifetime Kills Counter", ModuleCategory.STATISTICS, "Persistent total PvP eliminations.", Items.IRON_SWORD, true);
        add("stat_lifetime_deaths", "Lifetime Deaths Counter", ModuleCategory.STATISTICS, "Persistent total deaths for accurate K/D.", Items.BONE, true);
        add("stat_lifetime_wins", "Lifetime Wins Counter", ModuleCategory.STATISTICS, "Persistent total recorded PvP wins.", Items.GOLDEN_APPLE, true);
        add("stat_lifetime_donut", "Lifetime DonutMC Earnings", ModuleCategory.STATISTICS, "Cumulative $ tracked across all DonutSMP sessions.", Items.GOLD_BLOCK, true);
        add("stat_peak_fps", "All-Time Peak FPS Record", ModuleCategory.STATISTICS, "Remembers the highest FPS your laptop achieved.", Items.LIGHTNING_ROD, true);
        add("stat_packs_dl", "Lifetime Packs Downloaded", ModuleCategory.STATISTICS, "Counts total resource packs installed in-game.", Items.PAINTING, true);
        add("stat_autosave_min", "Per-Minute Stats Auto-Save", ModuleCategory.STATISTICS, "Saves your lifetime stats safely every 60 seconds.", Items.KNOWLEDGE_BOOK, true);
        add("stat_14day_window", "14-Day History Retention", ModuleCategory.STATISTICS, "Keeps a rolling 14-day history for trend graphs.", Items.BOOKSHELF, true);
        add("stat_kd_badge", "Combat Rank Rating Badge", ModuleCategory.STATISTICS, "Calculates an overall Bronze-to-Grandmaster score.", Items.NETHER_STAR, true);
        add("stat_crit_history", "Crit Efficiency Summary", ModuleCategory.STATISTICS, "Highlights your melee crit consistency.", Items.NETHERITE_SWORD, true);
        add("stat_streak_record", "All-Time Best Streak", ModuleCategory.STATISTICS, "Highlights your longest PvP win streak.", Items.BLAZE_POWDER, true);
        add("stat_casino_stats", "777 Arcade High-Score", ModuleCategory.STATISTICS, "Tracks peak virtual BeroCoins & total spins.", Items.GOLD_INGOT, true);
        add("stat_reflex_pb", "Personal Best Reflex (ms)", ModuleCategory.STATISTICS, "Tracks your fastest PvP reaction speed record.", Items.FEATHER, true);
        add("stat_today_summary", "Today's Activity Snapshot", ModuleCategory.STATISTICS, "Shows today's minutes, kills, and DonutMC earnings.", Items.SUNFLOWER, true);
        add("stat_growth_arrow", "Day-over-Day Growth Hint", ModuleCategory.STATISTICS, "Compares today's performance against previous sessions.", Items.EXPERIENCE_BOTTLE, true);
        add("stat_clean_reset", "Optional Stats Reset Guard", ModuleCategory.STATISTICS, "Protects lifetime stats from accidental wipes.", Items.SHIELD, true);
        add("stat_json_export", "Human-Readable JSON Storage", ModuleCategory.STATISTICS, "Stores all statistics cleanly in config/beroclient.json.", Items.PAPER, true);
        // DONUT_SMP (26 modules)
        add("donut_money_banner", "Top-Screen Money Banner", ModuleCategory.DONUT_SMP, "Drops an animated top banner whenever someone pays you.", Items.EMERALD, true);
        add("donut_money_sound", "Payment Cha-Ching Sound", ModuleCategory.DONUT_SMP, "Plays an XP chime when incoming money is detected.", Items.EXPERIENCE_BOTTLE, true);
        add("donut_session_income", "Session Income HUD", ModuleCategory.DONUT_SMP, "Displays total money earned in the current session.", Items.GOLD_INGOT, true);
        add("donut_hourly_rate", "Income Rate ($/hr) HUD", ModuleCategory.DONUT_SMP, "Calculates your live DonutSMP earnings per hour.", Items.CLOCK, true);
        add("donut_top_payment", "Biggest Payment Tracker", ModuleCategory.DONUT_SMP, "Remembers your largest single payment received.", Items.DIAMOND, true);
        add("donut_payment_log", "Recent Payments History", ModuleCategory.DONUT_SMP, "Logs senders, amounts, and timestamps in DonutMC Hub.", Items.BOOK, true);
        add("donut_auction_detect", "Auction Sale Detector", ModuleCategory.DONUT_SMP, "Detects /ah sale messages and adds them to income.", Items.GOLD_BLOCK, true);
        add("donut_orders_detect", "Orders Fill Detector", ModuleCategory.DONUT_SMP, "Tracks fulfilled /orders earnings automatically.", Items.CHEST, true);
        add("donut_shards_detect", "Shards Gain Detector", ModuleCategory.DONUT_SMP, "Detects shard rewards in chat and shows a toast.", Items.AMETHYST_SHARD, true);
        add("donut_spawner_timer", "Spawner Harvest Timer", ModuleCategory.DONUT_SMP, "15-minute countdown timer for spawner collection.", Items.SPAWNER, true);
        add("donut_afk_tracker", "AFK Profit Timer", ModuleCategory.DONUT_SMP, "Tracks AFK duration and estimated farm yield.", Items.CAMPFIRE, false);
        add("donut_money_guide", "Fast Money-Making Guide", ModuleCategory.DONUT_SMP, "Built-in DonutSMP money strategies & flip playbooks.", Items.ENCHANTED_BOOK, true);
        add("donut_flip_calc", "Auction Flip Calculator", ModuleCategory.DONUT_SMP, "Computes net profit, margin %, and ROI in-game.", Items.EMERALD_BLOCK, true);
        add("donut_goal_bar", "Savings Goal Progress Bar", ModuleCategory.DONUT_SMP, "Shows % progress toward your custom $ savings goal.", Items.NETHER_STAR, true);
        add("donut_milestones", "Income Milestone Alerts", ModuleCategory.DONUT_SMP, "Celebrates every $1M earned in a session.", Items.FIREWORK_ROCKET, true);
        add("donut_tip_ticker", "DonutSMP Quick-Tip Ticker", ModuleCategory.DONUT_SMP, "Rotates practical economy tips in the DonutMC Hub.", Items.PAPER, true);
        add("donut_shulker_val", "Bulk Shulker Price Helper", ModuleCategory.DONUT_SMP, "Quickly compute 27-stack shulker trade totals.", Items.SHULKER_BOX, true);
        add("donut_tax_calc", "Auction Fee Estimator", ModuleCategory.DONUT_SMP, "Estimates net profit after auction listing margins.", Items.GOLD_NUGGET, false);
        add("donut_kelp_guide", "Kelp & Bamboo Farm Blueprint", ModuleCategory.DONUT_SMP, "Quick profit tips for fast starter farms.", Items.DRIED_KELP_BLOCK, true);
        add("donut_end_guide", "End & Nether Loot Playbook", ModuleCategory.DONUT_SMP, "High-margin shulker & debris farming tips.", Items.END_STONE, true);
        add("donut_rtp_safety", "RTP & Base Safety Checklist", ModuleCategory.DONUT_SMP, "Reminds you to stash valuables in Ender Chest.", Items.ENDER_CHEST, true);
        add("donut_pay_test", "Money Banner Test Button", ModuleCategory.DONUT_SMP, "Preview the animated money notification anytime.", Items.BELL, true);
        add("donut_big_alert", "Whale Payment Highlight", ModuleCategory.DONUT_SMP, "Extra celebratory sound for payments over $500K.", Items.DIAMOND_BLOCK, true);
        add("donut_shard_goal", "Shard Target Reminder", ModuleCategory.DONUT_SMP, "Helps plan shard crate & spawner upgrades.", Items.PRISMARINE_SHARD, false);
        add("donut_trade_log", "Trade Session Summary", ModuleCategory.DONUT_SMP, "Summarizes total payments received this session.", Items.WRITABLE_BOOK, true);
        add("donut_peak_hour", "Peak Market Hours Tip", ModuleCategory.DONUT_SMP, "Reminds you when /ah and /orders volume is highest.", Items.SUNFLOWER, false);
        // ANTI_ALTTAB (24 modules)
        add("tool_mctiers_search", "MCTiers v2 Live Search", ModuleCategory.ANTI_ALTTAB, "Search any player's MCTiers rankings inside Minecraft.", Items.ENDER_EYE, true);
        add("tool_tier_colors", "Tier Badge Color Decoder", ModuleCategory.ANTI_ALTTAB, "Color-codes HT1/LT1 through LT5 badges cleanly.", Items.NETHER_STAR, true);
        add("tool_mctiers_history", "Recent Tier Lookups", ModuleCategory.ANTI_ALTTAB, "Caches recently searched players for instant recall.", Items.BOOK, true);
        add("tool_mojang_lookup", "Mojang UUID Lookup", ModuleCategory.ANTI_ALTTAB, "Fetches official Java Edition UUID and exact username.", Items.PLAYER_HEAD, true);
        add("tool_calculator", "In-Game Calculator", ModuleCategory.ANTI_ALTTAB, "Evaluate math, stack conversions (x64), and prices.", Items.REDSTONE, true);
        add("tool_notes", "Persistent Scratchpad Notes", ModuleCategory.ANTI_ALTTAB, "Save base coords, trade prices, or PvP notes.", Items.WRITABLE_BOOK, true);
        add("tool_stopwatch", "In-Game Stopwatch", ModuleCategory.ANTI_ALTTAB, "Start/pause/reset stopwatch for speedruns or farms.", Items.CLOCK, true);
        add("tool_countdown", "Custom Countdown Timer", ModuleCategory.ANTI_ALTTAB, "Set custom minute timers for events or restocks.", Items.BELL, true);
        add("tool_waypoints_book", "Local Coordinate Book", ModuleCategory.ANTI_ALTTAB, "Save named X/Y/Z bookmarks locally in config.", Items.FILLED_MAP, true);
        add("tool_server_snapshot", "Server Status Snapshot", ModuleCategory.ANTI_ALTTAB, "Displays server IP, ping, and player count.", Items.BEACON, true);
        add("tool_kit_checklist", "PvP Kit Readiness Check", ModuleCategory.ANTI_ALTTAB, "Checks sword, axe, pearls, totems, and gapples.", Items.CHEST, true);
        add("tool_enchant_ref", "Enchant & Potion Reference", ModuleCategory.ANTI_ALTTAB, "Quick max-level enchantments & PvP brew sheet.", Items.ENCHANTING_TABLE, true);
        add("tool_chat_highlight", "Chat Keyword Highlighter", ModuleCategory.ANTI_ALTTAB, "Shows a toast when your username appears in chat.", Items.GLOWSTONE_DUST, true);
        add("tool_session_log", "Session Activity Log", ModuleCategory.ANTI_ALTTAB, "Summarizes kills, money, and spins from this session.", Items.PAPER, true);
        add("tool_stack_conv", "Stack & Shulker Converter", ModuleCategory.ANTI_ALTTAB, "Converts raw counts to Stacks (64) & Shulkers (1728).", Items.SHULKER_BOX, true);
        add("tool_nether_calc", "Portal Sync Calculator", ModuleCategory.ANTI_ALTTAB, "Computes exact Overworld <-> Nether portal coords.", Items.OBSIDIAN, true);
        add("tool_brew_guide", "PvP Potion Brew Cheat Sheet", ModuleCategory.ANTI_ALTTAB, "Quick Speed II, Strength II, & Fire Res recipes.", Items.BREWING_STAND, true);
        add("tool_villager_ref", "Max Enchant Level Guide", ModuleCategory.ANTI_ALTTAB, "Quick reference for Prot IV, Sharp V, Mending.", Items.EMERALD, true);
        add("tool_self_tier", "1-Click My MCTiers Check", ModuleCategory.ANTI_ALTTAB, "Instantly look up your own Minecraft username.", Items.DIAMOND_HELMET, true);
        add("tool_color_codes", "Minecraft Color Code Ref", ModuleCategory.ANTI_ALTTAB, "Quick &0-&f formatting code reference.", Items.CYAN_DYE, false);
        add("tool_fps_checklist", "Laptop FPS Tuning Guide", ModuleCategory.ANTI_ALTTAB, "Quick reminders for Sodium & 3GB heap settings.", Items.FEATHER, true);
        add("tool_copy_coords", "Quick XYZ Logger", ModuleCategory.ANTI_ALTTAB, "One-click log of your exact position to Waypoint Book.", Items.COMPASS, true);
        add("tool_afk_note", "AFK Session Note Reminder", ModuleCategory.ANTI_ALTTAB, "Keeps your current grind goal visible in Utilities.", Items.OAK_SIGN, false);
        add("tool_zero_browser", "All-In-One No-Alt-Tab Hub", ModuleCategory.ANTI_ALTTAB, "Unified access to search, math, notes, and packs.", Items.ENDER_CHEST, true);
        // MINIGAMES (24 modules)
        add("game_slot_777", "777 Slot Machine", ModuleCategory.MINIGAMES, "Animated 3-reel 777 Slot Machine with jackpots.", Items.GOLD_BLOCK, true);
        add("game_daily_bonus", "Daily BeroCoins Bonus", ModuleCategory.MINIGAMES, "Claim 500 free virtual BeroCoins once per day.", Items.GOLD_INGOT, true);
        add("game_streak_mult", "Jackpot Streak Multiplier", ModuleCategory.MINIGAMES, "Consecutive wins boost virtual payout up to 3x.", Items.BLAZE_POWDER, true);
        add("game_slot_sfx", "Arcade Sound Effects", ModuleCategory.MINIGAMES, "Plays celebratory chimes on spins and 777 jackpots.", Items.NOTE_BLOCK, true);
        add("game_blackjack", "Blackjack (21) Mini-Game", ModuleCategory.MINIGAMES, "Play quick hands of 21 against the dealer.", Items.PAPER, true);
        add("game_high_low", "High-Low Dice Game", ModuleCategory.MINIGAMES, "Fast 2d6 dice prediction game for quick fun.", Items.QUARTZ_BLOCK, true);
        add("game_reflex_trainer", "PvP Reaction Trainer", ModuleCategory.MINIGAMES, "Measures your reaction time in milliseconds (ms).", Items.LIGHTNING_ROD, true);
        add("game_cps_bench", "10-Second CPS Benchmark", ModuleCategory.MINIGAMES, "Test your burst and sustained CPS inside the Hub.", Items.FEATHER, true);
        add("game_daily_challenges", "Daily Skill Challenges", ModuleCategory.MINIGAMES, "Legit daily goals (land 25 crits, earn $10k).", Items.ENCHANTED_BOOK, true);
        add("game_achievements", "BeroClient Achievements", ModuleCategory.MINIGAMES, "Unlock fun milestones with animated popups.", Items.NETHER_STAR, true);
        add("game_coin_vault", "Persistent BeroCoins Vault", ModuleCategory.MINIGAMES, "Saves your virtual coin balance locally.", Items.ENDER_CHEST, true);
        add("game_boredom_nudge", "AFK Fun Suggestion", ModuleCategory.MINIGAMES, "Reminds you of 777 Slots when idle.", Items.CLOCK, false);
        add("game_coin_flip", "Quick Coin Flip (50/50)", ModuleCategory.MINIGAMES, "Fast Heads/Tails virtual coin toss.", Items.SUNFLOWER, true);
        add("game_lucky_bet", "Dynamic Bet Tier Switcher", ModuleCategory.MINIGAMES, "Cycle virtual bets from 25 up to 500 coins.", Items.EMERALD, true);
        add("game_jackpot_fx", "777 Jackpot Banner Alert", ModuleCategory.MINIGAMES, "Triggers golden top banner on triple 7s.", Items.FIREWORK_ROCKET, true);
        add("game_pair_payout", "Pair Match Consolation Win", ModuleCategory.MINIGAMES, "Rewards 2x bet whenever two reels match.", Items.GOLD_NUGGET, true);
        add("game_bj_auto_stand", "Blackjack 21 Auto-Win", ModuleCategory.MINIGAMES, "Automatically stands when you hit exact 21.", Items.DIAMOND, true);
        add("game_reflex_best", "Reflex Best-Score Tracker", ModuleCategory.MINIGAMES, "Saves your fastest reaction speed in milliseconds.", Items.REDSTONE, true);
        add("game_spin_counter", "Total Spins Statistic", ModuleCategory.MINIGAMES, "Counts total 777 spins played.", Items.COMPASS, true);
        add("game_high_score", "Peak Coin Balance Tracker", ModuleCategory.MINIGAMES, "Tracks your highest virtual BeroCoins balance.", Items.DIAMOND_BLOCK, true);
        add("game_zero_real_money", "100% Virtual Fun Coins", ModuleCategory.MINIGAMES, "Strictly virtual coins for boredom relief only.", Items.SHIELD, true);
        add("game_dice_streak", "Dice Win Feedback", ModuleCategory.MINIGAMES, "Instant roll breakdown (d1 + d2 = sum).", Items.BONE_BLOCK, true);
        add("game_quick_hotkey", "Arcade Hotkey (K)", ModuleCategory.MINIGAMES, "Jump straight into 777 Slots anytime with K.", Items.LEVER, true);
        add("game_arcade_theme", "Golden Arcade Header", ModuleCategory.MINIGAMES, "Gold-accented casino theme inside Slot screen.", Items.GLOWSTONE, true);
        // VISUAL_FPS (26 modules)
        add("vis_menu_anim", "Smooth Menu Animations", ModuleCategory.VISUAL_FPS, "Cubic ease-out slide and fade on all GUIs.", Items.FEATHER, true);
        add("vis_theme_cyan", "Theme: Cyber Cyan", ModuleCategory.VISUAL_FPS, "Sleek electric cyan accent palette.", Items.DIAMOND, true);
        add("vis_theme_gold", "Theme: Donut Gold", ModuleCategory.VISUAL_FPS, "Warm royal gold accent palette.", Items.GOLD_INGOT, false);
        add("vis_theme_crimson", "Theme: PvP Crimson", ModuleCategory.VISUAL_FPS, "Aggressive esports crimson accent palette.", Items.REDSTONE, false);
        add("vis_theme_emerald", "Theme: Emerald Pulse", ModuleCategory.VISUAL_FPS, "Clean emerald green accent palette.", Items.EMERALD, false);
        add("vis_theme_violet", "Theme: Nebula Violet", ModuleCategory.VISUAL_FPS, "Rich cyber-purple accent palette.", Items.AMETHYST_SHARD, false);
        add("vis_theme_frost", "Theme: Arctic Frost", ModuleCategory.VISUAL_FPS, "Crisp ice-white & blue accent palette.", Items.PACKED_ICE, false);
        add("vis_ultra_fps", "Ultra-FPS Low-End Mode", ModuleCategory.VISUAL_FPS, "Disables animations & cosmetics for max laptop FPS.", Items.SUGAR, false);
        add("vis_ram_guard", "Low-RAM Spike Warning", ModuleCategory.VISUAL_FPS, "Alerts if JVM heap exceeds 88% to prevent stutters.", Items.REDSTONE_TORCH, true);
        add("vis_safe_bright", "Max Vanilla Brightness", ModuleCategory.VISUAL_FPS, "Keeps vanilla gamma at crisp 100% visibility.", Items.GLOWSTONE, false);
        add("vis_smooth_zoom", "Smooth Optical Zoom (C)", ModuleCategory.VISUAL_FPS, "Hold C for clean optical zoom.", Items.SPYGLASS, true);
        add("vis_glass_bg", "Translucent Glass Panels", ModuleCategory.VISUAL_FPS, "Modern dark glass cards with crisp 1px borders.", Items.TINTED_GLASS, true);
        add("vis_toast_slide", "Animated Top-Banner Slide", ModuleCategory.VISUAL_FPS, "Smooth drop-in & retract animation for toasts.", Items.PISTON, true);
        add("vis_compact_toasts", "Compact Toast Style", ModuleCategory.VISUAL_FPS, "Uses slimmer banners for unobstructed PvP view.", Items.PAPER, false);
        add("vis_accent_pulse", "Subtle Header Glow Pulse", ModuleCategory.VISUAL_FPS, "Gentle breathing accent line on menus.", Items.SEA_LANTERN, true);
        add("vis_fps_color", "Dynamic FPS Color Coding", ModuleCategory.VISUAL_FPS, "Green >=60 FPS, Yellow 30-59, Red <30 FPS.", Items.LIME_DYE, true);
        add("vis_item_icons", "Module Item Icons", ModuleCategory.VISUAL_FPS, "Renders 16x16 Minecraft item icons beside every feature.", Items.ITEM_FRAME, true);
        add("vis_sidebar_ui", "Modern Sidebar Navigation", ModuleCategory.VISUAL_FPS, "Sleek Lunar-style left vertical icon sidebar.", Items.LECTERN, true);
        add("vis_hover_desc", "Live Hover Description Bar", ModuleCategory.VISUAL_FPS, "Shows full explanation of any hovered module.", Items.BOOK, true);
        add("vis_pill_switches", "Animated ON/OFF Pill Badges", ModuleCategory.VISUAL_FPS, "Clean green/gray visual status pills on cards.", Items.SLIME_BALL, true);
        add("vis_category_stripe", "Category Color Accent Stripe", ModuleCategory.VISUAL_FPS, "Color-codes cards by their feature category.", Items.PAINTING, true);
        add("vis_dark_backdrop", "No-Blur Safe Backdrop", ModuleCategory.VISUAL_FPS, "Smooth dark backdrop without 1.21 blur crashes.", Items.BLACK_CONCRETE, true);
        add("vis_clean_hud_border", "Left-Accent HUD Cards", ModuleCategory.VISUAL_FPS, "Minimal 2px accent bar on HUD widgets.", Items.CYAN_STAINED_GLASS_PANE, true);
        add("vis_zero_alloc_hud", "Zero-Lag HUD Pipeline", ModuleCategory.VISUAL_FPS, "Lightweight HUD rendering tuned for dual-core CPUs.", Items.REDSTONE_LAMP, true);
        add("vis_stat_bars", "Animated Stat Bar Charts", ModuleCategory.VISUAL_FPS, "Glowing color-coded bars in Player Statistics.", Items.GOLD_BLOCK, true);
        add("vis_high_contrast", "High-Contrast Typography", ModuleCategory.VISUAL_FPS, "Full 0xFF alpha crisp text for 1.21.11 rendering.", Items.WHITE_DYE, true);
        // QOL_UTILITIES (26 modules)
        add("qol_toggle_sprint", "Legal Toggle Sprint", ModuleCategory.QOL_UTILITIES, "Automatically sprints while holding forward.", Items.LEATHER_BOOTS, true);
        add("qol_main_menu_btn", "Main Menu Hub Button", ModuleCategory.QOL_UTILITIES, "Adds BeroClient v2 button on the Title Screen.", Items.NETHER_STAR, true);
        add("qol_pause_menu_btn", "Pause Menu Hub Button", ModuleCategory.QOL_UTILITIES, "Adds quick BeroClient button to ESC Pause Menu.", Items.IRON_DOOR, true);
        add("qol_toggle_sfx", "UI Click Sound Feedback", ModuleCategory.QOL_UTILITIES, "Crisp click sound feedback when toggling modules.", Items.NOTE_BLOCK, true);
        add("qol_autosave", "Auto-Save Config (UTF-8)", ModuleCategory.QOL_UTILITIES, "Saves all settings cleanly without UTF-8 BOM.", Items.WRITABLE_BOOK, true);
        add("qol_auto_gg_hint", "Post-Match GG Reminder", ModuleCategory.QOL_UTILITIES, "Suggests typing 'gg' after winning a PvP match.", Items.PAPER, true);
        add("qol_break_reminder", "Eye & Posture Reminder", ModuleCategory.QOL_UTILITIES, "Gentle reminder every 45 mins to stretch & hydrate.", Items.WATER_BUCKET, false);
        add("qol_session_reset", "One-Click Session Reset", ModuleCategory.QOL_UTILITIES, "Reset session K/D, income, and timers anytime.", Items.MILK_BUCKET, true);
        add("qol_preset_pvp", "Preset: PvP Focus", ModuleCategory.QOL_UTILITIES, "Quick-enable PvP Coach & Combat HUD essentials.", Items.DIAMOND_SWORD, false);
        add("qol_preset_donut", "Preset: DonutSMP Grind", ModuleCategory.QOL_UTILITIES, "Quick-enable DonutSMP Money Banner & Spawner Timer.", Items.EMERALD, false);
        add("qol_preset_fps", "Preset: Max FPS Laptop", ModuleCategory.QOL_UTILITIES, "Optimizes all visual settings for low-end laptops.", Items.FEATHER, false);
        add("qol_chat_timestamps", "Local Toast Timestamps", ModuleCategory.QOL_UTILITIES, "Records exact HH:mm:ss timestamps on logs.", Items.CLOCK, true);
        add("qol_quick_search", "Instant Hub Search Filter", ModuleCategory.QOL_UTILITIES, "Filter all 264+ modules live by keyword.", Items.SPYGLASS, true);
        add("qol_fairplay_badge", "100% Fair-Play Verified", ModuleCategory.QOL_UTILITIES, "Zero cheats, zero automation, purely client-side.", Items.SHIELD, true);
        add("qol_hotkey_hub", "Hub Hotkey (Right Shift)", ModuleCategory.QOL_UTILITIES, "Instant open from anywhere in-game.", Items.TRIPWIRE_HOOK, true);
        add("qol_hotkey_pvp", "PvP Coach Hotkey (P)", ModuleCategory.QOL_UTILITIES, "Jump directly to PvP Coach screen.", Items.IRON_SWORD, true);
        add("qol_hotkey_donut", "DonutMC Hotkey (O)", ModuleCategory.QOL_UTILITIES, "Jump directly to DonutMC Helper screen.", Items.GOLD_INGOT, true);
        add("qol_hotkey_mctiers", "MCTiers Hotkey (M)", ModuleCategory.QOL_UTILITIES, "Jump directly to In-Game MCTiers Search.", Items.ENDER_EYE, true);
        add("qol_hotkey_packs", "Pack Store Hotkey (N)", ModuleCategory.QOL_UTILITIES, "Jump directly to Modrinth Resource Pack Store.", Items.PAINTING, true);
        add("qol_hotkey_stats", "Statistics Hotkey (I)", ModuleCategory.QOL_UTILITIES, "Jump directly to Player Statistics Over Time.", Items.BOOK, true);
        add("qol_hotkey_cos", "Cosmetics Hotkey (U)", ModuleCategory.QOL_UTILITIES, "Jump directly to Wings & Headwear Wardrobe.", Items.ELYTRA, true);
        add("qol_safe_client_only", "Client-Only Safety Lock", ModuleCategory.QOL_UTILITIES, "Never sends custom packets to multiplayer servers.", Items.IRON_BARS, true);
        add("qol_bom_free_json", "Windows-Safe JSON Writer", ModuleCategory.QOL_UTILITIES, "Avoids UTF-8 BOM bugs on Windows configs.", Items.ANVIL, true);
        add("qol_fast_paging", "Smooth Paginated Grid", ModuleCategory.QOL_UTILITIES, "Clean Prev/Next navigation across 264+ modules.", Items.ARROW, true);
        add("qol_category_counts", "Live Active Module Counter", ModuleCategory.QOL_UTILITIES, "Displays active/total modules in the top header.", Items.EXPERIENCE_BOTTLE, true);
        add("qol_v2_badge", "BeroClient v2.0 Engine", ModuleCategory.QOL_UTILITIES, "Modular Java 21 architecture built for Fabric 1.21.11.", Items.DIAMOND_BLOCK, true);
    }

    private void add(String id, String name, ModuleCategory cat, String desc, Item icon, boolean def) {
        FeatureModule m = new FeatureModule(id, name, cat, desc, icon, def);
        modules.add(m);
        byId.put(id, m);
    }

    public List<FeatureModule> getAll() { return Collections.unmodifiableList(modules); }
    public int count() { return modules.size(); }
    public int enabledCount() {
        int c = 0;
        for (FeatureModule m : modules) if (m.isEnabled()) c++;
        return c;
    }
    public FeatureModule get(String id) { return byId.get(id); }
    public boolean isEnabled(String id) {
        FeatureModule m = byId.get(id);
        return m != null && m.isEnabled();
    }
    public void setEnabled(String id, boolean enabled) {
        FeatureModule m = byId.get(id);
        if (m != null) m.setEnabled(enabled);
    }
    public List<FeatureModule> search(String query, ModuleCategory categoryFilter) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<FeatureModule> list = new ArrayList<>();
        for (FeatureModule m : modules) {
            if (categoryFilter != null && m.getCategory() != categoryFilter) continue;
            if (q.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getDescription().toLowerCase(Locale.ROOT).contains(q)
                    || m.getId().toLowerCase(Locale.ROOT).contains(q)) {
                list.add(m);
            }
        }
        return list;
    }
    public int getActiveAccentColor() {
        if (isEnabled("vis_theme_gold")) return 0xFFFFD166;
        if (isEnabled("vis_theme_crimson")) return 0xFFFF4D6D;
        if (isEnabled("vis_theme_emerald")) return 0xFF34D399;
        if (isEnabled("vis_theme_violet")) return 0xFFC084FC;
        if (isEnabled("vis_theme_frost")) return 0xFFE0F2FE;
        return 0xFF38BDF8;
    }
    public void applyPreset(String preset) {
        if ("pvp".equals(preset)) {
            setEnabled("vis_ultra_fps", false);
            setEnabled("pvp_gamemode_tracker", true);
            setEnabled("pvp_live_coach", true);
            setEnabled("pvp_crit_analyzer", true);
            setEnabled("pvp_combo_counter", true);
            setEnabled("pvp_cps_tracker", true);
            setEnabled("hud_fps", true);
            setEnabled("hud_ping", true);
            setEnabled("hud_armor_status", true);
            setEnabled("hud_potions", true);
            setEnabled("qol_toggle_sprint", true);
        } else if ("donut".equals(preset)) {
            setEnabled("donut_money_banner", true);
            setEnabled("donut_money_sound", true);
            setEnabled("donut_session_income", true);
            setEnabled("donut_hourly_rate", true);
            setEnabled("donut_spawner_timer", true);
            setEnabled("donut_goal_bar", true);
            setEnabled("hud_coords", true);
            setEnabled("hud_nether_coords", true);
        } else if ("fps".equals(preset)) {
            setEnabled("vis_ultra_fps", true);
            setEnabled("vis_menu_anim", false);
            setEnabled("vis_accent_pulse", false);
            setEnabled("cos_master_enable", false);
            setEnabled("hud_minimal_mode", true);
            setEnabled("hud_keystrokes", false);
            setEnabled("hud_fps", true);
            setEnabled("hud_memory", true);
        }
    }
}
