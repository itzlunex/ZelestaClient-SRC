package zelesta.topka.other.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FinderConfigMigration {
    public static final String[] SUS = new String[]{
        "Mode", "Scan Radius (chunks)", "Player Blocks", "Light Anomalies", "Sound Alert", "Log to File", "Base Color", "Sus Color", "New Chunk Color"
    };
    public static final String[] BASE = new String[]{
        "Keywords",
        "Any named stand",
        "Base Blocks",
        "Search range",
        "Light Anomalies",
        "Max Anomaly Y",
        "Log to bases.txt",
        "Storage Clusters",
        "Min containers"
    };
    public static final String[] DONUT = new String[]{
        "Spawner Radar",
        "Radar Range (chunks)",
        "Spawner Sound Alert",
        "Spawner Color",
        "Deep Vault Hunter",
        "Vault Max Y",
        "Combat Tag Monitor",
        "Claim Alerts",
        "Log to File"
    };

    private FinderConfigMigration() {
    }

    public static JsonObject apply(JsonObject modules) {
        if (modules == null) {
            return new JsonObject();
        } else {
            JsonObject orCreate = objectOrNull(modules, "SusChunks");
            JsonObject orCreate2 = objectOrNull(modules, "BaseFinder");
            JsonObject orCreate3 = objectOrNull(modules, "DonutSMP");
            JsonObject orCreate4 = objectOrNull(objectOrNull(modules, "StashFinder"), "settings");
            boolean flag = orCreate4 != null && orCreate4.has("Min per chunk");
            JsonObject orCreate5 = objectOrNull(objectOrNull(modules, "ClickGui"), "settings");
            boolean flag1 = objectOrNull(modules, "Blur") == null && booleanOr(orCreate5, "Background blur", false);
            if (orCreate == null && orCreate2 == null && orCreate3 == null && !flag1 && !flag) {
                return modules;
            } else {
                JsonObject orCreate6 = modules.deepCopy();
                if (flag1) {
                    JsonObject orCreate7 = getOrCreate(orCreate6, "Blur");
                    orCreate7.addProperty("enabled", true);
                    JsonObject orCreate8 = getOrCreate(orCreate7, "settings");
                    copyIfMissing(orCreate8, "Strength", orCreate5, "Blur strength");
                    copyIfMissing(orCreate8, "Darken", orCreate5, "Darken blur");
                }

                if (flag) {
                    copyIfMissing(getOrCreate(getOrCreate(orCreate6, "StashFinder"), "settings"), "Min Containers", orCreate4, "Min per chunk");
                }

                if (orCreate != null || orCreate2 != null) {
                    JsonObject orCreate7 = getOrCreate(orCreate6, "ChunkFinder");
                    if (!orCreate7.has("enabled") && (isEnabled(orCreate) || isEnabled(orCreate2))) {
                        orCreate7.addProperty("enabled", true);
                    }

                    copyIfMissing(orCreate7, "key", orCreate, "key");
                    copyIfMissing(orCreate7, "key", orCreate2, "key");
                    JsonObject orCreate8 = getOrCreate(orCreate7, "settings");
                    copyAll(orCreate8, objectOrNull(orCreate, "settings"), SUS);
                    JsonObject orCreate9 = objectOrNull(orCreate2, "settings");
                    copyAll(orCreate8, orCreate9, "Keywords", "Any named stand", "Light Anomalies", "Max Anomaly Y");
                    copyIfMissing(orCreate8, "Player Blocks", orCreate9, "Base Blocks");
                    copyIfMissing(orCreate8, "Log to File", orCreate9, "Log to bases.txt");
                    if (isEnabled(orCreate2) && booleanOr(orCreate9, "Storage Clusters", true)) {
                        JsonObject orCreate10 = getOrCreate(orCreate6, "StashFinder");
                        JsonObject orCreate11 = getOrCreate(orCreate10, "settings");
                        if (!orCreate11.has("Storage Clusters")) {
                            orCreate11.addProperty("Storage Clusters", true);
                            orCreate10.addProperty("enabled", true);
                            copyIfMissing(orCreate11, "Min Containers", orCreate9, "Min containers");
                        }
                    }

                    if (!orCreate8.has("Scan Radius (chunks)") && orCreate9 != null && orCreate9.has("Search range")) {
                        try {
                            int i = (int)Math.ceil(orCreate9.get("Search range").getAsDouble() / 16.0);
                            orCreate8.addProperty("Scan Radius (chunks)", Math.clamp((long)i, 2, 16));
                        } catch (IllegalStateException | NumberFormatException runtimeException) {
                        }
                    }
                }

                if (orCreate3 != null) {
                    JsonObject orCreate7 = objectOrNull(orCreate3, "settings");
                    JsonObject orCreate8 = getOrCreate(orCreate6, "SpawnerRadar");
                    if (!orCreate8.has("enabled")) {
                        orCreate8.addProperty("enabled", isEnabled(orCreate3) && booleanOr(orCreate7, "Spawner Radar", true));
                    }

                    copyIfMissing(orCreate8, "key", orCreate3, "key");
                    copyAll(getOrCreate(orCreate8, "settings"), orCreate7, "Radar Range (chunks)", "Spawner Sound Alert", "Spawner Color", "Log to File");
                    JsonObject orCreate9 = getOrCreate(orCreate6, "ServerAlerts");
                    if (!orCreate9.has("enabled")) {
                        orCreate9.addProperty(
                            "enabled",
                            isEnabled(orCreate3) && (booleanOr(orCreate7, "Claim Alerts", true) || booleanOr(orCreate7, "Combat Tag Monitor", true))
                        );
                    }

                    copyAll(getOrCreate(orCreate9, "settings"), orCreate7, "Claim Alerts", "Combat Tag Monitor");
                    if (isEnabled(orCreate3) && booleanOr(orCreate7, "Deep Vault Hunter", true)) {
                        JsonObject orCreate10 = getOrCreate(orCreate6, "StashFinder");
                        JsonObject orCreate11 = getOrCreate(orCreate10, "settings");
                        if (!orCreate11.has("Deep Vault Hunter")) {
                            if (!orCreate11.has("Storage Clusters") && !isEnabled(orCreate10)) {
                                orCreate11.addProperty("Storage Clusters", false);
                            }

                            orCreate11.addProperty("Deep Vault Hunter", true);
                            orCreate10.addProperty("enabled", true);
                        }

                        copyIfMissing(orCreate11, "Vault Max Y", orCreate7, "Vault Max Y");
                    }
                }

                return orCreate6;
            }
        }
    }

    private static JsonObject objectOrNull(JsonObject modules, String text) {
        JsonElement jsonElement = modules == null ? null : modules.get(text);
        return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : null;
    }

    private static void copyIfMissing(JsonObject orCreate, String text, JsonObject orCreate2, String text2) {
        if (!orCreate.has(text) && orCreate2 != null && orCreate2.has(text2)) {
            orCreate.add(text, orCreate2.get(text2).deepCopy());
        }
    }

    private static boolean booleanOr(JsonObject orCreate, String text, boolean var2) {
        JsonElement jsonElement = orCreate == null ? null : orCreate.get(text);
        return jsonElement != null && jsonElement.isJsonPrimitive() ? jsonElement.getAsBoolean() : var2;
    }

    private static JsonObject getOrCreate(JsonObject orCreate, String text) {
        JsonObject json = objectOrNull(orCreate, text);
        if (json == null) {
            json = new JsonObject();
            orCreate.add(text, json);
        }

        return json;
    }

    private static void copyAll(JsonObject orCreate, JsonObject orCreate2, String... texts) {
        for (String s : texts) {
            copyIfMissing(orCreate, s, orCreate2, s);
        }
    }

    private static boolean isEnabled(JsonObject orCreate) {
        return booleanOr(orCreate, "enabled", false);
    }
}
