package zelesta.topka.other.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.ZelestaHud;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudElement;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.setting.HudSetting;

@Environment(EnvType.CLIENT)
public final class ConfigStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Gson GSON_2 = new GsonBuilder().disableHtmlEscaping().create();
    private static final Path PATH = ConfigPaths.HUD;
    private static final Path PATH_2 = PATH.resolve("config.json");
    private static final Path PATH_3 = PATH.resolve("profiles");
    private static final long LONG_VALUE = 1000L;
    private static final int INT_VALUE = 1;
    private static final int INT_VALUE_2 = 1048576;
    private static boolean flag;
    private static long longValue = -1L;
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(var0 -> {
        Thread thread = new Thread(var0, "zelesta-hud-config-writer");
        thread.setDaemon(true);
        return thread;
    });

    private ConfigStorage() {
    }

    public static void load() {
        if (!Files.exists(PATH_2)) {
            apply(new JsonObject());
            save();
            ZelestaHud.LOGGER.info("[zelesta] config created with defaults");
        } else {
            try {
                apply(priv_hb(PATH_2));
                ZelestaHud.LOGGER.info("[zelesta] config loaded");
            } catch (IOException | RuntimeException var3) {
                ZelestaHud.LOGGER.error("[zelesta] config is broken, using defaults", var3);

                try {
                    Files.copy(PATH_2, PATH.resolve("config.broken.json"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException var2) {
                }

                apply(new JsonObject());
            }
        }
    }

    public static void flush() {
        EXECUTOR_SERVICE.shutdown();

        boolean flagx;
        try {
            flagx = EXECUTOR_SERVICE.awaitTermination(3L, TimeUnit.SECONDS);
        } catch (InterruptedException var3) {
            Thread.currentThread().interrupt();
            return;
        }

        if (!flagx) {
            try {
                ZelestaHud.LOGGER.warn("[zelesta] HUD config writer did not flush before shutdown");
            } catch (Exception var2) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void apply(JsonObject param0) {
        flag = true;

        try {
            JsonObject jsonobject = priv_jb(param0, "modules");

            for (HudModule hudmodule : HudModules.all()) {
                applyModule(hudmodule, priv_jb(jsonobject, hudmodule.id()));
            }

            HudModules.onConfigLoaded();
        } finally {
            flag = false;
        }
    }

    public static void save() {
        longValue = -1L;
        if (ZelestaHud.uiTest() == null) {
            priv_kb(PATH_2, asString());
            if (Client.get() != null && Client.get().configManager() != null) {
                Client.get().configManager().autoSave();
            }
        }
    }

    public static void tick() {
        if (longValue >= 0L && System.currentTimeMillis() - longValue >= 1000L) {
            save();
        }
    }

    public static JsonObject moduleToJson(HudModule var0) {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("enabled", var0.isEnabled());
        if (var0.isFavorite()) {
            jsonobject.addProperty("favorite", true);
        }

        jsonobject.add("key", var0.key().toJson());
        JsonObject jsonobject1 = new JsonObject();

        for (HudSetting hudsetting : var0.settings()) {
            jsonobject1.add(hudsetting.id(), hudsetting.toJson());
        }

        jsonobject.add("settings", jsonobject1);
        if (var0 instanceof HudElement hudelement) {
            jsonobject.addProperty("custom_position", hudelement.isCustomPosition());
            jsonobject.addProperty("anchor", hudelement.anchor().name());
            jsonobject.addProperty("x", hudelement.x());
            jsonobject.addProperty("y", hudelement.y());
            jsonobject.addProperty("scale", hudelement.scaleFactor());
        }

        return jsonobject;
    }

    public static boolean loadProfile(String var0) {
        Path path = PATH_3.resolve(priv_qb(var0));
        if (!Files.exists(path)) {
            return false;
        } else {
            Path path1 = path;

            try {
                apply(priv_hb(path1));
                HudModules.onConfigLoaded();
                save();
                return true;
            } catch (IOException | RuntimeException var4) {
                ZelestaHud.LOGGER.error("[zelesta] cannot load profile {}", var0, var4);
                return false;
            }
        }
    }

    public static boolean deleteProfile(String var0) {
        try {
            return Files.deleteIfExists(PATH_3.resolve(priv_qb(var0)));
        } catch (IOException var2) {
            return false;
        }
    }

    public static void applyModule(HudModule var0, JsonObject var1) {
        JsonElement jsonelement = var1.get("enabled");
        boolean flagx;
        if (jsonelement != null && jsonelement.isJsonPrimitive() && jsonelement.getAsJsonPrimitive().isBoolean()) {
            flagx = jsonelement.getAsBoolean();
        } else {
            flagx = var0.enabledByDefault();
            if ("fps".equals(var0.id())
                || "keystrokes".equals(var0.id())
                || "array_list".equals(var0.id())
                || "ping".equals(var0.id())
                || "cps".equals(var0.id())
                || "clock".equals(var0.id())
                || "island".equals(var0.id())
                || "warnings".equals(var0.id())
                || "item_counter".equals(var0.id())
                || "block_info".equals(var0.id())
                || "compass".equals(var0.id())
                || "session".equals(var0.id())
                || "stopwatch".equals(var0.id())) {
                flagx = false;
            }
        }

        var0.setState(flagx);
        JsonElement jsonelement1 = var1.get("favorite");
        var0.setFavorite(jsonelement1 != null && jsonelement1.isJsonPrimitive() && jsonelement1.getAsJsonPrimitive().isBoolean() && jsonelement1.getAsBoolean());
        if (var1.has("key")) {
            var0.key().fromJson(var1.get("key"));
        } else {
            var0.key().clearCurrent();
        }

        JsonObject jsonobject = priv_jb(var1, "settings");

        for (HudSetting hudsetting : var0.settings()) {
            if (jsonobject.has(hudsetting.id())) {
                hudsetting.fromJson(jsonobject.get(hudsetting.id()));
            } else {
                hudsetting.clearCurrent();
            }
        }

        if (var0 instanceof HudElement hudelement) {
            boolean flag1 = var1.has("custom_position") && var1.get("custom_position").getAsBoolean();
            if (flag1 && var1.has("anchor")) {
                try {
                    HudAnchor hudanchor = HudAnchor.valueOf(var1.get("anchor").getAsString());
                    float f = var1.has("x") ? var1.get("x").getAsFloat() : hudelement.x();
                    float f1 = var1.has("y") ? var1.get("y").getAsFloat() : hudelement.y();
                    hudelement.place(hudanchor, f, f1);
                } catch (Exception var11) {
                }
            } else {
                hudelement.resetPlacement();
            }

            if (var1.has("scale")) {
                hudelement.setScale(var1.get("scale").getAsFloat());
            } else {
                hudelement.setScale(1.0F);
            }

            hudelement.onConfigLoaded();
        }
    }

    public static void saveProfile(String var0) {
        priv_kb(PATH_3.resolve(priv_qb(var0)), asString());
    }

    public static void markDirty() {
        if (!flag && longValue < 0L) {
            longValue = System.currentTimeMillis();
        }
    }

    public static List<String> profiles() {
        ArrayList<String> arraylist = new ArrayList<>();
        if (!Files.isDirectory(PATH_3)) {
            return arraylist;
        } else {
            try (Stream<Path> stream = Files.list(PATH_3)) {
                stream.<String>map(path -> path.getFileName().toString())
                    .filter(s -> s.endsWith(".json"))
                    .map(s -> s.substring(0, s.length() - ".json".length()))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(arraylist::add);
            } catch (IOException var6) {
                ZelestaHud.LOGGER.error("[zelesta] cannot list profiles", var6);
            }

            return arraylist;
        }
    }

    private static String priv_qb(String var0) {
        String s = var0.replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
        String s1 = s.isEmpty() ? "profile" : s;
        return s1 + ".json";
    }

    private static void priv_db(Path param0, String param1) {
        try {
            Files.createDirectories(param0.getParent());
            Path path = param0.resolveSibling(param0.getFileName() + ".tmp");
            Files.writeString(path, param1, StandardCharsets.UTF_8);

            try {
                Files.move(path, param0, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var4) {
                Files.move(path, param0, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException var5) {
            ZelestaHud.LOGGER.error("[zelesta] cannot save {}", param0, var5);
        }
    }

    public static boolean importCode(String var0) {
        String s = var0.trim();
        if (!s.startsWith("zelesta1:")) {
            return false;
        } else {
            try {
                byte[] abyte = Base64.getUrlDecoder().decode(s.substring("zelesta1:".length()));
                InflaterInputStream inflaterinputstream = new InflaterInputStream(new ByteArrayInputStream(abyte));

                byte[] abyte1;
                try {
                    abyte1 = inflaterinputstream.readNBytes(1048577);
                } catch (Throwable var8) {
                    try {
                        inflaterinputstream.close();
                    } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                    }

                    throw var8;
                }

                inflaterinputstream.close();
                if (abyte1.length > 1048576) {
                    return false;
                } else {
                    JsonElement jsonelement = JsonParser.parseString(new String(abyte1, StandardCharsets.UTF_8));
                    if (!jsonelement.isJsonObject()) {
                        return false;
                    } else {
                        apply(jsonelement.getAsJsonObject());
                        HudModules.onConfigLoaded();
                        save();
                        return true;
                    }
                }
            } catch (IOException | RuntimeException var9) {
                ZelestaHud.LOGGER.warn("[zelesta] config code rejected", var9);
                return false;
            }
        }
    }

    public static String exportCode() {
        byte[] abyte = GSON_2.toJson(asString()).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();

        try (DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(bytearrayoutputstream)) {
            deflateroutputstream.write(abyte);
        } catch (IOException var7) {
            throw new IllegalStateException(var7);
        }

        return "zelesta1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytearrayoutputstream.toByteArray());
    }

    public static JsonObject asString() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("version", 1);
        JsonObject jsonobject1 = new JsonObject();

        for (HudModule hudmodule : HudModules.all()) {
            jsonobject1.add(hudmodule.id(), moduleToJson(hudmodule));
        }

        jsonobject.add("modules", jsonobject1);
        return jsonobject;
    }

    private static JsonObject priv_hb(Path var0) throws IOException {
        JsonElement jsonelement = JsonParser.parseString(Files.readString(var0, StandardCharsets.UTF_8));
        if (!jsonelement.isJsonObject()) {
            throw new JsonParseException("Config root is not an object");
        } else {
            return jsonelement.getAsJsonObject();
        }
    }

    private static void priv_kb(Path var0, JsonObject var1) {
        String s = GSON.toJson(var1);
        if (EXECUTOR_SERVICE.isShutdown()) {
            priv_db(var0, s);
        } else {
            try {
                EXECUTOR_SERVICE.submit(() -> priv_db(var0, s));
            } catch (RejectedExecutionException var4) {
                priv_db(var0, s);
            }
        }
    }

    private static JsonObject priv_jb(JsonObject var0, String var1) {
        JsonElement jsonelement = var0.get(var1);
        return jsonelement != null && jsonelement.isJsonObject() ? jsonelement.getAsJsonObject() : new JsonObject();
    }
}
