package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public abstract class MenuPage {
    public static final Font BOLD = FontRegistry.sf_bold;
    public static final Font MEDIUM = FontRegistry.sf_medium;
    public static final Font REGULAR = FontRegistry.sf_regular;
    public static final int TEXT = -1;
    public static final int SUBTLE = -1711276033;
    public static final int MUTED = 1728053247;
    public static final int DANGER = -38037;
    private static final float FLOAT_VALUE_4 = 16.0F;
    private static final float FLOAT_VALUE_5 = 44.0F;
    public static final float PILL_H = 20.0F;
    private static final float FLOAT_VALUE_6 = 10.0F;
    public final MainMenuScreen menu;
    public final MinecraftClient client = MinecraftClient.getInstance();
    private final List<MenuPage.Data_bb> list = new ArrayList<>();
    private final String text;
    private float floatValue = 44.0F;

    public abstract void renderBody(DrawContext context, MainMenuScreen.Box box, double x, double y, float alpha);

    public boolean clickBody(MainMenuScreen.Box box, double x, double y, boolean var6) {
        return false;
    }

    public boolean dragBody(MainMenuScreen.Box box, double var2, double var4) {
        return false;
    }

    public static float pillWidth(String text) {
        return MEDIUM.getWidth(text, 10.0F) + 22.0F;
    }

    private MainMenuScreen.Box contentBox(MainMenuScreen.Box pageBox) {
        return new MainMenuScreen.Box(pageBox.x() + 16.0F, pageBox.y() + 16.0F + this.floatValue, pageBox.w() - 32.0F, pageBox.h() - 32.0F - this.floatValue);
    }

    public final void pill(MainMenuScreen.Box box, MenuPage.Action action, double x, double y, float alpha, boolean var8) {
        boolean flag = box.contains(x, y);
        int client = ColorUtil.client();
        boolean flag1 = action.danger();
        int client2 = flag1 ? -38037 : client;
        int color = !var8 && !flag ? 352321535 : ColorUtil.replAlpha(client2, flag ? 0.34F : 0.22F);
        float radius = box.h() / 2.0F;
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(color, alpha), radius);
        int color2 = !var8 && !flag ? 654311423 : ColorUtil.replAlpha(client2, 0.6F);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(color2, alpha), radius);
        int color3 = flag && flag1 ? -38037 : -1;
        MEDIUM.drawCentered(
            action.label(), box.x() + box.w() / 2.0F, box.y() + (box.h() - MEDIUM.getHeight(10.0F)) / 2.0F, 10.0F, MainMenuScreen.fade(color3, alpha)
        );
        this.list.add(new MenuPage.Data_bb(box, action.run()));
    }

    public abstract String subtitle();

    public MenuPage(MainMenuScreen menu, String text) {
        this.menu = menu;
        this.text = text;
    }

    public void close() {
    }

    public void open() {
    }

    public void release() {
    }

    public void tick() {
    }

    public final boolean drag(MainMenuScreen.Box pageBox, double var2, double var4) {
        return this.dragBody(this.contentBox(pageBox), var2, var4);
    }

    public final void render(DrawContext context, MainMenuScreen.Box pageBox, double x, double y, float alpha) {
        this.list.clear();
        float x2 = pageBox.x() + 16.0F;
        float y2 = pageBox.y() + 16.0F;
        BOLD.draw(this.text, x2, y2, 17.0F, MainMenuScreen.fade(-1, alpha));
        String subtitle = this.subtitle();
        if (subtitle != null) {
            REGULAR.draw(subtitle, x2, y2 + 21.0F, 9.5F, MainMenuScreen.fade(1728053247, alpha));
        }

        float y3 = y2 + 2.0F;
        float x3 = pageBox.x() + pageBox.w() - 16.0F;
        float x4 = x3;
        float x5 = x2 + BOLD.getWidth(this.text, 17.0F) + 10.0F;
        List headerActions = this.headerActions();

        for (int i = headerActions.size() - 1; i >= 0; i--) {
            MenuPage.Action action = (MenuPage.Action)headerActions.get(i);
            float w = pillWidth(action.label());
            if (x4 - w < x5 && (x4 < x3 || x5 > x2)) {
                y3 += x5 > x2 ? 32.0F : 26.0F;
                x4 = x3;
                x5 = x2;
            }

            x4 -= w;
            this.pill(new MainMenuScreen.Box(x4, y3, w, 20.0F), action, x, y, alpha, false);
            x4 -= 6.0F;
        }

        this.floatValue = Math.max(44.0F, y3 - y2 + 20.0F + 8.0F);
        this.renderBody(context, this.contentBox(pageBox), x, y, alpha);
    }

    public List<MenuPage.Action> headerActions() {
        return List.of();
    }

    public final boolean click(MainMenuScreen.Box pageBox, double x, double y, boolean var6) {
        for (MenuPage.Data_bb data : this.list) {
            if (data.box().contains(x, y)) {
                this.menu.pressSound();
                data.run().run();
                return true;
            }
        }

        return this.clickBody(this.contentBox(pageBox), x, y, var6);
    }

    public void scroll(double var1) {
    }

    @Environment(EnvType.CLIENT)
    public static record Action(String label, Runnable run, boolean danger) {
        public Action(String var1, Runnable var2) {
            this(var1, var2, false);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bb(MainMenuScreen.Box box, Runnable run) {
    }
}
