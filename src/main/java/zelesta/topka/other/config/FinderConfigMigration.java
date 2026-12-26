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

    public static JsonObject apply(JsonObject var0) {
        if (var0 == null) {
            return new JsonObject();
        } else {
            JsonObject jsonobject = priv_znz(var0, "SusChunks");
            JsonObject jsonobject1 = priv_znz(var0, "BaseFinder");
            JsonObject jsonobject2 = priv_znz(var0, "DonutSMP");
            JsonObject jsonobject3 = priv_znz(priv_znz(var0, "StashFinder"), "settings");
            boolean flag = jsonobject3 != null && jsonobject3.has("Min per chunk");
            JsonObject jsonobject4 = priv_znz(priv_znz(var0, "ClickGui"), "settings");
            boolean flag1 = priv_znz(var0, "Blur") == null && priv_dnz(jsonobject4, "Background blur", false);
            if (jsonobject == null && jsonobject1 == null && jsonobject2 == null && !flag1 && !flag) {
                return var0;
            } else {
                JsonObject jsonobject5 = var0.deepCopy();
                if (flag1) {
                    JsonObject jsonobject6 = priv_snz(jsonobject5, "Blur");
                    jsonobject6.addProperty("enabled", true);
                    JsonObject jsonobject7 = priv_snz(jsonobject6, "settings");
                    priv_rnz(jsonobject7, "Strength", jsonobject4, "Blur strength");
                    priv_rnz(jsonobject7, "Darken", jsonobject4, "Darken blur");
                }

                if (flag) {
                    priv_rnz(priv_snz(priv_snz(jsonobject5, "StashFinder"), "settings"), "Min Containers", jsonobject3, "Min per chunk");
                }

                if (jsonobject != null || jsonobject1 != null) {
                    JsonObject jsonobject11 = priv_snz(jsonobject5, "ChunkFinder");
                    if (!jsonobject11.has("enabled") && (priv_knz(jsonobject) || priv_knz(jsonobject1))) {
                        jsonobject11.addProperty("enabled", true);
                    }

                    priv_rnz(jsonobject11, "key", jsonobject, "key");
                    priv_rnz(jsonobject11, "key", jsonobject1, "key");
                    JsonObject jsonobject13 = priv_snz(jsonobject11, "settings");
                    priv_qnz(jsonobject13, priv_znz(jsonobject, "settings"), SUS);
                    JsonObject jsonobject8 = priv_znz(jsonobject1, "settings");
                    priv_qnz(jsonobject13, jsonobject8, "Keywords", "Any named stand", "Light Anomalies", "Max Anomaly Y");
                    priv_rnz(jsonobject13, "Player Blocks", jsonobject8, "Base Blocks");
                    priv_rnz(jsonobject13, "Log to File", jsonobject8, "Log to bases.txt");
                    if (priv_knz(jsonobject1) && priv_dnz(jsonobject8, "Storage Clusters", true)) {
                        JsonObject jsonobject9 = priv_snz(jsonobject5, "StashFinder");
                        JsonObject jsonobject10 = priv_snz(jsonobject9, "settings");
                        if (!jsonobject10.has("Storage Clusters")) {
                            jsonobject10.addProperty("Storage Clusters", true);
                            jsonobject9.addProperty("enabled", true);
                            priv_rnz(jsonobject10, "Min Containers", jsonobject8, "Min containers");
                        }
                    }

                    if (!jsonobject13.has("Scan Radius (chunks)") && jsonobject8 != null && jsonobject8.has("Search range")) {
                        try {
                            int i = (int)Math.ceil(jsonobject8.get("Search range").getAsDouble() / 16.0);
                            jsonobject13.addProperty("Scan Radius (chunks)", Math.clamp((long)i, 2, 16));
                        } catch (IllegalStateException | NumberFormatException var14) {
                        }
                    }
                }

                if (jsonobject2 != null) {
                    JsonObject jsonobject12 = priv_znz(jsonobject2, "settings");
                    JsonObject jsonobject14 = priv_snz(jsonobject5, "SpawnerRadar");
                    if (!jsonobject14.has("enabled")) {
                        jsonobject14.addProperty("enabled", priv_knz(jsonobject2) && priv_dnz(jsonobject12, "Spawner Radar", true));
                    }

                    priv_rnz(jsonobject14, "key", jsonobject2, "key");
                    priv_qnz(priv_snz(jsonobject14, "settings"), jsonobject12, "Radar Range (chunks)", "Spawner Sound Alert", "Spawner Color", "Log to File");
                    JsonObject jsonobject15 = priv_snz(jsonobject5, "ServerAlerts");
                    if (!jsonobject15.has("enabled")) {
                        jsonobject15.addProperty(
                            "enabled",
                            priv_knz(jsonobject2) && (priv_dnz(jsonobject12, "Claim Alerts", true) || priv_dnz(jsonobject12, "Combat Tag Monitor", true))
                        );
                    }

                    priv_qnz(priv_snz(jsonobject15, "settings"), jsonobject12, "Claim Alerts", "Combat Tag Monitor");
                    if (priv_knz(jsonobject2) && priv_dnz(jsonobject12, "Deep Vault Hunter", true)) {
                        JsonObject jsonobject16 = priv_snz(jsonobject5, "StashFinder");
                        JsonObject jsonobject17 = priv_snz(jsonobject16, "settings");
                        if (!jsonobject17.has("Deep Vault Hunter")) {
                            if (!jsonobject17.has("Storage Clusters") && !priv_knz(jsonobject16)) {
                                jsonobject17.addProperty("Storage Clusters", false);
                            }

                            jsonobject17.addProperty("Deep Vault Hunter", true);
                            jsonobject16.addProperty("enabled", true);
                        }

                        priv_rnz(jsonobject17, "Vault Max Y", jsonobject12, "Vault Max Y");
                    }
                }

                return jsonobject5;
            }
        }
    }

    private static JsonObject priv_znz(JsonObject var0, String var1) {
        JsonElement jsonelement = var0 == null ? null : var0.get(var1);
        return jsonelement != null && jsonelement.isJsonObject() ? jsonelement.getAsJsonObject() : null;
    }

    private static void priv_rnz(JsonObject var0, String var1, JsonObject var2, String var3) {
        if (!var0.has(var1) && var2 != null && var2.has(var3)) {
            var0.add(var1, var2.get(var3).deepCopy());
        }
    }

    private static boolean priv_dnz(JsonObject var0, String var1, boolean var2) {
        JsonElement jsonelement = var0 == null ? null : var0.get(var1);
        return jsonelement != null && jsonelement.isJsonPrimitive() ? jsonelement.getAsBoolean() : var2;
    }

    private static JsonObject priv_snz(JsonObject var0, String var1) {
        JsonObject jsonobject = priv_znz(var0, var1);
        if (jsonobject == null) {
            jsonobject = new JsonObject();
            var0.add(var1, jsonobject);
        }

        return jsonobject;
    }

    private static void priv_qnz(JsonObject var0, JsonObject var1, String... var2) {
        for (String s : var2) {
            priv_rnz(var0, s, var1, s);
        }
    }

    private static boolean priv_knz(JsonObject var0) {
        return priv_dnz(var0, "enabled", false);
    }
}
