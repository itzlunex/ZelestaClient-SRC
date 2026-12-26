package zelesta.topka.other.theme;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThemePalette {
    public static final int ACCENT = 0;
    public static final int BACKGROUND = 1;
    public static final int OUTLINE = 2;
    public static final int TEXT = 3;
    public static final int TEXT2 = 4;
    public static final int ELEMENT = 5;
    public static final int SEPARATOR = 6;
    public static final int LIGHT_BG = 7;
    public static final int COLOR_COUNT = 8;
    public static final String[] NAMES = new String[]{
        "Visual color", "Background color", "Outline", "Light text", "Dark text", "HUD color", "Separator color", "Light background color"
    };
    public static final int OPACITY = 0;
    public static final int BLUR = 1;
    public static final String[] SLIDER_NAMES = new String[]{"Opacity", "Blur strength"};
    public static final float[] SLIDER_MIN = new float[]{0.1F, 0.0F};
    public static final float[] SLIDER_MAX = new float[]{1.0F, 6.0F};
    public static final float[] SLIDER_DEF = new float[]{1.0F, 0.0F};
    public static final float[] SLIDER_STEP = new float[]{0.0F, 1.0F};
    public static final int SHADOW = 0;
    public static final int DISTORTION = 1;
    public static final String[] BOOL_NAMES = new String[]{"Shadow effect", "Distortion effect"};
    public static final boolean[] BOOL_DEF = new boolean[]{true, false};
    public String name;
    public final int[] colors = new int[8];
    public final float[] sliders = new float[2];
    public final boolean[] booleans = new boolean[BOOL_NAMES.length];
    public boolean builtin = false;

    public ThemePalette(String var1) {
        this.name = var1;
        this.colors[0] = -1;
        this.colors[1] = -15856110;
        this.colors[2] = -1;
        this.colors[3] = -1;
        this.colors[4] = -1;
        this.colors[5] = -1;
        this.colors[6] = -1;
        this.colors[7] = -15066592;
        System.arraycopy(SLIDER_DEF, 0, this.sliders, 0, this.sliders.length);
        System.arraycopy(BOOL_DEF, 0, this.booleans, 0, this.booleans.length);
    }

    public int get(int var1) {
        return this.colors[var1];
    }

    public void set(int var1, int var2) {
        this.colors[var1] = var2;
    }

    public ThemePalette copy(String var1) {
        ThemePalette themepalette = new ThemePalette(var1);
        System.arraycopy(this.colors, 0, themepalette.colors, 0, 8);
        System.arraycopy(this.sliders, 0, themepalette.sliders, 0, this.sliders.length);
        System.arraycopy(this.booleans, 0, themepalette.booleans, 0, this.booleans.length);
        return themepalette;
    }

    public static int rgb(int var0, int var1, int var2) {
        return 0xFF000000 | (var0 & 0xFF) << 16 | (var1 & 0xFF) << 8 | var2 & 0xFF;
    }

    public void setBool(int var1, boolean var2) {
        this.booleans[var1] = var2;
    }

    public void setSlider(int var1, float var2) {
        this.sliders[var1] = priv_bbqw(var1, var2);
    }

    public float getSlider(int var1) {
        return priv_bbqw(var1, this.sliders[var1]);
    }

    private static float priv_bbqw(int var0, float var1) {
        float f = SLIDER_STEP[var0];
        if (f > 0.0F) {
            var1 = (float)Math.round(var1 / f) * f;
        }

        if (var1 < SLIDER_MIN[var0]) {
            return SLIDER_MIN[var0];
        } else {
            return var1 > SLIDER_MAX[var0] ? SLIDER_MAX[var0] : var1;
        }
    }

    public boolean getBool(int var1) {
        return this.booleans[var1];
    }
}
