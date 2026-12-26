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
    private static final Path HUD = ConfigPaths.HUD;
    private static final Path PARAM0 = HUD.resolve("config.json");
    private static final Path PATH_3 = HUD.resolve("profiles");
    private static final long LONG_VALUE = 1000L;
    private static final int INT_VALUE = 1;
    private static final int INT_VALUE_2 = 1048576;
    private static boolean flag;
    private static long lastTime = -1L;
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(action -> {
        Thread thread = new Thread(action, "zelesta-hud-config-writer");
        thread.setDaemon(true);
        return thread;
    });

    private ConfigStorage() {
    }

    public static void load() {
        if (!Files.exists(PARAM0)) {
            apply(new JsonObject());
            save();
            ZelestaHud.LOGGER.info("[zelesta] config created with defaults");
        } else {
            try {
                apply(readJson(PARAM0));
                ZelestaHud.LOGGER.info("[zelesta] config loaded");
            } catch (IOException | RuntimeException exception) {
                ZelestaHud.LOGGER.error("[zelesta] config is broken, using defaults", exception);

                try {
                    Files.copy(PARAM0, HUD.resolve("config.broken.json"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ioException) {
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
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return;
        }

        if (!flagx) {
            try {
                ZelestaHud.LOGGER.warn("[zelesta] HUD config writer did not flush before shutdown");
            } catch (Exception exception) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void apply(JsonObject param0) {
        flag = true;

        try {
            JsonObject param2 = objectOrNull(param0, "modules");

            for (HudModule hudModule : HudModules.all()) {
                applyModule(hudModule, objectOrNull(param2, hudModule.id()));
            }

            HudModules.onConfigLoaded();
        } finally {
            flag = false;
        }
    }

    public static void save() {
        lastTime = -1L;
        if (ZelestaHud.uiTest() == null) {
            saveAsync(PARAM0, asString());
            if (Client.get() != null && Client.get().configManager() != null) {
                Client.get().configManager().autoSave();
            }
        }
    }

    public static void tick() {
        if (lastTime >= 0L && System.currentTimeMillis() - lastTime >= 1000L) {
            save();
        }
    }

    public static JsonObject moduleToJson(HudModule hudModule) {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", hudModule.isEnabled());
        if (hudModule.isFavorite()) {
            json.addProperty("favorite", true);
        }

        json.add("key", hudModule.key().toJson());
        JsonObject settings = new JsonObject();

        for (HudSetting setting : hudModule.settings()) {
            settings.add(setting.id(), setting.toJson());
        }

        json.add("settings", settings);
        if (hudModule instanceof HudElement hudElement) {
            json.addProperty("custom_position", hudElement.isCustomPosition());
            json.addProperty("anchor", hudElement.anchor().name());
            json.addProperty("x", hudElement.x());
            json.addProperty("y", hudElement.y());
            json.addProperty("scale", hudElement.scaleFactor());
        }

        return json;
    }

    public static boolean loadProfile(String text) {
        Path param0 = PATH_3.resolve(toFileName(text));
        if (!Files.exists(param0)) {
            return false;
        } else {
            Path param2 = param0;

            try {
                apply(readJson(param2));
                HudModules.onConfigLoaded();
                save();
                return true;
            } catch (IOException | RuntimeException exception) {
                ZelestaHud.LOGGER.error("[zelesta] cannot load profile {}", text, exception);
                return false;
            }
        }
    }

    public static boolean deleteProfile(String text) {
        try {
            return Files.deleteIfExists(PATH_3.resolve(toFileName(text)));
        } catch (IOException ioException) {
            return false;
        }
    }

    public static void applyModule(HudModule hudModule, JsonObject param0) {
        JsonElement enabled = param0.get("enabled");
        boolean flagx;
        if (enabled != null && enabled.isJsonPrimitive() && enabled.getAsJsonPrimitive().isBoolean()) {
            flagx = enabled.getAsBoolean();
        } else {
            flagx = hudModule.enabledByDefault();
            if ("fps".equals(hudModule.id())
                || "keystrokes".equals(hudModule.id())
                || "array_list".equals(hudModule.id())
                || "ping".equals(hudModule.id())
                || "cps".equals(hudModule.id())
                || "clock".equals(hudModule.id())
                || "island".equals(hudModule.id())
                || "warnings".equals(hudModule.id())
                || "item_counter".equals(hudModule.id())
                || "block_info".equals(hudModule.id())
                || "compass".equals(hudModule.id())
                || "session".equals(hudModule.id())
                || "stopwatch".equals(hudModule.id())) {
                flagx = false;
            }
        }

        hudModule.setState(flagx);
        JsonElement favorite = param0.get("favorite");
        hudModule.setFavorite(favorite != null && favorite.isJsonPrimitive() && favorite.getAsJsonPrimitive().isBoolean() && favorite.getAsBoolean());
        if (param0.has("key")) {
            hudModule.key().fromJson(param0.get("key"));
        } else {
            hudModule.key().clearCurrent();
        }

        JsonObject json = objectOrNull(param0, "settings");

        for (HudSetting setting : hudModule.settings()) {
            if (json.has(setting.id())) {
                setting.fromJson(json.get(setting.id()));
            } else {
                setting.clearCurrent();
            }
        }

        if (hudModule instanceof HudElement hudElement) {
            boolean flag1 = param0.has("custom_position") && param0.get("custom_position").getAsBoolean();
            if (flag1 && param0.has("anchor")) {
                try {
                    HudAnchor hudAnchor = HudAnchor.valueOf(param0.get("anchor").getAsString());
                    float f = param0.has("x") ? param0.get("x").getAsFloat() : hudElement.x();
                    float f1 = param0.has("y") ? param0.get("y").getAsFloat() : hudElement.y();
                    hudElement.place(hudAnchor, f, f1);
                } catch (Exception exception) {
                }
            } else {
                hudElement.resetPlacement();
            }

            if (param0.has("scale")) {
                hudElement.setScale(param0.get("scale").getAsFloat());
            } else {
                hudElement.setScale(1.0F);
            }

            hudElement.onConfigLoaded();
        }
    }

    public static void saveProfile(String text) {
        saveAsync(PATH_3.resolve(toFileName(text)), asString());
    }

    public static void markDirty() {
        if (!flag && lastTime < 0L) {
            lastTime = System.currentTimeMillis();
        }
    }

    public static List<String> profiles() {
        ArrayList<String> list = new ArrayList<>();
        if (!Files.isDirectory(PATH_3)) {
            return list;
        } else {
            try (Stream<Path> stream = Files.list(PATH_3)) {
                stream.<String>map(path -> path.getFileName().toString())
                    .filter(text -> text.endsWith(".json"))
                    .map(text -> text.substring(0, text.length() - ".json".length()))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(list::add);
            } catch (IOException ioException) {
                ZelestaHud.LOGGER.error("[zelesta] cannot list profiles", ioException);
            }

            return list;
        }
    }

    private static String toFileName(String text) {
        String s = text.replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
        String s1 = s.isEmpty() ? "profile" : s;
        return s1 + ".json";
    }

    private static void writeAtomically(Path param0, String param1) {
        try {
            Files.createDirectories(param0.getParent());
            Path sibling = param0.resolveSibling(param0.getFileName() + ".tmp");
            Files.writeString(sibling, param1, StandardCharsets.UTF_8);

            try {
                Files.move(sibling, param0, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(sibling, param0, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ioException) {
            ZelestaHud.LOGGER.error("[zelesta] cannot save {}", param0, ioException);
        }
    }

    public static boolean importCode(String text) {
        String s = text.trim();
        if (!s.startsWith("zelesta1:")) {
            return false;
        } else {
            try {
                byte[] abyte = Base64.getUrlDecoder().decode(s.substring("zelesta1:".length()));
                InflaterInputStream inflaterInputStream = new InflaterInputStream(new ByteArrayInputStream(abyte));

                byte[] nBytes;
                try {
                    nBytes = inflaterInputStream.readNBytes(1048577);
                } catch (Throwable throwable) {
                    try {
                        inflaterInputStream.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }

                    throw throwable;
                }

                inflaterInputStream.close();
                if (nBytes.length > 1048576) {
                    return false;
                } else {
                    JsonElement jsonElement = JsonParser.parseString(new String(nBytes, StandardCharsets.UTF_8));
                    if (!jsonElement.isJsonObject()) {
                        return false;
                    } else {
                        apply(jsonElement.getAsJsonObject());
                        HudModules.onConfigLoaded();
                        save();
                        return true;
                    }
                }
            } catch (IOException | RuntimeException exception) {
                ZelestaHud.LOGGER.warn("[zelesta] config code rejected", exception);
                return false;
            }
        }
    }

    public static String exportCode() {
        byte[] bytes = GSON_2.toJson(asString()).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try (DeflaterOutputStream deflaterOutputStream = new DeflaterOutputStream(byteArrayOutputStream)) {
            deflaterOutputStream.write(bytes);
        } catch (IOException ioException) {
            throw new IllegalStateException(ioException);
        }

        return "zelesta1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(byteArrayOutputStream.toByteArray());
    }

    public static JsonObject asString() {
        JsonObject json = new JsonObject();
        json.addProperty("version", 1);
        JsonObject modules = new JsonObject();

        for (HudModule hudModule : HudModules.all()) {
            modules.add(hudModule.id(), moduleToJson(hudModule));
        }

        json.add("modules", modules);
        return json;
    }

    private static JsonObject readJson(Path param0) throws IOException {
        JsonElement jsonElement = JsonParser.parseString(Files.readString(param0, StandardCharsets.UTF_8));
        if (!jsonElement.isJsonObject()) {
            throw new JsonParseException("Config root is not an object");
        } else {
            return jsonElement.getAsJsonObject();
        }
    }

    private static void saveAsync(Path param0, JsonObject json) {
        String param1 = GSON.toJson(json);
        if (EXECUTOR_SERVICE.isShutdown()) {
            writeAtomically(param0, param1);
        } else {
            try {
                EXECUTOR_SERVICE.submit(() -> writeAtomically(param0, param1));
            } catch (RejectedExecutionException rejectedExecutionException) {
                writeAtomically(param0, param1);
            }
        }
    }

    private static JsonObject objectOrNull(JsonObject param0, String text) {
        JsonElement jsonElement = param0.get(text);
        return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
    }
}
