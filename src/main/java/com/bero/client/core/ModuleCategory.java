package com.bero.client.core;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum ModuleCategory {
    PVP_COACH("PvP & Coach", 0xFFFF5555, Items.DIAMOND_SWORD),
    HUD_WIDGETS("HUD Widgets", 0xFF38BDF8, Items.COMPASS),
    COSMETICS("Cosmetics", 0xFFF472B6, Items.ELYTRA),
    RESOURCE_PACKS("Pack Store", 0xFF34D399, Items.PAINTING),
    STATISTICS("Statistics", 0xFF60A5FA, Items.WRITABLE_BOOK),
    DONUT_SMP("DonutSMP", 0xFFFFD166, Items.EMERALD),
    ANTI_ALTTAB("No Alt-Tab", 0xFF22D3EE, Items.ENDER_EYE),
    MINIGAMES("Mini-Games", 0xFFFF79C6, Items.GOLD_BLOCK),
    VISUAL_FPS("Visual & FPS", 0xFF4ADE80, Items.SPYGLASS),
    QOL_UTILITIES("QoL & Tools", 0xFFC084FC, Items.NETHER_STAR);

    private final String displayName;
    private final int accentColor;
    private final Item iconItem;

    ModuleCategory(String displayName, int accentColor, Item iconItem) {
        this.displayName = displayName;
        this.accentColor = accentColor;
        this.iconItem = iconItem;
    }

    public String getDisplayName() { return displayName; }
    public int getAccentColor() { return accentColor; }
    public Item getIconItem() { return iconItem; }
}
