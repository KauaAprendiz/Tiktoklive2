package com.example.tiktoklive;

import com.google.gson.*;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class TikTokConfig {
    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("tiktoklive.json");

    public static String apiKey = "";
    public static List<String> channels = new ArrayList<>();

    public static void load() {
        try {
            if (!Files.exists(PATH)) {
                save();
                return;
            }
            JsonObject obj = JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
            apiKey = obj.has("apiKey") ? obj.get("apiKey").getAsString() : "";
            channels.clear();
            if (obj.has("channels")) {
                for (JsonElement e : obj.getAsJsonArray("channels")) {
                    channels.add(e.getAsString());
                }
            }
        } catch (Exception e) {
            TikTokLiveMod.LOGGER.error("Falha ao carregar tiktoklive.json", e);
        }
    }

    public static void save() {
        JsonObject obj = new JsonObject();
        obj.addProperty("apiKey", apiKey);
        JsonArray arr = new JsonArray();
        channels.forEach(arr::add);
        obj.add("channels", arr);
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, new GsonBuilder().setPrettyPrinting().create().toJson(obj));
        } catch (IOException e) {
            TikTokLiveMod.LOGGER.error("Falha ao salvar tiktoklive.json", e);
        }
    }
}
