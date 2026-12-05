package com.bero.client.ui;

import com.bero.client.BeroClientMod;
import com.bero.client.animation.UIAnimator;
import com.bero.client.core.FeatureModule;
import com.bero.client.core.ModuleCategory;
import com.bero.client.ui.widgets.GlassButton;
import com.bero.client.ui.widgets.ModuleToggleCard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class BeroHubScreen extends Screen {
    private final Screen parent;
    private final long openTimeMs = System.currentTimeMillis();
    private ModuleCategory selectedCategory = null;
    private String searchQuery = "";
    private int page = 0;
    private static final int PAGE_SIZE = 10;

    private TextFieldWidget searchField;
    private final List<ModuleToggleCard> visibleCards = new ArrayList<>();

    public BeroHubScreen(Screen parent) {
        super(Text.literal("BeroClient v2.1 Hub"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        this.visibleCards.clear();

        int frameW = Math.min(590, this.width - 16);
        int frameX = (this.width - frameW) / 2;
        int sideW = 108;
        int mainX = frameX + sideW + 10;
        int mainW = frameW - sideW - 18;

        // Left Neon Glass Navigation Sidebar
        int sy = 38;
        this.addDrawableChild(new GlassButton(frameX + 8, sy, sideW - 12, 20, "PvP Coach", Items.DIAMOND_SWORD, b -> this.client.setScreen(new PvpCoachScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 23, sideW - 12, 20, "Statistics", Items.WRITABLE_BOOK, b -> this.client.setScreen(new PlayerStatsScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 46, sideW - 12, 20, "Cosmetics", Items.ELYTRA, b -> this.client.setScreen(new CosmeticsScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 69, sideW - 12, 20, "Pack Store", Items.PAINTING, b -> this.client.setScreen(new ResourcePackScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 92, sideW - 12, 20, "DonutMC", Items.EMERALD, b -> this.client.setScreen(new DonutHelperScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 115, sideW - 12, 20, "777 Slots", Items.GOLD_BLOCK, b -> this.client.setScreen(new SlotMachineScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 138, sideW - 12, 20, "MCTiers", Items.ENDER_EYE, b -> this.client.setScreen(new McTiersSearchScreen(this))));
        this.addDrawableChild(new GlassButton(frameX + 8, sy + 161, sideW - 12, 20, "Utilities", Items.NETHER_STAR, b -> this.client.setScreen(new UtilitiesScreen(this))));

        // Search Bar + Quick Presets
        int searchY = 38;
        this.searchField = new TextFieldWidget(this.textRenderer, mainX, searchY, mainW - 148, 18, Text.literal("Search 264+ features..."));
        this.searchField.setText(searchQuery);
        this.searchField.setChangedListener(text -> {
            this.searchQuery = text;
            this.page = 0;
            this.init();
        });
        this.addDrawableChild(this.searchField);

        this.addDrawableChild(new GlassButton(mainX + mainW - 142, searchY - 1, 44, 20, "PvP", b -> {
            BeroClientMod.MODULES.applyPreset("pvp");
            BeroClientMod.CONFIG.save();
            init();
        }));
        this.addDrawableChild(new GlassButton(mainX + mainW - 94, searchY - 1, 46, 20, "Donut", b -> {
            BeroClientMod.MODULES.applyPreset("donut");
            BeroClientMod.CONFIG.save();
            init();
        }));
        this.addDrawableChild(new GlassButton(mainX + mainW - 44, searchY - 1, 44, 20, "FPS", b -> {
            BeroClientMod.MODULES.applyPreset("fps");
            BeroClientMod.CONFIG.save();
            init();
        }));

        // Category Filter Glass Pills
        ModuleCategory[] cats = ModuleCategory.values();
        int tabW1 = (mainW - 15) / 6;
        this.addDrawableChild(new GlassButton(mainX, 61, tabW1, 16, "ALL", b -> {
            selectedCategory = null; page = 0; init();
        }).setHighlighted(selectedCategory == null));

        for (int i = 0; i < 5; i++) {
            ModuleCategory cat = cats[i];
            this.addDrawableChild(new GlassButton(mainX + (i + 1) * (tabW1 + 3), 61, tabW1, 16, shortCat(cat), b -> {
                selectedCategory = cat; page = 0; init();
            }).setHighlighted(selectedCategory == cat).setCustomAccent(cat.getAccentColor()));
        }

        int tabW2 = (mainW - 12) / 5;
        for (int i = 5; i < cats.length; i++) {
            ModuleCategory cat = cats[i];
            int idx = i - 5;
            this.addDrawableChild(new GlassButton(mainX + idx * (tabW2 + 3), 79, tabW2, 16, shortCat(cat), b -> {
                selectedCategory = cat; page = 0; init();
            }).setHighlighted(selectedCategory == cat).setCustomAccent(cat.getAccentColor()));
        }

        // 2-Column Custom Neon Glass Module Cards with Animated ON/OFF Switches
        List<FeatureModule> filtered = BeroClientMod.MODULES.search(searchQuery, selectedCategory);
        int totalPages = Math.max(1, (int) Math.ceil(filtered.size() / (double) PAGE_SIZE));
        if (page >= totalPages) page = totalPages - 1;

        int start = page * PAGE_SIZE;
        int end = Math.min(filtered.size(), start + PAGE_SIZE);
        int colW = (mainW - 8) / 2;
        int gridY = 100;

        for (int idx = start; idx < end; idx++) {
            FeatureModule mod = filtered.get(idx);
            int local = idx - start;
            int col = local % 2;
            int row = local / 2;
            int bx = mainX + col * (colW + 8);
            int by = gridY + row * 26;

            ModuleToggleCard card = new ModuleToggleCard(bx, by, colW, 23, mod);
            visibleCards.add(card);
            this.addDrawableChild(card);
        }

        // Footer Controls
        int footerY = this.height - 28;
        this.addDrawableChild(new GlassButton(mainX, footerY, 64, 18, "< Prev", b -> {
            if (page > 0) { page--; init(); }
        }));
        this.addDrawableChild(new GlassButton(mainX + 68, footerY, 64, 18, "Next >", b -> {
            if (page + 1 < totalPages) { page++; init(); }
        }));
        this.addDrawableChild(new GlassButton(mainX + mainW - 68, footerY, 68, 18, "Close", b -> this.close())
                .setCustomAccent(0xFFFF4D6D));
    }

    private String shortCat(ModuleCategory cat) {
        return switch (cat) {
            case PVP_COACH -> "PvP";
            case HUD_WIDGETS -> "HUD";
            case COSMETICS -> "Wings";
            case RESOURCE_PACKS -> "Packs";
            case STATISTICS -> "Stats";
            case DONUT_SMP -> "Donut";
            case ANTI_ALTTAB -> "Tools";
            case MINIGAMES -> "Games";
            case VISUAL_FPS -> "FPS";
            case QOL_UTILITIES -> "QoL";
        };
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xBF050A14);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        float p = UIAnimator.easeOutCubic(UIAnimator.progressSince(openTimeMs, 240L));
        int accent = UIAnimator.pulseColor(BeroClientMod.MODULES.getActiveAccentColor(), 1.2f);
        int frameW = Math.min(590, this.width - 16);
        int frameX = (this.width - frameW) / 2;
        int sideW = 108;
        int slideY = (int) ((1f - p) * -12);

        this.renderBackground(context, mouseX, mouseY, deltaTicks);

        // Main Neon Glass Frame
        BeroDraw.drawNeonFrame(context, frameX, 8 + slideY, frameW, this.height - 16, accent);

        // Sidebar divider
        context.fill(frameX + sideW, 34, frameX + sideW + 1, this.height - 46, 0x4438BDF8);

        // Header Accent Line & Title
        context.fill(frameX + 8, 31 + slideY, frameX + frameW - 8, 32 + slideY, 0x5538BDF8);
        String title = "BEROCLIENT v2.1  |  " + BeroClientMod.MODULES.enabledCount()
                + "/" + BeroClientMod.MODULES.count() + " Legit Features Active";
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), frameX + 12, 16 + slideY, accent);

        super.render(context, mouseX, mouseY, deltaTicks);

        // Hover Tooltip Description Bar
        FeatureModule hoveredMod = null;
        for (ModuleToggleCard card : visibleCards) {
            if (card.isHovered()) {
                hoveredMod = card.getModule();
                break;
            }
        }

        List<FeatureModule> filtered = BeroClientMod.MODULES.search(searchQuery, selectedCategory);
        int totalPages = Math.max(1, (int) Math.ceil(filtered.size() / (double) PAGE_SIZE));
        String infoLine = hoveredMod != null
                ? "[" + hoveredMod.getCategory().getDisplayName() + "] " + hoveredMod.getName() + ": " + hoveredMod.getDescription()
                : "Hover any card for details  |  Page " + (page + 1) + "/" + totalPages + " (" + filtered.size() + " modules)";

        BeroDraw.fillRounded(context, frameX + 8, this.height - 46, frameW - 16, 14, 0xCC0D172B);
        context.drawTextWithShadow(this.textRenderer, Text.literal(infoLine), frameX + 14, this.height - 43,
                hoveredMod != null ? accent : 0xFF94A3B8);
    }

    @Override
    public void close() {
        BeroClientMod.CONFIG.save();
        if (this.client != null) this.client.setScreen(parent);
    }
}
