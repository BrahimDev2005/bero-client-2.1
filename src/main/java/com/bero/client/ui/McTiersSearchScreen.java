package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.api.McTiersClient;
import com.bero.client.api.MojangLookupClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.Map;

public class McTiersSearchScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget usernameField;
    private volatile String statusText = "Enter any Minecraft player name to check MCTiers v2 & Mojang UUID.";
    private volatile McTiersClient.PlayerTierProfile lastTierProfile = null;
    private volatile MojangLookupClient.MojangProfile lastMojangProfile = null;

    public McTiersSearchScreen(Screen parent) {
        super(Text.literal("In-Game MCTiers Lookup"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(480, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        this.usernameField = new TextFieldWidget(this.textRenderer, panelX, 42, panelW - 180, 20, Text.literal("Username"));
        this.addDrawableChild(this.usernameField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Search MCTiers"), b -> runSearch())
                .dimensions(panelX + panelW - 174, 42, 92, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("My Profile"), b -> {
            if (this.client != null && this.client.getSession() != null) {
                this.usernameField.setText(this.client.getSession().getUsername());
                runSearch();
            }
        }).dimensions(panelX + panelW - 78, 42, 78, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back to Hub"), b -> this.close())
                .dimensions(panelX + panelW - 95, this.height - 28, 95, 20).build());
    }

    private void runSearch() {
        String name = this.usernameField.getText().trim();
        if (name.isEmpty()) {
            statusText = "Please enter a username first.";
            return;
        }
        statusText = "Fetching live MCTiers v2 & Mojang data for '" + name + "'...";
        lastTierProfile = null;
        lastMojangProfile = null;

        BeroClientMod.MCTIERS.lookupPlayer(name).thenAccept(profile -> {
            this.lastTierProfile = profile;
            this.statusText = profile.error() != null ? profile.error() : "Loaded MCTiers profile for " + profile.username();
        });

        BeroClientMod.MOJANG.lookupUuid(name).thenAccept(mp -> this.lastMojangProfile = mp);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xCC090F1E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFF8BE9FD;
        int panelW = Math.min(480, this.width - 24);
        int panelX = (this.width - panelW) / 2;

        context.fill(panelX, 10, panelX + panelW, 32, 0xE60F172A);
        context.fill(panelX, 30, panelX + panelW, 32, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("IN-GAME MCTIERS TIER-LIST & UUID SEARCH (NO ALT-TAB)"), panelX + 8, 17, accent);

        context.drawTextWithShadow(this.textRenderer, Text.literal(statusText), panelX, 70, 0xFFFACC15);

        int cardY = 88;
        context.fill(panelX, cardY, panelX + panelW, cardY + 130, 0xD90F172A);

        McTiersClient.PlayerTierProfile p = lastTierProfile;
        if (p != null && p.error() == null) {
            context.drawTextWithShadow(this.textRenderer,
                    Text.literal("Player: " + p.username() + "   |   Region: " + p.region()
                            + "   |   Points: " + p.points() + "   |   Overall: #" + p.overallRank()),
                    panelX + 10, cardY + 10, 0xFFF8FAFC);

            int row = 0;
            int col = 0;
            for (Map.Entry<String, String> entry : p.gamemodeTiers().entrySet()) {
                int tx = panelX + 12 + col * 150;
                int ty = cardY + 32 + row * 16;
                int color = McTiersClient.getTierColor(entry.getValue());
                context.drawTextWithShadow(this.textRenderer,
                        Text.literal(entry.getKey() + ": " + entry.getValue()), tx, ty, color);
                col++;
                if (col >= 3) { col = 0; row++; }
            }
            if (p.gamemodeTiers().isEmpty()) {
                context.drawTextWithShadow(this.textRenderer, Text.literal("No ranked gamemode tiers found."), panelX + 10, cardY + 34, 0xFF94A3B8);
            }
        }

        MojangLookupClient.MojangProfile mp = lastMojangProfile;
        if (mp != null && mp.error() == null) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Mojang UUID: " + mp.uuid()), panelX + 10, cardY + 112, 0xFF94A3B8);
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
