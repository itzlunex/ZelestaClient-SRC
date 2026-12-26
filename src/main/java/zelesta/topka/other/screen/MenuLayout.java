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
    private static final Font FONT = FontRegistry.sf_bold;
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
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long longValue = System.nanoTime();

    private MenuLayout(List<MenuLayout.Data_dy> var1, List<ClickableWidget> var2) {
        this.list = var1;
        this.optionWidgets = var2;
    }

    public static MenuLayout of(OptionListWidget var0) {
        ArrayList arraylist = new ArrayList();
        ArrayList arraylist1 = new ArrayList();

        for (ParentElement parentelement : var0.children()) {
            ArrayList arraylist2 = new ArrayList();

            for (Element element : parentelement.children()) {
                if (element instanceof TextWidget textwidget) {
                    arraylist.add(new MenuLayout.Data_dy(textwidget.getMessage().getString(), List.of()));
                } else if (element instanceof ClickableWidget clickablewidget) {
                    arraylist2.add(clickablewidget);
                }
            }

            if (!arraylist2.isEmpty()) {
                if (arraylist2.size() == 1 && (float)((ClickableWidget)arraylist2.getFirst()).getWidth() < 200.0F && !arraylist.isEmpty()) {
                    MenuLayout.Data_dy menulayout$data_dy = (MenuLayout.Data_dy)arraylist.getLast();
                    if (menulayout$data_dy.header() == null
                        && menulayout$data_dy.widgets().size() == 1
                        && (float)menulayout$data_dy.widgets().getFirst().getWidth() < 200.0F) {
                        menulayout$data_dy.widgets().add((ClickableWidget)arraylist2.getFirst());
                        arraylist1.addAll(arraylist2);
                        continue;
                    }
                }

                arraylist.add(new MenuLayout.Data_dy(null, arraylist2));
                arraylist1.addAll(arraylist2);
            }
        }

        return new MenuLayout(arraylist, arraylist1);
    }

    public List<ClickableWidget> optionWidgets() {
        return this.optionWidgets;
    }

    private static MainMenuScreen.Box priv_aapc(Screen var0) {
        if (MenuFrame.active(var0)) {
            return new MainMenuScreen.Box(0.0F, 0.0F, (float)var0.width, (float)var0.height);
        } else {
            float f = Math.min((float)var0.width - 32.0F, 560.0F);
            return new MainMenuScreen.Box(((float)var0.width - f) / 2.0F, 16.0F, f, (float)var0.height - 32.0F);
        }
    }

    private static MainMenuScreen.Box priv_bbpc(MainMenuScreen.Box var0) {
        return new MainMenuScreen.Box(var0.x() + 16.0F, var0.y() + 16.0F + 40.0F, var0.w() - 32.0F, var0.h() - 32.0F - 40.0F);
    }

    public boolean scroll(Screen var1, double var2, double var4, double var6) {
        if (!priv_aapc(var1).contains(var2, var4)) {
            return false;
        } else {
            this.floatValue2 = MathHelper.clamp(this.floatValue2 - (float)var6 * 28.0F, 0.0F, this.floatValue3);
            return true;
        }
    }

    private float priv_apd(MainMenuScreen.Box var1) {
        float f = var1.y() - (float)Math.floor((double)this.floatValue);
        float f1 = f;

        for (MenuLayout.Data_dy menulayout$data_dy : this.list) {
            if (menulayout$data_dy.header() != null) {
                f += 22.0F;
            } else {
                int i = menulayout$data_dy.widgets().size();
                float f2 = (var1.w() - 8.0F * (float)(i - 1)) / (float)i;
                float f3 = var1.x();

                for (ClickableWidget clickablewidget : menulayout$data_dy.widgets()) {
                    clickablewidget.setWidth(Math.round(f2));
                    clickablewidget.setPosition(Math.round(f3), Math.round(f));
                    clickablewidget.visible = f + 20.0F > var1.y() && f < var1.y() + var1.h();
                    f3 += f2 + 8.0F;
                }

                f += 26.0F;
            }
        }

        return f - f1 - 6.0F;
    }

    private List<ClickableWidget> priv_bpd(Screen var1) {
        ArrayList arraylist = new ArrayList();

        for (Element element : var1.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickablewidget = (ClickableWidget)element;
                if (!(clickablewidget instanceof TextWidget) && !this.optionWidgets.contains(clickablewidget)) {
                    arraylist.add(clickablewidget);
                }
            }
        }

        return arraylist;
    }

    public void render(Screen var1, DrawContext var2, int var3, int var4, float var5) {
        long i = Util.getMeasuringTimeMs();
        long j = System.nanoTime();
        float f = MathHelper.clamp((float)(j - this.longValue) / 1.0E9F, 0.0F, 0.1F);
        this.longValue = j;
        MainMenuScreen.Box mainmenuscreen$box = priv_aapc(var1);
        MainMenuScreen.Box mainmenuscreen$box1 = priv_bbpc(mainmenuscreen$box);
        this.floatValue = MainMenuScreen.approach(this.floatValue, this.floatValue2, f, 16.0F);
        float f1 = this.priv_apd(mainmenuscreen$box1);
        this.floatValue3 = Math.max(0.0F, f1 - mainmenuscreen$box1.h());
        this.floatValue2 = MathHelper.clamp(this.floatValue2, 0.0F, this.floatValue3);
        List<ClickableWidget> listx = this.priv_bpd(var1);
        float f2 = mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F;

        for (int k = listx.size() - 1; k >= 0; k--) {
            ClickableWidget clickablewidget = listx.get(k);
            clickablewidget.setWidth(90);
            f2 -= 90.0F;
            clickablewidget.setPosition(Math.round(f2), Math.round(mainmenuscreen$box.y() + 16.0F));
            f2 -= 6.0F;
        }

        boolean flag = MenuFrame.active(var1);
        float f7 = flag ? (float)MenuFrame.offsetX() : 0.0F;
        float f3 = flag ? (float)MenuFrame.offsetY() : 0.0F;
        float f4 = flag ? MenuFrame.scale() : 1.0F;
        Render2D.beginGuiOverlay();
        if (!flag) {
            VanillaScreenRestyle.backdrop(var1);
            VanillaScreenRestyle.glassCard(mainmenuscreen$box, 0.58F);
        }

        FONT.draw(
            MainMenuScreen.ellipsize(FONT, var1.getTitle().getString(), 17.0F, f2 - mainmenuscreen$box.x() - 32.0F),
            f7 + (mainmenuscreen$box.x() + 16.0F) * f4,
            f3 + (mainmenuscreen$box.y() + 16.0F + 2.0F) * f4,
            17.0F * f4,
            -1
        );
        RenderStateGuard.enable(
            f7 + mainmenuscreen$box1.x() * f4, f3 + mainmenuscreen$box1.y() * f4, mainmenuscreen$box1.w() * f4, mainmenuscreen$box1.h() * f4
        );
        float f5 = mainmenuscreen$box1.y() - this.floatValue;

        for (MenuLayout.Data_dy menulayout$data_dy : this.list) {
            if (menulayout$data_dy.header() != null) {
                FONT.draw(
                    menulayout$data_dy.header().toUpperCase(Locale.ROOT),
                    f7 + (mainmenuscreen$box1.x() + 2.0F) * f4,
                    f3 + (f5 + 8.0F) * f4,
                    8.5F * f4,
                    -2130706433
                );
                f5 += 22.0F;
            } else {
                f5 += 26.0F;
            }
        }

        RenderStateGuard.disable();
        if (this.floatValue3 > 0.0F) {
            float f8 = mainmenuscreen$box1.h();
            float f9 = Math.max(18.0F, f8 * f8 / (f8 + this.floatValue3));
            float f6 = mainmenuscreen$box1.y() + (f8 - f9) * (this.floatValue / this.floatValue3);
            Draw.rect(f7 + (mainmenuscreen$box.x() + mainmenuscreen$box.w() - 7.0F) * f4, f3 + f6 * f4, 2.5F * f4, f9 * f4, 1090519039, 1.25F * f4);
        }

        Render2D.endGuiOverlay();
        var2.enableScissor(
            Math.round(mainmenuscreen$box1.x()) - 2,
            Math.round(mainmenuscreen$box1.y()),
            Math.round(mainmenuscreen$box1.x() + mainmenuscreen$box1.w()) + 2,
            Math.round(mainmenuscreen$box1.y() + mainmenuscreen$box1.h())
        );
        var2.getMatrices().pushMatrix();
        var2.getMatrices().translate(0.0F, (float)Math.floor((double)this.floatValue) - this.floatValue);

        for (ClickableWidget clickablewidget1 : this.optionWidgets) {
            clickablewidget1.render(var2, var3, var4, var5);
        }

        var2.getMatrices().popMatrix();
        var2.disableScissor();

        for (ClickableWidget clickablewidget2 : listx) {
            clickablewidget2.render(var2, var3, var4, var5);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dy(String header, List<ClickableWidget> widgets) {
    }
}
