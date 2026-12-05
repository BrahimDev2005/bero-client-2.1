package com.bero.client.pvp;

public enum PvpGamemode {
    SWORD("Sword", "Focus on sprint-resetting (W-tap) & 100% cooldown timing."),
    AXE("Axe & Shield", "Bait shield raises, punish with axe disable, then combo with sword."),
    NETHPOT("NethPot", "Track pearl + splash timings; never drop below 6 hearts un-potted."),
    CRYSTAL("Crystal (CPvP)", "Keep feet protected inside obsidian; prioritize offhand totem safety."),
    UHC("UHC", "Use bow/rod/lava spacing; save golden heads for mid-fight momentum."),
    SMP("SMP Kit", "Manage shield cooldowns, slow-falling/pearls, and totem reserves."),
    MACE("Mace", "Time wind-charge launches cleanly and switch to sword on flat ground."),
    DUELS("General Duels", "Maintain steady crosshair placement and vary A/D strafe rhythm.");

    private final String displayName;
    private final String coreTip;

    PvpGamemode(String displayName, String coreTip) {
        this.displayName = displayName;
        this.coreTip = coreTip;
    }

    public String getDisplayName() { return displayName; }
    public String getCoreTip() { return coreTip; }
}
