package com.bero.client.ui.widgets;

import com.bero.client.BeroClientMod;
import com.bero.client.core.FeatureModule;
import com.bero.client.ui.BeroDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ModuleToggleCard extends ButtonWidget {
    private final FeatureModule module;
    private float toggleAnim;

    public ModuleToggleCard(int x, int y, int width, int height, FeatureModule module) {
        super(x, y, width, height, net.minecraft.text.Text.literal(module.getName()), btn -> {
            module.toggle();
            BeroClientMod.CONFIG.save();
        }, DEFAULT_NARRATION_SUPPLIER);
        this.module = module;
        this.toggleAnim = module.isEnabled() ? 1f : 0f;
    }

    public FeatureModule getModule() {
        return module;
    }

    @Override
    protected void drawIcon(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        float target = module.isEnabled() ? 1f : 0f;
        if (BeroClientMod.MODULES.isEnabled("vis_ultra_fps")) {
            toggleAnim = target;
        } else {
            toggleAnim += (target - toggleAnim) * 0.35f;
            if (Math.abs(target - toggleAnim) < 0.02f) toggleAnim = target;
        }

        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        int accent = BeroClientMod.MODULES.getActiveAccentColor();
        int catColor = module.getCategory().getAccentColor();

        int bg = this.isHovered() ? 0xEB15243F : (module.isEnabled() ? 0xDD101C33 : 0xCC0B1324);
        int border = this.isHovered() ? accent : (module.isEnabled() ? (0xAA000000 | (accent & 0x00FFFFFF)) : 0xFF26354F);

        BeroDraw.drawGlassCard(context, x, y, w, h, bg, border);

        // Left category color dot/bar
        context.fill(x + 2, y + 4, x + 4, y + h - 4, module.isEnabled() ? catColor : 0xFF475569);

        // Rounded icon slot + 16x16 Minecraft Item Icon
        if (BeroClientMod.MODULES.isEnabled("vis_item_icons")) {
            BeroDraw.fillRounded(context, x + 7, y + (h - 18) / 2, 18, 18, 0xAA070E1D);
            context.drawItem(module.getIconStack(), x + 8, y + (h - 16) / 2);
        }

        // Feature Name
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int maxTextW = w - 74;
        String title = module.getName();
        while (font.getWidth(title) > maxTextW && title.length() > 4) {
            title = title.substring(0, title.length() - 2) + "..";
        }
        int titleX = BeroClientMod.MODULES.isEnabled("vis_item_icons") ? x + 29 : x + 10;
        context.drawTextWithShadow(font, net.minecraft.text.Text.literal(title), titleX, y + (h - 8) / 2,
                module.isEnabled() ? 0xFFF8FAFC : 0xFF94A3B8);

        // Animated Sliding ON/OFF Pill Switch
        BeroDraw.drawTogglePill(context, font, x + w - 42, y + (h - 14) / 2, module.isEnabled(), toggleAnim, accent);
    }
}
