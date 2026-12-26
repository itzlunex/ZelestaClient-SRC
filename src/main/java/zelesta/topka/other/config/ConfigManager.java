package zelesta.topka.other.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.hud.HudLayout;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.cosmetic.CosmeticsManager;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.EnumSetting;
import zelesta.topka.features.module.api.settings.impl.GridSetting;
import zelesta.topka.features.module.api.settings.impl.GroupSetting;
import zelesta.topka.features.module.api.settings.impl.ListSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.PositionSetting;
import zelesta.topka.features.module.api.settings.impl.RangeSetting;
import zelesta.topka.features.module.api.settings.impl.RegistryListSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.api.settings.impl.TextSetting;
import zelesta.topka.features.module.impl.combat.aura.rotation.RotationMode;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.features.module.impl.utils.VoiceAssistant;
import zelesta.topka.other.manager.Theme;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.screen.clickgui.ClickGuiWindow;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.theme.ThemeInfectAnimation;
import zelesta.topka.other.utils.other.Keyboard;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class ConfigManager {
    public static final String DEFAULT_CONFIG = "Default";
    public static final String EXTENSION = ".txt";
    private static final Path CONFIG_DIR = ConfigPaths.CONFIGS;
    private static final Path SIBLING = ConfigPaths.ROOT.resolve("autosave.txt");
    private static final Path PATH_2 = ConfigPaths.ROOT.resolve("old-json");
    private static final Gson GSON = new Gson();
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 128;
    private static final int INT_VALUE_3 = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final SecretKeySpec LEGACY_KEY = legacyKey();
    private Map<String, String> map = new LinkedHashMap<>();
    private JsonObject modules = new JsonObject();
    private final Map<String, String> map2 = new HashMap<>();
    private boolean flag;
    private int intValue = 0;

    public boolean load(String loaded) {
        return this.load(loaded, EnumSet.allOf(ConfigManager.Part.class));
    }

    public boolean load(String text, Set<ConfigManager.Part> set) {
        Path sibling = this.configPath(text);
        boolean flagx = Files.exists(sibling) && this.loadFile(sibling, "Default".equalsIgnoreCase(text), set);
        if (flagx) {
            VoiceAssistant.configChanged(false);
        }

        return flagx;
    }

    public void init() {
        JsonObject json = this.createJson();
        this.modules = json.getAsJsonObject("modules");
        this.map = toTextEntries(json);
        this.map.remove("Hud Layout");
        this.map.remove("Cosmetics");
        this.map2.clear();

        for (String orDefault : this.map.keySet()) {
            this.map2.put(normalizeKey(orDefault), orDefault);
        }

        this.writeDefaultConfig();
        this.migrateLegacyFolders();
        if (!this.loadInitialConfig()) {
        }

        this.flag = true;
    }

    public void setup() {
        try {
            Files.createDirectories(CONFIG_DIR);
            Files.createDirectories(ConfigPaths.NEURO);
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    public void save(String text) {
        this.saveChecked(text);
    }

    public boolean isProtected(String text) {
        return "Default".equalsIgnoreCase(text);
    }

    public void tick() {
        if (!this.flag) {
            this.loadInitialConfig();
            this.flag = true;
        } else if (++this.intValue >= 600) {
            this.intValue = 0;
            this.autoSave();
        }
    }

    public Path getConfigDir() {
        return CONFIG_DIR;
    }

    public void resetModuleSettings(Module module) {
        if (this.hasModuleDefaults(module)) {
            this.applyModule(module, this.modules.getAsJsonObject(module.getName()).getAsJsonObject("settings"));
        }
    }

    public Path configFile(String text) {
        return this.configPath(text);
    }

    public boolean hasModuleDefaults(Module module) {
        JsonObject asJsonObject = this.modules.getAsJsonObject(module.getName());
        return asJsonObject != null && !asJsonObject.getAsJsonObject("settings").isEmpty();
    }

    private static boolean matchesKey(String text, String text2) {
        return text.equals(text2) || text.startsWith(text2 + ":");
    }

    private static String decode(byte[] allBytes) throws GeneralSecurityException {
        String s = new String(allBytes, StandardCharsets.UTF_8).stripLeading();
        if (s.startsWith("\ufeff")) {
            s = s.substring(1);
        }

        return s.startsWith("{") ? s : new String(decrypt(allBytes), StandardCharsets.UTF_8);
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }

    private void migrateLegacyFiles(Path root, Path path) {
        if (Files.isDirectory(root)) {
            ArrayList<Path> list = new ArrayList<>();

            try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(root, "*.json")) {
                for (Path path2 : directoryStream) {
                    list.add(path2);
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
                return;
            }

            Iterator iterator = list.iterator();

            while (true) {
                Path path2;
                JsonObject json;
                while (true) {
                    if (!iterator.hasNext()) {
                        return;
                    }

                    path2 = (Path)iterator.next();

                    try {
                        JsonElement jsonElement = JsonParser.parseString(decode(Files.readAllBytes(path2)));
                        if (jsonElement.isJsonObject() && jsonElement.getAsJsonObject().has("modules")) {
                            json = jsonElement.getAsJsonObject();
                            break;
                        }
                    } catch (RuntimeException | IOException | GeneralSecurityException exception) {
                    }
                }

                String fileName = path2.getFileName().toString();
                String text = fileName.substring(0, fileName.length() - 5);
                Path sibling = text.equalsIgnoreCase("auto") ? SIBLING : this.configPath(text);

                try {
                    if (!Files.exists(sibling) && !this.isProtected(text)) {
                        writeAtomically(sibling, this.toText(json, "Zelesta config: " + text + " (converted)"));
                    }

                    Files.createDirectories(path);
                    Files.move(path2, path.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException | RuntimeException exception) {
                    PrintStream err = System.err;
                    String s4 = String.valueOf(path2);
                    String s2 = String.valueOf(exception);
                    err.println("[zelesta] Could not migrate " + s4 + ": " + s2);
                }
            }
        }
    }

    private static int parseKeybind(String orDefault) {
        if (!orDefault.equalsIgnoreCase("none") && !orDefault.isEmpty()) {
            String orDefault2 = orDefault;

            try {
                return Keyboard.legacyMouse(Integer.parseInt(orDefault2));
            } catch (NumberFormatException numberFormatException) {
                return Keyboard.keyCode(orDefault);
            }
        } else {
            return -1;
        }
    }

    private static String unescape(String text) {
        if (text.indexOf(92) < 0) {
            return text;
        } else {
            StringBuilder builder = new StringBuilder(text.length());

            for (int i = 0; i < text.length(); i++) {
                char c0 = text.charAt(i);
                if (c0 == '\\' && i + 1 < text.length()) {
                    char c1 = text.charAt(++i);
                    builder.append(c1 == 'n' ? '\n' : (c1 == 'r' ? '\r' : c1));
                } else {
                    builder.append(c0);
                }
            }

            return builder.toString();
        }
    }

    private static String keybindName(int boardKey) {
        if (boardKey == -1) {
            return "none";
        } else {
            String orDefault = Keyboard.keyName(boardKey);
            return orDefault != null && !orDefault.isBlank() && Keyboard.keyCode(orDefault) == boardKey ? orDefault : Integer.toString(boardKey);
        }
    }

    private static void flattenSection(JsonObject json, String text, String text2, Map<String, String> map) {
        if (json.has(text) && json.get(text).isJsonObject()) {
            for (Entry entry : json.getAsJsonObject(text).entrySet()) {
                if (!text2.equals("Gui") || !((String)entry.getKey()).equals("accent")) {
                    String s = (String)entry.getKey();
                    map.put(text2 + " : " + s, valueToString((JsonElement)entry.getValue()));
                }
            }
        }
    }

    private static boolean isTrue(String text) {
        return "on".equalsIgnoreCase(text) || "true".equalsIgnoreCase(text);
    }

    private static boolean valuesEqual(String text, String text2) {
        if (text.equals(text2)) {
            return true;
        } else {
            try {
                return Double.parseDouble(text) == Double.parseDouble(text2);
            } catch (NumberFormatException numberFormatException) {
                return false;
            }
        }
    }

    private static void copyLegacyToggle(Map<String, String> map, String text, String text2) {
        if (isTrue(map.get(text2))) {
            map.put(text, "on");
        }

        String s = map.get(text2 + ":bind");
        if (s != null && parseKeybind(map.getOrDefault(text + ":bind", "none")) == -1) {
            map.put(text + ":bind", s);
        }

        map.keySet().removeIf(text3 -> matchesKey(text3, text2));
    }

    private static JsonElement parseValue(String orDefault) {
        String orDefault2 = orDefault.strip();
        if (orDefault2.startsWith("{") || orDefault2.startsWith("[")) {
            String orDefault3 = orDefault2;

            try {
                return JsonParser.parseString(orDefault3);
            } catch (JsonParseException jsonParseException) {
            }
        }

        return new JsonPrimitive(orDefault);
    }

    private static String valueToString(JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            return jsonElement.isJsonPrimitive() ? jsonElement.getAsString() : GSON.toJson(jsonElement);
        } else {
            return "";
        }
    }

    private static void addNoRenderOption(Map<String, String> map, JsonObject json, String text, boolean var3, String... texts) {
        String s = map.get(normalizeKey("No Render : " + text));
        boolean flagx = s == null ? var3 : isTrue(s);

        for (String s1 : texts) {
            if (flagx || !json.has(s1)) {
                json.addProperty(s1, flagx);
            }
        }
    }

    private static void convertFinderModule(Map<String, String> map, JsonObject modules, String orDefault, String[] texts) {
        JsonObject json = new JsonObject();
        String s = map.get(normalizeKey(orDefault));
        if (s != null) {
            json.addProperty("enabled", s.equalsIgnoreCase("on") || s.equalsIgnoreCase("true"));
        }

        String orDefault2 = map.get(normalizeKey(orDefault + " : Bind"));
        if (orDefault2 != null) {
            json.addProperty("key", parseKeybind(orDefault2));
        }

        JsonObject settings = new JsonObject();

        for (String s2 : texts) {
            String orDefault3 = map.get(normalizeKey(orDefault + " : " + s2));
            if (orDefault3 != null) {
                settings.add(s2, parseValue(orDefault3));
            }
        }

        if (!json.isEmpty() || !settings.isEmpty()) {
            json.add("settings", settings);
            modules.add(orDefault, json);
        }
    }

    private static JsonObject migrateTrapSettings(String name, JsonObject settings) {
        JsonObject json = settings.deepCopy();
        if (!json.has("Timing") && json.get("Instant") instanceof JsonPrimitive jsonPrimitive) {
            json.addProperty("Timing", jsonPrimitive.getAsBoolean() ? "Instant" : "Vanilla");
        }

        if (name.equals("AutoWeb") && !json.has("Face") && (json.has("Placement options") || json.has("Place upper web"))) {
            json.addProperty("Face", "Custom");
        }

        if (!json.has("Render") && json.get("Placement animation") instanceof JsonPrimitive jsonPrimitive2) {
            json.addProperty("Render", jsonPrimitive2.getAsBoolean() ? "Both" : "None");
        }

        if (!json.has("Wall range") && json.get("Through walls") instanceof JsonPrimitive jsonPrimitive3 && !jsonPrimitive3.getAsBoolean()) {
            json.addProperty("Wall range", 0);
        }

        copyRenamedKey(json, "Blocks per action", "Blocks per tick");
        copyRenamedKey(json, "Delay per action", "Place delay");
        copyRenamedKey(json, "Fill color", "Placement color");
        copyRenamedKey(json, "Outline color", "Placement color");
        return json;
    }

    private void applyGui(JsonObject gui) {
        String theme = gui.has("theme") ? gui.get("theme").getAsString() : null;
        if (theme != null) {
            Theme selectedTheme = null;

            for (Theme selectedTheme2 : Theme.values()) {
                if (selectedTheme2.name().equalsIgnoreCase(theme)) {
                    selectedTheme = selectedTheme2;
                    break;
                }
            }

            if (selectedTheme != null) {
                ClickGuiScreen.selectedTheme = selectedTheme;
                ClickGuiScreen.preSelectedTheme = selectedTheme;
                if (ClickGuiScreen.animation14 != null) {
                    ClickGuiScreen.animation14.reset();
                }

                if (Client.get() != null && Client.get().guiManager() != null) {
                    Client.get().guiManager().setGuiTheme(selectedTheme);
                }
            }
        }

        ClickGuiWindow clickGuiWindow = ClickGuiWindow.get();
        if (clickGuiWindow != null) {
            ThemeInfectAnimation.start(
                clickGuiWindow.x() + clickGuiWindow.windowWidth() / 2.0F, clickGuiWindow.y() + clickGuiWindow.windowHeight() / 2.0F, ColorUtil.client()
            );
        }
    }

    private void applySetting(JsonObject json, Setting<?> setting) {
        JsonElement jsonElement = json.get(setting.getName());
        if (jsonElement != null) {
            if (setting instanceof PositionSetting positionSetting && jsonElement.isJsonObject()) {
                JsonObject json2 = jsonElement.getAsJsonObject();
                positionSetting.position.set(json2.get("x").getAsFloat(), json2.get("y").getAsFloat());
                positionSetting.targetPosition.set(positionSetting.position);
                return;
            }

            if (setting instanceof MultiModeSetting multiModeSetting && jsonElement.isJsonObject()) {
                JsonObject json2 = jsonElement.getAsJsonObject();

                for (BooleanSetting booleanSetting : multiModeSetting.getValues()) {
                    String name = booleanSetting.getName().toLowerCase();
                    if (json2.has(name)) {
                        booleanSetting.set(json2.get(name).getAsBoolean());
                    }
                }

                return;
            }

            if (setting instanceof RangeSetting rangeSetting && jsonElement.isJsonObject()) {
                JsonObject json2 = jsonElement.getAsJsonObject();
                if (json2.has("min") && json2.has("max")) {
                    rangeSetting.set(json2.get("min").getAsFloat(), json2.get("max").getAsFloat());
                }

                return;
            }

            if (setting instanceof RegistryListSetting registryListSetting && jsonElement.isJsonArray()) {
                registryListSetting.getIds().clear();

                for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                    String s1 = jsonElement2.getAsString();
                    if (!registryListSetting.getIds().contains(s1)) {
                        registryListSetting.getIds().add(s1);
                    }
                }

                return;
            }

            if (setting instanceof GridSetting gridSetting && jsonElement.isJsonArray()) {
                ArrayList list = new ArrayList();

                for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                    list.add(jsonElement2.getAsString());
                }

                gridSetting.fromRows(list);
                return;
            }

            if (setting instanceof EnumSetting enumSetting) {
                String s = jsonElement.getAsString();

                for (Object asObject : enumSetting.values) {
                    if (asObject.toString().equalsIgnoreCase(s) || asObject instanceof Enum oenum && oenum.name().equalsIgnoreCase(s)) {
                        enumSetting.setAsObject(asObject);
                        break;
                    }
                }
            } else if (setting instanceof GroupSetting groupSetting) {
                if (jsonElement.isJsonPrimitive()) {
                    groupSetting.opened = jsonElement.getAsBoolean();
                }
            } else if (setting instanceof BooleanSetting booleanSetting) {
                booleanSetting.set(jsonElement.getAsBoolean());
            } else if (setting instanceof TextSetting textSetting) {
                textSetting.set(jsonElement.getAsBoolean());
            } else if (setting instanceof NumberSetting numberSetting) {
                numberSetting.setBounded(jsonElement.getAsFloat());
            } else if (setting instanceof ModeSetting modeSetting) {
                modeSetting.load(jsonElement.getAsString());
            } else if (setting instanceof ListSetting listSetting) {
                listSetting.set(jsonElement.getAsString());
            } else if (setting instanceof BindSetting bindSetting) {
                bindSetting.set(parseKeybind(jsonElement.getAsString()));
            } else if (setting instanceof ColorSetting colorSetting) {
                colorSetting.set(ColorUtil.parseColor(jsonElement));
            } else if (setting instanceof StringSetting stringSetting) {
                stringSetting.set(jsonElement.getAsString());
            }
        }
    }

    private static JsonObject sectionToJson(Map<String, String> map, Map<String, String> map2, String orDefault) {
        JsonObject json = new JsonObject();
        String s2 = normalizeKey(orDefault);
        String s = s2 + ":";

        for (Entry entry : map.entrySet()) {
            if (((String)entry.getKey()).startsWith(s)) {
                String orDefault2 = map2.getOrDefault(entry.getKey(), (String)entry.getKey());
                int index = orDefault2.indexOf(58);
                json.add(orDefault2.substring(index + 1).strip(), parseValue((String)entry.getValue()));
            }
        }

        return json;
    }

    private void writeSetting(JsonObject settings, Setting<?> setting) {
        if (setting instanceof PositionSetting positionSetting) {
            JsonObject json = new JsonObject();
            json.addProperty("x", positionSetting.position.x);
            json.addProperty("y", positionSetting.position.y);
            settings.add(setting.getName(), json);
        } else if (setting instanceof MultiModeSetting multiModeSetting) {
            JsonObject json = new JsonObject();

            for (BooleanSetting booleanSetting : multiModeSetting.getValues()) {
                json.addProperty(booleanSetting.getName().toLowerCase(), booleanSetting.getValue());
            }

            settings.add(setting.getName(), json);
        } else if (setting instanceof RegistryListSetting registryListSetting) {
            JsonArray jsonArray = new JsonArray();

            for (String s2 : registryListSetting.getIds()) {
                jsonArray.add(s2);
            }

            settings.add(setting.getName(), jsonArray);
        } else if (setting instanceof GridSetting gridSetting) {
            JsonArray jsonArray = new JsonArray();

            for (String s : gridSetting.toRows()) {
                jsonArray.add(s);
            }

            settings.add(setting.getName(), jsonArray);
        } else if (setting instanceof RangeSetting rangeSetting) {
            JsonObject json = new JsonObject();
            json.addProperty("min", rangeSetting.getSelectedMin());
            json.addProperty("max", rangeSetting.getSelectedMax());
            settings.add(setting.getName(), json);
        } else if (setting instanceof EnumSetting enumSetting) {
            Object object = enumSetting.getValue();
            settings.addProperty(setting.getName(), object != null ? object.toString() : "");
        } else if (setting instanceof GroupSetting groupSetting) {
            settings.addProperty(setting.getName(), groupSetting.opened);
        } else {
            if (setting instanceof ModeSetting modeSetting && !modeSetting.extra.isEmpty()) {
                settings.addProperty(setting.getName(), String.join("|", modeSetting.pickedValuesAll()));
                return;
            }

            if (setting instanceof ColorSetting colorSetting) {
                settings.addProperty(setting.getName(), ColorUtil.hex(colorSetting.getValue()));
            } else if (setting instanceof BindSetting bindSetting) {
                settings.addProperty(setting.getName(), keybindName(bindSetting.getValue()));
            } else if (setting instanceof BooleanSetting booleanSetting) {
                settings.addProperty(setting.getName(), booleanSetting.rawValue());
            } else {
                Object setting2 = setting.getValue();
                if (setting2 instanceof Boolean obool) {
                    settings.addProperty(setting.getName(), obool);
                } else if (setting2 instanceof Number number) {
                    settings.addProperty(setting.getName(), number);
                } else if (setting2 instanceof String s1) {
                    settings.addProperty(setting.getName(), s1);
                } else if (setting2 instanceof Enum oenum) {
                    settings.addProperty(setting.getName(), oenum.name());
                } else if (setting2 != null) {
                    settings.addProperty(setting.getName(), setting2.toString());
                }
            }
        }
    }

    private static void copyRenamedKey(JsonObject json, String text, String text2) {
        if (!json.has(text) && json.has(text2)) {
            json.add(text, json.get(text2));
        }
    }

    private static SecretKeySpec legacyKey() {
        String s = "SHA-256";

        try {
            byte[] abyte = MessageDigest.getInstance(s).digest("JajkoBonzoWARE".getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(abyte, "AES");
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 unavailable", noSuchAlgorithmException);
        }
    }

    private static boolean writeAtomically(Path sibling, String text) {
        Path sibling2 = sibling;

        Path sibling3;
        try {
            Files.createDirectories(sibling2.getParent());
            String s = String.valueOf(sibling.getFileName());
            sibling3 = sibling.resolveSibling(s + ".tmp");
            Files.writeString(sibling3, text, StandardCharsets.UTF_8);
        } catch (IOException ioException) {
            ioException.printStackTrace();
            return false;
        }

        sibling2 = sibling3;
        Path sibling4 = sibling;
        byte b0 = 2;

        try {
            CopyOption[] copyOptions = new CopyOption[b0];
            copyOptions[0] = StandardCopyOption.REPLACE_EXISTING;
            copyOptions[1] = StandardCopyOption.ATOMIC_MOVE;
            Files.move(sibling2, sibling4, copyOptions);
            return true;
        } catch (IOException ioException) {
            ioException.printStackTrace();
            return false;
        }
    }

    private void writeDefaultConfig() {
        StringBuilder builder = new StringBuilder("# Zelesta default config. Rewritten on every start, save your own config under another name.\n");
        builder.append("DiscordRPC = on\n");
        builder.append("VoiceAssistant = on\n");
        builder.append("Sprint = on\n");
        builder.append("FullBright = on\n");
        builder.append("AttackAura = off\n");
        builder.append("AttackAura").append(" : ").append("Bind").append(" = none\n");
        builder.append("AttackAura").append(" : ").append("Click mode = 1.9\n");
        builder.append("AttackAura").append(" : ").append("Range = 3.0\n");
        builder.append("AttackAura").append(" : ").append("Pre-aim range = 3.0\n");
        builder.append("AttackAura").append(" : ").append("Rotation = ").append(RotationMode.GRIM.getName()).append('\n');
        builder.append("AttackAura").append(" : ").append("Movement correction = Focused\n");
        builder.append("AttackAura").append(" : ").append("Criticals = Smart\n");
        builder.append("AttackAura").append(" : ").append("Through walls = true\n");
        builder.append("Criticals = off\n");
        builder.append("Velocity = off\n");
        builder.append("NoSlow = off\n");
        builder.append("AutoGApple = off\n");
        builder.append("Speed = off\n");
        builder.append("BackTrack").append(" : ").append("Min range = 0.0\n");
        builder.append("BackTrack").append(" : ").append("Max range = 6.0\n");
        builder.append("BackTrack").append(" : ").append("Delay = 30000.0\n");
        builder.append("BackTrack").append(" : ").append("Box color = ").append(ColorUtil.hex(-4806145)).append('\n');
        builder.append("FakeLag").append(" : ").append("Min delay = 200.0\n");
        builder.append("FakeLag").append(" : ").append("Max delay = 400.0\n");
        builder.append("FakeLag").append(" : ").append("Color = ").append(ColorUtil.hex(-4806145)).append('\n');
        builder.append("Gui").append(" : ").append("Layout = Classic\n");
        builder.append("HUD").append(" : ").append("Style = Classic\n");
        builder.append("HUD").append(" : ").append("HUD Glint = true\n");
        builder.append("Theme").append(" : ").append("Mode = ").append(ThemeColors.Mode.ONE_COLOR.display).append('\n');
        builder.append("Theme").append(" : ").append("Color 1 = ").append(ColorUtil.hex(-4806145)).append('\n');
        builder.append("Theme").append(" : ").append("Color 2 = ").append(ColorUtil.hex(-5197648)).append('\n');
        writeAtomically(this.configPath("Default"), builder.toString());
    }

    private static boolean isReady() {
        return true;
    }

    private String toText(JsonObject json, String text) {
        Map<?, ?> map = toTextEntries(json);
        StringBuilder builder = new StringBuilder("# ").append(text).append('\n');
        builder.append("# Only values that differ from stock are listed. Format: Module = on/off, Module : Setting = value\n");

        for (Entry entry : map.entrySet()) {
            String orDefault = this.map2.getOrDefault(normalizeKey((String)entry.getKey()), (String)entry.getKey());
            String s1 = (String)entry.getValue();
            boolean flagx = orDefault.equals("Hud Layout") || orDefault.equals("Cosmetics");
            String s2 = this.map.get(orDefault);
            if (flagx
                || s2 != null
                || orDefault.startsWith("Theme : ")
                || orDefault.startsWith("Gui : ")
                || matchesKey(normalizeKey(orDefault), "norender")
                || matchesKey(normalizeKey(orDefault), "nojumpdelay")) {
                if (s2 != null && s2.startsWith("#") && s1.matches("-?\\d+")) {
                    s1 = ColorUtil.hex(Integer.parseInt(s1));
                }

                if (flagx || s2 == null || !valuesEqual(s2, s1)) {
                    builder.append(orDefault).append(" = ").append(escape(s1)).append('\n');
                }
            }
        }

        return builder.toString();
    }

    private static JsonObject textToJson(Map<String, String> map, Map<String, String> map2) {
        JsonObject json = new JsonObject();
        JsonObject modules = new JsonObject();

        for (Module module : Client.get().moduleManager().values()) {
            String name = module.getName();
            JsonObject json2 = new JsonObject();
            String s1 = map.get(normalizeKey(name));
            if (s1 != null) {
                json2.addProperty("enabled", s1.equalsIgnoreCase("on") || s1.equalsIgnoreCase("true"));
            }

            String orDefault = map.get(normalizeKey(name + " : Bind"));
            if (orDefault != null) {
                json2.addProperty("key", parseKeybind(orDefault));
            }

            JsonObject settings = new JsonObject();

            for (Setting setting : module.getSettings()) {
                String name2 = setting.getName();
                String orDefault2 = map.get(normalizeKey(name + " : " + name2));
                if (orDefault2 != null) {
                    settings.add(setting.getName(), parseValue(orDefault2));
                }
            }

            if (name.equals("StashFinder")) {
                String orDefault2 = map.get(normalizeKey(name + " : Min per chunk"));
                if (orDefault2 != null) {
                    settings.add("Min per chunk", parseValue(orDefault2));
                }
            }

            if (name.equals("ClickGui")) {
                for (String s4 : new String[]{"Background blur", "Blur strength", "Darken blur"}) {
                    String orDefault2 = map.get(normalizeKey(name + " : " + s4));
                    if (orDefault2 != null) {
                        settings.add(s4, parseValue(orDefault2));
                    }
                }
            }

            json2.add("settings", settings);
            modules.add(name, json2);
        }

        convertFinderModule(map, modules, "SusChunks", FinderConfigMigration.SUS);
        convertFinderModule(map, modules, "BaseFinder", FinderConfigMigration.BASE);
        convertFinderModule(map, modules, "DonutSMP", FinderConfigMigration.DONUT);
        json.add("modules", modules);
        json.add("theme_state", sectionToJson(map, map2, "Theme"));
        json.add("gui", sectionToJson(map, map2, "Gui"));
        String orDefault = map.get(normalizeKey("Hud Layout"));
        if (orDefault != null && parseValue(orDefault).isJsonObject()) {
            json.add("hud", parseValue(orDefault));
        }

        String orDefault2 = map.get(normalizeKey("Cosmetics"));
        if (orDefault2 != null && parseValue(orDefault2).isJsonObject()) {
            json.add("cosmetics", parseValue(orDefault2));
        }

        return json;
    }

    public ConfigManager.Summary summary(String text) {
        try {
            JsonObject modules = this.readConfig(this.configPath(text)).getAsJsonObject("modules");
            int enabled = 0;

            for (Entry entry : modules.entrySet()) {
                JsonObject json = ((JsonElement)entry.getValue()).getAsJsonObject();
                if (json.has("enabled") && json.get("enabled").getAsBoolean()) {
                    enabled++;
                }
            }

            return new ConfigManager.Summary(enabled, modules.size());
        } catch (IOException | RuntimeException exception) {
            PrintStream err = System.err;
            String s = String.valueOf(exception);
            err.println("[zelesta] Could not read config " + text + ": " + s);
            return null;
        }
    }

    private boolean loadInitialConfig() {
        return Files.exists(SIBLING) && this.loadFile(SIBLING, false, EnumSet.allOf(ConfigManager.Part.class)) ? true : this.load("Default");
    }

    private boolean loadFile(Path sibling, boolean var2, Set<ConfigManager.Part> set) {
        if (!isReady()) {
            return false;
        } else {
            ConfigManager configManager = this;
            ConfigManager configManager2 = this;
            Path sibling2 = sibling;

            try {
                configManager.applyConfig(configManager2.readConfig(sibling2), var2, set);
                return true;
            } catch (IOException | RuntimeException exception) {
                PrintStream err = System.err;
                String s2 = String.valueOf(sibling);
                String s1 = String.valueOf(exception);
                err.println("[zelesta] Could not load config " + s2 + ": " + s1);
                return false;
            }
        }
    }

    private static String normalizeKey(String orDefault) {
        int index = orDefault.indexOf(58);
        if (index < 0) {
            return orDefault.replace(" ", "").toLowerCase(Locale.ROOT);
        } else {
            String s2 = normalizeKey(orDefault.substring(0, index));
            String s1 = normalizeKey(orDefault.substring(index + 1));
            return s2 + ":" + s1;
        }
    }

    private void applyModule(Module module, JsonObject settings) {
        String name = module.getName();

        JsonObject json = switch (name) {
            case "AutoTrap", "AutoWeb" -> migrateTrapSettings(module.getName(), settings);
            default -> settings;
        };

        for (Setting setting : module.getSettings()) {
            try {
                this.applySetting(json, setting);
            } catch (NumberFormatException | IllegalStateException | UnsupportedOperationException runtimeException) {
                PrintStream err = System.err;
                String name2 = module.getName();
                String name3 = setting.getName();
                String message = runtimeException.getMessage();
                err.println("[zelesta] Skipped saved value of " + name2 + "." + name3 + ": " + message);
            }
        }
    }

    private static void parseText(String text, Map<String, String> map, Map<String, String> map2) {
        for (String s : text.split("\\R")) {
            String s1 = s.strip();
            if (s1.startsWith("\ufeff")) {
                s1 = s1.substring(1);
            }

            if (!s1.isEmpty() && !s1.startsWith("#") && !s1.startsWith("//")) {
                int index = s1.indexOf(61);
                int j = index + 1;
                if (index <= 0) {
                    int index2 = s1.lastIndexOf(32);
                    if (s1.indexOf(58) <= 0 || index2 <= s1.indexOf(58) + 1) {
                        continue;
                    }

                    index = index2;
                    j = index2 + 1;
                }

                String orDefault = s1.substring(0, index).strip();
                int index2 = orDefault.indexOf(58);
                if (index2 > 0) {
                    String s6 = orDefault.substring(0, index2).strip();
                    String s4 = orDefault.substring(index2 + 1).strip();
                    orDefault = s6 + " : " + s4;
                }

                String s2 = normalizeKey(orDefault);
                map.put(s2, unescape(s1.substring(j).strip()));
                map2.putIfAbsent(s2, orDefault);
            }
        }
    }

    private JsonObject createJson() {
        JsonObject json = new JsonObject();
        JsonObject modules = new JsonObject();

        for (Module module : Client.get().moduleManager().values()) {
            JsonObject json2 = new JsonObject();
            json2.addProperty("enabled", module.isToggled());
            json2.addProperty("key", module.getKey());
            JsonObject settings = new JsonObject();

            for (Setting setting : module.getSettings()) {
                this.writeSetting(settings, setting);
            }

            json2.add("settings", settings);
            modules.add(module.getName(), json2);
        }

        json.add("modules", modules);
        json.add("theme_state", ThemeColors.toJson());
        json.add("cosmetics", CosmeticsManager.toJson());
        JsonObject gui = new JsonObject();
        Theme selectedTheme = ClickGuiScreen.selectedTheme;
        if (selectedTheme == null && Client.get() != null && Client.get().guiManager() != null) {
            selectedTheme = Client.get().guiManager().getCurrentTheme();
        }

        if (selectedTheme != null) {
            gui.addProperty("theme", selectedTheme.name());
        }

        ClickGui clickGui = Client.get().moduleManager().get(ClickGui.class);
        if (clickGui != null) {
            gui.addProperty("client_layout", 1);
        }

        json.add("gui", gui);

        try {
            json.add("hud", ConfigStorage.asString());
        } catch (RuntimeException runtimeException) {
            runtimeException.printStackTrace();
        }

        return json;
    }

    private static void migrateLegacyKeys(Map<String, String> map) {
        if (map.keySet().stream().anyMatch(text -> matchesKey(text, "norender"))) {
            boolean isTrue = isTrue(map.get("norender"));
            boolean isTrue2 = isTrue(map.get("removals"));
            JsonElement jsonElement = parseValue(map.getOrDefault("removals:elements", "{}"));
            JsonObject json = jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
            boolean flag2 = isTrue2 || !isTrue;
            if (!flag2) {
                json.entrySet().forEach(entry -> entry.setValue(new JsonPrimitive(false)));
            }

            for (String s : List.of("hurt cam", "nausea", "portal overlay", "glow", "entity fire", "view bobbing", "dynamic fov")) {
                if (!json.has(s)) {
                    json.addProperty(s, flag2);
                }
            }

            if (isTrue || !isTrue2) {
                addNoRenderOption(map, json, "Remove negative effects", true, "blindness and darkness", "in-wall overlay", "nausea");
                addNoRenderOption(map, json, "Remove fire overlay", true, "fire overlay");
                addNoRenderOption(map, json, "Remove lava fog", true, "lava fog");
                addNoRenderOption(map, json, "Remove totem pop animation", true, "totem pop animation");
                addNoRenderOption(map, json, "Remove camera shake", true, "hand sway");
                addNoRenderOption(map, json, "Remove weather", false, "weather", "weather particles");
                addNoRenderOption(map, json, "Remove scoreboard", false, "scoreboard");
                addNoRenderOption(map, json, "Remove boss bar", false, "bossbar");
                addNoRenderOption(map, json, "Remove bobbing", false, "view bobbing");
                addNoRenderOption(map, json, "Remove vignette", false, "vignette");
                addNoRenderOption(map, json, "Remove entity shadows", false, "entity shadows");
                addNoRenderOption(map, json, "Remove attack indicator", false, "attack indicator");
                addNoRenderOption(map, json, "Camera through blocks", false, "camera through blocks");
                addNoRenderOption(map, json, "Hide holograms", false, "holograms");
                addNoRenderOption(map, json, "Hide item frames", false, "item frames");
                addNoRenderOption(map, json, "Hide xp bottles", false, "xp bottles");
                addNoRenderOption(map, json, "Hide xp orbs", false, "xp orbs");
                addNoRenderOption(map, json, "Hide particles", false, "all particles");
            }

            map.put("removals:elements", json.toString());
            copyLegacyToggle(map, "removals", "norender");
        }

        if (isTrue(map.get("nojumpdelay"))) {
            if (!isTrue(map.get("nodelay"))) {
                for (String s1 : List.of("xpbottle", "attack", "blockbreak", "crystal", "blockplace", "bottles", "rightclick")) {
                    map.put("nodelay:" + s1, "false");
                }
            }

            map.put("nodelay:jump", "true");
        }

        copyLegacyToggle(map, "nodelay", "nojumpdelay");
        if (isTrue(map.get("extendedfirework"))) {
            map.putIfAbsent("superfirework:preferlongrockets", "true");
            map.putIfAbsent("superfirework:strongerboost", Boolean.toString(isTrue(map.get("superfirework"))));
        }

        copyLegacyToggle(map, "superfirework", "extendedfirework");
    }

    private void applyConfig(JsonObject config, boolean var2, Set<ConfigManager.Part> set) {
        JsonObject json = FinderConfigMigration.apply(config.getAsJsonObject("modules"));

        for (Module module : Client.get().moduleManager().values()) {
            if (json.has(module.getName())) {
                JsonObject asJsonObject = json.getAsJsonObject(module.getName());
                if (set.contains(ConfigManager.Part.MODULES) && asJsonObject.has("enabled")) {
                    module.setEnabled(asJsonObject.get("enabled").getAsBoolean(), false);
                }

                if (set.contains(ConfigManager.Part.KEYBINDS) && asJsonObject.has("key")) {
                    module.setKey(Keyboard.legacyMouse(asJsonObject.get("key").getAsInt()));
                }

                if (set.contains(ConfigManager.Part.MODULES) && asJsonObject.has("settings")) {
                    this.applyModule(module, asJsonObject.getAsJsonObject("settings"));
                }
            }
        }

        if (set.contains(ConfigManager.Part.THEME) && config.has("theme_state") && config.get("theme_state").isJsonObject()) {
            ThemeColors.fromJson(config.getAsJsonObject("theme_state"));
        }

        if (set.contains(ConfigManager.Part.COSMETICS) && config.has("cosmetics") && config.get("cosmetics").isJsonObject()) {
            CosmeticsManager.fromJson(config.getAsJsonObject("cosmetics"));
        }

        if (set.contains(ConfigManager.Part.THEME) && config.has("gui")) {
            this.applyGui(config.getAsJsonObject("gui"));
        }

        if (set.contains(ConfigManager.Part.HUD) && config.has("hud") && config.get("hud").isJsonObject()) {
            try {
                ConfigStorage.apply(config.getAsJsonObject("hud"));
                HudModules.onConfigLoaded();
                if (config.has("gui") && !config.getAsJsonObject("gui").has("client_layout")) {
                    HudLayout.requestClientLayout();
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }

        if (var2 && HudModules.hud() != null) {
            HudModules.hud().setGlint(true);
        }
    }

    private static Map<String, String> toTextEntries(JsonObject json) {
        LinkedHashMap map = new LinkedHashMap();
        if (json.has("modules") && json.get("modules").isJsonObject()) {
            for (Entry entry : json.getAsJsonObject("modules").entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    String s = (String)entry.getKey();
                    JsonObject json2 = ((JsonElement)entry.getValue()).getAsJsonObject();
                    if (json2.has("enabled")) {
                        map.put(s, json2.get("enabled").getAsBoolean() ? "on" : "off");
                    }

                    if (json2.has("key")) {
                        map.put(s + " : Bind", keybindName(Keyboard.legacyMouse(json2.get("key").getAsInt())));
                    }

                    if (json2.has("settings") && json2.get("settings").isJsonObject()) {
                        for (Entry entry2 : json2.getAsJsonObject("settings").entrySet()) {
                            String s1 = (String)entry2.getKey();
                            map.put(s + " : " + s1, valueToString((JsonElement)entry2.getValue()));
                        }
                    }
                }
            }
        }

        flattenSection(json, "theme_state", "Theme", map);
        flattenSection(json, "gui", "Gui", map);
        if (json.has("hud") && json.get("hud").isJsonObject()) {
            map.put("Hud Layout", GSON.toJson(json.get("hud")));
        }

        if (json.has("cosmetics") && json.get("cosmetics").isJsonObject()) {
            map.put("Cosmetics", GSON.toJson(json.get("cosmetics")));
        }

        return map;
    }

    private void migrateLegacyFolders() {
        this.migrateLegacyFiles(ConfigPaths.ROOT, PATH_2);
        this.migrateLegacyFiles(ConfigPaths.MODULES, PATH_2.resolve("modules"));
    }

    private Path configPath(String text) {
        String s = text.endsWith(".txt") ? text.substring(0, text.length() - ".txt".length()) : text;
        return CONFIG_DIR.resolve(s + ".txt");
    }

    private JsonObject readConfig(Path sibling) throws IOException {
        LinkedHashMap map = new LinkedHashMap();

        for (Entry entry : this.map.entrySet()) {
            map.put(normalizeKey((String)entry.getKey()), (String)entry.getValue());
        }

        HashMap map2 = new HashMap<>(this.map2);
        LinkedHashMap map3 = new LinkedHashMap();
        parseText(Files.readString(sibling, StandardCharsets.UTF_8), map3, map2);
        migrateLegacyKeys(map3);
        map.putAll(map3);
        return textToJson(map, map2);
    }

    public static byte[] decrypt(byte[] allBytes) throws GeneralSecurityException {
        if (allBytes.length < 28) {
            throw new GeneralSecurityException("data too short to be an encrypted config");
        } else {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, LEGACY_KEY, new GCMParameterSpec(128, Arrays.copyOf(allBytes, 12)));
            return cipher.doFinal(allBytes, 12, allBytes.length - 12);
        }
    }

    public static byte[] encrypt(byte[] var0) throws GeneralSecurityException {
        byte[] abyte = new byte[12];
        SECURE_RANDOM.nextBytes(abyte);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(1, LEGACY_KEY, new GCMParameterSpec(128, abyte));
        byte[] abyte1 = cipher.doFinal(var0);
        byte[] abyte2 = new byte[abyte.length + abyte1.length];
        System.arraycopy(abyte, 0, abyte2, 0, abyte.length);
        System.arraycopy(abyte1, 0, abyte2, abyte.length, abyte1.length);
        return abyte2;
    }

    public void autoSave() {
        if (this.flag && !Panic.isPanicActive()) {
            writeAtomically(SIBLING, this.toText(this.createJson(), "Zelesta autosave"));
        }
    }

    public boolean saveChecked(String text) {
        boolean flagx = writeAtomically(this.configPath(text), this.toText(this.createJson(), "Zelesta config: " + text));
        if (flagx) {
            VoiceAssistant.configChanged(true);
        }

        return flagx;
    }

    public List<String> listConfigs() {
        TreeSet treeSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(CONFIG_DIR, "*.txt")) {
            for (Path path : directoryStream) {
                String fileName = path.getFileName().toString();
                treeSet.add(fileName.substring(0, fileName.length() - ".txt".length()));
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }

        return new ArrayList<>(treeSet);
    }

    @Environment(EnvType.CLIENT)
    public static enum Part {
        MODULES,
        KEYBINDS,
        HUD,
        THEME,
        COSMETICS;
    }

    @Environment(EnvType.CLIENT)
    public static record Summary(int enabled, int total) {
    }
}
