package zelesta.topka.other.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import zelesta.topka.other.compat.OptionScreens;

@Environment(EnvType.CLIENT)
public final class MenuFrame {
    private static final float FLOAT_VALUE = 320.0F;
    private static final float FLOAT_VALUE_2 = 240.0F;
    private static final float FLOAT_VALUE_3 = 440.0F;
    private static final float FLOAT_VALUE_4 = 320.0F;
    private static final float FLOAT_VALUE_5 = 1.5F;
    private static final float FLOAT_VALUE_6 = 460.0F;
    private static final float FLOAT_VALUE_7 = 14.0F;
    private static Screen screen;
    private static long longValue;

    private MenuFrame() {
    }

    public static void begin(Screen var0, DrawContext var1, float var2) {
        MainMenuScreen.frameHost().renderFrame(var1, var2);
        float f = scale();
        float f1 = var0 == screen
            ? (1.0F - MainMenuScreen.easeOut(MathHelper.clamp((float)(Util.getMeasuringTimeMs() - longValue) / 460.0F, 0.0F, 1.0F))) * 14.0F
            : 0.0F;
        var1.getMatrices().pushMatrix();
        var1.getMatrices().translate((float)offsetX(), (float)offsetY() + f1);
        var1.getMatrices().scale(f, f);
    }

    public static void end(DrawContext var0) {
        var0.getMatrices().popMatrix();
    }

    public static float scale() {
        MainMenuScreen.Box mainmenuscreen$box = priv_ioz();
        float f = Math.min(mainmenuscreen$box.w() / 320.0F, mainmenuscreen$box.h() / 240.0F);
        float f1 = Math.clamp(Math.min(mainmenuscreen$box.w() / 440.0F, mainmenuscreen$box.h() / 320.0F), 1.0F, 1.5F);
        float f2 = (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
        return Math.max(1.0F, (float)Math.round((f < 1.0F ? f : f1) * f2)) / f2;
    }

    public static Click local(Click var0) {
        return new Click(localX(var0.x()), localY(var0.y()), var0.buttonInfo());
    }

    public static int width(Screen var0, int var1) {
        return active(var0) ? (int)(priv_ioz().w() / scale()) : var1;
    }

    public static boolean active(Screen var0) {
        MainMenuScreen mainmenuscreen = MainMenuScreen.frameHost();
        return mainmenuscreen != null
            && var0 != mainmenuscreen
            && !(var0 instanceof TitleScreen)
            && VanillaScreenRestyle.menuContext()
            && !VanillaScreenRestyle.dialog(var0)
            && OptionScreens.vanillaOrSodium(var0);
    }

    public static int height(Screen var0, int var1) {
        return active(var0) ? (int)(priv_ioz().h() / scale()) : var1;
    }

    public static void opened(Screen var0) {
        screen = var0;
        longValue = Util.getMeasuringTimeMs();
    }

    public static int offsetX() {
        return Math.round(priv_ioz().x());
    }

    public static boolean menuText() {
        Screen screenx = MinecraftClient.getInstance().currentScreen;
        return screenx != null && (VanillaScreenRestyle.styled() || VanillaScreenRestyle.handles(screenx));
    }

    private static MainMenuScreen.Box priv_ioz() {
        Window window = MinecraftClient.getInstance().getWindow();
        return MainMenuScreen.frameHost().frameBox(window.getScaledWidth(), window.getScaledHeight());
    }

    public static double localX(double var0) {
        return (var0 - (double)offsetX()) / (double)scale();
    }

    public static double localY(double var0) {
        return (var0 - (double)offsetY()) / (double)scale();
    }

    public static int offsetY() {
        return Math.round(priv_ioz().y());
    }

    public static boolean leave(Click var0, boolean var1) {
        return MainMenuScreen.frameHost().frameClick(var0, var1);
    }
}
