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
    private static final Path PATH = ConfigPaths.ROOT.resolve("autosave.txt");
    private static final Path PATH_2 = ConfigPaths.ROOT.resolve("old-json");
    private static final Gson GSON = new Gson();
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 128;
    private static final int INT_VALUE_3 = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final SecretKeySpec SECRET_KEY_SPEC = priv_nny();
    private Map<String, String> map = new LinkedHashMap<>();
    private JsonObject jsonObject = new JsonObject();
    private final Map<String, String> map2 = new HashMap<>();
    private boolean flag;
    private int intValue = 0;

    public boolean load(String var1) {
        return this.load(var1, EnumSet.allOf(ConfigManager.Part.class));
    }

    public boolean load(String var1, Set<ConfigManager.Part> var2) {
        Path path = this.priv_inx(var1);
        boolean flagx = Files.exists(path) && this.priv_vnx(path, "Default".equalsIgnoreCase(var1), var2);
        if (flagx) {
            VoiceAssistant.configChanged(false);
        }

        return flagx;
    }

    public void init() {
        JsonObject jsonobject = this.priv_iny();
        this.jsonObject = jsonobject.getAsJsonObject("modules");
        this.map = priv_hny(jsonobject);
        this.map.remove("Hud Layout");
        this.map.remove("Cosmetics");
        this.map2.clear();

        for (String s : this.map.keySet()) {
            this.map2.put(priv_tny(s), s);
        }

        this.priv_fnx();
        this.priv_pnx();
        if (!this.priv_unx()) {
        }

        this.flag = true;
    }

    public void setup() {
        try {
            Files.createDirectories(CONFIG_DIR);
            Files.createDirectories(ConfigPaths.NEURO);
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void save(String var1) {
        this.saveChecked(var1);
    }

    public boolean isProtected(String var1) {
        return "Default".equalsIgnoreCase(var1);
    }

    public void tick() {
        if (!this.flag) {
            this.priv_unx();
            this.flag = true;
        } else if (++this.intValue >= 600) {
            this.intValue = 0;
            this.autoSave();
        }
    }

    public Path getConfigDir() {
        return CONFIG_DIR;
    }

    public void resetModuleSettings(Module var1) {
        if (this.hasModuleDefaults(var1)) {
            this.priv_fny(var1, this.jsonObject.getAsJsonObject(var1.getName()).getAsJsonObject("settings"));
        }
    }

    public Path configFile(String var1) {
        return this.priv_inx(var1);
    }

    public boolean hasModuleDefaults(Module var1) {
        JsonObject jsonobject = this.jsonObject.getAsJsonObject(var1.getName());
        return jsonobject != null && !jsonobject.getAsJsonObject("settings").isEmpty();
    }

    private static boolean priv_ynx(String var0, String var1) {
        return var0.equals(var1) || var0.startsWith(var1 + ":");
    }

    private static String priv_mny(byte[] var0) throws GeneralSecurityException {
        String s = new String(var0, StandardCharsets.UTF_8).stripLeading();
        if (s.startsWith("\ufeff")) {
            s = s.substring(1);
        }

        return s.startsWith("{") ? s : new String(decrypt(var0), StandardCharsets.UTF_8);
    }

    private static String priv_cny(String var0) {
        return var0.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }

    private void priv_wnx(Path var1, Path var2) {
        if (Files.isDirectory(var1)) {
            ArrayList<Path> arraylist = new ArrayList<>();

            try (DirectoryStream<Path> directorystream = Files.newDirectoryStream(var1, "*.json")) {
                for (Path path : directorystream) {
                    arraylist.add(path);
                }
            } catch (IOException var19) {
                var19.printStackTrace();
                return;
            }

            Iterator var20 = arraylist.iterator();

            while (true) {
                Path path2;
                JsonObject jsonobject;
                while (true) {
                    if (!var20.hasNext()) {
                        return;
                    }

                    path2 = (Path)var20.next();

                    try {
                        JsonElement jsonelement = JsonParser.parseString(priv_mny(Files.readAllBytes(path2)));
                        if (jsonelement.isJsonObject() && jsonelement.getAsJsonObject().has("modules")) {
                            jsonobject = jsonelement.getAsJsonObject();
                            break;
                        }
                    } catch (RuntimeException | IOException | GeneralSecurityException var17) {
                    }
                }

                String s3 = path2.getFileName().toString();
                String s = s3.substring(0, s3.length() - 5);
                Path path1 = s.equalsIgnoreCase("auto") ? PATH : this.priv_inx(s);

                try {
                    if (!Files.exists(path1) && !this.isProtected(s)) {
                        priv_ony(path1, this.priv_lnx(jsonobject, "Zelesta config: " + s + " (converted)"));
                    }

                    Files.createDirectories(var2);
                    Files.move(path2, var2.resolve(s3), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException | RuntimeException var16) {
                    PrintStream printstream = System.err;
                    String s4 = String.valueOf(path2);
                    String s2 = String.valueOf(var16);
                    printstream.println("[zelesta] Could not migrate " + s4 + ": " + s2);
                }
            }
        }
    }

    private static int priv_rny(String var0) {
        if (!var0.equalsIgnoreCase("none") && !var0.isEmpty()) {
            String s = var0;

            try {
                return Keyboard.legacyMouse(Integer.parseInt(s));
            } catch (NumberFormatException var3) {
                return Keyboard.keyCode(var0);
            }
        } else {
            return -1;
        }
    }

    private static String priv_jny(String var0) {
        if (var0.indexOf(92) < 0) {
            return var0;
        } else {
            StringBuilder stringbuilder = new StringBuilder(var0.length());

            for (int i = 0; i < var0.length(); i++) {
                char c0 = var0.charAt(i);
                if (c0 == '\\' && i + 1 < var0.length()) {
                    char c1 = var0.charAt(++i);
                    stringbuilder.append(c1 == 'n' ? '\n' : (c1 == 'r' ? '\r' : c1));
                } else {
                    stringbuilder.append(c0);
                }
            }

            return stringbuilder.toString();
        }
    }

    private static String priv_qny(int var0) {
        if (var0 == -1) {
            return "none";
        } else {
            String s = Keyboard.keyName(var0);
            return s != null && !s.isBlank() && Keyboard.keyCode(s) == var0 ? s : Integer.toString(var0);
        }
    }

    private static void priv_kny(JsonObject var0, String var1, String var2, Map<String, String> var3) {
        if (var0.has(var1) && var0.get(var1).isJsonObject()) {
            for (Entry entry : var0.getAsJsonObject(var1).entrySet()) {
                if (!var2.equals("Gui") || !((String)entry.getKey()).equals("accent")) {
                    String s = (String)entry.getKey();
                    var3.put(var2 + " : " + s, priv_dny((JsonElement)entry.getValue()));
                }
            }
        }
    }

    private static boolean priv_aanx(String var0) {
        return "on".equalsIgnoreCase(var0) || "true".equalsIgnoreCase(var0);
    }

    private static boolean priv_mnx(String var0, String var1) {
        if (var0.equals(var1)) {
            return true;
        } else {
            try {
                return Double.parseDouble(var0) == Double.parseDouble(var1);
            } catch (NumberFormatException var3) {
                return false;
            }
        }
    }

    private static void priv_any(Map<String, String> var0, String var1, String var2) {
        if (priv_aanx(var0.get(var2))) {
            var0.put(var1, "on");
        }

        String s = var0.get(var2 + ":bind");
        if (s != null && priv_rny(var0.getOrDefault(var1 + ":bind", "none")) == -1) {
            var0.put(var1 + ":bind", s);
        }

        var0.keySet().removeIf(var1x -> priv_ynx(var1x, var2));
    }

    private static JsonElement priv_zny(String var0) {
        String s = var0.strip();
        if (s.startsWith("{") || s.startsWith("[")) {
            String s1 = s;

            try {
                return JsonParser.parseString(s1);
            } catch (JsonParseException var4) {
            }
        }

        return new JsonPrimitive(var0);
    }

    private static String priv_dny(JsonElement var0) {
        if (var0 != null && !var0.isJsonNull()) {
            return var0.isJsonPrimitive() ? var0.getAsString() : GSON.toJson(var0);
        } else {
            return "";
        }
    }

    private static void priv_bbnx(Map<String, String> var0, JsonObject var1, String var2, boolean var3, String... var4) {
        String s = var0.get(priv_tny("No Render : " + var2));
        boolean flagx = s == null ? var3 : priv_aanx(s);

        for (String s1 : var4) {
            if (flagx || !var1.has(s1)) {
                var1.addProperty(s1, flagx);
            }
        }
    }

    private static void priv_xny(Map<String, String> var0, JsonObject var1, String var2, String[] var3) {
        JsonObject jsonobject = new JsonObject();
        String s = var0.get(priv_tny(var2));
        if (s != null) {
            jsonobject.addProperty("enabled", s.equalsIgnoreCase("on") || s.equalsIgnoreCase("true"));
        }

        String s1 = var0.get(priv_tny(var2 + " : Bind"));
        if (s1 != null) {
            jsonobject.addProperty("key", priv_rny(s1));
        }

        JsonObject jsonobject1 = new JsonObject();

        for (String s2 : var3) {
            String s3 = var0.get(priv_tny(var2 + " : " + s2));
            if (s3 != null) {
                jsonobject1.add(s2, priv_zny(s3));
            }
        }

        if (!jsonobject.isEmpty() || !jsonobject1.isEmpty()) {
            jsonobject.add("settings", jsonobject1);
            var1.add(var2, jsonobject);
        }
    }

    private static JsonObject priv_pny(String var0, JsonObject var1) {
        JsonObject jsonobject = var1.deepCopy();
        if (!jsonobject.has("Timing") && jsonobject.get("Instant") instanceof JsonPrimitive jsonprimitive) {
            jsonobject.addProperty("Timing", jsonprimitive.getAsBoolean() ? "Instant" : "Vanilla");
        }

        if (var0.equals("AutoWeb") && !jsonobject.has("Face") && (jsonobject.has("Placement options") || jsonobject.has("Place upper web"))) {
            jsonobject.addProperty("Face", "Custom");
        }

        if (!jsonobject.has("Render") && jsonobject.get("Placement animation") instanceof JsonPrimitive jsonprimitive1) {
            jsonobject.addProperty("Render", jsonprimitive1.getAsBoolean() ? "Both" : "None");
        }

        if (!jsonobject.has("Wall range") && jsonobject.get("Through walls") instanceof JsonPrimitive jsonprimitive2 && !jsonprimitive2.getAsBoolean()) {
            jsonobject.addProperty("Wall range", 0);
        }

        priv_wny(jsonobject, "Blocks per action", "Blocks per tick");
        priv_wny(jsonobject, "Delay per action", "Place delay");
        priv_wny(jsonobject, "Fill color", "Placement color");
        priv_wny(jsonobject, "Outline color", "Placement color");
        return jsonobject;
    }

    private void priv_vny(JsonObject var1) {
        String s = var1.has("theme") ? var1.get("theme").getAsString() : null;
        if (s != null) {
            Theme theme = null;

            for (Theme theme1 : Theme.values()) {
                if (theme1.name().equalsIgnoreCase(s)) {
                    theme = theme1;
                    break;
                }
            }

            if (theme != null) {
                ClickGuiScreen.selectedTheme = theme;
                ClickGuiScreen.preSelectedTheme = theme;
                if (ClickGuiScreen.animation14 != null) {
                    ClickGuiScreen.animation14.reset();
                }

                if (Client.get() != null && Client.get().guiManager() != null) {
                    Client.get().guiManager().setGuiTheme(theme);
                }
            }
        }

        ClickGuiWindow clickguiwindow = ClickGuiWindow.get();
        if (clickguiwindow != null) {
            ThemeInfectAnimation.start(
                clickguiwindow.x() + clickguiwindow.windowWidth() / 2.0F, clickguiwindow.y() + clickguiwindow.windowHeight() / 2.0F, ColorUtil.client()
            );
        }
    }

    private void priv_lny(JsonObject var1, Setting<?> var2) {
        JsonElement jsonelement = var1.get(var2.getName());
        if (jsonelement != null) {
            if (var2 instanceof PositionSetting positionsetting && jsonelement.isJsonObject()) {
                JsonObject jsonobject2 = jsonelement.getAsJsonObject();
                positionsetting.position.set(jsonobject2.get("x").getAsFloat(), jsonobject2.get("y").getAsFloat());
                positionsetting.targetPosition.set(positionsetting.position);
                return;
            }

            if (var2 instanceof MultiModeSetting multimodesetting && jsonelement.isJsonObject()) {
                JsonObject jsonobject1 = jsonelement.getAsJsonObject();

                for (BooleanSetting booleansetting1 : multimodesetting.getValues()) {
                    String s2 = booleansetting1.getName().toLowerCase();
                    if (jsonobject1.has(s2)) {
                        booleansetting1.set(jsonobject1.get(s2).getAsBoolean());
                    }
                }

                return;
            }

            if (var2 instanceof RangeSetting rangesetting && jsonelement.isJsonObject()) {
                JsonObject jsonobject = jsonelement.getAsJsonObject();
                if (jsonobject.has("min") && jsonobject.has("max")) {
                    rangesetting.set(jsonobject.get("min").getAsFloat(), jsonobject.get("max").getAsFloat());
                }

                return;
            }

            if (var2 instanceof RegistryListSetting registrylistsetting && jsonelement.isJsonArray()) {
                registrylistsetting.getIds().clear();

                for (JsonElement jsonelement1 : jsonelement.getAsJsonArray()) {
                    String s1 = jsonelement1.getAsString();
                    if (!registrylistsetting.getIds().contains(s1)) {
                        registrylistsetting.getIds().add(s1);
                    }
                }

                return;
            }

            if (var2 instanceof GridSetting gridsetting && jsonelement.isJsonArray()) {
                ArrayList arraylist = new ArrayList();

                for (JsonElement jsonelement2 : jsonelement.getAsJsonArray()) {
                    arraylist.add(jsonelement2.getAsString());
                }

                gridsetting.fromRows(arraylist);
                return;
            }

            if (var2 instanceof EnumSetting enumsetting) {
                String s = jsonelement.getAsString();

                for (Object object : enumsetting.values) {
                    if (object.toString().equalsIgnoreCase(s) || object instanceof Enum oenum && oenum.name().equalsIgnoreCase(s)) {
                        enumsetting.setAsObject(object);
                        break;
                    }
                }
            } else if (var2 instanceof GroupSetting groupsetting) {
                if (jsonelement.isJsonPrimitive()) {
                    groupsetting.opened = jsonelement.getAsBoolean();
                }
            } else if (var2 instanceof BooleanSetting booleansetting) {
                booleansetting.set(jsonelement.getAsBoolean());
            } else if (var2 instanceof TextSetting textsetting) {
                textsetting.set(jsonelement.getAsBoolean());
            } else if (var2 instanceof NumberSetting numbersetting) {
                numbersetting.setBounded(jsonelement.getAsFloat());
            } else if (var2 instanceof ModeSetting modesetting) {
                modesetting.load(jsonelement.getAsString());
            } else if (var2 instanceof ListSetting listsetting) {
                listsetting.set(jsonelement.getAsString());
            } else if (var2 instanceof BindSetting bindsetting) {
                bindsetting.set(priv_rny(jsonelement.getAsString()));
            } else if (var2 instanceof ColorSetting colorsetting) {
                colorsetting.set(ColorUtil.parseColor(jsonelement));
            } else if (var2 instanceof StringSetting stringsetting) {
                stringsetting.set(jsonelement.getAsString());
            }
        }
    }

    private static JsonObject priv_eny(Map<String, String> var0, Map<String, String> var1, String var2) {
        JsonObject jsonobject = new JsonObject();
        String s2 = priv_tny(var2);
        String s = s2 + ":";

        for (Entry entry : var0.entrySet()) {
            if (((String)entry.getKey()).startsWith(s)) {
                String s1 = var1.getOrDefault(entry.getKey(), (String)entry.getKey());
                int i = s1.indexOf(58);
                jsonobject.add(s1.substring(i + 1).strip(), priv_zny((String)entry.getValue()));
            }
        }

        return jsonobject;
    }

    private void priv_gny(JsonObject var1, Setting<?> var2) {
        if (var2 instanceof PositionSetting positionsetting) {
            JsonObject jsonobject2 = new JsonObject();
            jsonobject2.addProperty("x", positionsetting.position.x);
            jsonobject2.addProperty("y", positionsetting.position.y);
            var1.add(var2.getName(), jsonobject2);
        } else if (var2 instanceof MultiModeSetting multimodesetting) {
            JsonObject jsonobject1 = new JsonObject();

            for (BooleanSetting booleansetting1 : multimodesetting.getValues()) {
                jsonobject1.addProperty(booleansetting1.getName().toLowerCase(), booleansetting1.getValue());
            }

            var1.add(var2.getName(), jsonobject1);
        } else if (var2 instanceof RegistryListSetting registrylistsetting) {
            JsonArray jsonarray1 = new JsonArray();

            for (String s2 : registrylistsetting.getIds()) {
                jsonarray1.add(s2);
            }

            var1.add(var2.getName(), jsonarray1);
        } else if (var2 instanceof GridSetting gridsetting) {
            JsonArray var21 = new JsonArray();

            for (String s : gridsetting.toRows()) {
                var21.add(s);
            }

            var1.add(var2.getName(), var21);
        } else if (var2 instanceof RangeSetting rangesetting) {
            JsonObject jsonobject = new JsonObject();
            jsonobject.addProperty("min", rangesetting.getSelectedMin());
            jsonobject.addProperty("max", rangesetting.getSelectedMax());
            var1.add(var2.getName(), jsonobject);
        } else if (var2 instanceof EnumSetting enumsetting) {
            Object object1 = enumsetting.getValue();
            var1.addProperty(var2.getName(), object1 != null ? object1.toString() : "");
        } else if (var2 instanceof GroupSetting groupsetting) {
            var1.addProperty(var2.getName(), groupsetting.opened);
        } else {
            if (var2 instanceof ModeSetting modesetting && !modesetting.extra.isEmpty()) {
                var1.addProperty(var2.getName(), String.join("|", modesetting.pickedValuesAll()));
                return;
            }

            if (var2 instanceof ColorSetting colorsetting) {
                var1.addProperty(var2.getName(), ColorUtil.hex(colorsetting.getValue()));
            } else if (var2 instanceof BindSetting bindsetting) {
                var1.addProperty(var2.getName(), priv_qny(bindsetting.getValue()));
            } else if (var2 instanceof BooleanSetting booleansetting) {
                var1.addProperty(var2.getName(), booleansetting.rawValue());
            } else {
                Object object = var2.getValue();
                if (object instanceof Boolean obool) {
                    var1.addProperty(var2.getName(), obool);
                } else if (object instanceof Number number) {
                    var1.addProperty(var2.getName(), number);
                } else if (object instanceof String s1) {
                    var1.addProperty(var2.getName(), s1);
                } else if (object instanceof Enum oenum) {
                    var1.addProperty(var2.getName(), oenum.name());
                } else if (object != null) {
                    var1.addProperty(var2.getName(), object.toString());
                }
            }
        }
    }

    private static void priv_wny(JsonObject var0, String var1, String var2) {
        if (!var0.has(var1) && var0.has(var2)) {
            var0.add(var1, var0.get(var2));
        }
    }

    private static SecretKeySpec priv_nny() {
        String s = "SHA-256";

        try {
            byte[] abyte = MessageDigest.getInstance(s).digest("JajkoBonzoWARE".getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(abyte, "AES");
        } catch (NoSuchAlgorithmException var2) {
            throw new IllegalStateException("SHA-256 unavailable", var2);
        }
    }

    private static boolean priv_ony(Path var0, String var1) {
        Path path1 = var0;

        Path path;
        try {
            Files.createDirectories(path1.getParent());
            String s = String.valueOf(var0.getFileName());
            path = var0.resolveSibling(s + ".tmp");
            Files.writeString(path, var1, StandardCharsets.UTF_8);
        } catch (IOException var8) {
            var8.printStackTrace();
            return false;
        }

        path1 = path;
        Path path2 = var0;
        byte b0 = 2;

        try {
            CopyOption[] acopyoption = new CopyOption[b0];
            acopyoption[0] = StandardCopyOption.REPLACE_EXISTING;
            acopyoption[1] = StandardCopyOption.ATOMIC_MOVE;
            Files.move(path1, path2, acopyoption);
            return true;
        } catch (IOException var7) {
            var7.printStackTrace();
            return false;
        }
    }

    private void priv_fnx() {
        StringBuilder stringbuilder = new StringBuilder("# Zelesta default config. Rewritten on every start, save your own config under another name.\n");
        stringbuilder.append("DiscordRPC = on\n");
        stringbuilder.append("VoiceAssistant = on\n");
        stringbuilder.append("Sprint = on\n");
        stringbuilder.append("FullBright = on\n");
        stringbuilder.append("AttackAura = off\n");
        stringbuilder.append("AttackAura").append(" : ").append("Bind").append(" = none\n");
        stringbuilder.append("AttackAura").append(" : ").append("Click mode = 1.9\n");
        stringbuilder.append("AttackAura").append(" : ").append("Range = 3.0\n");
        stringbuilder.append("AttackAura").append(" : ").append("Pre-aim range = 3.0\n");
        stringbuilder.append("AttackAura").append(" : ").append("Rotation = ").append(RotationMode.GRIM.getName()).append('\n');
        stringbuilder.append("AttackAura").append(" : ").append("Movement correction = Focused\n");
        stringbuilder.append("AttackAura").append(" : ").append("Criticals = Smart\n");
        stringbuilder.append("AttackAura").append(" : ").append("Through walls = true\n");
        stringbuilder.append("Criticals = off\n");
        stringbuilder.append("Velocity = off\n");
        stringbuilder.append("NoSlow = off\n");
        stringbuilder.append("AutoGApple = off\n");
        stringbuilder.append("Speed = off\n");
        stringbuilder.append("BackTrack").append(" : ").append("Min range = 0.0\n");
        stringbuilder.append("BackTrack").append(" : ").append("Max range = 6.0\n");
        stringbuilder.append("BackTrack").append(" : ").append("Delay = 30000.0\n");
        stringbuilder.append("BackTrack").append(" : ").append("Box color = ").append(ColorUtil.hex(-4806145)).append('\n');
        stringbuilder.append("FakeLag").append(" : ").append("Min delay = 200.0\n");
        stringbuilder.append("FakeLag").append(" : ").append("Max delay = 400.0\n");
        stringbuilder.append("FakeLag").append(" : ").append("Color = ").append(ColorUtil.hex(-4806145)).append('\n');
        stringbuilder.append("Gui").append(" : ").append("Layout = Classic\n");
        stringbuilder.append("HUD").append(" : ").append("Style = Classic\n");
        stringbuilder.append("HUD").append(" : ").append("HUD Glint = true\n");
        stringbuilder.append("Theme").append(" : ").append("Mode = ").append(ThemeColors.Mode.ONE_COLOR.display).append('\n');
        stringbuilder.append("Theme").append(" : ").append("Color 1 = ").append(ColorUtil.hex(-4806145)).append('\n');
        stringbuilder.append("Theme").append(" : ").append("Color 2 = ").append(ColorUtil.hex(-5197648)).append('\n');
        priv_ony(this.priv_inx("Default"), stringbuilder.toString());
    }

    private static boolean priv_gnx() {
        return true;
    }

    private String priv_lnx(JsonObject var1, String var2) {
        Map<?, ?> mapx = priv_hny(var1);
        StringBuilder stringbuilder = new StringBuilder("# ").append(var2).append('\n');
        stringbuilder.append("# Only values that differ from stock are listed. Format: Module = on/off, Module : Setting = value\n");

        for (Entry entry : mapx.entrySet()) {
            String s = this.map2.getOrDefault(priv_tny((String)entry.getKey()), (String)entry.getKey());
            String s1 = (String)entry.getValue();
            boolean flagx = s.equals("Hud Layout") || s.equals("Cosmetics");
            String s2 = this.map.get(s);
            if (flagx
                || s2 != null
                || s.startsWith("Theme : ")
                || s.startsWith("Gui : ")
                || priv_ynx(priv_tny(s), "norender")
                || priv_ynx(priv_tny(s), "nojumpdelay")) {
                if (s2 != null && s2.startsWith("#") && s1.matches("-?\\d+")) {
                    s1 = ColorUtil.hex(Integer.parseInt(s1));
                }

                if (flagx || s2 == null || !priv_mnx(s2, s1)) {
                    stringbuilder.append(s).append(" = ").append(priv_cny(s1)).append('\n');
                }
            }
        }

        return stringbuilder.toString();
    }

    private static JsonObject priv_sny(Map<String, String> var0, Map<String, String> var1) {
        JsonObject jsonobject = new JsonObject();
        JsonObject jsonobject1 = new JsonObject();

        for (Module module : Client.get().moduleManager().values()) {
            String s = module.getName();
            JsonObject jsonobject2 = new JsonObject();
            String s1 = var0.get(priv_tny(s));
            if (s1 != null) {
                jsonobject2.addProperty("enabled", s1.equalsIgnoreCase("on") || s1.equalsIgnoreCase("true"));
            }

            String s2 = var0.get(priv_tny(s + " : Bind"));
            if (s2 != null) {
                jsonobject2.addProperty("key", priv_rny(s2));
            }

            JsonObject jsonobject3 = new JsonObject();

            for (Setting setting : module.getSettings()) {
                String s6 = setting.getName();
                String s3 = var0.get(priv_tny(s + " : " + s6));
                if (s3 != null) {
                    jsonobject3.add(setting.getName(), priv_zny(s3));
                }
            }

            if (s.equals("StashFinder")) {
                String s9 = var0.get(priv_tny(s + " : Min per chunk"));
                if (s9 != null) {
                    jsonobject3.add("Min per chunk", priv_zny(s9));
                }
            }

            if (s.equals("ClickGui")) {
                for (String s4 : new String[]{"Background blur", "Blur strength", "Darken blur"}) {
                    String s5 = var0.get(priv_tny(s + " : " + s4));
                    if (s5 != null) {
                        jsonobject3.add(s4, priv_zny(s5));
                    }
                }
            }

            jsonobject2.add("settings", jsonobject3);
            jsonobject1.add(s, jsonobject2);
        }

        priv_xny(var0, jsonobject1, "SusChunks", FinderConfigMigration.SUS);
        priv_xny(var0, jsonobject1, "BaseFinder", FinderConfigMigration.BASE);
        priv_xny(var0, jsonobject1, "DonutSMP", FinderConfigMigration.DONUT);
        jsonobject.add("modules", jsonobject1);
        jsonobject.add("theme_state", priv_eny(var0, var1, "Theme"));
        jsonobject.add("gui", priv_eny(var0, var1, "Gui"));
        String s7 = var0.get(priv_tny("Hud Layout"));
        if (s7 != null && priv_zny(s7).isJsonObject()) {
            jsonobject.add("hud", priv_zny(s7));
        }

        String s8 = var0.get(priv_tny("Cosmetics"));
        if (s8 != null && priv_zny(s8).isJsonObject()) {
            jsonobject.add("cosmetics", priv_zny(s8));
        }

        return jsonobject;
    }

    public ConfigManager.Summary summary(String var1) {
        try {
            JsonObject jsonobject = this.priv_onx(this.priv_inx(var1)).getAsJsonObject("modules");
            int i = 0;

            for (Entry entry : jsonobject.entrySet()) {
                JsonObject jsonobject1 = ((JsonElement)entry.getValue()).getAsJsonObject();
                if (jsonobject1.has("enabled") && jsonobject1.get("enabled").getAsBoolean()) {
                    i++;
                }
            }

            return new ConfigManager.Summary(i, jsonobject.size());
        } catch (IOException | RuntimeException var7) {
            PrintStream printstream = System.err;
            String s = String.valueOf(var7);
            printstream.println("[zelesta] Could not read config " + var1 + ": " + s);
            return null;
        }
    }

    private boolean priv_unx() {
        return Files.exists(PATH) && this.priv_vnx(PATH, false, EnumSet.allOf(ConfigManager.Part.class)) ? true : this.load("Default");
    }

    private boolean priv_vnx(Path var1, boolean var2, Set<ConfigManager.Part> var3) {
        if (!priv_gnx()) {
            return false;
        } else {
            ConfigManager configmanager = this;
            ConfigManager configmanager1 = this;
            Path path = var1;

            try {
                configmanager.priv_uny(configmanager1.priv_onx(path), var2, var3);
                return true;
            } catch (IOException | RuntimeException var12) {
                PrintStream printstream = System.err;
                String s2 = String.valueOf(var1);
                String s1 = String.valueOf(var12);
                printstream.println("[zelesta] Could not load config " + s2 + ": " + s1);
                return false;
            }
        }
    }

    private static String priv_tny(String var0) {
        int i = var0.indexOf(58);
        if (i < 0) {
            return var0.replace(" ", "").toLowerCase(Locale.ROOT);
        } else {
            String s2 = priv_tny(var0.substring(0, i));
            String s1 = priv_tny(var0.substring(i + 1));
            return s2 + ":" + s1;
        }
    }

    private void priv_fny(Module var1, JsonObject var2) {
        String s = var1.getName();

        JsonObject jsonobject = switch (s) {
            case "AutoTrap", "AutoWeb" -> priv_pny(var1.getName(), var2);
            default -> var2;
        };

        for (Setting setting : var1.getSettings()) {
            try {
                this.priv_lny(jsonobject, setting);
            } catch (NumberFormatException | IllegalStateException | UnsupportedOperationException var14) {
                PrintStream printstream = System.err;
                String s4 = var1.getName();
                String s5 = setting.getName();
                String s3 = var14.getMessage();
                printstream.println("[zelesta] Skipped saved value of " + s4 + "." + s5 + ": " + s3);
            }
        }
    }

    private static void priv_bny(String var0, Map<String, String> var1, Map<String, String> var2) {
        for (String s : var0.split("\\R")) {
            String s1 = s.strip();
            if (s1.startsWith("\ufeff")) {
                s1 = s1.substring(1);
            }

            if (!s1.isEmpty() && !s1.startsWith("#") && !s1.startsWith("//")) {
                int i = s1.indexOf(61);
                int j = i + 1;
                if (i <= 0) {
                    int k = s1.lastIndexOf(32);
                    if (s1.indexOf(58) <= 0 || k <= s1.indexOf(58) + 1) {
                        continue;
                    }

                    i = k;
                    j = k + 1;
                }

                String s5 = s1.substring(0, i).strip();
                int l = s5.indexOf(58);
                if (l > 0) {
                    String s6 = s5.substring(0, l).strip();
                    String s4 = s5.substring(l + 1).strip();
                    s5 = s6 + " : " + s4;
                }

                String s2 = priv_tny(s5);
                var1.put(s2, priv_jny(s1.substring(j).strip()));
                var2.putIfAbsent(s2, s5);
            }
        }
    }

    private JsonObject priv_iny() {
        JsonObject jsonobject = new JsonObject();
        JsonObject jsonobject1 = new JsonObject();

        for (Module module : Client.get().moduleManager().values()) {
            JsonObject jsonobject2 = new JsonObject();
            jsonobject2.addProperty("enabled", module.isToggled());
            jsonobject2.addProperty("key", module.getKey());
            JsonObject jsonobject3 = new JsonObject();

            for (Setting setting : module.getSettings()) {
                this.priv_gny(jsonobject3, setting);
            }

            jsonobject2.add("settings", jsonobject3);
            jsonobject1.add(module.getName(), jsonobject2);
        }

        jsonobject.add("modules", jsonobject1);
        jsonobject.add("theme_state", ThemeColors.toJson());
        jsonobject.add("cosmetics", CosmeticsManager.toJson());
        JsonObject jsonobject4 = new JsonObject();
        Theme theme = ClickGuiScreen.selectedTheme;
        if (theme == null && Client.get() != null && Client.get().guiManager() != null) {
            theme = Client.get().guiManager().getCurrentTheme();
        }

        if (theme != null) {
            jsonobject4.addProperty("theme", theme.name());
        }

        ClickGui clickgui = Client.get().moduleManager().get(ClickGui.class);
        if (clickgui != null) {
            jsonobject4.addProperty("client_layout", 1);
        }

        jsonobject.add("gui", jsonobject4);

        try {
            jsonobject.add("hud", ConfigStorage.asString());
        } catch (RuntimeException var9) {
            var9.printStackTrace();
        }

        return jsonobject;
    }

    private static void priv_nnx(Map<String, String> var0) {
        if (var0.keySet().stream().anyMatch(var0x -> priv_ynx(var0x, "norender"))) {
            boolean flagx = priv_aanx(var0.get("norender"));
            boolean flag1 = priv_aanx(var0.get("removals"));
            JsonElement jsonelement = priv_zny(var0.getOrDefault("removals:elements", "{}"));
            JsonObject jsonobject = jsonelement.isJsonObject() ? jsonelement.getAsJsonObject() : new JsonObject();
            boolean flag2 = flag1 || !flagx;
            if (!flag2) {
                jsonobject.entrySet().forEach(var0x -> var0x.setValue(new JsonPrimitive(false)));
            }

            for (String s : List.of("hurt cam", "nausea", "portal overlay", "glow", "entity fire", "view bobbing", "dynamic fov")) {
                if (!jsonobject.has(s)) {
                    jsonobject.addProperty(s, flag2);
                }
            }

            if (flagx || !flag1) {
                priv_bbnx(var0, jsonobject, "Remove negative effects", true, "blindness and darkness", "in-wall overlay", "nausea");
                priv_bbnx(var0, jsonobject, "Remove fire overlay", true, "fire overlay");
                priv_bbnx(var0, jsonobject, "Remove lava fog", true, "lava fog");
                priv_bbnx(var0, jsonobject, "Remove totem pop animation", true, "totem pop animation");
                priv_bbnx(var0, jsonobject, "Remove camera shake", true, "hand sway");
                priv_bbnx(var0, jsonobject, "Remove weather", false, "weather", "weather particles");
                priv_bbnx(var0, jsonobject, "Remove scoreboard", false, "scoreboard");
                priv_bbnx(var0, jsonobject, "Remove boss bar", false, "bossbar");
                priv_bbnx(var0, jsonobject, "Remove bobbing", false, "view bobbing");
                priv_bbnx(var0, jsonobject, "Remove vignette", false, "vignette");
                priv_bbnx(var0, jsonobject, "Remove entity shadows", false, "entity shadows");
                priv_bbnx(var0, jsonobject, "Remove attack indicator", false, "attack indicator");
                priv_bbnx(var0, jsonobject, "Camera through blocks", false, "camera through blocks");
                priv_bbnx(var0, jsonobject, "Hide holograms", false, "holograms");
                priv_bbnx(var0, jsonobject, "Hide item frames", false, "item frames");
                priv_bbnx(var0, jsonobject, "Hide xp bottles", false, "xp bottles");
                priv_bbnx(var0, jsonobject, "Hide xp orbs", false, "xp orbs");
                priv_bbnx(var0, jsonobject, "Hide particles", false, "all particles");
            }

            var0.put("removals:elements", jsonobject.toString());
            priv_any(var0, "removals", "norender");
        }

        if (priv_aanx(var0.get("nojumpdelay"))) {
            if (!priv_aanx(var0.get("nodelay"))) {
                for (String s1 : List.of("xpbottle", "attack", "blockbreak", "crystal", "blockplace", "bottles", "rightclick")) {
                    var0.put("nodelay:" + s1, "false");
                }
            }

            var0.put("nodelay:jump", "true");
        }

        priv_any(var0, "nodelay", "nojumpdelay");
        if (priv_aanx(var0.get("extendedfirework"))) {
            var0.putIfAbsent("superfirework:preferlongrockets", "true");
            var0.putIfAbsent("superfirework:strongerboost", Boolean.toString(priv_aanx(var0.get("superfirework"))));
        }

        priv_any(var0, "superfirework", "extendedfirework");
    }

    private void priv_uny(JsonObject var1, boolean var2, Set<ConfigManager.Part> var3) {
        JsonObject jsonobject = FinderConfigMigration.apply(var1.getAsJsonObject("modules"));

        for (Module module : Client.get().moduleManager().values()) {
            if (jsonobject.has(module.getName())) {
                JsonObject jsonobject1 = jsonobject.getAsJsonObject(module.getName());
                if (var3.contains(ConfigManager.Part.MODULES) && jsonobject1.has("enabled")) {
                    module.setEnabled(jsonobject1.get("enabled").getAsBoolean(), false);
                }

                if (var3.contains(ConfigManager.Part.KEYBINDS) && jsonobject1.has("key")) {
                    module.setKey(Keyboard.legacyMouse(jsonobject1.get("key").getAsInt()));
                }

                if (var3.contains(ConfigManager.Part.MODULES) && jsonobject1.has("settings")) {
                    this.priv_fny(module, jsonobject1.getAsJsonObject("settings"));
                }
            }
        }

        if (var3.contains(ConfigManager.Part.THEME) && var1.has("theme_state") && var1.get("theme_state").isJsonObject()) {
            ThemeColors.fromJson(var1.getAsJsonObject("theme_state"));
        }

        if (var3.contains(ConfigManager.Part.COSMETICS) && var1.has("cosmetics") && var1.get("cosmetics").isJsonObject()) {
            CosmeticsManager.fromJson(var1.getAsJsonObject("cosmetics"));
        }

        if (var3.contains(ConfigManager.Part.THEME) && var1.has("gui")) {
            this.priv_vny(var1.getAsJsonObject("gui"));
        }

        if (var3.contains(ConfigManager.Part.HUD) && var1.has("hud") && var1.get("hud").isJsonObject()) {
            try {
                ConfigStorage.apply(var1.getAsJsonObject("hud"));
                HudModules.onConfigLoaded();
                if (var1.has("gui") && !var1.getAsJsonObject("gui").has("client_layout")) {
                    HudLayout.requestClientLayout();
                }
            } catch (Exception var8) {
                var8.printStackTrace();
            }
        }

        if (var2 && HudModules.hud() != null) {
            HudModules.hud().setGlint(true);
        }
    }

    private static Map<String, String> priv_hny(JsonObject var0) {
        LinkedHashMap linkedhashmap = new LinkedHashMap();
        if (var0.has("modules") && var0.get("modules").isJsonObject()) {
            for (Entry entry : var0.getAsJsonObject("modules").entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    String s = (String)entry.getKey();
                    JsonObject jsonobject = ((JsonElement)entry.getValue()).getAsJsonObject();
                    if (jsonobject.has("enabled")) {
                        linkedhashmap.put(s, jsonobject.get("enabled").getAsBoolean() ? "on" : "off");
                    }

                    if (jsonobject.has("key")) {
                        linkedhashmap.put(s + " : Bind", priv_qny(Keyboard.legacyMouse(jsonobject.get("key").getAsInt())));
                    }

                    if (jsonobject.has("settings") && jsonobject.get("settings").isJsonObject()) {
                        for (Entry entry1 : jsonobject.getAsJsonObject("settings").entrySet()) {
                            String s1 = (String)entry1.getKey();
                            linkedhashmap.put(s + " : " + s1, priv_dny((JsonElement)entry1.getValue()));
                        }
                    }
                }
            }
        }

        priv_kny(var0, "theme_state", "Theme", linkedhashmap);
        priv_kny(var0, "gui", "Gui", linkedhashmap);
        if (var0.has("hud") && var0.get("hud").isJsonObject()) {
            linkedhashmap.put("Hud Layout", GSON.toJson(var0.get("hud")));
        }

        if (var0.has("cosmetics") && var0.get("cosmetics").isJsonObject()) {
            linkedhashmap.put("Cosmetics", GSON.toJson(var0.get("cosmetics")));
        }

        return linkedhashmap;
    }

    private void priv_pnx() {
        this.priv_wnx(ConfigPaths.ROOT, PATH_2);
        this.priv_wnx(ConfigPaths.MODULES, PATH_2.resolve("modules"));
    }

    private Path priv_inx(String var1) {
        String s = var1.endsWith(".txt") ? var1.substring(0, var1.length() - ".txt".length()) : var1;
        return CONFIG_DIR.resolve(s + ".txt");
    }

    private JsonObject priv_onx(Path var1) throws IOException {
        LinkedHashMap linkedhashmap = new LinkedHashMap();

        for (Entry entry : this.map.entrySet()) {
            linkedhashmap.put(priv_tny((String)entry.getKey()), (String)entry.getValue());
        }

        HashMap hashmap = new HashMap<>(this.map2);
        LinkedHashMap linkedhashmap1 = new LinkedHashMap();
        priv_bny(Files.readString(var1, StandardCharsets.UTF_8), linkedhashmap1, hashmap);
        priv_nnx(linkedhashmap1);
        linkedhashmap.putAll(linkedhashmap1);
        return priv_sny(linkedhashmap, hashmap);
    }

    public static byte[] decrypt(byte[] var0) throws GeneralSecurityException {
        if (var0.length < 28) {
            throw new GeneralSecurityException("data too short to be an encrypted config");
        } else {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, SECRET_KEY_SPEC, new GCMParameterSpec(128, Arrays.copyOf(var0, 12)));
            return cipher.doFinal(var0, 12, var0.length - 12);
        }
    }

    public static byte[] encrypt(byte[] var0) throws GeneralSecurityException {
        byte[] abyte = new byte[12];
        SECURE_RANDOM.nextBytes(abyte);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(1, SECRET_KEY_SPEC, new GCMParameterSpec(128, abyte));
        byte[] abyte1 = cipher.doFinal(var0);
        byte[] abyte2 = new byte[abyte.length + abyte1.length];
        System.arraycopy(abyte, 0, abyte2, 0, abyte.length);
        System.arraycopy(abyte1, 0, abyte2, abyte.length, abyte1.length);
        return abyte2;
    }

    public void autoSave() {
        if (this.flag && !Panic.isPanicActive()) {
            priv_ony(PATH, this.priv_lnx(this.priv_iny(), "Zelesta autosave"));
        }
    }

    public boolean saveChecked(String var1) {
        boolean flagx = priv_ony(this.priv_inx(var1), this.priv_lnx(this.priv_iny(), "Zelesta config: " + var1));
        if (flagx) {
            VoiceAssistant.configChanged(true);
        }

        return flagx;
    }

    public List<String> listConfigs() {
        TreeSet treeset = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        try (DirectoryStream<Path> directorystream = Files.newDirectoryStream(CONFIG_DIR, "*.txt")) {
            for (Path path : directorystream) {
                String s = path.getFileName().toString();
                treeset.add(s.substring(0, s.length() - ".txt".length()));
            }
        } catch (IOException var8) {
            var8.printStackTrace();
        }

        return new ArrayList<>(treeset);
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
