package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.ui.widgets.GlassButton;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class CosmeticsScreen extends Screen {
    private final Screen parent;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("BeroClient Cosmetics Wardrobe"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int frameW = Math.min(540, this.width - 20);
        int frameX = (this.width - frameW) / 2;
        int rightX = frameX + 195;
        int rightW = frameW - 207;

        this.addDrawableChild(new GlassButton(rightX, 48, rightW, 24,
                "Wings: " + BeroClientMod.COSMETICS.getWingStyle().label, Items.ELYTRA, b -> {
            BeroClientMod.COSMETICS.cycleWingStyle();
            BeroClientMod.CONFIG.save();
            init();
        }));

        this.addDrawableChild(new GlassButton(rightX, 78, rightW, 24,
                "Headwear: " + BeroClientMod.COSMETICS.getHeadStyle().label, Items.GOLDEN_HELMET, b -> {
            BeroClientMod.COSMETICS.cycleHeadStyle();
            BeroClientMod.CONFIG.save();
            init();
        }));

        this.addDrawableChild(new GlassButton(rightX, 108, rightW, 24,
                "Aura / Trail: " + BeroClientMod.COSMETICS.getTrailStyle().label, Items.BLAZE_POWDER, b -> {
            BeroClientMod.COSMETICS.cycleTrailStyle();
            BeroClientMod.CONFIG.save();
            init();
        }));

        this.addDrawableChild(new GlassButton(rightX, 138, rightW, 24,
                "Color: " + BeroClientMod.COSMETICS.getColorPreset().label, Items.PRISMARINE_CRYSTALS, b -> {
            BeroClientMod.COSMETICS.cycleColorPreset();
            BeroClientMod.CONFIG.save();
            init();
        }));

        boolean hideFp = BeroClientMod.MODULES.isEnabled("cos_hide_first_person");
        this.addDrawableChild(new GlassButton(rightX, 168, rightW, 24,
                "Hide in 1st-Person: " + (hideFp ? "ON" : "OFF"), Items.SPYGLASS, b -> {
            BeroClientMod.MODULES.setEnabled("cos_hide_first_person", !hideFp);
            BeroClientMod.CONFIG.save();
            init();
        }).setHighlighted(hideFp));

        this.addDrawableChild(new GlassButton(frameX + frameW - 108, this.height - 34, 96, 20, "Back to Hub", b -> this.close()));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xBF050A14);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);
        int accent = 0xFFF472B6;
        int frameW = Math.min(540, this.width - 20);
        int frameX = (this.width - frameW) / 2;

        BeroDraw.drawNeonFrame(context, frameX, 10, frameW, this.height - 20, accent);
        context.drawTextWithShadow(this.textRenderer, Text.literal("COSMETICS WARDROBE  |  LIVE 3D CHARACTER PREVIEW"), frameX + 12, 20, accent);

        // Left 3D Character Preview Stage
        int stageX = frameX + 12;
        int stageY = 44;
        int stageW = 172;
        int stageH = Math.max(150, this.height - 92);
        int cosColor = 0xFF000000 | BeroClientMod.COSMETICS.getColorPreset().rgb;

        BeroDraw.drawGlassCard(context, stageX, stageY, stageW, stageH, 0xCC0A1120, 0x66F472B6);

        // Stylized Glowing Wing & Halo Backdrop Preview behind the 3D Player
        int centerX = stageX + stageW / 2;
        int centerY = stageY + stageH / 2;
        if (BeroClientMod.COSMETICS.getWingStyle() != com.bero.client.cosmetics.CosmeticsManager.WingStyle.NONE) {
            int flap = (int) (Math.sin(System.currentTimeMillis() * 0.005) * 4);
            int wingGlow = (0x88 << 24) | (cosColor & 0x00FFFFFF);
            // Left & right neon wing silhouettes
            BeroDraw.fillRounded(context, centerX - 62, centerY - 26 + flap, 42, 16, wingGlow);
            BeroDraw.fillRounded(context, centerX - 50, centerY - 8 + flap, 30, 14, wingGlow);
            BeroDraw.fillRounded(context, centerX + 20, centerY - 26 + flap, 42, 16, wingGlow);
            BeroDraw.fillRounded(context, centerX + 20, centerY - 8 + flap, 30, 14, wingGlow);
        }
        if (BeroClientMod.COSMETICS.getHeadStyle() != com.bero.client.cosmetics.CosmeticsManager.HeadStyle.NONE) {
            int haloY = centerY - 56;
            BeroDraw.drawRoundedBorder(context, centerX - 18, haloY, 36, 7, 0xFFFFD700);
        }

        // Render REAL 3D Player Entity if in-world!
        if (this.client != null && this.client.player != null) {
            InventoryScreen.drawEntity(context, stageX + 8, stageY + 10, stageX + stageW - 8, stageY + stageH - 18,
                    48, 0.0625f, (float) mouseX, (float) mouseY, this.client.player);
        } else {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Join a world for"), centerX, centerY - 6, 0xFF94A3B8);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Live 3D Player Preview"), centerX, centerY + 6, accent);
        }

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("3D PREVIEW (Press F5 in-game)"),
                centerX, stageY + stageH - 13, 0xFF94A3B8);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
