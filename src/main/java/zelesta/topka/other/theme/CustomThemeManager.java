package zelesta.topka.other.theme;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class CustomThemeManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomThemeManager.class);
    private static final Path PATH = ConfigPaths.ROOT.resolve("custom_themes.json");
    private static final int INT_VALUE = 1;
    private static final List<CustomThemeManager.Theme> LAVENDER = List.of(
        new CustomThemeManager.Theme("Lavender", ThemeColors.Mode.ONE_COLOR, -4806145, -4806145, 1.0F),
        new CustomThemeManager.Theme("Aurora", ThemeColors.Mode.TWO_COLORS, -5644289, -18215, 1.0F),
        new CustomThemeManager.Theme("Eclipse", ThemeColors.Mode.TWO_COLORS, -15260083, -38609, 1.0F),
        new CustomThemeManager.Theme("Cyberpunk", ThemeColors.Mode.TWO_COLORS, -3654657, -13967361, 1.0F),
        new CustomThemeManager.Theme("Jade", ThemeColors.Mode.TWO_COLORS, -14624355, -1445000, 1.0F),
        new CustomThemeManager.Theme("Rose Gold", ThemeColors.Mode.TWO_COLORS, -5030559, -12423, 1.0F)
    );
    private static volatile List<CustomThemeManager.Theme> list = List.of();
    private static volatile String activeThemeName = "";
    private static volatile boolean flag;
    private static boolean flag2;

    private CustomThemeManager() {
    }

    public static synchronized boolean update(CustomThemeManager.Theme var0, String var1, ThemeColors.Mode var2, int var3, int var4) {
        if (var1 == null) {
            return false;
        } else {
            String s = var1.strip();
            int i = getThemes().indexOf(var0);
            if (i >= 0 && !s.isEmpty() && !nameInUse(s, var0)) {
                CustomThemeManager.Theme customthememanager$theme = new CustomThemeManager.Theme(s, var2, var3, var4, var0.speed);
                ArrayList arraylist = new ArrayList<>(list);
                arraylist.set(i, customthememanager$theme);
                boolean flagx = var0.name.equalsIgnoreCase(activeThemeName);
                if (!priv_yqw(arraylist, flagx ? s : activeThemeName)) {
                    return false;
                } else {
                    if (flagx) {
                        customthememanager$theme.apply();
                    }

                    return true;
                }
            } else {
                return false;
            }
        }
    }

    public static synchronized void load() {
        flag2 = false;
        if (Files.notExists(PATH)) {
            list = LAVENDER;
            activeThemeName = ThemeColors.getMode() == ThemeColors.Mode.ONE_COLOR && ThemeColors.getColor1() == -4806145 ? LAVENDER.getFirst().name : "";
            flag2 = true;
            priv_aaqw(list, activeThemeName);
        } else {
            try (BufferedReader bufferedreader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                JsonObject jsonobject = JsonParser.parseReader(bufferedreader).getAsJsonObject();
                ArrayList<CustomThemeManager.Theme> arraylist = new ArrayList<>();
                String s = jsonobject.has("active") ? jsonobject.get("active").getAsString() : "";
                JsonArray jsonarray = jsonobject.getAsJsonArray("themes");
                if (jsonarray == null) {
                    throw new IllegalStateException("Missing theme list");
                }

                for (JsonElement jsonelement : jsonarray) {
                    if (!jsonelement.isJsonObject()) {
                        throw new IllegalStateException("Invalid theme entry");
                    }

                    JsonObject jsonobject1 = jsonelement.getAsJsonObject();
                    String s1 = jsonobject1.get("name").getAsString();
                    ThemeColors.Mode themecolors$mode = ThemeColors.Mode.parse(jsonobject1.get("mode").getAsString());
                    int i = jsonobject1.get("color1").getAsInt();
                    int j = jsonobject1.get("color2").getAsInt();
                    float f = jsonobject1.get("speed").getAsFloat();
                    arraylist.add(new CustomThemeManager.Theme(s1, themecolors$mode == null ? ThemeColors.Mode.ONE_COLOR : themecolors$mode, i, j, f));
                }

                int k = jsonobject.has("paletteVersion") ? jsonobject.get("paletteVersion").getAsInt() : 0;
                if (k < 1) {
                    List listx = LAVENDER.stream().filter(var1x -> arraylist.stream().noneMatch(var1xxx -> var1xxx.name.equalsIgnoreCase(var1x.name))).toList();
                    arraylist.addAll(0, listx);
                }

                list = List.copyOf(arraylist);
                activeThemeName = s;
                flag2 = true;
                if (k < 1) {
                    priv_aaqw(list, activeThemeName);
                }
            } catch (IOException | RuntimeException var15) {
                LOGGER.warn("Could not read themes", var15);
                if (!flag) {
                    list = LAVENDER;
                }
            }
        }
    }

    public static synchronized void apply(String var0) {
        for (CustomThemeManager.Theme customthememanager$theme : list) {
            if (customthememanager$theme.name.equalsIgnoreCase(var0)) {
                customthememanager$theme.apply();
                activeThemeName = customthememanager$theme.name;
                save();
                return;
            }
        }
    }

    public static synchronized void init() {
        if (!flag) {
            load();
            flag = true;
        }
    }

    public static synchronized boolean delete(String var0) {
        List listx = getThemes().stream().filter(var1x -> !var1x.name.equalsIgnoreCase(var0)).toList();
        return listx.size() != list.size() && priv_yqw(listx, activeThemeName.equalsIgnoreCase(var0) ? "" : activeThemeName);
    }

    public static synchronized void save() {
        if (flag) {
            priv_aaqw(list, activeThemeName);
        }
    }

    public static synchronized void clearActive() {
        if (!activeThemeName.isEmpty()) {
            activeThemeName = "";
            save();
        }
    }

    public static synchronized boolean saveCurrentAs(String var0) {
        if (var0 == null) {
            return false;
        } else {
            String s = var0.strip();
            if (!s.isEmpty() && !nameInUse(s, null)) {
                CustomThemeManager.Theme customthememanager$theme = new CustomThemeManager.Theme(
                    s, ThemeColors.getMode(), ThemeColors.getColor1(), ThemeColors.getColor2(), ThemeColors.getSpeed()
                );
                ArrayList arraylist = new ArrayList<>(list);
                arraylist.add(customthememanager$theme);
                return priv_yqw(arraylist, s);
            } else {
                return false;
            }
        }
    }

    public static String getActiveThemeName() {
        return activeThemeName;
    }

    public static boolean nameInUse(String var0, CustomThemeManager.Theme var1) {
        return getThemes().stream().anyMatch(var2 -> var2 != var1 && var2.name.equalsIgnoreCase(var0));
    }

    private static boolean priv_yqw(List<CustomThemeManager.Theme> var0, String var1) {
        if (!priv_aaqw(var0, var1)) {
            return false;
        } else {
            list = List.copyOf(var0);
            activeThemeName = var1;
            return true;
        }
    }

    public static List<CustomThemeManager.Theme> getThemes() {
        if (!flag) {
            init();
        }

        return list;
    }

    private static boolean priv_aaqw(List<CustomThemeManager.Theme> var0, String var1) {
        if (!flag2) {
            return false;
        } else {
            Path path = null;

            try {
                Files.createDirectories(PATH.getParent());
                JsonObject jsonobject = new JsonObject();
                jsonobject.addProperty("paletteVersion", 1);
                jsonobject.addProperty("active", var1);
                JsonArray jsonarray = new JsonArray();

                for (CustomThemeManager.Theme customthememanager$theme : var0) {
                    JsonObject jsonobject1 = new JsonObject();
                    jsonobject1.addProperty("name", customthememanager$theme.name);
                    jsonobject1.addProperty("mode", customthememanager$theme.mode.name());
                    jsonobject1.addProperty("color1", customthememanager$theme.color1);
                    jsonobject1.addProperty("color2", customthememanager$theme.color2);
                    jsonobject1.addProperty("speed", customthememanager$theme.speed);
                    jsonarray.add(jsonobject1);
                }

                jsonobject.add("themes", jsonarray);
                path = Files.createTempFile(PATH.getParent(), "custom-themes-", ".tmp");
                Files.writeString(path, jsonobject.toString(), StandardCharsets.UTF_8);

                try {
                    Files.move(path, PATH, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException var9) {
                    Files.move(path, PATH, StandardCopyOption.REPLACE_EXISTING);
                }

                return true;
            } catch (IOException var10) {
                LOGGER.warn("Could not save themes", var10);
                if (path != null) {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException var8) {
                        LOGGER.warn("Could not remove temporary themes file", var8);
                    }
                }

                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Theme {
        public final String name;
        public final ThemeColors.Mode mode;
        public final int color1;
        public final int color2;
        public final float speed;

        public Theme(String var1, ThemeColors.Mode var2, int var3, int var4, float var5) {
            this.name = var1;
            this.mode = var2;
            this.color1 = var3;
            this.color2 = var4;
            this.speed = var5;
        }

        public void apply() {
            ThemeColors.setMode(this.mode);
            ThemeColors.setColor1(this.color1);
            ThemeColors.setColor2(this.color2);
            ThemeColors.setSpeed(this.speed);
        }
    }
}
