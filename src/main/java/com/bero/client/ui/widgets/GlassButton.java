package com.bero.client.ui.widgets;

import com.bero.client.BeroClientMod;
import com.bero.client.ui.BeroDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class GlassButton extends ButtonWidget {
    private final ItemStack iconStack;
    private boolean highlighted;
    private int customAccent = 0;

    public GlassButton(int x, int y, int width, int height, String label, Item icon, PressAction onPress) {
        super(x, y, width, height, net.minecraft.text.Text.literal(label), onPress, DEFAULT_NARRATION_SUPPLIER);
        this.iconStack = icon != null ? new ItemStack(icon) : null;
    }

    public GlassButton(int x, int y, int width, int height, String label, PressAction onPress) {
        this(x, y, width, height, label, null, onPress);
    }

    public GlassButton setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
        return this;
    }

    public GlassButton setCustomAccent(int accent) {
        this.customAccent = accent;
        return this;
    }

    @Override
    protected void drawIcon(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        int accent = customAccent != 0 ? customAccent : BeroClientMod.MODULES.getActiveAccentColor();

        int bg = highlighted ? 0xE8162A47 : (this.isHovered() ? 0xE013223D : 0xCC0D1629);
        int border = highlighted ? accent : (this.isHovered() ? accent : 0x6638BDF8);

        BeroDraw.drawGlassCard(context, x, y, w, h, bg, border);
        if (highlighted) {
            context.fill(x + 2, y + 3, x + 4, y + h - 3, accent);
        }

        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int textColor = highlighted ? accent : (this.isHovered() ? 0xFFFFFFFF : 0xFFE2E8F0);

        if (iconStack != null) {
            context.drawItem(iconStack, x + 5, y + (h - 16) / 2);
            context.drawTextWithShadow(font, this.getMessage(), x + 25, y + (h - 8) / 2, textColor);
        } else {
            context.drawCenteredTextWithShadow(font, this.getMessage(), x + w / 2, y + (h - 8) / 2, textColor);
        }
    }
}
