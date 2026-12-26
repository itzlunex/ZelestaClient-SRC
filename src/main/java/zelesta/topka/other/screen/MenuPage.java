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
    private static final float FLOAT_VALUE = 16.0F;
    private static final float FLOAT_VALUE_2 = 44.0F;
    public static final float PILL_H = 20.0F;
    private static final float FLOAT_VALUE_3 = 10.0F;
    public final MainMenuScreen menu;
    public final MinecraftClient client = MinecraftClient.getInstance();
    private final List<MenuPage.Data_bb> list = new ArrayList<>();
    private final String text;
    private float floatValue = 44.0F;

    public abstract void renderBody(DrawContext var1, MainMenuScreen.Box var2, double var3, double var5, float var7);

    public boolean clickBody(MainMenuScreen.Box var1, double var2, double var4, boolean var6) {
        return false;
    }

    public boolean dragBody(MainMenuScreen.Box var1, double var2, double var4) {
        return false;
    }

    public static float pillWidth(String var0) {
        return MEDIUM.getWidth(var0, 10.0F) + 22.0F;
    }

    private MainMenuScreen.Box priv_hpf(MainMenuScreen.Box var1) {
        return new MainMenuScreen.Box(var1.x() + 16.0F, var1.y() + 16.0F + this.floatValue, var1.w() - 32.0F, var1.h() - 32.0F - this.floatValue);
    }

    public final void pill(MainMenuScreen.Box var1, MenuPage.Action var2, double var3, double var5, float var7, boolean var8) {
        boolean flag = var1.contains(var3, var5);
        int i = ColorUtil.client();
        boolean flag1 = var2.danger();
        int j = flag1 ? -38037 : i;
        int k = !var8 && !flag ? 352321535 : ColorUtil.replAlpha(j, flag ? 0.34F : 0.22F);
        float f = var1.h() / 2.0F;
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(k, var7), f);
        int l = !var8 && !flag ? 654311423 : ColorUtil.replAlpha(j, 0.6F);
        Draw.outline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, MainMenuScreen.fade(l, var7), f);
        int i1 = flag && flag1 ? -38037 : -1;
        MEDIUM.drawCentered(
            var2.label(), var1.x() + var1.w() / 2.0F, var1.y() + (var1.h() - MEDIUM.getHeight(10.0F)) / 2.0F, 10.0F, MainMenuScreen.fade(i1, var7)
        );
        this.list.add(new MenuPage.Data_bb(var1, var2.run()));
    }

    public abstract String subtitle();

    public MenuPage(MainMenuScreen var1, String var2) {
        this.menu = var1;
        this.text = var2;
    }

    public void close() {
    }

    public void open() {
    }

    public void release() {
    }

    public void tick() {
    }

    public final boolean drag(MainMenuScreen.Box var1, double var2, double var4) {
        return this.dragBody(this.priv_hpf(var1), var2, var4);
    }

    public final void render(DrawContext var1, MainMenuScreen.Box var2, double var3, double var5, float var7) {
        this.list.clear();
        float f = var2.x() + 16.0F;
        float f1 = var2.y() + 16.0F;
        BOLD.draw(this.text, f, f1, 17.0F, MainMenuScreen.fade(-1, var7));
        String s = this.subtitle();
        if (s != null) {
            REGULAR.draw(s, f, f1 + 21.0F, 9.5F, MainMenuScreen.fade(1728053247, var7));
        }

        float f2 = f1 + 2.0F;
        float f3 = var2.x() + var2.w() - 16.0F;
        float f4 = f3;
        float f5 = f + BOLD.getWidth(this.text, 17.0F) + 10.0F;
        List listx = this.headerActions();

        for (int i = listx.size() - 1; i >= 0; i--) {
            MenuPage.Action menupage$action = (MenuPage.Action)listx.get(i);
            float f6 = pillWidth(menupage$action.label());
            if (f4 - f6 < f5 && (f4 < f3 || f5 > f)) {
                f2 += f5 > f ? 32.0F : 26.0F;
                f4 = f3;
                f5 = f;
            }

            f4 -= f6;
            this.pill(new MainMenuScreen.Box(f4, f2, f6, 20.0F), menupage$action, var3, var5, var7, false);
            f4 -= 6.0F;
        }

        this.floatValue = Math.max(44.0F, f2 - f1 + 20.0F + 8.0F);
        this.renderBody(var1, this.priv_hpf(var2), var3, var5, var7);
    }

    public List<MenuPage.Action> headerActions() {
        return List.of();
    }

    public final boolean click(MainMenuScreen.Box var1, double var2, double var4, boolean var6) {
        for (MenuPage.Data_bb menupage$data_bb : this.list) {
            if (menupage$data_bb.box().contains(var2, var4)) {
                this.menu.pressSound();
                menupage$data_bb.run().run();
                return true;
            }
        }

        return this.clickBody(this.priv_hpf(var1), var2, var4, var6);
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
