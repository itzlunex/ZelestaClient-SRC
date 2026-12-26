package zelesta.topka.other.lang;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.impl.render.TargetEspSettings;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class Lang {
    private static final Path PATH = ConfigPaths.ROOT.resolve("language.txt");
    private static final Map<String, String> MAP = TargetEspSettings.build();
    private static Lang.Language language = priv_hoe();

    private Lang() {
    }

    public static void init() {
        PrintStream printstream = System.out;
        int j = MAP.size();
        String s = tag();
        printstream.println("[Lang] translations in dictionary: " + j + ", language: " + s);
    }

    public static String pick(String var0, String var1) {
        return language == Lang.Language.ENGLISH ? var1 : var0;
    }

    public static Lang.Language getLanguage() {
        return language;
    }

    public static String tr(String var0) {
        if (var0 != null && language == Lang.Language.ENGLISH) {
            String s = MAP.get(var0);
            return s != null ? s : var0;
        } else {
            return var0;
        }
    }

    public static String tag() {
        return language == Lang.Language.ENGLISH ? "EN" : "RU";
    }

    public static void setLanguage(Lang.Language var0) {
        if (var0 != null && var0 != language) {
            language = var0;
            priv_koe();
        }
    }

    private static Lang.Language priv_hoe() {
        try {
            if (Files.exists(PATH)) {
                String s = Files.readString(PATH, StandardCharsets.UTF_8).trim();
                if (s.equalsIgnoreCase("EN") || s.equalsIgnoreCase("ENGLISH")) {
                    return Lang.Language.ENGLISH;
                }
            }
        } catch (Exception var1) {
        }

        return Lang.Language.RUSSIAN;
    }

    private static void priv_koe() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, language == Lang.Language.ENGLISH ? "EN" : "RU", StandardCharsets.UTF_8);
        } catch (Exception var1) {
        }
    }

    public static boolean isEnglish() {
        return language == Lang.Language.ENGLISH;
    }

    public static void toggle() {
        setLanguage(language == Lang.Language.ENGLISH ? Lang.Language.RUSSIAN : Lang.Language.ENGLISH);
    }

    @Environment(EnvType.CLIENT)
    public static enum Language {
        RUSSIAN,
        ENGLISH;
    }
}
