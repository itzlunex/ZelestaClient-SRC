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

    public static String get(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        } else if (text.indexOf("${") < 0) {
            return text;
        } else {
            String text2 = text;

            for (Entry entry : HASH_MAP.entrySet()) {
                text2 = text2.replace((CharSequence)entry.getKey(), (CharSequence)entry.getValue());
            }

            return text2;
        }
    }

    public static String removeFormatting(String text) {
        if (text != null && !text.isEmpty()) {
            return text.indexOf("${") < 0 ? text : PATTERN.matcher(text).replaceAll("");
        } else {
            return text;
        }
    }

    public static String stripForWidth(String text) {
        return text != null && !text.isEmpty() ? removeFormatting(get(text)) : text;
    }

    public static String replaceColor(String text, int var1, int var2, int var3) {
        return PATTERN.matcher(text).replaceAll(Matcher.quoteReplacement(getColor(var1, var2, var3)));
    }

    public static String replaceColor(String text, int var1, int var2, int var3, int var4) {
        return PATTERN.matcher(text).replaceAll(Matcher.quoteReplacement(getColor(var1, var2, var3, var4)));
    }

    public static int overColor(int from, int to, float progress) {
        return ColorUtil.overCol(from, to, progress);
    }

    public static String typeRGBA() {
        return "rgba";
    }

    public static ColorFormatUtil.ParseTag parseTag(String text, int var1, int color) {
        if (text == null || var1 < 0 || var1 >= text.length() - 1) {
            return null;
        } else if (text.charAt(var1) == '$' && text.charAt(var1 + 1) == '{') {
            Matcher matcher = PATTERN.matcher(text);
            if (!matcher.find(var1) || matcher.start() != var1) {
                return null;
            } else if (matcher.group().equalsIgnoreCase(reset())) {
                return new ColorFormatUtil.ParseTag(color, matcher.end() - var1);
            } else {
                String s = matcher.group(1).toLowerCase();
                int red = clampByte(Integer.parseInt(matcher.group(2)));
                int green = clampByte(Integer.parseInt(matcher.group(3)));
                int blue = clampByte(Integer.parseInt(matcher.group(4)));
                int alpha = s.equals(typeRGBA()) && matcher.group(5) != null ? clampByte(Integer.parseInt(matcher.group(5))) : ColorUtil.alpha(color);
                return new ColorFormatUtil.ParseTag(ColorUtil.getColor(red, green, blue, alpha), matcher.end() - var1);
            }
        } else {
            return null;
        }
    }

    public static Text gradient(String text) {
        MutableText text2 = Text.empty();

        for (int colorIndex = 0; colorIndex < text.length(); colorIndex++) {
            int j = ColorUtil.fade(colorIndex);
            text2.append(Text.literal(String.valueOf(text.charAt(colorIndex))).styled(style -> style.withColor(j)));
        }

        return text2;
    }

    private static int clampByte(int var0) {
        return Math.max(0, Math.min(255, var0));
    }

    public static String typeRGB() {
        return "rgb";
    }

    public static String getColor(int color) {
        return getColor(ColorUtil.red(color), ColorUtil.green(color), ColorUtil.blue(color), ColorUtil.alpha(color));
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
