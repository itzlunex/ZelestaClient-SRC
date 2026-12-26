package zelesta.topka.other.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import zelesta.engine.Client;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudDraw;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class GlassWidgets {
    private static final float FLOAT_VALUE = 7.0F;
    private static final float FLOAT_VALUE_2 = 11.0F;
    private static final float FLOAT_VALUE_3 = 2.0F;
    private static final float FLOAT_VALUE_4 = 5.0F;
    private static final float FLOAT_VALUE_5 = 5.5F;
    private static final long LONG_VALUE = 200L;
    private static long longValue = -4611686018427387904L;
    private static boolean flag;

    private GlassWidgets() {
    }

    public static boolean enabled() {
        long i = Util.getMeasuringTimeMs();
        if (i - longValue >= 200L) {
            longValue = i;
            flag = priv_yoo();
        }

        return flag;
    }

    private static boolean priv_yoo() {
        if (!MainMenuScreen.glassUi()) {
            return false;
        } else {
            Panic panic = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(Panic.class) : null;
            return panic == null || !panic.isEnabled();
        }
    }

    private static void priv_aaoo(
        DrawContext var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7, int var8, int var9, int var10
    ) {
        Corners corners = Corners.round(Math.min(var4 * 0.5F, 7.0F));
        int i = var6 ? ColorUtil.interpolateColor(var8, var9, var5) : var10;
        HudDraw.fill(var0, var1, var2, var3, var4, corners, i, i, i, i, var7);
        int j = var6 ? ColorUtil.interpolateColor(352321535, ColorUtil.replAlpha(ColorUtil.client(), 0.5F), var5) : 184549375;
        HudDraw.border(var0, var1, var2, var3, var4, corners, 1.0F, j, var7);
    }

    public static boolean highlighted(ClickableWidget var0) {
        return var0.isHovered() || var0.isFocused() && MinecraftClient.getInstance().getNavigationType().isKeyboard();
    }

    public static boolean sliderTrack(DrawContext var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7) {
        if (!VanillaScreenRestyle.styled()) {
            return false;
        } else {
            float f = var1 + 11.0F;
            float f1 = var1 + var3 - 11.0F;
            float f2 = var2 + var4 - 5.5F;
            float f3 = Math.clamp(var5, f, f1);
            Corners corners = Corners.round(1.0F);
            int j = var6 ? ColorUtil.client() : 1090519039;
            HudDraw.fill(var0, f, f2, f1 - f, 2.0F, corners, 587202559, 587202559, 587202559, 587202559, var7);
            HudDraw.fill(var0, f, f2, f3 - f, 2.0F, corners, j, j, j, j, var7);
            int k = var6 ? -1 : -2130706433;
            HudDraw.fill(var0, f3 - 2.5F, f2 + 1.0F - 2.5F, 5.0F, 5.0F, Corners.round(2.5F), k, k, k, k, var7);
            return true;
        }
    }

    public static void panel(DrawContext var0, float var1, float var2, float var3, float var4, float var5, boolean var6) {
        panel(var0, var1, var2, var3, var4, var5, var6, 1.0F);
    }

    public static void panel(DrawContext var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7) {
        if (!(var3 <= 1.0F) && !(var4 <= 1.0F)) {
            if (VanillaScreenRestyle.styled()) {
                priv_aaoo(var0, var1, var2, var3, var4, var5, var6, var7, 218103807, 486539263, 117440511);
            } else {
                priv_aaoo(var0, var1, var2, var3, var4, var5, var6, var7, -1206774759, -937220301, -1944972263);
            }
        }
    }
}
