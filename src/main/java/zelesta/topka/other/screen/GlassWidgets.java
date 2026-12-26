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
    private static long lastTime = -4611686018427387904L;
    private static boolean isRestyleEnabled;

    private GlassWidgets() {
    }

    public static boolean enabled() {
        long now = Util.getMeasuringTimeMs();
        if (now - lastTime >= 200L) {
            lastTime = now;
            isRestyleEnabled = isRestyleEnabled();
        }

        return isRestyleEnabled;
    }

    private static boolean isRestyleEnabled() {
        if (!MainMenuScreen.glassUi()) {
            return false;
        } else {
            Panic panic = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(Panic.class) : null;
            return panic == null || !panic.isEnabled();
        }
    }

    private static void drawSurface(
        DrawContext context, float x, float y, float width, float height, float progress, boolean active, float alpha, int from, int to, int var10
    ) {
        Corners corners = Corners.round(Math.min(height * 0.5F, 7.0F));
        int i = active ? ColorUtil.interpolateColor(from, to, progress) : var10;
        HudDraw.fill(context, x, y, width, height, corners, i, i, i, i, alpha);
        int color = active ? ColorUtil.interpolateColor(352321535, ColorUtil.replAlpha(ColorUtil.client(), 0.5F), progress) : 184549375;
        HudDraw.border(context, x, y, width, height, corners, 1.0F, color, alpha);
    }

    public static boolean highlighted(ClickableWidget clickableWidget) {
        return clickableWidget.isHovered() || clickableWidget.isFocused() && MinecraftClient.getInstance().getNavigationType().isKeyboard();
    }

    public static boolean sliderTrack(DrawContext context, float x, float y, float width, float height, float var5, boolean active, float alpha) {
        if (!VanillaScreenRestyle.styled()) {
            return false;
        } else {
            float x2 = x + 11.0F;
            float f1 = x + width - 11.0F;
            float y2 = y + height - 5.5F;
            float clamped = Math.clamp(var5, x2, f1);
            Corners corners = Corners.round(1.0F);
            int client = active ? ColorUtil.client() : 1090519039;
            HudDraw.fill(context, x2, y2, f1 - x2, 2.0F, corners, 587202559, 587202559, 587202559, 587202559, alpha);
            HudDraw.fill(context, x2, y2, clamped - x2, 2.0F, corners, client, client, client, client, alpha);
            int k = active ? -1 : -2130706433;
            HudDraw.fill(context, clamped - 2.5F, y2 + 1.0F - 2.5F, 5.0F, 5.0F, Corners.round(2.5F), k, k, k, k, alpha);
            return true;
        }
    }

    public static void panel(DrawContext context, float x, float y, float width, float height, float progress, boolean active) {
        panel(context, x, y, width, height, progress, active, 1.0F);
    }

    public static void panel(DrawContext context, float x, float y, float width, float height, float progress, boolean active, float alpha) {
        if (!(width <= 1.0F) && !(height <= 1.0F)) {
            if (VanillaScreenRestyle.styled()) {
                drawSurface(context, x, y, width, height, progress, active, alpha, 218103807, 486539263, 117440511);
            } else {
                drawSurface(context, x, y, width, height, progress, active, alpha, -1206774759, -937220301, -1944972263);
            }
        }
    }
}
