package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextWidget;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class MenuLayout {
    private static final Font REGULAR = FontRegistry.sf_bold;
    private static final float FLOAT_VALUE = 16.0F;
    private static final float FLOAT_VALUE_2 = 40.0F;
    private static final float FLOAT_VALUE_3 = 560.0F;
    private static final float FLOAT_VALUE_4 = 20.0F;
    private static final float FLOAT_VALUE_5 = 6.0F;
    private static final float FLOAT_VALUE_6 = 8.0F;
    private static final float FLOAT_VALUE_7 = 22.0F;
    private static final int INT_VALUE = 90;
    private static final float FLOAT_VALUE_8 = 200.0F;
    private final List<MenuLayout.Data_dy> list;
    private final List<ClickableWidget> optionWidgets;
    private float current;
    private float target;
    private float floatValue3;
    private long lastTime = System.nanoTime();

    private MenuLayout(List<MenuLayout.Data_dy> list, List<ClickableWidget> optionWidgets) {
        this.list = list;
        this.optionWidgets = optionWidgets;
    }

    public static MenuLayout of(OptionListWidget body) {
        ArrayList list = new ArrayList();
        ArrayList optionWidgets = new ArrayList();

        for (ParentElement parentElement : body.children()) {
            ArrayList widgets = new ArrayList();

            for (Element element : parentElement.children()) {
                if (element instanceof TextWidget textWidget) {
                    list.add(new MenuLayout.Data_dy(textWidget.getMessage().getString(), List.of()));
                } else if (element instanceof ClickableWidget clickableWidget) {
                    widgets.add(clickableWidget);
                }
            }

            if (!widgets.isEmpty()) {
                if (widgets.size() == 1 && (float)((ClickableWidget)widgets.getFirst()).getWidth() < 200.0F && !list.isEmpty()) {
                    MenuLayout.Data_dy data = (MenuLayout.Data_dy)list.getLast();
                    if (data.header() == null
                        && data.widgets().size() == 1
                        && (float)data.widgets().getFirst().getWidth() < 200.0F) {
                        data.widgets().add((ClickableWidget)widgets.getFirst());
                        optionWidgets.addAll(widgets);
                        continue;
                    }
                }

                list.add(new MenuLayout.Data_dy(null, widgets));
                optionWidgets.addAll(widgets);
            }
        }

        return new MenuLayout(list, optionWidgets);
    }

    public List<ClickableWidget> optionWidgets() {
        return this.optionWidgets;
    }

    private static MainMenuScreen.Box panelBox(Screen currentScreen) {
        if (MenuFrame.active(currentScreen)) {
            return new MainMenuScreen.Box(0.0F, 0.0F, (float)currentScreen.width, (float)currentScreen.height);
        } else {
            float w = Math.min((float)currentScreen.width - 32.0F, 560.0F);
            return new MainMenuScreen.Box(((float)currentScreen.width - w) / 2.0F, 16.0F, w, (float)currentScreen.height - 32.0F);
        }
    }

    private static MainMenuScreen.Box contentBox(MainMenuScreen.Box box) {
        return new MainMenuScreen.Box(box.x() + 16.0F, box.y() + 16.0F + 40.0F, box.w() - 32.0F, box.h() - 32.0F - 40.0F);
    }

    public boolean scroll(Screen currentScreen, double var2, double var4, double var6) {
        if (!panelBox(currentScreen).contains(var2, var4)) {
            return false;
        } else {
            this.target = MathHelper.clamp(this.target - (float)var6 * 28.0F, 0.0F, this.floatValue3);
            return true;
        }
    }

    private float layoutWidgets(MainMenuScreen.Box box) {
        float f = box.y() - (float)Math.floor((double)this.current);
        float f1 = f;

        for (MenuLayout.Data_dy data : this.list) {
            if (data.header() != null) {
                f += 22.0F;
            } else {
                int i = data.widgets().size();
                float f2 = (box.w() - 8.0F * (float)(i - 1)) / (float)i;
                float f3 = box.x();

                for (ClickableWidget clickableWidget : data.widgets()) {
                    clickableWidget.setWidth(Math.round(f2));
                    clickableWidget.setPosition(Math.round(f3), Math.round(f));
                    clickableWidget.visible = f + 20.0F > box.y() && f < box.y() + box.h();
                    f3 += f2 + 8.0F;
                }

                f += 26.0F;
            }
        }

        return f - f1 - 6.0F;
    }

    private List<ClickableWidget> clickableWidgets(Screen currentScreen) {
        ArrayList list = new ArrayList();

        for (Element element : currentScreen.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickableWidget = (ClickableWidget)element;
                if (!(clickableWidget instanceof TextWidget) && !this.optionWidgets.contains(clickableWidget)) {
                    list.add(clickableWidget);
                }
            }
        }

        return list;
    }

    public void render(Screen currentScreen, DrawContext context, int var3, int var4, float var5) {
        long now = Util.getMeasuringTimeMs();
        long now2 = System.nanoTime();
        float clamped = MathHelper.clamp((float)(now2 - this.lastTime) / 1.0E9F, 0.0F, 0.1F);
        this.lastTime = now2;
        MainMenuScreen.Box box = panelBox(currentScreen);
        MainMenuScreen.Box box2 = contentBox(box);
        this.current = MainMenuScreen.approach(this.current, this.target, clamped, 16.0F);
        float f1 = this.layoutWidgets(box2);
        this.floatValue3 = Math.max(0.0F, f1 - box2.h());
        this.target = MathHelper.clamp(this.target, 0.0F, this.floatValue3);
        List<ClickableWidget> list = this.clickableWidgets(currentScreen);
        float f2 = box.x() + box.w() - 16.0F;

        for (int k = list.size() - 1; k >= 0; k--) {
            ClickableWidget clickableWidget = list.get(k);
            clickableWidget.setWidth(90);
            f2 -= 90.0F;
            clickableWidget.setPosition(Math.round(f2), Math.round(box.y() + 16.0F));
            f2 -= 6.0F;
        }

        boolean flag = MenuFrame.active(currentScreen);
        float offsetX = flag ? (float)MenuFrame.offsetX() : 0.0F;
        float offsetY = flag ? (float)MenuFrame.offsetY() : 0.0F;
        float scale = flag ? MenuFrame.scale() : 1.0F;
        Render2D.beginGuiOverlay();
        if (!flag) {
            VanillaScreenRestyle.backdrop(currentScreen);
            VanillaScreenRestyle.glassCard(box, 0.58F);
        }

        REGULAR.draw(
            MainMenuScreen.ellipsize(REGULAR, currentScreen.getTitle().getString(), 17.0F, f2 - box.x() - 32.0F),
            offsetX + (box.x() + 16.0F) * scale,
            offsetY + (box.y() + 16.0F + 2.0F) * scale,
            17.0F * scale,
            -1
        );
        RenderStateGuard.enable(
            offsetX + box2.x() * scale, offsetY + box2.y() * scale, box2.w() * scale, box2.h() * scale
        );
        float f5 = box2.y() - this.current;

        for (MenuLayout.Data_dy data : this.list) {
            if (data.header() != null) {
                REGULAR.draw(
                    data.header().toUpperCase(Locale.ROOT),
                    offsetX + (box2.x() + 2.0F) * scale,
                    offsetY + (f5 + 8.0F) * scale,
                    8.5F * scale,
                    -2130706433
                );
                f5 += 22.0F;
            } else {
                f5 += 26.0F;
            }
        }

        RenderStateGuard.disable();
        if (this.floatValue3 > 0.0F) {
            float f8 = box2.h();
            float f9 = Math.max(18.0F, f8 * f8 / (f8 + this.floatValue3));
            float f6 = box2.y() + (f8 - f9) * (this.current / this.floatValue3);
            Draw.rect(offsetX + (box.x() + box.w() - 7.0F) * scale, offsetY + f6 * scale, 2.5F * scale, f9 * scale, 1090519039, 1.25F * scale);
        }

        Render2D.endGuiOverlay();
        context.enableScissor(
            Math.round(box2.x()) - 2,
            Math.round(box2.y()),
            Math.round(box2.x() + box2.w()) + 2,
            Math.round(box2.y() + box2.h())
        );
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0.0F, (float)Math.floor((double)this.current) - this.current);

        for (ClickableWidget optionWidget : this.optionWidgets) {
            optionWidget.render(context, var3, var4, var5);
        }

        context.getMatrices().popMatrix();
        context.disableScissor();

        for (ClickableWidget clickableWidget : list) {
            clickableWidget.render(context, var3, var4, var5);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dy(String header, List<ClickableWidget> widgets) {
    }
}
