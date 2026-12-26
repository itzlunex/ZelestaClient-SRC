package zelesta.topka.other.utils.render;

import java.util.HashMap;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;

@Environment(EnvType.CLIENT)
public final class ColorFormatUtil {
    public static final Pattern PATTERN = Pattern.compile("\\$\\{(rgba|rgb)\\((\\d{1,3}),(\\d{1,3}),(\\d{1,3})(?:,(\\d{1,3}))?\\)}|\\$\\{reset}", 2);
    private static final HashMap<String, String> HASH_MAP = new HashMap<>();

    private ColorFormatUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String reset() {
        return "${reset}";
    }

    public static String get(String var0) {
        if (var0 == null || var0.isEmpty()) {
            return var0;
        } else if (var0.indexOf("${") < 0) {
            return var0;
        } else {
            String s = var0;

            for (Entry entry : HASH_MAP.entrySet()) {
                s = s.replace((CharSequence)entry.getKey(), (CharSequence)entry.getValue());
            }

            return s;
        }
    }

    public static String removeFormatting(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            return var0.indexOf("${") < 0 ? var0 : PATTERN.matcher(var0).replaceAll("");
        } else {
            return var0;
        }
    }

    public static String stripForWidth(String var0) {
        return var0 != null && !var0.isEmpty() ? removeFormatting(get(var0)) : var0;
    }

    public static String replaceColor(String var0, int var1, int var2, int var3) {
        return PATTERN.matcher(var0).replaceAll(Matcher.quoteReplacement(getColor(var1, var2, var3)));
    }

    public static String replaceColor(String var0, int var1, int var2, int var3, int var4) {
        return PATTERN.matcher(var0).replaceAll(Matcher.quoteReplacement(getColor(var1, var2, var3, var4)));
    }

    public static int overColor(int var0, int var1, float var2) {
        return ColorUtil.overCol(var0, var1, var2);
    }

    public static String typeRGBA() {
        return "rgba";
    }

    public static ColorFormatUtil.ParseTag parseTag(String var0, int var1, int var2) {
        if (var0 == null || var1 < 0 || var1 >= var0.length() - 1) {
            return null;
        } else if (var0.charAt(var1) == '$' && var0.charAt(var1 + 1) == '{') {
            Matcher matcher = PATTERN.matcher(var0);
            if (!matcher.find(var1) || matcher.start() != var1) {
                return null;
            } else if (matcher.group().equalsIgnoreCase(reset())) {
                return new ColorFormatUtil.ParseTag(var2, matcher.end() - var1);
            } else {
                String s = matcher.group(1).toLowerCase();
                int i = priv_iqz(Integer.parseInt(matcher.group(2)));
                int j = priv_iqz(Integer.parseInt(matcher.group(3)));
                int k = priv_iqz(Integer.parseInt(matcher.group(4)));
                int l = s.equals(typeRGBA()) && matcher.group(5) != null ? priv_iqz(Integer.parseInt(matcher.group(5))) : ColorUtil.alpha(var2);
                return new ColorFormatUtil.ParseTag(ColorUtil.getColor(i, j, k, l), matcher.end() - var1);
            }
        } else {
            return null;
        }
    }

    public static Text gradient(String var0) {
        MutableText mutabletext = Text.empty();

        for (int i = 0; i < var0.length(); i++) {
            int j = ColorUtil.fade(i);
            mutabletext.append(Text.literal(String.valueOf(var0.charAt(i))).styled(var1x -> var1x.withColor(j)));
        }

        return mutabletext;
    }

    private static int priv_iqz(int var0) {
        return Math.max(0, Math.min(255, var0));
    }

    public static String typeRGB() {
        return "rgb";
    }

    public static String getColor(int var0) {
        return getColor(ColorUtil.red(var0), ColorUtil.green(var0), ColorUtil.blue(var0), ColorUtil.alpha(var0));
    }

    public static String getColor(int var0, int var1, int var2) {
        return "${rgb(" + var0 + "," + var1 + "," + var2 + ")}";
    }

    public static String getColor(int var0, int var1, int var2, int var3) {
        return "${rgba(" + var0 + "," + var1 + "," + var2 + "," + var3 + ")}";
    }

    static {
        HASH_MAP.put("${black}", Formatting.BLACK.toString());
        HASH_MAP.put("${dark_blue}", Formatting.DARK_BLUE.toString());
        HASH_MAP.put("${dark_green}", Formatting.DARK_GREEN.toString());
        HASH_MAP.put("${dark_aqua}", Formatting.DARK_AQUA.toString());
        HASH_MAP.put("${dark_red}", Formatting.DARK_RED.toString());
        HASH_MAP.put("${dark_purple}", Formatting.DARK_PURPLE.toString());
        HASH_MAP.put("${orange}", Formatting.GOLD.toString());
        HASH_MAP.put("${gray}", Formatting.GRAY.toString());
        HASH_MAP.put("${dark_gray}", Formatting.DARK_GRAY.toString());
        HASH_MAP.put("${blue}", Formatting.BLUE.toString());
        HASH_MAP.put("${green}", Formatting.GREEN.toString());
        HASH_MAP.put("${aqua}", Formatting.AQUA.toString());
        HASH_MAP.put("${red}", Formatting.RED.toString());
        HASH_MAP.put("${purple}", Formatting.LIGHT_PURPLE.toString());
        HASH_MAP.put("${yellow}", Formatting.YELLOW.toString());
        HASH_MAP.put("${white}", Formatting.WHITE.toString());
        HASH_MAP.put("${bold}", Formatting.BOLD.toString());
        HASH_MAP.put("${reset}", Formatting.RESET.toString());
    }

    @Environment(EnvType.CLIENT)
    public static record ParseTag(int color, int length) {
    }
}
