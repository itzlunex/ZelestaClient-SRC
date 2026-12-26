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

    public static void setMode(ThemeColors.Mode var0) {
        if (var0 != null) {
            mode = var0;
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

    public static void fromJson(JsonObject var0) {
        if (var0 != null) {
            JsonElement jsonelement = priv_lqx(var0, "Mode", "mode");
            if (jsonelement != null) {
                setMode(ThemeColors.Mode.parse(jsonelement.getAsString()));
            }

            JsonElement jsonelement1 = priv_lqx(var0, "Color 1", "color1");
            if (jsonelement1 != null) {
                color1 = ColorUtil.parseColor(jsonelement1);
            }

            JsonElement jsonelement2 = priv_lqx(var0, "Color 2", "color2");
            if (jsonelement2 != null) {
                color2 = ColorUtil.parseColor(jsonelement2);
            }

            JsonElement jsonelement3 = priv_lqx(var0, "Speed", "speed");
            if (jsonelement3 != null) {
                setSpeed(jsonelement3.getAsFloat());
            }

            JsonElement jsonelement4 = priv_lqx(var0, "Flow", "flow");
            if (jsonelement4 != null) {
                setFlow(ThemeColors.Flow.parse(jsonelement4.getAsString()));
            }
        }
    }

    public static JsonObject toJson() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("Mode", mode.display);
        jsonobject.addProperty("Color 1", ColorUtil.hex(color1));
        jsonobject.addProperty("Color 2", ColorUtil.hex(color2));
        jsonobject.addProperty("Speed", speed);
        jsonobject.addProperty("Flow", flow.display);
        return jsonobject;
    }

    public static boolean staticGradient() {
        return mode == ThemeColors.Mode.TWO_COLORS && flow == ThemeColors.Flow.STATIC;
    }

    public static void applyPreset(Theme var0) {
        if (var0 != null) {
            if (var0 == Theme.RAINBOW) {
                mode = ThemeColors.Mode.RAINBOW;
            } else {
                mode = ThemeColors.Mode.ONE_COLOR;
                color1 = var0.getClient();
                switch (var0) {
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
        return priv_wqx(var0, ThemeColors.Flow.SHIFTING);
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

    public static void setColor1(int var0) {
        color1 = var0;
    }

    public static void setColor2(int var0) {
        color2 = var0;
    }

    private static int priv_wqx(long var0, ThemeColors.Flow var2) {
        if (mode == ThemeColors.Mode.RAINBOW) {
            return ColorUtil.getGlobalRainbow(1.0F, var0);
        } else if (mode == ThemeColors.Mode.TWO_COLORS) {
            int i = (int)(18.0F / speed);
            int j = (int)(var0 / (long)Math.max(1, i));
            if (var2 == ThemeColors.Flow.STATIC) {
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

    public static void setSpeed(float var0) {
        speed = Math.max(0.2F, Math.min(var0, 3.0F));
    }

    public static int secondary() {
        return switch (mode) {
            case ONE_COLOR -> color1;
            case TWO_COLORS -> color2;
            case RAINBOW -> accentAt(1500L);
        };
    }

    private static JsonElement priv_lqx(JsonObject var0, String var1, String var2) {
        if (var0.has(var1)) {
            return var0.get(var1);
        } else {
            return var0.has(var2) ? var0.get(var2) : null;
        }
    }

    public static void setFlow(ThemeColors.Flow var0) {
        if (var0 != null) {
            flow = var0;
        }
    }

    public static int accentAt(long var0) {
        return priv_wqx(var0, flow);
    }

    public static ThemeColors.Flow getFlow() {
        return flow;
    }

    @Environment(EnvType.CLIENT)
    public static enum Flow {
        SHIFTING("Shifting"),
        STATIC("Static");

        public final String display;

        private Flow(String var3) {
            this.display = var3;
        }

        public static ThemeColors.Flow parse(String var0) {
            if (var0 == null) {
                return null;
            } else {
                String s = var0.trim();

                for (ThemeColors.Flow themecolors$flow : values()) {
                    if (themecolors$flow.name().equalsIgnoreCase(s) || themecolors$flow.display.equalsIgnoreCase(s)) {
                        return themecolors$flow;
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

        private Mode(String var3) {
            this.display = var3;
        }

        public static ThemeColors.Mode parse(String var0) {
            if (var0 == null) {
                return null;
            } else {
                String s = var0.trim();

                for (ThemeColors.Mode themecolors$mode : values()) {
                    if (themecolors$mode.name().equalsIgnoreCase(s) || themecolors$mode.display.equalsIgnoreCase(s)) {
                        return themecolors$mode;
                    }
                }

                return !s.equalsIgnoreCase("THREE_COLORS")
                        && !s.equalsIgnoreCase("FOUR_COLORS")
                        && !s.equalsIgnoreCase("3 Colors")
                        && !s.equalsIgnoreCase("4 Colors")
                    ? null
                    : TWO_COLORS;
            }
        }
    }
}
