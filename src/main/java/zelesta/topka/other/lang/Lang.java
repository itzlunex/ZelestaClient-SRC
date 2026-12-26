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
    private static Lang.Language language = loadLanguage();

    private Lang() {
    }

    public static void init() {
        PrintStream out = System.out;
        int j = MAP.size();
        String tag = tag();
        out.println("[Lang] translations in dictionary: " + j + ", language: " + tag);
    }

    public static String pick(String text, String text2) {
        return language == Lang.Language.ENGLISH ? text2 : text;
    }

    public static Lang.Language getLanguage() {
        return language;
    }

    public static String tr(String text) {
        if (text != null && language == Lang.Language.ENGLISH) {
            String s = MAP.get(text);
            return s != null ? s : text;
        } else {
            return text;
        }
    }

    public static String tag() {
        return language == Lang.Language.ENGLISH ? "EN" : "RU";
    }

    public static void setLanguage(Lang.Language language2) {
        if (language2 != null && language2 != language) {
            language = language2;
            saveLanguage();
        }
    }

    private static Lang.Language loadLanguage() {
        try {
            if (Files.exists(PATH)) {
                String s = Files.readString(PATH, StandardCharsets.UTF_8).trim();
                if (s.equalsIgnoreCase("EN") || s.equalsIgnoreCase("ENGLISH")) {
                    return Lang.Language.ENGLISH;
                }
            }
        } catch (Exception exception) {
        }

        return Lang.Language.RUSSIAN;
    }

    private static void saveLanguage() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, language == Lang.Language.ENGLISH ? "EN" : "RU", StandardCharsets.UTF_8);
        } catch (Exception exception) {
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
