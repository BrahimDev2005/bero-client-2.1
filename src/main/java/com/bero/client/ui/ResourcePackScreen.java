package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.packs.ResourcePackBrowser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ResourcePackScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget queryField;
    private volatile List<ResourcePackBrowser.PackHit> results = new ArrayList<>();
    private volatile String statusMsg = "Search Modrinth Resource Packs and install without leaving Minecraft!";

    public ResourcePackScreen(Screen parent) {
        super(Text.literal("In-Game Resource Pack Store"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(540, this.width - 20);
        int panelX = (this.width - panelW) / 2;

        this.queryField = new TextFieldWidget(this.textRenderer, panelX, 38, panelW - 150, 20, Text.literal("Search packs..."));
        this.addDrawableChild(this.queryField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Search"), b -> runSearch(queryField.getText()))
                .dimensions(panelX + panelW - 144, 38, 66, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload"), b -> {
            if (this.client != null) {
                statusMsg = "Reloading Minecraft Resource Packs...";
                this.client.getResourcePackManager().scanPacks();
                this.client.reloadResources();
            }
        }).dimensions(panelX + panelW - 74, 38, 74, 20).build());

        // Quick Category Presets
        int qY = 64;
        int qW = (panelW - 15) / 4;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("PvP 16x"), b -> runSearch("pvp 16x"))
                .dimensions(panelX, qY, qW, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("FPS 8x8"), b -> runSearch("8x8 fps"))
                .dimensions(panelX + qW + 5, qY, qW, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Custom Sky"), b -> runSearch("sky"))
                .dimensions(panelX + (qW + 5) * 2, qY, qW, 18).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Dark UI"), b -> runSearch("dark gui"))
                .dimensions(panelX + (qW + 5) * 3, qY, qW, 18).build());

        // Install buttons for current search results
        int listY = 104;
        for (int i = 0; i < Math.min(5, results.size()); i++) {
            ResourcePackBrowser.PackHit hit = results.get(i);
            int y = listY + i * 24;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Download"), b -> {
                statusMsg = "Downloading '" + hit.title() + "' into resourcepacks...";
                BeroClientMod.PACKS.downloadAndInstall(hit).thenAccept(msg -> this.statusMsg = msg);
            }).dimensions(panelX + panelW - 76, y, 76, 20).build());
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, this.height - 28, 95, 20).build());
    }

    private void runSearch(String query) {
        statusMsg = "Searching Modrinth for '" + query + "'...";
        BeroClientMod.PACKS.searchPacks(query).thenAccept(list -> {
            this.results = list;
            this.statusMsg = list.isEmpty() ? "No packs found. Try another keyword." : "Found " + list.size() + " packs! Click Download to install.";
            if (this.client != null) {
                this.client.execute(this::init);
            }
        });
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xD4070D19);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFF34D399;
        int panelW = Math.min(540, this.width - 20);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xEE0F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("IN-GAME RESOURCE PACK STORE (MODRINTH LIVE)"), panelX + 8, 17, accent);

        context.drawTextWithShadow(this.textRenderer, Text.literal(statusMsg), panelX, 88, 0xFFFACC15);

        int listY = 104;
        for (int i = 0; i < Math.min(5, results.size()); i++) {
            ResourcePackBrowser.PackHit hit = results.get(i);
            int y = listY + i * 24;
            context.fill(panelX, y, panelX + panelW - 82, y + 20, 0xCC0F172A);
            String title = hit.title().length() > 30 ? hit.title().substring(0, 28) + ".." : hit.title();
            String meta = title + "  by " + hit.author() + " (" + (hit.downloads() / 1000) + "K DL)";
            context.drawTextWithShadow(this.textRenderer, Text.literal(meta), panelX + 6, y + 6, 0xFFF8FAFC);
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
