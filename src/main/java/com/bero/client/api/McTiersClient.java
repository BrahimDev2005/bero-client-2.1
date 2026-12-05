package com.bero.client.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class McTiersClient {
    public record PlayerTierProfile(
            String username,
            String region,
            int points,
            int overallRank,
            Map<String, String> gamemodeTiers,
            String error
    ) {}

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private final Map<String, PlayerTierProfile> cache = new ConcurrentHashMap<>();
    private final List<String> recentSearches = Collections.synchronizedList(new ArrayList<>());

    public CompletableFuture<PlayerTierProfile> lookupPlayer(String username) {
        String clean = username == null ? "" : username.trim();
        if (clean.isEmpty()) {
            return CompletableFuture.completedFuture(new PlayerTierProfile("", "-", 0, 0, Map.of(), "Enter a valid Minecraft username."));
        }
        String key = clean.toLowerCase(Locale.ROOT);
        if (cache.containsKey(key)) {
            return CompletableFuture.completedFuture(cache.get(key));
        }

        String encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8);
        String url = "https://mctiers.com/api/v2/profile/by-name/" + encoded;

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("User-Agent", "BeroClient-Fabric-1.21.11/1.0")
                .header("Accept", "application/json")
                .GET()
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    if (resp.statusCode() == 404) {
                        return new PlayerTierProfile(clean, "-", 0, 0, Map.of(), "Player not found on MCTiers.");
                    }
                    if (resp.statusCode() != 200) {
                        return new PlayerTierProfile(clean, "-", 0, 0, Map.of(), "MCTiers API returned HTTP " + resp.statusCode());
                    }
                    PlayerTierProfile parsed = parseProfile(clean, resp.body());
                    cache.put(key, parsed);
                    addRecent(parsed.username());
                    return parsed;
                })
                .exceptionally(ex -> new PlayerTierProfile(clean, "-", 0, 0, Map.of(), "Network error: " + ex.getMessage()));
    }

    private PlayerTierProfile parseProfile(String fallbackName, String jsonBody) {
        try {
            JsonObject root = JsonParser.parseString(jsonBody).getAsJsonObject();
            String name = root.has("name") && !root.get("name").isJsonNull() ? root.get("name").getAsString() : fallbackName;
            String region = root.has("region") && !root.get("region").isJsonNull() ? root.get("region").getAsString() : "N/A";
            int points = root.has("points") && !root.get("points").isJsonNull() ? root.get("points").getAsInt() : 0;
            int overall = root.has("overall") && !root.get("overall").isJsonNull() ? root.get("overall").getAsInt() : 0;

            Map<String, String> tiers = new LinkedHashMap<>();
            if (root.has("rankings") && root.get("rankings").isJsonObject()) {
                JsonObject rankings = root.getAsJsonObject("rankings");
                for (Map.Entry<String, JsonElement> entry : rankings.entrySet()) {
                    if (entry.getValue().isJsonObject()) {
                        JsonObject r = entry.getValue().getAsJsonObject();
                        int tier = r.has("tier") && !r.get("tier").isJsonNull() ? r.get("tier").getAsInt() : 5;
                        int pos = r.has("pos") && !r.get("pos").isJsonNull() ? r.get("pos").getAsInt() : 1;
                        boolean retired = r.has("retired") && !r.get("retired").isJsonNull() && r.get("retired").getAsBoolean();
                        String prefix = retired ? "R" : "";
                        String badge = prefix + (pos == 0 ? "HT" : "LT") + tier;
                        tiers.put(entry.getKey().toUpperCase(Locale.ROOT), badge);
                    }
                }
            }
            return new PlayerTierProfile(name, region, points, overall, tiers, null);
        } catch (Exception e) {
            return new PlayerTierProfile(fallbackName, "-", 0, 0, Map.of(), "Failed to parse MCTiers response.");
        }
    }

    private void addRecent(String name) {
        recentSearches.remove(name);
        recentSearches.add(0, name);
        while (recentSearches.size() > 8) {
            recentSearches.remove(recentSearches.size() - 1);
        }
    }

    public List<String> getRecentSearches() {
        synchronized (recentSearches) {
            return new ArrayList<>(recentSearches);
        }
    }

    public static int getTierColor(String badge) {
        if (badge == null) return 0xFFE2E8F0;
        if (badge.contains("1")) return 0xFFFFD700; // Gold Tier 1
        if (badge.contains("2")) return 0xFFFF79C6; // Pink/Magenta Tier 2
        if (badge.contains("3")) return 0xFF38BDF8; // Cyan Tier 3
        if (badge.contains("4")) return 0xFF50FA7B; // Green Tier 4
        return 0xFFCBD5E1; // Silver Tier 5
    }
}
