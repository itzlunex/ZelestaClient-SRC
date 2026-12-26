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

    public ThemePalette(String name) {
        this.name = name;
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

    public ThemePalette copy(String name) {
        ThemePalette themePalette = new ThemePalette(name);
        System.arraycopy(this.colors, 0, themePalette.colors, 0, 8);
        System.arraycopy(this.sliders, 0, themePalette.sliders, 0, this.sliders.length);
        System.arraycopy(this.booleans, 0, themePalette.booleans, 0, this.booleans.length);
        return themePalette;
    }

    public static int rgb(int red, int green, int blue) {
        return 0xFF000000 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }

    public void setBool(int var1, boolean var2) {
        this.booleans[var1] = var2;
    }

    public void setSlider(int var1, float slider) {
        this.sliders[var1] = clampSlider(var1, slider);
    }

    public float getSlider(int var1) {
        return clampSlider(var1, this.sliders[var1]);
    }

    private static float clampSlider(int var0, float slider) {
        float f = SLIDER_STEP[var0];
        if (f > 0.0F) {
            slider = (float)Math.round(slider / f) * f;
        }

        if (slider < SLIDER_MIN[var0]) {
            return SLIDER_MIN[var0];
        } else {
            return slider > SLIDER_MAX[var0] ? SLIDER_MAX[var0] : slider;
        }
    }

    public boolean getBool(int var1) {
        return this.booleans[var1];
    }
}
