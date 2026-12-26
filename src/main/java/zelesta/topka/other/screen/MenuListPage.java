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
    private float current;
    private float target;
    private float floatValue3;
    private float current2;

    @Override
    public void renderBody(DrawContext context, MainMenuScreen.Box box, double var3, double var5, float alpha) {
        this.current2 = MainMenuScreen.approach(this.current2, this.selected != null ? 1.0F : 0.0F, this.menu.frameDt(), 14.0F);
        MainMenuScreen.Box box2 = this.listBox(box);
        int i = (this.items.size() + columnCount(box2)) / columnCount(box2);
        this.floatValue3 = Math.max(0.0F, (float)i * (this.cardHeight() + 8.0F) - 8.0F - box2.h());
        this.target = MathHelper.clamp(this.target, 0.0F, this.floatValue3);
        this.current = MainMenuScreen.approach(this.current, this.target, this.menu.frameDt(), 16.0F);
        int client = ColorUtil.client();
        RenderStateGuard.enable(box2.x() - 6.0F, box2.y(), box2.w() + 12.0F, box2.h());
        context.enableScissor(
            (int)Math.floor((double)(box2.x() - 6.0F)),
            (int)Math.floor((double)box2.y()),
            (int)Math.ceil((double)(box2.x() + box2.w() + 6.0F)),
            (int)Math.ceil((double)(box2.y() + Math.max(0.0F, box2.h())))
        );
        this.drawAddCard(this.cardBox(box2, 0), box2, var3, var5, alpha, client);

        for (int k = 0; k < this.items.size(); k++) {
            MainMenuScreen.Box box3 = this.cardBox(box2, k + 1);
            if (!(box3.y() + box3.h() < box2.y())
                && !(box3.y() > box2.y() + box2.h())) {
                Object object = this.items.get(k);
                boolean flag = object == this.selected;
                boolean flag1 = box2.contains(var3, var5) && box3.contains(var3, var5);
                if (flag) {
                    Draw.glow(
                        box3.x(),
                        box3.y(),
                        box3.w(),
                        box3.h(),
                        MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.35F), alpha),
                        12.0F,
                        10.0F,
                        0.8F
                    );
                }

                Draw.rect(
                    box3.x(),
                    box3.y(),
                    box3.w(),
                    box3.h(),
                    MainMenuScreen.fade(flag1 ? 452984831 : 234881023, alpha),
                    12.0F
                );
                this.renderCard(context, (T)object, box3, alpha);
                int color = flag ? client : (flag1 ? 1090519039 : 419430399);
                Draw.outline(
                    box3.x(),
                    box3.y(),
                    box3.w(),
                    box3.h(),
                    flag ? 1.5F : 1.0F,
                    MainMenuScreen.fade(color, alpha),
                    12.0F
                );
            }
        }

        context.disableScissor();
        RenderStateGuard.disable();
        if (this.current2 > 0.01F && this.selected != null) {
            this.drawActionBar(box, var3, var5, alpha * this.current2);
        }
    }

    @Override
    public boolean clickBody(MainMenuScreen.Box box, double x, double y, boolean var6) {
        MainMenuScreen.Box box2 = this.listBox(box);
        if (!box2.contains(x, y)) {
            return false;
        } else {
            for (int i = 0; i <= this.items.size(); i++) {
                if (this.cardBox(box2, i).contains(x, y)) {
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

    public MenuListPage(MainMenuScreen menu, String text) {
        super(menu, text);
    }

    public final T selected() {
        return this.selected;
    }

    public abstract void activate(T var1);

    public abstract List<MenuPage.Action> itemActions(T selected);

    public abstract MenuPage.Action createAction();

    @Override
    public void scroll(double var1) {
        this.target = MathHelper.clamp(this.target - (float)var1 * 30.0F, 0.0F, this.floatValue3);
    }

    public abstract float cardHeight();

    public abstract void renderCard(DrawContext context, T var2, MainMenuScreen.Box box, float alpha);

    public final void setItems(List<T> items) {
        this.items.clear();
        this.items.addAll(items);
        if (!this.items.contains(this.selected)) {
            this.selected = null;
        }
    }

    private void drawAddCard(MainMenuScreen.Box box, MainMenuScreen.Box box2, double var3, double var5, float alpha, int color) {
        boolean flag = box2.contains(var3, var5) && box.contains(var3, var5);
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(flag ? ColorUtil.replAlpha(color, 0.14F) : 150994943, alpha), 12.0F);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(flag ? color : 721420287, alpha), 12.0F);
        float centerX = box.x() + box.w() / 2.0F;
        float f1 = box.y() + box.h() / 2.0F - 7.0F;
        int color2 = flag ? color : -1711276033;
        Draw.rect(centerX - 8.0F, f1 - 1.0F, 16.0F, 2.0F, MainMenuScreen.fade(color2, alpha), 1.0F);
        Draw.rect(centerX - 1.0F, f1 - 8.0F, 2.0F, 16.0F, MainMenuScreen.fade(color2, alpha), 1.0F);
        MEDIUM.drawCentered(this.createAction().label(), centerX, f1 + 14.0F, 10.5F, MainMenuScreen.fade(flag ? -1 : -1711276033, alpha));
    }

    private MainMenuScreen.Box cardBox(MainMenuScreen.Box box, int var2) {
        int i = columnCount(box);
        float w = (box.w() - 8.0F * (float)(i - 1)) / (float)i;
        float cardHeight = this.cardHeight();
        return new MainMenuScreen.Box(box.x() + (float)(var2 % i) * (w + 8.0F), box.y() + (float)(var2 / i) * (cardHeight + 8.0F) - this.current, w, cardHeight);
    }

    private void drawActionBar(MainMenuScreen.Box box, double var2, double var4, float alpha) {
        List<MenuPage.Action> list = this.itemActions(this.selected);
        float width = 8.0F;

        for (MenuPage.Action action : list) {
            width += pillWidth(action.label()) + 6.0F;
        }

        width += 2.0F;
        float x = box.x() + (box.w() - width) / 2.0F;
        float y = box.y() + box.h() - 32.0F + (1.0F - alpha) * 12.0F;
        Draw.rect(x, y, width, 32.0F, MainMenuScreen.fade(973078528, alpha), 16.0F);
        Draw.glassOutline(x, y, width, 32.0F, 1.0F, 16.0F, 0.6F * alpha, 0.4F);
        float x2 = x + 8.0F;

        for (int i = 0; i < list.size(); i++) {
            MenuPage.Action action = list.get(i);
            float w = pillWidth(action.label());
            this.pill(new MainMenuScreen.Box(x2, y + 6.0F, w, 20.0F), action, var2, var4, alpha, i == 0);
            x2 += w + 6.0F;
        }
    }

    private static int columnCount(MainMenuScreen.Box box) {
        return Math.max(1, (int)((box.w() + 8.0F) / 176.0F));
    }

    private MainMenuScreen.Box listBox(MainMenuScreen.Box box) {
        return new MainMenuScreen.Box(box.x(), box.y(), box.w(), box.h() - 40.0F * this.current2);
    }
}
