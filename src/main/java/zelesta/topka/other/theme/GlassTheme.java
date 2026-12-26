package zelesta.topka.other.theme;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class GlassTheme {
    private GlassTheme() {
    }

    public static boolean getShadow() {
        return ThemeStorage.get().getActive().getBool(0);
    }

    public static boolean getDistortion() {
        return ThemeStorage.get().getActive().getBool(1);
    }

    public static int getSeparatorColor() {
        return ColorUtil.getColor(255, 0.1F);
    }

    public static int getSeparatorColor(float factor) {
        return ColorUtil.multAlpha(ThemeStorage.get().getActive().get(6), factor);
    }

    public static int getOutlineColor(float factor) {
        return ColorUtil.multAlpha(ThemeStorage.get().getActive().get(2), factor);
    }

    public static int getOutlineColor() {
        return ThemeStorage.get().getActive().get(2);
    }

    public static int getDarkTextColor(float alpha) {
        return ColorUtil.replAlpha(ThemeStorage.get().getActive().get(4), alpha);
    }

    public static int getDarkTextColor() {
        return ColorUtil.getColor(175);
    }

    public static int getTextColor(float alpha) {
        return ColorUtil.replAlpha(ThemeStorage.get().getActive().get(3), alpha);
    }

    public static int getTextColor() {
        return ColorUtil.getColor(255);
    }

    public static int getLightBackgroundColor() {
        return ThemeStorage.get().getActive().get(7);
    }

    public static int getLightBackgroundColor(float factor) {
        return ColorUtil.multAlpha(ThemeStorage.get().getActive().get(7), factor);
    }

    public static int getVisualColor() {
        return ColorUtil.client();
    }

    public static int getBackgroundColor(float alpha) {
        return ColorUtil.replAlpha(ThemeStorage.get().getActive().get(1), alpha);
    }

    public static int getBackgroundColor() {
        return ThemeStorage.get().getActive().get(1);
    }

    public static int getHudColor() {
        return ThemeColors.currentAccent();
    }

    public static int getHudColor(float alpha) {
        return ColorUtil.replAlpha(ThemeColors.currentAccent(), alpha);
    }

    public static float getOpacity() {
        return ThemeStorage.get().getActive().getSlider(0);
    }

    public static int getBlur() {
        return Math.round(ThemeStorage.get().getActive().getSlider(1));
    }

    public static int byIndex(int var0) {
        return ThemeStorage.get().getActive().get(var0);
    }
}
