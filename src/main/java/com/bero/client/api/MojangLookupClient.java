package com.bero.client.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class MojangLookupClient {
    public record MojangProfile(String name, String uuid, String error) {}

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    public CompletableFuture<MojangProfile> lookupUuid(String username) {
        String clean = username == null ? "" : username.trim();
        if (clean.isEmpty()) {
            return CompletableFuture.completedFuture(new MojangProfile("", "", "Enter a username."));
        }
        String encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.mojang.com/users/profiles/minecraft/" + encoded))
                .timeout(Duration.ofSeconds(6))
                .GET()
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    if (resp.statusCode() != 200) {
                        return new MojangProfile(clean, "", "Not found (HTTP " + resp.statusCode() + ")");
                    }
                    JsonObject obj = JsonParser.parseString(resp.body()).getAsJsonObject();
                    String name = obj.get("name").getAsString();
                    String rawId = obj.get("id").getAsString();
                    String formatted = rawId.length() == 32
                            ? rawId.substring(0, 8) + "-" + rawId.substring(8, 12) + "-" + rawId.substring(12, 16) + "-" + rawId.substring(16, 20) + "-" + rawId.substring(20)
                            : rawId;
                    return new MojangProfile(name, formatted, null);
                })
                .exceptionally(ex -> new MojangProfile(clean, "", "Lookup error: " + ex.getMessage()));
    }
}
