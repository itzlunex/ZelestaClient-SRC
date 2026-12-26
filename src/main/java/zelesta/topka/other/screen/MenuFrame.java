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
    private static long lastTime;

    private MenuFrame() {
    }

    public static void begin(Screen screen2, DrawContext context, float var2) {
        MainMenuScreen.frameHost().renderFrame(context, var2);
        float scale = scale();
        float f1 = screen2 == screen
            ? (1.0F - MainMenuScreen.easeOut(MathHelper.clamp((float)(Util.getMeasuringTimeMs() - lastTime) / 460.0F, 0.0F, 1.0F))) * 14.0F
            : 0.0F;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate((float)offsetX(), (float)offsetY() + f1);
        context.getMatrices().scale(scale, scale);
    }

    public static void end(DrawContext context) {
        context.getMatrices().popMatrix();
    }

    public static float scale() {
        MainMenuScreen.Box frameBox = frameBox();
        float f = Math.min(frameBox.w() / 320.0F, frameBox.h() / 240.0F);
        float clamped = Math.clamp(Math.min(frameBox.w() / 440.0F, frameBox.h() / 320.0F), 1.0F, 1.5F);
        float scaleFactor = (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
        return Math.max(1.0F, (float)Math.round((f < 1.0F ? f : clamped) * scaleFactor)) / scaleFactor;
    }

    public static Click local(Click click) {
        return new Click(localX(click.x()), localY(click.y()), click.buttonInfo());
    }

    public static int width(Screen currentScreen, int var1) {
        return active(currentScreen) ? (int)(frameBox().w() / scale()) : var1;
    }

    public static boolean active(Screen currentScreen) {
        MainMenuScreen frameHost = MainMenuScreen.frameHost();
        return frameHost != null
            && currentScreen != frameHost
            && !(currentScreen instanceof TitleScreen)
            && VanillaScreenRestyle.menuContext()
            && !VanillaScreenRestyle.dialog(currentScreen)
            && OptionScreens.vanillaOrSodium(currentScreen);
    }

    public static int height(Screen currentScreen, int var1) {
        return active(currentScreen) ? (int)(frameBox().h() / scale()) : var1;
    }

    public static void opened(Screen screen2) {
        screen = screen2;
        lastTime = Util.getMeasuringTimeMs();
    }

    public static int offsetX() {
        return Math.round(frameBox().x());
    }

    public static boolean menuText() {
        Screen currentScreen = MinecraftClient.getInstance().currentScreen;
        return currentScreen != null && (VanillaScreenRestyle.styled() || VanillaScreenRestyle.handles(currentScreen));
    }

    private static MainMenuScreen.Box frameBox() {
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
        return Math.round(frameBox().y());
    }

    public static boolean leave(Click click, boolean var1) {
        return MainMenuScreen.frameHost().frameClick(click, var1);
    }
}
