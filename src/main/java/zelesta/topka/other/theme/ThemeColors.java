package zelesta.topka.other.theme;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Theme;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class ThemeColors {
    public static final int DEFAULT_COLOR1 = -2985473;
    public static final int DEFAULT_COLOR2 = -9321217;
    public static final int START_COLOR1 = -4806145;
    public static final int START_COLOR2 = -5197648;
    private static ThemeColors.Mode mode = ThemeColors.Mode.ONE_COLOR;
    private static int color1 = -4806145;
    private static int color2 = -5197648;
    private static float speed = 1.0F;
    private static ThemeColors.Flow flow = ThemeColors.Flow.SHIFTING;

    private ThemeColors() {
    }

    public static void setMode(ThemeColors.Mode mode2) {
        if (mode2 != null) {
            mode = mode2;
        }
    }

    public static ThemeColors.Mode getMode() {
        return mode;
    }

    public static int primary() {
        return mode == ThemeColors.Mode.RAINBOW ? accentAt(0L) : color1;
    }

    public static int currentAccent() {
        return accentAt(0L);
    }

    public static void fromJson(JsonObject themeState) {
        if (themeState != null) {
            JsonElement jsonElement = firstPresent(themeState, "Mode", "mode");
            if (jsonElement != null) {
                setMode(ThemeColors.Mode.parse(jsonElement.getAsString()));
            }

            JsonElement jsonElement2 = firstPresent(themeState, "Color 1", "color1");
            if (jsonElement2 != null) {
                color1 = ColorUtil.parseColor(jsonElement2);
            }

            JsonElement jsonElement3 = firstPresent(themeState, "Color 2", "color2");
            if (jsonElement3 != null) {
                color2 = ColorUtil.parseColor(jsonElement3);
            }

            JsonElement jsonElement4 = firstPresent(themeState, "Speed", "speed");
            if (jsonElement4 != null) {
                setSpeed(jsonElement4.getAsFloat());
            }

            JsonElement jsonElement5 = firstPresent(themeState, "Flow", "flow");
            if (jsonElement5 != null) {
                setFlow(ThemeColors.Flow.parse(jsonElement5.getAsString()));
            }
        }
    }

    public static JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("Mode", mode.display);
        json.addProperty("Color 1", ColorUtil.hex(color1));
        json.addProperty("Color 2", ColorUtil.hex(color2));
        json.addProperty("Speed", speed);
        json.addProperty("Flow", flow.display);
        return json;
    }

    public static boolean staticGradient() {
        return mode == ThemeColors.Mode.TWO_COLORS && flow == ThemeColors.Flow.STATIC;
    }

    public static void applyPreset(Theme theme) {
        if (theme != null) {
            if (theme == Theme.RAINBOW) {
                mode = ThemeColors.Mode.RAINBOW;
            } else {
                mode = ThemeColors.Mode.ONE_COLOR;
                color1 = theme.getClient();
                switch (theme) {
                    case NIGHT:
                        color2 = -6255617;
                        break;
                    case AKAR:
                        color2 = -43691;
                        break;
                    case VIOLKA:
                        color2 = -2603798;
                        break;
                    case TOXIS:
                        color2 = -11141237;
                        break;
                    case Purple:
                        color2 = -6273814;
                        break;
                    case White:
                        color2 = -5197648;
                }
            }
        }
    }

    public static int visualAccentAt(long var0) {
        return colorAt(var0, ThemeColors.Flow.SHIFTING);
    }

    public static int getColor2() {
        return color2;
    }

    public static int getColor1() {
        return color1;
    }

    public static float getSpeed() {
        return speed;
    }

    public static void setColor1(int color2) {
        color1 = color2;
    }

    public static void setColor2(int color3) {
        color2 = color3;
    }

    private static int colorAt(long var0, ThemeColors.Flow shifting) {
        if (mode == ThemeColors.Mode.RAINBOW) {
            return ColorUtil.getGlobalRainbow(1.0F, var0);
        } else if (mode == ThemeColors.Mode.TWO_COLORS) {
            int i = (int)(18.0F / speed);
            int j = (int)(var0 / (long)Math.max(1, i));
            if (shifting == ThemeColors.Flow.STATIC) {
                int k = Math.floorMod(j, 360);
                k = (k >= 180 ? 360 - k : k) * 2;
                return ColorUtil.interpolateColor(color1, color2, (float)k / 360.0F, false);
            } else {
                return ColorUtil.interpolateColorsBackAndForth(i, j, color1, color2, false);
            }
        } else {
            return color1;
        }
    }

    public static void setSpeed(float speed2) {
        speed = Math.max(0.2F, Math.min(speed2, 3.0F));
    }

    public static int secondary() {
        return switch (mode) {
            case ONE_COLOR -> color1;
            case TWO_COLORS -> color2;
            case RAINBOW -> accentAt(1500L);
        };
    }

    private static JsonElement firstPresent(JsonObject themeState, String text, String text2) {
        if (themeState.has(text)) {
            return themeState.get(text);
        } else {
            return themeState.has(text2) ? themeState.get(text2) : null;
        }
    }

    public static void setFlow(ThemeColors.Flow flow2) {
        if (flow2 != null) {
            flow = flow2;
        }
    }

    public static int accentAt(long var0) {
        return colorAt(var0, flow);
    }

    public static ThemeColors.Flow getFlow() {
        return flow;
    }

    @Environment(EnvType.CLIENT)
    public static enum Flow {
        SHIFTING("Shifting"),
        STATIC("Static");

        public final String display;

        private Flow(String display) {
            this.display = display;
        }

        public static ThemeColors.Flow parse(String text) {
            if (text == null) {
                return null;
            } else {
                String s = text.trim();

                for (ThemeColors.Flow flow : values()) {
                    if (flow.name().equalsIgnoreCase(s) || flow.display.equalsIgnoreCase(s)) {
                        return flow;
                    }
                }

                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode {
        ONE_COLOR("1 Color"),
        TWO_COLORS("2 Colors"),
        RAINBOW("Rainbow");

        public final String display;

        private Mode(String display) {
            this.display = display;
        }

        public static ThemeColors.Mode parse(String mode) {
            if (mode == null) {
                return null;
            } else {
                String mode2 = mode.trim();

                for (ThemeColors.Mode mode3 : values()) {
                    if (mode3.name().equalsIgnoreCase(mode2) || mode3.display.equalsIgnoreCase(mode2)) {
                        return mode3;
                    }
                }

                return !mode2.equalsIgnoreCase("THREE_COLORS")
                        && !mode2.equalsIgnoreCase("FOUR_COLORS")
                        && !mode2.equalsIgnoreCase("3 Colors")
                        && !mode2.equalsIgnoreCase("4 Colors")
                    ? null
                    : TWO_COLORS;
            }
        }
    }
}
