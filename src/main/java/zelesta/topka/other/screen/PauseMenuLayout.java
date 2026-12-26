package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.screen.Screen;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Shadow;
import zelesta.hud.render.font.Fonts;
import zelesta.hud.render.font.MsdfFont;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class PauseMenuLayout {
    private static final Font FONT = FontRegistry.sf_bold;
    private static final Font FONT_2 = FontRegistry.sf_medium;
    private static final float FLOAT_VALUE = 40.0F;
    private static final float FLOAT_VALUE_2 = 18.0F;
    private static final float FLOAT_VALUE_3 = 30.0F;
    private static final float FLOAT_VALUE_4 = 16.0F;
    private static final Shadow SHADOW = Shadow.soft(1711276032, 14.0F, 3.0F);
    private static final float FLOAT_VALUE_5 = 10.0F;
    private static final float FLOAT_VALUE_6 = 17.0F;
    private static final int INT_VALUE = -1;
    private static final int INT_VALUE_2 = -38037;
    private static final Map<String, Integer> MAP = Map.ofEntries(
        Map.entry("menu.returnToGame", 57660),
        Map.entry("menu.options", 57684),
        Map.entry("modmenu.title", 57641),
        Map.entry("menu.shareToLan", 57774),
        Map.entry("menu.server_links", 57576),
        Map.entry("menu.returnToMenu", 57664),
        Map.entry("menu.disconnect", 57664)
    );
    private final List<PauseMenuLayout.Data_bx> list = new ArrayList<>();
    private final float[] floatValues;
    private final long measuringTimeNano = Util.getMeasuringTimeNano();
    private long measuringTimeNano2 = this.measuringTimeNano;
    private float floatValue;

    private PauseMenuLayout(Screen screen) {
        for (Element widget : screen.children()) {
            if (widget instanceof PressableWidget) {
                PressableWidget widget2 = (PressableWidget)widget;
                String s = translationKey(widget2);
                Integer icon = MAP.get(s);
                if (icon == null) {
                    widget2.visible = false;
                } else {
                    this.list.add(new PauseMenuLayout.Data_bx(widget2, icon, "menu.returnToMenu".equals(s) || "menu.disconnect".equals(s)));
                }
            }
        }

        this.floatValues = new float[this.list.size()];
        this.layoutButtons(screen);
    }

    public static PauseMenuLayout of(Screen screen) {
        return new PauseMenuLayout(screen);
    }

    private static String translationKey(PressableWidget widget) {
        return widget.getMessage().getContent() instanceof TranslatableTextContent translatableTextContent ? translatableTextContent.getKey() : "";
    }

    private void layoutButtons(Screen screen) {
        int i = Math.max(1, (int)(((float)screen.width - 32.0F + 18.0F) / 58.0F));
        int j = Math.max(1, (this.list.size() + i - 1) / i);
        int k = (this.list.size() + j - 1) / j;
        float f = (float)j * 40.0F + (float)(j - 1) * 30.0F;
        float f1 = ((float)screen.height - f) / 2.0F;
        this.floatValue = f1 - 44.0F;

        for (int l = 0; l < this.list.size(); l++) {
            int i1 = l / k;
            int j1 = Math.min(k, this.list.size() - i1 * k);
            float f2 = (float)j1 * 40.0F + (float)(j1 - 1) * 18.0F;
            float f3 = ((float)screen.width - f2) / 2.0F + (float)(l % k) * 58.0F;
            float f4 = f1 + (float)i1 * 70.0F;
            PressableWidget pressableWidget = this.list.get(l).widget();
            pressableWidget.setDimensionsAndPosition(40, 40, Math.round(f3), Math.round(f4));
        }
    }

    public void render(Screen screen, DrawContext context, int var3, int var4) {
        long measuringTimeNano = Util.getMeasuringTimeNano();
        float clamped = MathHelper.clamp((float)(measuringTimeNano - this.measuringTimeNano2) / 1.0E9F, 0.0F, 0.1F);
        this.measuringTimeNano2 = measuringTimeNano;
        float alpha = MainMenuScreen.easeOut(MathHelper.clamp((float)(measuringTimeNano - this.measuringTimeNano) / 4.6E8F, 0.0F, 1.0F));
        int client = ColorUtil.client();
        MsdfFont textures = Fonts.textures();
        Render2D.beginGuiOverlay();
        Draw.rect(0.0F, 0.0F, (float)screen.width, (float)screen.height, MainMenuScreen.fade(-1945630708, alpha));
        FONT.drawCentered(screen.getTitle().getString(), (float)screen.width / 2.0F, this.floatValue, 17.0F, MainMenuScreen.fade(-1, alpha));

        for (int k = 0; k < this.list.size(); k++) {
            PauseMenuLayout.Data_bx data = this.list.get(k);
            PressableWidget pressableWidget = data.widget();
            MainMenuScreen.Box box = new MainMenuScreen.Box(
                (float)pressableWidget.getX(),
                (float)pressableWidget.getY(),
                (float)pressableWidget.getWidth(),
                (float)pressableWidget.getHeight()
            );
            boolean flag = pressableWidget.active && box.contains((double)var3, (double)var4);
            this.floatValues[k] = MainMenuScreen.approach(this.floatValues[k], flag ? 1.0F : 0.0F, clamped, 14.0F);
            float progress = this.floatValues[k];
            int client2 = data.exit() ? -38037 : client;
            float alpha2 = alpha * (pressableWidget.active ? 1.0F : 0.4F);
            float radius = box.w() / 2.0F;
            float x = box.x() + radius;
            float y = box.y() + radius;
            float f7 = 1.0F + 0.06F * progress;
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(x, y);
            context.getMatrices().scale(f7, f7);
            context.getMatrices().translate(-x, -y);
            Corners corners = Corners.round(radius);
            HudDraw.shadow(context, box.x(), box.y(), box.w(), box.h(), corners, SHADOW, alpha2);
            int i1 = ColorUtil.interpolateColor(-652995044, -434298839, progress);
            HudDraw.fill(context, box.x(), box.y(), box.w(), box.h(), corners, i1, i1, i1, i1, alpha2);
            int color = ColorUtil.interpolateColor(536870911, ColorUtil.replAlpha(client2, 0.7F), progress);
            HudDraw.border(context, box.x(), box.y(), box.w(), box.h(), corners, 1.0F, color, alpha2);
            int to = MainMenuScreen.fade(ColorUtil.interpolateColor(data.exit() ? -29556 : -218103809, client2, progress), alpha2);
            if (textures != null) {
                textures.drawIcon(context, data.icon(), x, y, 16.0F, to);
            }

            context.getMatrices().popMatrix();
            if (progress > 0.01F) {
                FONT_2.drawCentered(
                    pressableWidget.getMessage().getString(),
                    box.x() + radius,
                    box.y() + box.h() + 9.0F,
                    10.0F,
                    MainMenuScreen.fade(ColorUtil.interpolateColor(-1, client2, 0.6F), alpha2 * progress)
                );
            }
        }

        Render2D.endGuiOverlay();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bx(PressableWidget widget, int icon, boolean exit) {
    }
}
