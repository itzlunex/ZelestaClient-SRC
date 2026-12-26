package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;

@Environment(EnvType.CLIENT)
public abstract class MenuListPage<T> extends MenuPage {
    public static final float CARD_RADIUS = 12.0F;
    private static final float FLOAT_VALUE = 8.0F;
    private static final float FLOAT_VALUE_2 = 168.0F;
    private static final float FLOAT_VALUE_3 = 32.0F;
    public final List<T> items = new ArrayList<>();
    private T selected;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;

    @Override
    public void renderBody(DrawContext var1, MainMenuScreen.Box var2, double var3, double var5, float var7) {
        this.floatValue4 = MainMenuScreen.approach(this.floatValue4, this.selected != null ? 1.0F : 0.0F, this.menu.frameDt(), 14.0F);
        MainMenuScreen.Box mainmenuscreen$box = this.priv_qop(var2);
        int i = (this.items.size() + priv_dop(mainmenuscreen$box)) / priv_dop(mainmenuscreen$box);
        this.floatValue3 = Math.max(0.0F, (float)i * (this.cardHeight() + 8.0F) - 8.0F - mainmenuscreen$box.h());
        this.floatValue2 = MathHelper.clamp(this.floatValue2, 0.0F, this.floatValue3);
        this.floatValue = MainMenuScreen.approach(this.floatValue, this.floatValue2, this.menu.frameDt(), 16.0F);
        int j = ColorUtil.client();
        RenderStateGuard.enable(mainmenuscreen$box.x() - 6.0F, mainmenuscreen$box.y(), mainmenuscreen$box.w() + 12.0F, mainmenuscreen$box.h());
        var1.enableScissor(
            (int)Math.floor((double)(mainmenuscreen$box.x() - 6.0F)),
            (int)Math.floor((double)mainmenuscreen$box.y()),
            (int)Math.ceil((double)(mainmenuscreen$box.x() + mainmenuscreen$box.w() + 6.0F)),
            (int)Math.ceil((double)(mainmenuscreen$box.y() + Math.max(0.0F, mainmenuscreen$box.h())))
        );
        this.priv_zop(this.priv_rop(mainmenuscreen$box, 0), mainmenuscreen$box, var3, var5, var7, j);

        for (int k = 0; k < this.items.size(); k++) {
            MainMenuScreen.Box mainmenuscreen$box1 = this.priv_rop(mainmenuscreen$box, k + 1);
            if (!(mainmenuscreen$box1.y() + mainmenuscreen$box1.h() < mainmenuscreen$box.y())
                && !(mainmenuscreen$box1.y() > mainmenuscreen$box.y() + mainmenuscreen$box.h())) {
                Object object = this.items.get(k);
                boolean flag = object == this.selected;
                boolean flag1 = mainmenuscreen$box.contains(var3, var5) && mainmenuscreen$box1.contains(var3, var5);
                if (flag) {
                    Draw.glow(
                        mainmenuscreen$box1.x(),
                        mainmenuscreen$box1.y(),
                        mainmenuscreen$box1.w(),
                        mainmenuscreen$box1.h(),
                        MainMenuScreen.fade(ColorUtil.replAlpha(j, 0.35F), var7),
                        12.0F,
                        10.0F,
                        0.8F
                    );
                }

                Draw.rect(
                    mainmenuscreen$box1.x(),
                    mainmenuscreen$box1.y(),
                    mainmenuscreen$box1.w(),
                    mainmenuscreen$box1.h(),
                    MainMenuScreen.fade(flag1 ? 452984831 : 234881023, var7),
                    12.0F
                );
                this.renderCard(var1, (T)object, mainmenuscreen$box1, var7);
                int l = flag ? j : (flag1 ? 1090519039 : 419430399);
                Draw.outline(
                    mainmenuscreen$box1.x(),
                    mainmenuscreen$box1.y(),
                    mainmenuscreen$box1.w(),
                    mainmenuscreen$box1.h(),
                    flag ? 1.5F : 1.0F,
                    MainMenuScreen.fade(l, var7),
                    12.0F
                );
            }
        }

        var1.disableScissor();
        RenderStateGuard.disable();
        if (this.floatValue4 > 0.01F && this.selected != null) {
            this.priv_sop(var2, var3, var5, var7 * this.floatValue4);
        }
    }

