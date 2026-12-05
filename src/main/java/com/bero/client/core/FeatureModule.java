package com.bero.client.core;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class FeatureModule {
    private final String id;
    private final String name;
    private final ModuleCategory category;
    private final String description;
    private final Item iconItem;
    private final boolean defaultEnabled;
    private boolean enabled;
    private ItemStack cachedStack;

    public FeatureModule(String id, String name, ModuleCategory category, String description, Item iconItem, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.iconItem = iconItem != null ? iconItem : category.getIconItem();
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public ModuleCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public boolean isDefaultEnabled() { return defaultEnabled; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }

    public ItemStack getIconStack() {
        if (cachedStack == null) {
            cachedStack = new ItemStack(iconItem);
        }
        return cachedStack;
    }
}
