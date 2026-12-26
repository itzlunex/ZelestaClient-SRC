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
    private final long longValue = Util.getMeasuringTimeNano();
    private long longValue2 = this.longValue;
    private float floatValue;

    private PauseMenuLayout(Screen var1) {
        for (Element element : var1.children()) {
            if (element instanceof PressableWidget) {
                PressableWidget pressablewidget = (PressableWidget)element;
                String s = priv_wpq(pressablewidget);
                Integer integer = MAP.get(s);
                if (integer == null) {
                    pressablewidget.visible = false;
                } else {
                    this.list.add(new PauseMenuLayout.Data_bx(pressablewidget, integer, "menu.returnToMenu".equals(s) || "menu.disconnect".equals(s)));
                }
            }
        }

        this.floatValues = new float[this.list.size()];
        this.priv_lpq(var1);
    }

    public static PauseMenuLayout of(Screen var0) {
        return new PauseMenuLayout(var0);
    }

    private static String priv_wpq(PressableWidget var0) {
        return var0.getMessage().getContent() instanceof TranslatableTextContent translatabletextcontent ? translatabletextcontent.getKey() : "";
    }

    private void priv_lpq(Screen var1) {
        int i = Math.max(1, (int)(((float)var1.width - 32.0F + 18.0F) / 58.0F));
        int j = Math.max(1, (this.list.size() + i - 1) / i);
        int k = (this.list.size() + j - 1) / j;
        float f = (float)j * 40.0F + (float)(j - 1) * 30.0F;
        float f1 = ((float)var1.height - f) / 2.0F;
        this.floatValue = f1 - 44.0F;

        for (int l = 0; l < this.list.size(); l++) {
            int i1 = l / k;
            int j1 = Math.min(k, this.list.size() - i1 * k);
            float f2 = (float)j1 * 40.0F + (float)(j1 - 1) * 18.0F;
            float f3 = ((float)var1.width - f2) / 2.0F + (float)(l % k) * 58.0F;
            float f4 = f1 + (float)i1 * 70.0F;
            PressableWidget pressablewidget = this.list.get(l).widget();
            pressablewidget.setDimensionsAndPosition(40, 40, Math.round(f3), Math.round(f4));
        }
    }

    public void render(Screen var1, DrawContext var2, int var3, int var4) {
        long i = Util.getMeasuringTimeNano();
        float f = MathHelper.clamp((float)(i - this.longValue2) / 1.0E9F, 0.0F, 0.1F);
        this.longValue2 = i;
        float f1 = MainMenuScreen.easeOut(MathHelper.clamp((float)(i - this.longValue) / 4.6E8F, 0.0F, 1.0F));
        int j = ColorUtil.client();
        MsdfFont msdffont = Fonts.textures();
        Render2D.beginGuiOverlay();
        Draw.rect(0.0F, 0.0F, (float)var1.width, (float)var1.height, MainMenuScreen.fade(-1945630708, f1));
        FONT.drawCentered(var1.getTitle().getString(), (float)var1.width / 2.0F, this.floatValue, 17.0F, MainMenuScreen.fade(-1, f1));

        for (int k = 0; k < this.list.size(); k++) {
            PauseMenuLayout.Data_bx pausemenulayout$data_bx = this.list.get(k);
            PressableWidget pressablewidget = pausemenulayout$data_bx.widget();
            MainMenuScreen.Box mainmenuscreen$box = new MainMenuScreen.Box(
                (float)pressablewidget.getX(),
                (float)pressablewidget.getY(),
                (float)pressablewidget.getWidth(),
                (float)pressablewidget.getHeight()
            );
            boolean flag = pressablewidget.active && mainmenuscreen$box.contains((double)var3, (double)var4);
            this.floatValues[k] = MainMenuScreen.approach(this.floatValues[k], flag ? 1.0F : 0.0F, f, 14.0F);
            float f2 = this.floatValues[k];
            int l = pausemenulayout$data_bx.exit() ? -38037 : j;
            float f3 = f1 * (pressablewidget.active ? 1.0F : 0.4F);
            float f4 = mainmenuscreen$box.w() / 2.0F;
            float f5 = mainmenuscreen$box.x() + f4;
            float f6 = mainmenuscreen$box.y() + f4;
            float f7 = 1.0F + 0.06F * f2;
            var2.getMatrices().pushMatrix();
            var2.getMatrices().translate(f5, f6);
            var2.getMatrices().scale(f7, f7);
            var2.getMatrices().translate(-f5, -f6);
            Corners corners = Corners.round(f4);
            HudDraw.shadow(var2, mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), corners, SHADOW, f3);
            int i1 = ColorUtil.interpolateColor(-652995044, -434298839, f2);
            HudDraw.fill(var2, mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), corners, i1, i1, i1, i1, f3);
            int j1 = ColorUtil.interpolateColor(536870911, ColorUtil.replAlpha(l, 0.7F), f2);
            HudDraw.border(var2, mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), corners, 1.0F, j1, f3);
            int k1 = MainMenuScreen.fade(ColorUtil.interpolateColor(pausemenulayout$data_bx.exit() ? -29556 : -218103809, l, f2), f3);
            if (msdffont != null) {
                msdffont.drawIcon(var2, pausemenulayout$data_bx.icon(), f5, f6, 16.0F, k1);
            }

            var2.getMatrices().popMatrix();
            if (f2 > 0.01F) {
                FONT_2.drawCentered(
                    pressablewidget.getMessage().getString(),
                    mainmenuscreen$box.x() + f4,
                    mainmenuscreen$box.y() + mainmenuscreen$box.h() + 9.0F,
                    10.0F,
                    MainMenuScreen.fade(ColorUtil.interpolateColor(-1, l, 0.6F), f3 * f2)
                );
            }
        }

        Render2D.endGuiOverlay();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bx(PressableWidget widget, int icon, boolean exit) {
    }
}