    @Override
    public boolean clickBody(MainMenuScreen.Box var1, double var2, double var4, boolean var6) {
        MainMenuScreen.Box mainmenuscreen$box = this.priv_qop(var1);
        if (!mainmenuscreen$box.contains(var2, var4)) {
            return false;
        } else {
            for (int i = 0; i <= this.items.size(); i++) {
                if (this.priv_rop(mainmenuscreen$box, i).contains(var2, var4)) {
                    if (i == 0) {
                        this.menu.pressSound();
                        this.createAction().run().run();
                        return true;
                    }

                    Object object = this.items.get(i - 1);
                    if (var6 && object == this.selected) {
                        this.activate((T)object);
                    } else {
                        this.selected = (T)(object == this.selected ? null : object);
                        this.menu.hoverSound();
                    }

                    return true;
                }
            }

            return false;
        }
    }

    public MenuListPage(MainMenuScreen var1, String var2) {
        super(var1, var2);
    }

    public final T selected() {
        return this.selected;
    }

    public abstract void activate(T var1);

    public abstract List<MenuPage.Action> itemActions(T var1);

    public abstract MenuPage.Action createAction();

    @Override
    public void scroll(double var1) {
        this.floatValue2 = MathHelper.clamp(this.floatValue2 - (float)var1 * 30.0F, 0.0F, this.floatValue3);
    }

    public abstract float cardHeight();

    public abstract void renderCard(DrawContext var1, T var2, MainMenuScreen.Box var3, float var4);

    public final void setItems(List<T> var1) {
        this.items.clear();
        this.items.addAll(var1);
        if (!this.items.contains(this.selected)) {
            this.selected = null;
        }
    }

    private void priv_zop(MainMenuScreen.Box var1, MainMenuScreen.Box var2, double var3, double var5, float var7, int var8) {
        boolean flag = var2.contains(var3, var5) && var1.contains(var3, var5);
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(flag ? ColorUtil.replAlpha(var8, 0.14F) : 150994943, var7), 12.0F);
        Draw.outline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, MainMenuScreen.fade(flag ? var8 : 721420287, var7), 12.0F);
        float f = var1.x() + var1.w() / 2.0F;
        float f1 = var1.y() + var1.h() / 2.0F - 7.0F;
        int i = flag ? var8 : -1711276033;
        Draw.rect(f - 8.0F, f1 - 1.0F, 16.0F, 2.0F, MainMenuScreen.fade(i, var7), 1.0F);
        Draw.rect(f - 1.0F, f1 - 8.0F, 2.0F, 16.0F, MainMenuScreen.fade(i, var7), 1.0F);
        MEDIUM.drawCentered(this.createAction().label(), f, f1 + 14.0F, 10.5F, MainMenuScreen.fade(flag ? -1 : -1711276033, var7));
    }

    private MainMenuScreen.Box priv_rop(MainMenuScreen.Box var1, int var2) {
        int i = priv_dop(var1);
        float f = (var1.w() - 8.0F * (float)(i - 1)) / (float)i;
        float f1 = this.cardHeight();
        return new MainMenuScreen.Box(var1.x() + (float)(var2 % i) * (f + 8.0F), var1.y() + (float)(var2 / i) * (f1 + 8.0F) - this.floatValue, f, f1);
    }

    private void priv_sop(MainMenuScreen.Box var1, double var2, double var4, float var6) {
        List<MenuPage.Action> list = this.itemActions(this.selected);
        float f = 8.0F;

        for (MenuPage.Action menupage$action : list) {
            f += pillWidth(menupage$action.label()) + 6.0F;
        }

        f += 2.0F;
        float f3 = var1.x() + (var1.w() - f) / 2.0F;
        float f4 = var1.y() + var1.h() - 32.0F + (1.0F - var6) * 12.0F;
        Draw.rect(f3, f4, f, 32.0F, MainMenuScreen.fade(973078528, var6), 16.0F);
        Draw.glassOutline(f3, f4, f, 32.0F, 1.0F, 16.0F, 0.6F * var6, 0.4F);
        float f1 = f3 + 8.0F;

        for (int i = 0; i < list.size(); i++) {
            MenuPage.Action menupage$action1 = list.get(i);
            float f2 = pillWidth(menupage$action1.label());
            this.pill(new MainMenuScreen.Box(f1, f4 + 6.0F, f2, 20.0F), menupage$action1, var2, var4, var6, i == 0);
            f1 += f2 + 6.0F;
        }
    }

    private static int priv_dop(MainMenuScreen.Box var0) {
        return Math.max(1, (int)((var0.w() + 8.0F) / 176.0F));
    }

    private MainMenuScreen.Box priv_qop(MainMenuScreen.Box var1) {
        return new MainMenuScreen.Box(var1.x(), var1.y(), var1.w(), var1.h() - 40.0F * this.floatValue4);
    }
}
