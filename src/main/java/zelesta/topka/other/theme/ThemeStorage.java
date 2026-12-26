package zelesta.topka.other.theme;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class ThemeStorage {
    private static final Path PATH = ConfigPaths.ROOT.resolve("theme");
    private static final Path PATH_2 = PATH.resolve(".active");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ThemeStorage themeStorage;
    public static final int MAX_THEMES = 9;
    private final List<ThemePalette> themes = new ArrayList<>();
    private ThemePalette active;

    public void load() {
        this.themes.clear();
        this.themes.add(createBuiltin("Blue", ThemePalette.rgb(124, 143, 246), ThemePalette.rgb(143, 161, 250)));
        this.themes.add(createBuiltin("Red", ThemePalette.rgb(246, 124, 126), ThemePalette.rgb(246, 124, 126)));

        try {
            Files.createDirectories(PATH);

            try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(PATH, "*.json")) {
                for (Path path : directoryStream) {
                    ThemePalette theme = this.readTheme(path);
                    if (theme != null && !this.nameInUse(theme.name, null)) {
                        this.themes.add(theme);
                    }
                }
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }

        String activeName = this.readActiveName();
        this.active = this.themes.stream().filter(themePalette -> themePalette.name.equals(activeName)).findFirst().orElse(this.themes.get(0));
    }

    public static ThemeStorage get() {
        if (themeStorage == null) {
            themeStorage = new ThemeStorage();
            themeStorage.load();
        }

        return themeStorage;
    }

    public void deleteTheme(ThemePalette themePalette) {
        if (themePalette != null && !themePalette.builtin && this.themes.size() > 1) {
            this.themes.remove(themePalette);

            try {
                String name = themePalette.name;
                Files.deleteIfExists(PATH.resolve(name + ".json"));
            } catch (IOException ioException) {
            }

            if (this.active == themePalette) {
                this.active = this.themes.get(0);
                this.saveActiveName();
            }
        }
    }

    public ThemePalette createTheme(String name) {
        if (!this.canCreate()) {
            return this.getActive();
        } else {
            name = this.uniqueName(name, null);
            ThemePalette active = this.getActive();
            ThemePalette active2 = active.copy(name);
            this.themes.add(active2);
            this.setActive(active2);
            this.saveTheme(active2);
            return active2;
        }
    }

    public void renameTheme(ThemePalette active, String name) {
        if (active != null && !active.builtin) {
            name = name == null ? "" : name.trim();
            if (!name.isEmpty() && !name.equalsIgnoreCase(active.name)) {
                try {
                    String name2 = active.name;
                    Files.deleteIfExists(PATH.resolve(name2 + ".json"));
                } catch (IOException ioException) {
                }

                active.name = this.uniqueName(name, active);
                this.saveTheme(active);
                if (this.active == active) {
                    this.saveActiveName();
                }
            }
        }
    }

    public void setActive(ThemePalette active) {
        if (active != null) {
            this.active = active;
            this.saveActiveName();
        }
    }

    public ThemePalette getActive() {
        if (this.active == null) {
            this.active = this.themes.isEmpty() ? new ThemePalette("Default") : this.themes.get(0);
            if (this.themes.isEmpty()) {
                this.themes.add(this.active);
            }
        }

        return this.active;
    }

    private static String colorKey(int var0) {
        return switch (var0) {
            case 0 -> "accent";
            case 1 -> "background";
            case 2 -> "outline";
            case 3 -> "text";
            case 4 -> "text2";
            case 5 -> "element";
            case 6 -> "separator";
            case 7 -> "lightbg";
            default -> "c" + var0;
        };
    }

    private void saveActiveName() {
        try {
            Files.createDirectories(PATH);
            Files.write(PATH_2, this.getActive().name.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ioException) {
        }
    }

    private static String toggleKey(int var0) {
        return switch (var0) {
            case 0 -> "shadow";
            case 1 -> "distortion";
            default -> "b" + var0;
        };
    }

    private ThemePalette readTheme(Path path) {
        try {
            ThemePalette themePalette;
            try (InputStreamReader inputStreamReader = new InputStreamReader(new FileInputStream(path.toFile()), StandardCharsets.UTF_8)) {
                JsonObject reader = JsonParser.parseReader(inputStreamReader).getAsJsonObject();
                String name = reader.has("name") ? reader.get("name").getAsString() : stripExtension(path.getFileName().toString());
                ThemePalette themePalette2 = new ThemePalette(name);

                for (int i = 0; i < 8; i++) {
                    String s1 = colorKey(i);
                    if (reader.has(s1)) {
                        themePalette2.colors[i] = reader.get(s1).getAsInt();
                    }
                }

                for (int j = 0; j < themePalette2.sliders.length; j++) {
                    String s2 = sliderKey(j);
                    if (reader.has(s2)) {
                        themePalette2.setSlider(j, reader.get(s2).getAsFloat());
                    }
                }

                for (int k = 0; k < themePalette2.booleans.length; k++) {
                    String s3 = toggleKey(k);
                    if (reader.has(s3)) {
                        themePalette2.setBool(k, reader.get(s3).getAsBoolean());
                    }
                }

                themePalette = themePalette2;
            }

            return themePalette;
        } catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    private String readActiveName() {
        try {
            if (Files.exists(PATH_2)) {
                return new String(Files.readAllBytes(PATH_2), StandardCharsets.UTF_8).trim();
            }
        } catch (IOException ioException) {
        }

        return null;
    }

    public boolean canCreate() {
        return this.themes.size() < 9;
    }

    public void saveTheme(ThemePalette active) {
        if (active != null && !active.builtin) {
            try {
                Files.createDirectories(PATH);
                JsonObject json = new JsonObject();
                json.addProperty("name", active.name);

                for (int i = 0; i < 8; i++) {
                    json.addProperty(colorKey(i), active.colors[i]);
                }

                for (int j = 0; j < active.sliders.length; j++) {
                    json.addProperty(sliderKey(j), active.sliders[j]);
                }

                for (int k = 0; k < active.booleans.length; k++) {
                    json.addProperty(toggleKey(k), active.booleans[k]);
                }

                String name = active.name;
                Path path = PATH.resolve(name + ".json");

                try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(path.toFile()), StandardCharsets.UTF_8)) {
                    GSON.toJson(json, outputStreamWriter);
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    private static ThemePalette createBuiltin(String name, int var1, int var2) {
        ThemePalette themePalette = new ThemePalette(name);
        themePalette.builtin = true;
        themePalette.colors[0] = var1;
        themePalette.colors[5] = var2;
        themePalette.colors[3] = ThemePalette.rgb(255, 255, 255);
        themePalette.colors[4] = ThemePalette.rgb(177, 177, 177);
        themePalette.colors[1] = ThemePalette.rgb(15, 15, 15);
        themePalette.colors[2] = ColorUtil.getColor(255, 255, 255, 15);
        themePalette.colors[6] = ColorUtil.getColor(255, 255, 255, 15);
        themePalette.colors[7] = ColorUtil.getColor(255, 255, 255, 10);
        themePalette.setSlider(0, 0.9F);
        themePalette.setSlider(1, 4.0F);
        themePalette.setBool(0, true);
        themePalette.setBool(1, false);
        return themePalette;
    }

    private static String sliderKey(int var0) {
        return switch (var0) {
            case 0 -> "opacity";
            case 1 -> "blur";
            default -> "s" + var0;
        };
    }

    private String uniqueName(String name, ThemePalette active) {
        if (name == null || name.isBlank()) {
            name = "Theme";
        }

        name = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (name.isEmpty()) {
            name = "Theme";
        }

        String name2 = name;
        int i = 1;

        while (this.nameInUse(name2, active)) {
            name2 = name + " " + ++i;
        }

        return name2;
    }

    private static String stripExtension(String fileName) {
        int index = fileName.lastIndexOf(46);
        return index > 0 ? fileName.substring(0, index) : fileName;
    }

    private boolean nameInUse(String name, ThemePalette active) {
        return this.themes.stream().anyMatch(themePalette -> themePalette != active && themePalette.name.equalsIgnoreCase(name));
    }

    public void saveActive() {
        this.saveTheme(this.getActive());
    }

    public List<ThemePalette> getThemes() {
        return this.themes;
    }
}
