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
    private static volatile List<CustomThemeManager.Theme> lavender = List.of();
    private static volatile String activeThemeName = "";
    private static volatile boolean flag;
    private static boolean flag2;

    private CustomThemeManager() {
    }

    public static synchronized boolean update(CustomThemeManager.Theme activeTheme, String text, ThemeColors.Mode twoColors, int color1, int color2) {
        if (text == null) {
            return false;
        } else {
            String text2 = text.strip();
            int index = getThemes().indexOf(activeTheme);
            if (index >= 0 && !text2.isEmpty() && !nameInUse(text2, activeTheme)) {
                CustomThemeManager.Theme theme = new CustomThemeManager.Theme(text2, twoColors, color1, color2, activeTheme.speed);
                ArrayList lavender2 = new ArrayList<>(lavender);
                lavender2.set(index, theme);
                boolean flagx = activeTheme.name.equalsIgnoreCase(activeThemeName);
                if (!applyChange(lavender2, flagx ? text2 : activeThemeName)) {
                    return false;
                } else {
                    if (flagx) {
                        theme.apply();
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
            lavender = LAVENDER;
            activeThemeName = ThemeColors.getMode() == ThemeColors.Mode.ONE_COLOR && ThemeColors.getColor1() == -4806145 ? LAVENDER.getFirst().name : "";
            flag2 = true;
            writeThemes(lavender, activeThemeName);
        } else {
            try (BufferedReader bufferedReader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                JsonObject reader = JsonParser.parseReader(bufferedReader).getAsJsonObject();
                ArrayList<CustomThemeManager.Theme> list = new ArrayList<>();
                String active = reader.has("active") ? reader.get("active").getAsString() : "";
                JsonArray themes = reader.getAsJsonArray("themes");
                if (themes == null) {
                    throw new IllegalStateException("Missing theme list");
                }

                for (JsonElement theme : themes) {
                    if (!theme.isJsonObject()) {
                        throw new IllegalStateException("Invalid theme entry");
                    }

                    JsonObject theme2 = theme.getAsJsonObject();
                    String name = theme2.get("name").getAsString();
                    ThemeColors.Mode mode = ThemeColors.Mode.parse(theme2.get("mode").getAsString());
                    int color1 = theme2.get("color1").getAsInt();
                    int color2 = theme2.get("color2").getAsInt();
                    float speed = theme2.get("speed").getAsFloat();
                    list.add(new CustomThemeManager.Theme(name, mode == null ? ThemeColors.Mode.ONE_COLOR : mode, color1, color2, speed));
                }

                int paletteVersion = reader.has("paletteVersion") ? reader.get("paletteVersion").getAsInt() : 0;
                if (paletteVersion < 1) {
                    List list2 = LAVENDER.stream().filter(theme -> list.stream().noneMatch(theme2 -> theme2.name.equalsIgnoreCase(theme.name))).toList();
                    list.addAll(0, list2);
                }

                lavender = List.copyOf(list);
                activeThemeName = active;
                flag2 = true;
                if (paletteVersion < 1) {
                    writeThemes(lavender, activeThemeName);
                }
            } catch (IOException | RuntimeException exception) {
                LOGGER.warn("Could not read themes", exception);
                if (!flag) {
                    lavender = LAVENDER;
                }
            }
        }
    }

    public static synchronized void apply(String text) {
        for (CustomThemeManager.Theme theme : lavender) {
            if (theme.name.equalsIgnoreCase(text)) {
                theme.apply();
                activeThemeName = theme.name;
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

    public static synchronized boolean delete(String name) {
        List lavender2 = getThemes().stream().filter(theme -> !theme.name.equalsIgnoreCase(name)).toList();
        return lavender2.size() != lavender.size() && applyChange(lavender2, activeThemeName.equalsIgnoreCase(name) ? "" : activeThemeName);
    }

    public static synchronized void save() {
        if (flag) {
            writeThemes(lavender, activeThemeName);
        }
    }

    public static synchronized void clearActive() {
        if (!activeThemeName.isEmpty()) {
            activeThemeName = "";
            save();
        }
    }

    public static synchronized boolean saveCurrentAs(String text) {
        if (text == null) {
            return false;
        } else {
            String text2 = text.strip();
            if (!text2.isEmpty() && !nameInUse(text2, null)) {
                CustomThemeManager.Theme theme = new CustomThemeManager.Theme(
                    text2, ThemeColors.getMode(), ThemeColors.getColor1(), ThemeColors.getColor2(), ThemeColors.getSpeed()
                );
                ArrayList lavender2 = new ArrayList<>(lavender);
                lavender2.add(theme);
                return applyChange(lavender2, text2);
            } else {
                return false;
            }
        }
    }

    public static String getActiveThemeName() {
        return activeThemeName;
    }

    public static boolean nameInUse(String text, CustomThemeManager.Theme activeTheme) {
        return getThemes().stream().anyMatch(theme -> theme != activeTheme && theme.name.equalsIgnoreCase(text));
    }

    private static boolean applyChange(List<CustomThemeManager.Theme> lavender2, String activeThemeName2) {
        if (!writeThemes(lavender2, activeThemeName2)) {
            return false;
        } else {
            lavender = List.copyOf(lavender2);
            activeThemeName = activeThemeName2;
            return true;
        }
    }

    public static List<CustomThemeManager.Theme> getThemes() {
        if (!flag) {
            init();
        }

        return lavender;
    }

    private static boolean writeThemes(List<CustomThemeManager.Theme> lavender, String activeThemeName) {
        if (!flag2) {
            return false;
        } else {
            Path tempFile = null;

            try {
                Files.createDirectories(PATH.getParent());
                JsonObject json = new JsonObject();
                json.addProperty("paletteVersion", 1);
                json.addProperty("active", activeThemeName);
                JsonArray themes = new JsonArray();

                for (CustomThemeManager.Theme theme : lavender) {
                    JsonObject json2 = new JsonObject();
                    json2.addProperty("name", theme.name);
                    json2.addProperty("mode", theme.twoColors.name());
                    json2.addProperty("color1", theme.color1);
                    json2.addProperty("color2", theme.color2);
                    json2.addProperty("speed", theme.speed);
                    themes.add(json2);
                }

                json.add("themes", themes);
                tempFile = Files.createTempFile(PATH.getParent(), "custom-themes-", ".tmp");
                Files.writeString(tempFile, json.toString(), StandardCharsets.UTF_8);

                try {
                    Files.move(tempFile, PATH, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                    Files.move(tempFile, PATH, StandardCopyOption.REPLACE_EXISTING);
                }

                return true;
            } catch (IOException ioException) {
                LOGGER.warn("Could not save themes", ioException);
                if (tempFile != null) {
                    try {
                        Files.deleteIfExists(tempFile);
                    } catch (IOException ioException2) {
                        LOGGER.warn("Could not remove temporary themes file", ioException2);
                    }
                }

                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Theme {
        public final String name;
        public final ThemeColors.Mode twoColors;
        public final int color1;
        public final int color2;
        public final float speed;

        public Theme(String name, ThemeColors.Mode twoColors, int color1, int color2, float speed) {
            this.name = name;
            this.twoColors = twoColors;
            this.color1 = color1;
            this.color2 = color2;
            this.speed = speed;
        }

        public void apply() {
            ThemeColors.setMode(this.twoColors);
            ThemeColors.setColor1(this.color1);
            ThemeColors.setColor2(this.color2);
            ThemeColors.setSpeed(this.speed);
        }
    }
}
