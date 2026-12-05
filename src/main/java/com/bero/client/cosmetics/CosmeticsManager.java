package com.bero.client.cosmetics;

import com.bero.client.BeroClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class CosmeticsManager {
    public enum WingStyle {
        NONE("None"),
        DRAGON("Dragon Wings"),
        ANGEL("Angel Wings"),
        CYBER("Cyber Neon"),
        PHOENIX("Phoenix Flame"),
        CRYSTAL("Crystal Prism"),
        BUTTERFLY("Butterfly");

        public final String label;
        WingStyle(String label) { this.label = label; }
    }

    public enum HeadStyle {
        NONE("None"),
        HALO("Golden Halo"),
        CROWN("Royal Crown"),
        HORNS("Devil Horns"),
        VISOR("Cyber Visor"),
        ORBIT("Emerald Orbit");

        public final String label;
        HeadStyle(String label) { this.label = label; }
    }

    public enum TrailStyle {
        NONE("None"),
        FLAME("Flame Trail"),
        FROST("Frost Spark"),
        ENDER("Ender Dust"),
        HEART("Heart Aura"),
        CYBER("Cyber Ring");

        public final String label;
        TrailStyle(String label) { this.label = label; }
    }

    public enum ColorPreset {
        CYAN("Cyber Cyan", 0x38BDF8),
        GOLD("Royal Gold", 0xFFD700),
        CRIMSON("PvP Crimson", 0xFF4D6D),
        EMERALD("Emerald", 0x34D399),
        VIOLET("Nebula Violet", 0xC084FC),
        WHITE("Angel White", 0xF8FAFC),
        RAINBOW("Rainbow", 0x38BDF8);

        public final String label;
        public final int rgb;
        ColorPreset(String label, int rgb) {
            this.label = label;
            this.rgb = rgb;
        }
    }

    private WingStyle wingStyle = WingStyle.CYBER;
    private HeadStyle headStyle = HeadStyle.HALO;
    private TrailStyle trailStyle = TrailStyle.NONE;
    private ColorPreset colorPreset = ColorPreset.CYAN;
    private int tickCounter = 0;

    public void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        if (BeroClientMod.MODULES.isEnabled("vis_ultra_fps")) return;
        if (!BeroClientMod.MODULES.isEnabled("cos_master_enable")) return;

        // Keep first-person PvP vision 100% clean if enabled
        if (BeroClientMod.MODULES.isEnabled("cos_hide_first_person") && client.options.getPerspective().isFirstPerson()) {
            return;
        }

        tickCounter++;
        // Render every 2nd tick to stay ultra-lightweight on low-end CPUs
        if (tickCounter % 2 != 0) return;

        ClientPlayerEntity p = client.player;
        ClientWorld w = client.world;
        int rgb = resolveColorRgb();

        if (wingStyle != WingStyle.NONE && BeroClientMod.MODULES.isEnabled("cos_wings_enable")) {
            renderWings(p, w, rgb);
        }
        if (headStyle != HeadStyle.NONE && BeroClientMod.MODULES.isEnabled("cos_head_enable")) {
            renderHeadwear(p, w, rgb);
        }
        if (trailStyle != TrailStyle.NONE && BeroClientMod.MODULES.isEnabled("cos_trail_enable")) {
            renderTrail(p, w, rgb);
        }
    }

    private int resolveColorRgb() {
        if (colorPreset == ColorPreset.RAINBOW || BeroClientMod.MODULES.isEnabled("cos_rainbow_cycle")) {
            float hue = (System.currentTimeMillis() % 4000L) / 4000f;
            return java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
        }
        return colorPreset.rgb;
    }

    private void renderWings(ClientPlayerEntity p, ClientWorld w, int rgb) {
        double yawRad = Math.toRadians(p.bodyYaw + 180.0);
        double backX = -Math.sin(yawRad) * 0.35;
        double backZ = Math.cos(yawRad) * 0.35;
        double rightX = Math.cos(yawRad);
        double rightZ = Math.sin(yawRad);

        double flap = BeroClientMod.MODULES.isEnabled("cos_wing_flap")
                ? Math.sin(System.currentTimeMillis() * 0.006) * 0.22 : 0.0;

        DustParticleEffect dust = new DustParticleEffect(rgb, 0.75f);
        double baseY = p.getY() + 1.15;

        // Draw symmetric 5-point wing ribs on left and right
        double[][] pts = switch (wingStyle) {
            case DRAGON -> new double[][]{{0.35, 0.25}, {0.65, 0.45}, {0.95, 0.35}, {0.75, -0.05}, {0.45, -0.25}};
            case ANGEL -> new double[][]{{0.30, 0.35}, {0.60, 0.50}, {0.85, 0.25}, {0.70, -0.10}, {0.40, -0.30}};
            case PHOENIX -> new double[][]{{0.32, 0.30}, {0.68, 0.55}, {1.05, 0.45}, {0.80, 0.05}, {0.50, -0.20}};
            case BUTTERFLY -> new double[][]{{0.35, 0.35}, {0.72, 0.40}, {0.65, 0.0}, {0.75, -0.25}, {0.35, -0.25}};
            default -> new double[][]{{0.30, 0.25}, {0.62, 0.42}, {0.90, 0.20}, {0.68, -0.10}, {0.38, -0.22}};
        };

        for (int side : new int[]{-1, 1}) {
            for (double[] pt : pts) {
                double spread = pt[0];
                double yOff = pt[1] + flap * spread;
                double px = p.getX() + backX + rightX * (side * spread);
                double py = baseY + yOff;
                double pz = p.getZ() + backZ + rightZ * (side * spread);
                w.addParticle(dust, false, false, px, py, pz, 0, 0, 0);
            }
        }
    }

    private void renderHeadwear(ClientPlayerEntity p, ClientWorld w, int rgb) {
        double headY = p.getY() + p.getHeight() + 0.28;
        int headRgb = headStyle == HeadStyle.HALO || headStyle == HeadStyle.CROWN ? 0xFFD700
                : (headStyle == HeadStyle.HORNS ? 0xFF3344 : rgb);
        DustParticleEffect dust = new DustParticleEffect(headRgb, 0.65f);

        if (headStyle == HeadStyle.HALO || headStyle == HeadStyle.CROWN) {
            int points = 8;
            double radius = headStyle == HeadStyle.CROWN ? 0.28 : 0.36;
            double spin = System.currentTimeMillis() * 0.002;
            for (int i = 0; i < points; i++) {
                double a = spin + (i * Math.PI * 2.0 / points);
                double spike = (headStyle == HeadStyle.CROWN && i % 2 == 0) ? 0.12 : 0.0;
                w.addParticle(dust, false, false, p.getX() + Math.cos(a) * radius, headY + spike, p.getZ() + Math.sin(a) * radius, 0, 0, 0);
            }
        } else if (headStyle == HeadStyle.HORNS) {
            double yawRad = Math.toRadians(p.getYaw());
            double rx = Math.cos(yawRad) * 0.22;
            double rz = Math.sin(yawRad) * 0.22;
            for (int side : new int[]{-1, 1}) {
                w.addParticle(dust, false, false, p.getX() + rx * side, headY - 0.05, p.getZ() + rz * side, 0, 0, 0);
                w.addParticle(dust, false, false, p.getX() + rx * side * 1.4, headY + 0.14, p.getZ() + rz * side * 1.4, 0, 0, 0);
            }
        } else if (headStyle == HeadStyle.ORBIT) {
            double a = System.currentTimeMillis() * 0.005;
            w.addParticle(new DustParticleEffect(0x34D399, 0.85f), false, false,
                    p.getX() + Math.cos(a) * 0.55, headY - 0.2, p.getZ() + Math.sin(a) * 0.55, 0, 0, 0);
            w.addParticle(new DustParticleEffect(0x38BDF8, 0.85f), false, false,
                    p.getX() + Math.cos(a + Math.PI) * 0.55, headY - 0.2, p.getZ() + Math.sin(a + Math.PI) * 0.55, 0, 0, 0);
        } else if (headStyle == HeadStyle.VISOR) {
            double yawRad = Math.toRadians(p.getYaw());
            double fx = -Math.sin(yawRad) * 0.32;
            double fz = Math.cos(yawRad) * 0.32;
            double rx = Math.cos(yawRad);
            double rz = Math.sin(yawRad);
            for (int i = -1; i <= 1; i++) {
                w.addParticle(dust, false, false, p.getX() + fx + rx * (i * 0.14), p.getY() + p.getStandingEyeHeight(), p.getZ() + fz + rz * (i * 0.14), 0, 0, 0);
            }
        }
    }

    private void renderTrail(ClientPlayerEntity p, ClientWorld w, int rgb) {
        if (p.getVelocity().horizontalLengthSquared() < 0.002 && trailStyle != TrailStyle.CYBER) return;
        double x = p.getX();
        double y = p.getY() + 0.12;
        double z = p.getZ();
        switch (trailStyle) {
            case FLAME -> w.addParticle(ParticleTypes.FLAME, false, false, x, y, z, 0, 0.02, 0);
            case FROST -> w.addParticle(ParticleTypes.SNOWFLAKE, false, false, x, y + 0.1, z, 0, 0.01, 0);
            case ENDER -> w.addParticle(ParticleTypes.PORTAL, false, false, x, y + 0.2, z, 0, 0.02, 0);
            case HEART -> { if (tickCounter % 6 == 0) w.addParticle(ParticleTypes.HEART, false, false, x, y + 0.5, z, 0, 0.03, 0); }
            case CYBER -> {
                double a = System.currentTimeMillis() * 0.006;
                w.addParticle(new DustParticleEffect(rgb, 0.7f), false, false, x + Math.cos(a) * 0.5, y, z + Math.sin(a) * 0.5, 0, 0, 0);
            }
            default -> {}
        }
    }

    public WingStyle getWingStyle() { return wingStyle; }
    public void cycleWingStyle() {
        WingStyle[] vals = WingStyle.values();
        wingStyle = vals[(wingStyle.ordinal() + 1) % vals.length];
    }
    public void setWingStyleByName(String name) {
        try { wingStyle = WingStyle.valueOf(name); } catch (Exception ignored) {}
    }

    public HeadStyle getHeadStyle() { return headStyle; }
    public void cycleHeadStyle() {
        HeadStyle[] vals = HeadStyle.values();
        headStyle = vals[(headStyle.ordinal() + 1) % vals.length];
    }
    public void setHeadStyleByName(String name) {
        try { headStyle = HeadStyle.valueOf(name); } catch (Exception ignored) {}
    }

    public TrailStyle getTrailStyle() { return trailStyle; }
    public void cycleTrailStyle() {
        TrailStyle[] vals = TrailStyle.values();
        trailStyle = vals[(trailStyle.ordinal() + 1) % vals.length];
    }
    public void setTrailStyleByName(String name) {
        try { trailStyle = TrailStyle.valueOf(name); } catch (Exception ignored) {}
    }

    public ColorPreset getColorPreset() { return colorPreset; }
    public void cycleColorPreset() {
        ColorPreset[] vals = ColorPreset.values();
        colorPreset = vals[(colorPreset.ordinal() + 1) % vals.length];
    }
    public void setColorPresetByName(String name) {
        try { colorPreset = ColorPreset.valueOf(name); } catch (Exception ignored) {}
    }
}
