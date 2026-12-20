package com.parrot.originscommands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraftforge.fml.loading.FMLPaths;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("origins_commands.json");
    private static JsonObject root;
    private ConfigManager() {}

    public static synchronized void load() {
        try {
            if (Files.notExists(FILE)) {
                Files.createDirectories(FILE.getParent());
                Files.writeString(FILE, defaultConfig());
            }
            root = GSON.fromJson(Files.readString(FILE), JsonObject.class);
            if (root == null) root = new JsonObject();
            OriginsCommands.LOGGER.info("Loaded config: {}", FILE);
        } catch (IOException | RuntimeException e) {
            OriginsCommands.LOGGER.error("Could not load config", e);
            root = GSON.fromJson(defaultConfig(), JsonObject.class);
        }
    }

    public static synchronized boolean enabled() {
        return !root.has("enabled") || root.get("enabled").getAsBoolean();
    }

    public static synchronized int delaySeconds() {
        return root.has("delaySeconds") ? Math.max(0, root.get("delaySeconds").getAsInt()) : 30;
    }

    public static synchronized JsonObject commandsFor(String originId) {
        if (!root.has("origins") || !root.getAsJsonObject("origins").has(originId)) return null;
        return root.getAsJsonObject("origins").getAsJsonObject(originId);
    }

    private static String defaultConfig() {
        return "{\n" +
            "  \"enabled\": true,\n" +
            "  \"delaySeconds\": 30,\n" +
            "  \"origins\": {\n" + 
            "\"gh_classes:berserker\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio passive1 dualaxes:dualaxe 3\"] },\n" +
            "\"gh_classes:healer\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:hunter\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:mage_ender\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:mage_evoker\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:mage_fire\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:mage_frost\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "\"gh_classes:mage_nature\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "    \"gh_classes:mage_lightning\": { \"commands\": [\"give {player} epicfight skill add TomasGabrio guard efs_iss:mana_shield 3\"] },\n" +
            "    \"origins:elytrian\": { \"commands\": [\"effect give {player} minecraft:slow_falling 120 0\"] }\n" +
            "  }\n" +
            "}\n";
    }
}
