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
        this.themes.add(priv_kqx("Blue", ThemePalette.rgb(124, 143, 246), ThemePalette.rgb(143, 161, 250)));
        this.themes.add(priv_kqx("Red", ThemePalette.rgb(246, 124, 126), ThemePalette.rgb(246, 124, 126)));

        try {
            Files.createDirectories(PATH);

            try (DirectoryStream<Path> directorystream = Files.newDirectoryStream(PATH, "*.json")) {
                for (Path path : directorystream) {
                    ThemePalette themepalette = this.priv_dqx(path);
                    if (themepalette != null && !this.priv_sqx(themepalette.name, null)) {
                        this.themes.add(themepalette);
                    }
                }
            }
        } catch (IOException var7) {
            var7.printStackTrace();
        }

        String s = this.priv_rqx();
        this.active = this.themes.stream().filter(var1x -> var1x.name.equals(s)).findFirst().orElse(this.themes.get(0));
    }

    public static ThemeStorage get() {
        if (themeStorage == null) {
            themeStorage = new ThemeStorage();
            themeStorage.load();
        }

        return themeStorage;
    }

    public void deleteTheme(ThemePalette var1) {
        if (var1 != null && !var1.builtin && this.themes.size() > 1) {
            this.themes.remove(var1);

            try {
                String s = var1.name;
                Files.deleteIfExists(PATH.resolve(s + ".json"));
            } catch (IOException var3) {
            }

            if (this.active == var1) {
                this.active = this.themes.get(0);
                this.priv_qqx();
            }
        }
    }

    public ThemePalette createTheme(String var1) {
        if (!this.canCreate()) {
            return this.getActive();
        } else {
            var1 = this.priv_zqx(var1, null);
            ThemePalette themepalette = this.getActive();
            ThemePalette themepalette1 = themepalette.copy(var1);
            this.themes.add(themepalette1);
            this.setActive(themepalette1);
            this.saveTheme(themepalette1);
            return themepalette1;
        }
    }

    public void renameTheme(ThemePalette var1, String var2) {
        if (var1 != null && !var1.builtin) {
            var2 = var2 == null ? "" : var2.trim();
            if (!var2.isEmpty() && !var2.equalsIgnoreCase(var1.name)) {
                try {
                    String s = var1.name;
                    Files.deleteIfExists(PATH.resolve(s + ".json"));
                } catch (IOException var4) {
                }

                var1.name = this.priv_zqx(var2, var1);
                this.saveTheme(var1);
                if (this.active == var1) {
                    this.priv_qqx();
                }
            }
        }
    }

    public void setActive(ThemePalette var1) {
        if (var1 != null) {
            this.active = var1;
            this.priv_qqx();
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

    private static String priv_xqx(int var0) {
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

    private void priv_qqx() {
        try {
            Files.createDirectories(PATH);
            Files.write(PATH_2, this.getActive().name.getBytes(StandardCharsets.UTF_8));
        } catch (IOException var2) {
        }
    }

    private static String priv_iqx(int var0) {
        return switch (var0) {
            case 0 -> "shadow";
            case 1 -> "distortion";
            default -> "b" + var0;
        };
    }

    private ThemePalette priv_dqx(Path var1) {
        try {
            ThemePalette themepalette1;
            try (InputStreamReader inputstreamreader = new InputStreamReader(new FileInputStream(var1.toFile()), StandardCharsets.UTF_8)) {
                JsonObject jsonobject = JsonParser.parseReader(inputstreamreader).getAsJsonObject();
                String s = jsonobject.has("name") ? jsonobject.get("name").getAsString() : priv_uqx(var1.getFileName().toString());
                ThemePalette themepalette = new ThemePalette(s);

                for (int i = 0; i < 8; i++) {
                    String s1 = priv_xqx(i);
                    if (jsonobject.has(s1)) {
                        themepalette.colors[i] = jsonobject.get(s1).getAsInt();
                    }
                }

                for (int j = 0; j < themepalette.sliders.length; j++) {
                    String s2 = priv_eqx(j);
                    if (jsonobject.has(s2)) {
                        themepalette.setSlider(j, jsonobject.get(s2).getAsFloat());
                    }
                }

                for (int k = 0; k < themepalette.booleans.length; k++) {
                    String s3 = priv_iqx(k);
                    if (jsonobject.has(s3)) {
                        themepalette.setBool(k, jsonobject.get(s3).getAsBoolean());
                    }
                }

                themepalette1 = themepalette;
            }

            return themepalette1;
        } catch (Exception var11) {
            var11.printStackTrace();
            return null;
        }
    }

    private String priv_rqx() {
        try {
            if (Files.exists(PATH_2)) {
                return new String(Files.readAllBytes(PATH_2), StandardCharsets.UTF_8).trim();
            }
        } catch (IOException var2) {
        }

        return null;
    }

    public boolean canCreate() {
        return this.themes.size() < 9;
    }

    public void saveTheme(ThemePalette var1) {
        if (var1 != null && !var1.builtin) {
            try {
                Files.createDirectories(PATH);
                JsonObject jsonobject = new JsonObject();
                jsonobject.addProperty("name", var1.name);

                for (int i = 0; i < 8; i++) {
                    jsonobject.addProperty(priv_xqx(i), var1.colors[i]);
                }

                for (int j = 0; j < var1.sliders.length; j++) {
                    jsonobject.addProperty(priv_eqx(j), var1.sliders[j]);
                }

                for (int k = 0; k < var1.booleans.length; k++) {
                    jsonobject.addProperty(priv_iqx(k), var1.booleans[k]);
                }

                String s = var1.name;
                Path path = PATH.resolve(s + ".json");

                try (OutputStreamWriter outputstreamwriter = new OutputStreamWriter(new FileOutputStream(path.toFile()), StandardCharsets.UTF_8)) {
                    GSON.toJson(jsonobject, outputstreamwriter);
                }
            } catch (IOException var10) {
                var10.printStackTrace();
            }
        }
    }

    private static ThemePalette priv_kqx(String var0, int var1, int var2) {
        ThemePalette themepalette = new ThemePalette(var0);
        themepalette.builtin = true;
        themepalette.colors[0] = var1;
        themepalette.colors[5] = var2;
        themepalette.colors[3] = ThemePalette.rgb(255, 255, 255);
        themepalette.colors[4] = ThemePalette.rgb(177, 177, 177);
        themepalette.colors[1] = ThemePalette.rgb(15, 15, 15);
        themepalette.colors[2] = ColorUtil.getColor(255, 255, 255, 15);
        themepalette.colors[6] = ColorUtil.getColor(255, 255, 255, 15);
        themepalette.colors[7] = ColorUtil.getColor(255, 255, 255, 10);
        themepalette.setSlider(0, 0.9F);
        themepalette.setSlider(1, 4.0F);
        themepalette.setBool(0, true);
        themepalette.setBool(1, false);
        return themepalette;
    }

    private static String priv_eqx(int var0) {
        return switch (var0) {
            case 0 -> "opacity";
            case 1 -> "blur";
            default -> "s" + var0;
        };
    }

    private String priv_zqx(String var1, ThemePalette var2) {
        if (var1 == null || var1.isBlank()) {
            var1 = "Theme";
        }

        var1 = var1.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (var1.isEmpty()) {
            var1 = "Theme";
        }

        String s = var1;
        int i = 1;

        while (this.priv_sqx(s, var2)) {
            s = var1 + " " + ++i;
        }

        return s;
    }

    private static String priv_uqx(String var0) {
        int i = var0.lastIndexOf(46);
        return i > 0 ? var0.substring(0, i) : var0;
    }

    private boolean priv_sqx(String var1, ThemePalette var2) {
        return this.themes.stream().anyMatch(var2xx -> var2xx != var2 && var2xx.name.equalsIgnoreCase(var1));
    }

    public void saveActive() {
        this.saveTheme(this.getActive());
    }

    public List<ThemePalette> getThemes() {
        return this.themes;
    }
}
