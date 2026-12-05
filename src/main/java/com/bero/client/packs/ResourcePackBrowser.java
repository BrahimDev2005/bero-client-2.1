package com.bero.client.packs;

import com.bero.client.BeroClientMod;
import com.bero.client.notifications.ToastNotification;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class ResourcePackBrowser {
    public record PackHit(String projectId, String slug, String title, String author, int downloads, String description) {}

    private static final String USER_AGENT = "Bero/BeroClient/2.0.0 (Minecraft 1.21.11 Fabric)";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public CompletableFuture<List<PackHit>> searchPacks(String query) {
        String q = query == null ? "" : query.trim();
        String encodedQuery = URLEncoder.encode(q, StandardCharsets.UTF_8);
        String facets = URLEncoder.encode("[[\"project_type:resourcepack\"]]", StandardCharsets.UTF_8);
        String url = "https://api.modrinth.com/v2/search?query=" + encodedQuery + "&limit=8&facets=" + facets;

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    List<PackHit> out = new ArrayList<>();
                    if (resp.statusCode() != 200) return out;
                    JsonObject root = JsonParser.parseString(resp.body()).getAsJsonObject();
                    JsonArray hits = root.getAsJsonArray("hits");
                    if (hits == null) return out;
                    for (JsonElement el : hits) {
                        JsonObject o = el.getAsJsonObject();
                        String id = o.has("project_id") ? o.get("project_id").getAsString() : "";
                        String slug = o.has("slug") ? o.get("slug").getAsString() : id;
                        String title = o.has("title") ? o.get("title").getAsString() : slug;
                        String author = o.has("author") ? o.get("author").getAsString() : "Unknown";
                        int downloads = o.has("downloads") ? o.get("downloads").getAsInt() : 0;
                        String desc = o.has("description") ? o.get("description").getAsString() : "";
                        out.add(new PackHit(id, slug, title, author, downloads, desc));
                    }
                    return out;
                })
                .exceptionally(ex -> List.of());
    }

    public CompletableFuture<String> downloadAndInstall(PackHit pack) {
        String versionsUrl = "https://api.modrinth.com/v2/project/" + URLEncoder.encode(pack.projectId(), StandardCharsets.UTF_8) + "/version";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(versionsUrl))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenCompose(resp -> {
                    if (resp.statusCode() != 200) {
                        return CompletableFuture.completedFuture("Failed to fetch versions (HTTP " + resp.statusCode() + ")");
                    }
                    JsonArray arr = JsonParser.parseString(resp.body()).getAsJsonArray();
                    if (arr.isEmpty()) {
                        return CompletableFuture.completedFuture("No downloadable version found for " + pack.title());
                    }

                    // Prefer a version listing 1.21.11 or 1.21, fallback to latest
                    JsonObject chosen = arr.get(0).getAsJsonObject();
                    for (JsonElement el : arr) {
                        JsonObject ver = el.getAsJsonObject();
                        if (ver.has("game_versions") && ver.get("game_versions").toString().contains("1.21.11")) {
                            chosen = ver;
                            break;
                        }
                    }

                    JsonArray files = chosen.getAsJsonArray("files");
                    if (files == null || files.isEmpty()) {
                        return CompletableFuture.completedFuture("No .zip file found in version.");
                    }
                    JsonObject fileObj = files.get(0).getAsJsonObject();
                    String fileUrl = fileObj.get("url").getAsString();
                    String fileName = fileObj.get("filename").getAsString().replaceAll("[^A-Za-z0-9._-]", "_");

                    MinecraftClient client = MinecraftClient.getInstance();
                    Path packDir = client.getResourcePackDir();
                    Path target = packDir.resolve(fileName);

                    try {
                        Files.createDirectories(packDir);
                    } catch (Exception e) {
                        return CompletableFuture.completedFuture("Cannot access resourcepacks folder: " + e.getMessage());
                    }

                    HttpRequest dlReq = HttpRequest.newBuilder()
                            .uri(URI.create(fileUrl))
                            .timeout(Duration.ofSeconds(45))
                            .header("User-Agent", USER_AGENT)
                            .GET()
                            .build();

                    return HTTP.sendAsync(dlReq, HttpResponse.BodyHandlers.ofFile(target))
                            .thenApply(dlResp -> {
                                if (dlResp.statusCode() != 200) {
                                    return "Download failed (HTTP " + dlResp.statusCode() + ")";
                                }
                                BeroClientMod.STATS.recordPackInstalled();
                                client.execute(() -> {
                                    client.getResourcePackManager().scanPacks();
                                    BeroClientMod.NOTIFICATIONS.push(ToastNotification.Type.INFO,
                                            "PACK INSTALLED!",
                                            pack.title() + " -> Saved to resourcepacks!",
                                            5000L, true);
                                });
                                return "Installed: " + fileName + " (Ready in Resource Packs!)";
                            });
                })
                .exceptionally(ex -> "Install error: " + ex.getMessage());
    }
}
