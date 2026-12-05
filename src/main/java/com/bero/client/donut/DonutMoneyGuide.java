package com.bero.client.donut;

import java.util.List;

public final class DonutMoneyGuide {
    public record Strategy(String title, String difficulty, String estProfit, String steps) {}

    private static final List<Strategy> STRATEGIES = List.of(
            new Strategy(
                    "1. /orders Arbitrage Flipping",
                    "Easy (Starter)",
                    "$250K - $1.5M / hr",
                    "Check /orders for high-demand blocks (Obsidian, Kelp, Wood, Glass), buy cheaper on /ah or farm fast, and fill orders immediately."
            ),
            new Strategy(
                    "2. Auction House (/ah) Snipe & Relist",
                    "Medium",
                    "$500K - $4M / hr",
                    "Sort /ah by Lowest Price on Skeleton Spawners, Elytras, Shulkers & Netherite tools. Buy underpriced listings and relist 15-25% higher."
            ),
            new Strategy(
                    "3. Skeleton / Blaze Spawner Stack",
                    "Medium-High",
                    "$1M - $6M / hr",
                    "Hide a compact chunk-aligned farm far from spawn (/rtp), collect bones/rods with looting, and auto-sell or fill bulk /orders."
            ),
            new Strategy(
                    "4. Bulk Kelp & Bamboo Fuel Farm",
                    "Easy (AFK)",
                    "$300K - $1.2M / hr",
                    "Smelt dried kelp blocks or sell bamboo/sugar cane in bulk during peak hours when builders post urgent /orders."
            ),
            new Strategy(
                    "5. End / Nether Resource Runs",
                    "Medium (Risk)",
                    "$800K - $3M / hr",
                    "Farm Shulker Shells, Chorus Fruit, Ancient Debris, and Quartz far out; store valuables in Ender Chest before returning."
            ),
            new Strategy(
                    "6. Shards & AFK Zone Compounding",
                    "Easy (Passive)",
                    "Passive + Crates",
                    "Convert idle time into Shards, buy spawner/crate keys when prices dip, and never keep all cash exposed without checking trade values."
            )
    );

    public static List<Strategy> getStrategies() {
        return STRATEGIES;
    }
}
