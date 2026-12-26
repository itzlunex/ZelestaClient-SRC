package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.text.OrderedText;
import net.minecraft.client.gui.screen.option.TelemetryInfoScreen;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screen.option.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen.WorldEntryReason;
import org.joml.Matrix3x2fStack;
import zelesta.hud.anim.Spring;
import zelesta.mixins.ConfirmScreenAccessor;
import zelesta.mixins.ConnectScreenAccessor;
import zelesta.mixins.DisconnectedScreenAccessor;
import zelesta.mixins.LevelLoadingScreenAccessor;
import zelesta.mixins.ProgressScreenAccessor;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class VanillaScreenRestyle {
    private static final Font FONT = FontRegistry.sf_bold;
    private static final Font FONT_2 = FontRegistry.sf_regular;
    private static final float FLOAT_VALUE = 18.0F;
    private static final float FLOAT_VALUE_2 = 14.0F;
    private static final float FLOAT_VALUE_3 = 18.0F;
    private static final float FLOAT_VALUE_4 = 10.5F;
    private static final float FLOAT_VALUE_5 = 14.0F;
    private static final float FLOAT_VALUE_6 = 20.0F;
    private static final float FLOAT_VALUE_7 = 6.0F;
    private static final float FLOAT_VALUE_8 = 150.0F;
    private static final float FLOAT_VALUE_9 = 280.0F;
    private static final float FLOAT_VALUE_10 = 260.0F;
    private static final float FLOAT_VALUE_11 = -1.0F;
    private static final float FLOAT_VALUE_12 = 5.0F;
    private static final long LONG_VALUE = 2200L;
    private static final long LONG_VALUE_2 = 250L;
    private static final float FLOAT_VALUE_13 = 0.93F;
    private static final Spring SPRING = new Spring(0.0, 0.44, 0.8);
    private static final Spring SPRING_2 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_3 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_4 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_5 = new Spring(0.0, 0.46, 0.84);
    private static long longValue;
    private static Screen screen;
    private static float floatValue;
    private static long longValue2;
    private static final List<VanillaScreenRestyle.Data_dh> SERVER_NOT_FOUND = List.of(
        new VanillaScreenRestyle.Data_dh("Server not found", "That address doesn't exist. Check the IP for typos.", "unknownhost", "unknown host", "unresolved"),
        new VanillaScreenRestyle.Data_dh("Connection throttled", "You reconnected too fast. Wait a few seconds and try again.", "throttl"),
        new VanillaScreenRestyle.Data_dh("Connection timed out", "The server didn't answer. It may be offline or blocking you.", "timed out", "timeout"),
        new VanillaScreenRestyle.Data_dh(
            "Connection refused", "Nothing answers on that address. The server is offline or the port is wrong.", "connection refused"
        ),
        new VanillaScreenRestyle.Data_dh(
            "No network", "The server can't be reached from your network. Check your internet connection.", "network is unreachable", "no route to host"
        ),
        new VanillaScreenRestyle.Data_dh("Banned", "This account is banned from the server.", "banned"),
        new VanillaScreenRestyle.Data_dh("Not whitelisted", "This server only lets in whitelisted players.", "whitelist", "white-list"),
        new VanillaScreenRestyle.Data_dh("Server is full", "No free slots right now. Try again later.", "server_full", "server is full"),
        new VanillaScreenRestyle.Data_dh("Version mismatch", "The server runs a different Minecraft version.", "outdated", "incompatible"),
        new VanillaScreenRestyle.Data_dh(
            "Authentication failed",
            "This game session is offline, so online servers refuse it. Open Accounts in the main menu and sign in with your Microsoft account.",
            "invalidsession",
            "invalid session",
            "failed to verify",
            "authservers",
            "unverified_username"
        ),
        new VanillaScreenRestyle.Data_dh("Logged in elsewhere", "This account just joined from another location.", "duplicate_login", "another location"),
        new VanillaScreenRestyle.Data_dh("Kicked", "The server removed you.", "kicked"),
        new VanillaScreenRestyle.Data_dh("Connection lost", "The connection dropped unexpectedly.", "connection reset", "endofstream", "end of stream")
    );

    private VanillaScreenRestyle() {
    }

    public static boolean handles(Screen var0) {
        if (!GlassWidgets.enabled()) {
            return false;
        } else if (var0 instanceof LevelLoadingScreen levelloadingscreen) {
            return ((LevelLoadingScreenAccessor)levelloadingscreen).zelesta$getReason() == WorldEntryReason.OTHER;
        } else {
            if (var0 instanceof MenuLayoutHolder menulayoutholder && menulayoutholder.zelesta$menuLayout() != null) {
                return true;
            }

            if (!(var0 instanceof MessageScreen) && !(var0 instanceof AccessibilityOnboardingScreen)) {
                return var0 instanceof ConfirmScreen ? true : menuContext() && dialog(var0);
            } else {
                return true;
            }
        }
    }

    public static boolean render(Screen var0, DrawContext var1, int var2, int var3, float var4) {
        if (!handles(var0)) {
            return false;
        } else if (var0 instanceof LevelLoadingScreen levelloadingscreen) {
            priv_wpe(var0, "Loading world", null, ((LevelLoadingScreenAccessor)levelloadingscreen).zelesta$getLoadProgress(), var1, var2, var3, var4);
            return true;
        } else if (var0 instanceof AccessibilityOnboardingScreen) {
            var1.fill(0, 0, var1.getScaledWindowWidth(), var1.getScaledWindowHeight(), -15724524);
            MainMenuScreen.Box mainmenuscreen$box = priv_rpe(var0);
            if (mainmenuscreen$box != null) {
                var1.createNewRootLayer();
                GlassWidgets.panel(var1, mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), 0.0F, true);
            }

            var1.createNewRootLayer();
            return false;
        } else if (var0 instanceof MenuLayoutHolder menulayoutholder) {
            menulayoutholder.zelesta$menuLayout().render(var0, var1, var2, var3, var4);
            return true;
        } else if (var0 instanceof ConfirmScreen confirmscreen) {
            priv_fpe(
                confirmscreen,
                priv_ope(confirmscreen, confirmscreen.getTitle().getString(), priv_qpe(((ConfirmScreenAccessor)confirmscreen).zelesta$getMessage())),
                var1,
                var2,
                var3,
                var4
            );
            return true;
        } else if (var0 instanceof DisconnectedScreen disconnectedscreen) {
            return priv_ppe(disconnectedscreen, var1, var2, var3, var4);
        } else if (var0 instanceof ProgressScreen progressscreen) {
            ProgressScreenAccessor mdy = (ProgressScreenAccessor)progressscreen;
            priv_wpe(
                var0,
                priv_qpe(mdy.zelesta$getProgressTitle()),
                priv_qpe(mdy.zelesta$getTask()),
                mdy.zelesta$getProgress() > 0 ? (float)mdy.zelesta$getProgress() / 100.0F : -1.0F,
                var1,
                var2,
                var3,
                var4
            );
            return true;
        } else if (var0 instanceof ConnectScreen connectscreen) {
            priv_wpe(var0, priv_qpe(var0.getTitle()), priv_qpe(((ConnectScreenAccessor)connectscreen).zelesta$getStatus()), -1.0F, var1, var2, var3, var4);
            return true;
        } else {
            priv_wpe(var0, priv_qpe(var0.getTitle()), null, -1.0F, var1, var2, var3, var4);
            return true;
        }
    }

    public static void layoutDialogButtons(ConfirmScreen var0) {
        if (menuContext() || styled()) {
            priv_gpe(priv_ope(var0, var0.getTitle().getString(), priv_qpe(((ConfirmScreenAccessor)var0).zelesta$getMessage())).card(), priv_epe(var0));
        }
    }

    public static boolean settings(Screen var0) {
        return var0 instanceof GameOptionsScreen
            || var0 instanceof OptionsScreen
            || var0 instanceof PackScreen
            || var0 instanceof TelemetryInfoScreen
            || var0 instanceof CreditsAndAttributionScreen
            || var0 instanceof ConfirmScreen;
    }

    public static boolean dialog(Screen var0) {
        return var0 instanceof ConfirmScreen
            || var0 instanceof ProgressScreen
            || var0 instanceof ConnectScreen
            || var0 instanceof MessageScreen
            || var0 instanceof LevelLoadingScreen
            || var0 instanceof DisconnectedScreen;
    }

    public static boolean menuContext() {
        return MinecraftClient.getInstance().world == null && GlassWidgets.enabled();
    }

    private static void priv_wpe(Screen var0, String var1, String var2, float var3, DrawContext var4, int var5, int var6, float var7) {
        List<PressableWidget> list = priv_epe(var0);
        boolean flag = var2 != null && !var2.isBlank();
        float f = 36.0F + (flag ? 18.0F : 0.0F) + 14.0F + 4.0F + 18.0F + (list.isEmpty() ? 0.0F : 32.0F);
        float f1 = Math.min(260.0F, (float)var0.width - 24.0F);
        MainMenuScreen.Box mainmenuscreen$box = new MainMenuScreen.Box(((float)var0.width - f1) / 2.0F, ((float)var0.height - f) / 2.0F, f1, f);
        MainMenuScreen.Box mainmenuscreen$box1 = priv_spe(mainmenuscreen$box);
        float f2 = priv_xpe();
        float f3 = mainmenuscreen$box1.x() + mainmenuscreen$box1.w() / 2.0F;
        float f4 = mainmenuscreen$box1.w() - 36.0F;
        Render2D.beginGuiOverlay();
        backdrop(var0);
        priv_zpe(mainmenuscreen$box1, 0.62F, f2);
        float f5 = mainmenuscreen$box1.y() + 18.0F;
        FONT.drawCentered(MainMenuScreen.ellipsize(FONT, var1 == null ? "" : var1, 14.0F, f4), f3, f5, 14.0F, ColorUtil.multAlpha(-1, f2));
        f5 += 18.0F;
        if (flag) {
            f5 += 4.0F;
            FONT_2.drawCentered(MainMenuScreen.ellipsize(FONT_2, var2, 10.5F, f4), f3, f5, 10.5F, ColorUtil.multAlpha(-1275068417, f2));
            f5 += 14.0F;
        }

        f5 += 14.0F;
        int i = ColorUtil.multAlpha(ColorUtil.client(), f2);
        float f6 = mainmenuscreen$box1.x() + 18.0F;
        Draw.rect(f6, f5, f4, 4.0F, ColorUtil.multAlpha(654311423, f2), 2.0F);
        if (var3 >= 0.0F) {
            float f7 = f4 * priv_dpe(var0, MathHelper.clamp(var3, 0.0F, 1.0F));
            Draw.glow(f6, f5, f7, 4.0F, ColorUtil.replAlpha(i, 0.45F * f2), 2.0F, 6.0F, 0.8F);
            Draw.rect(f6, f5, f7, 4.0F, i, 2.0F);
        } else {
            float f13 = (float)(Util.getMeasuringTimeMs() % 2200L) / 2200.0F;
            float f8 = f13 * f13 * (3.0F - 2.0F * f13);
            float f9 = f4 * 0.32F;
            float f10 = (f4 + f9) * f8 - f9;
            float f11 = Math.max(0.0F, f10);
            float f12 = Math.min(f4, f10 + f9);
            if (f12 > f11) {
                Draw.rect(f6 + f11, f5, f12 - f11, 4.0F, i, 2.0F);
            }
        }

        Render2D.endGuiOverlay();
        if (!list.isEmpty()) {
            float f14 = mainmenuscreen$box.y() + mainmenuscreen$box.h() - 18.0F - 20.0F;
            int j = (int)Math.min(150.0F, mainmenuscreen$box.w() - 36.0F);

            for (PressableWidget pressablewidget : list) {
                pressablewidget.setWidth(j);
                pressablewidget.setPosition(Math.round(mainmenuscreen$box.x() + (mainmenuscreen$box.w() - (float)j) / 2.0F), Math.round(f14));
            }

            priv_ipe(var0, var4, var5, var6, var7);
        }
    }

    private static MainMenuScreen.Box priv_rpe(Screen var0) {
        float f = Float.MAX_VALUE;
        float f1 = Float.MAX_VALUE;
        float f2 = -Float.MAX_VALUE;
        float f3 = -Float.MAX_VALUE;

        for (Element element : var0.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickablewidget = (ClickableWidget)element;
                if (clickablewidget.visible) {
                    f = Math.min(f, (float)clickablewidget.getX());
                    f1 = Math.min(f1, (float)clickablewidget.getY());
                    f2 = Math.max(f2, (float)clickablewidget.getRight());
                    f3 = Math.max(f3, (float)clickablewidget.getBottom());
                }
            }
        }

        if (f2 <= f) {
            return null;
        } else {
            float f4 = Math.max(8.0F, f - 18.0F);
            float f5 = Math.max(8.0F, f1 - 18.0F);
            return new MainMenuScreen.Box(
                f4, f5, Math.min((float)var0.width - 8.0F, f2 + 18.0F) - f4, Math.min((float)var0.height - 8.0F, f3 + 18.0F) - f5
            );
        }
    }

    private static String priv_qpe(Text var0) {
        return var0 == null ? null : var0.getString();
    }

    public static boolean styled() {
        if (!GlassWidgets.enabled()) {
            return false;
        } else {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            return minecraftclient.world == null || settings(minecraftclient.currentScreen);
        }
    }

    public static void settingsCard(Screen var0) {
        MainMenuScreen.Box mainmenuscreen$box = priv_rpe(var0);
        Render2D.beginGuiOverlay();
        backdrop(var0);
        if (mainmenuscreen$box != null) {
            glassCard(mainmenuscreen$box, 0.58F);
        }

        Render2D.endGuiOverlay();
    }

    public static void backdrop(Screen var0) {
        if (MinecraftClient.getInstance().world != null) {
            Draw.rect(0.0F, 0.0F, (float)var0.width, (float)var0.height, -1609954802);
        } else if (!MainMenuScreen.renderSharedBackground()) {
            Draw.rect(0.0F, 0.0F, (float)var0.width, (float)var0.height, -267382764);
        }
    }

    private static VanillaScreenRestyle.Data_cw priv_ope(Screen var0, String var1, String var2) {
        List list = priv_epe(var0);
        float f = (float)list.size() * 150.0F + (float)Math.max(0, list.size() - 1) * 6.0F;
        float f1 = MathHelper.clamp(f + 36.0F, 280.0F, (float)var0.width - 24.0F);
        float f2 = f1 - 36.0F;
        List list1 = priv_upe(FONT, var1, 14.0F, f2);
        List list2 = var2 == null ? List.of() : priv_upe(FONT_2, var2, 10.5F, f2);
        float f3 = 18.0F + (float)list1.size() * 18.0F + 6.0F + (float)list2.size() * 14.0F + 16.0F + 20.0F + 18.0F;
        return new VanillaScreenRestyle.Data_cw(
            new MainMenuScreen.Box(((float)var0.width - f1) / 2.0F, ((float)var0.height - f3) / 2.0F, f1, f3), list1, list2
        );
    }

    private static void priv_fpe(Screen var0, VanillaScreenRestyle.Data_cw var1, DrawContext var2, int var3, int var4, float var5) {
        MainMenuScreen.Box mainmenuscreen$box = priv_spe(var1.card());
        float f = priv_xpe();
        Render2D.beginGuiOverlay();
        backdrop(var0);
        priv_zpe(mainmenuscreen$box, 0.62F, f);
        float f1 = mainmenuscreen$box.x() + mainmenuscreen$box.w() / 2.0F;
        float f2 = mainmenuscreen$box.y() + 18.0F;

        for (String s : var1.title()) {
            FONT.drawCentered(s, f1, f2, 14.0F, ColorUtil.multAlpha(-1, f));
            f2 += 18.0F;
        }

        f2 += 6.0F;

        for (String s1 : var1.message()) {
            FONT_2.drawCentered(s1, f1, f2, 10.5F, ColorUtil.multAlpha(-1275068417, f));
            f2 += 14.0F;
        }

        Render2D.endGuiOverlay();
        priv_ipe(var0, var2, var3, var4, var5);
    }

    private static boolean priv_ppe(DisconnectedScreen var0, DrawContext var1, int var2, int var3, float var4) {
        TextRenderer textrenderer = MinecraftClient.getInstance().textRenderer;
        Text text = ((DisconnectedScreenAccessor)var0).zelesta$getInfo().reason();
        VanillaScreenRestyle.Data_dh vanillascreenrestyle$data_dh = priv_vpe(text);
        MutableText mutabletext = (vanillascreenrestyle$data_dh == null
                ? var0.getTitle().copy()
                : Text.literal(vanillascreenrestyle$data_dh.title()))
            .formatted(Formatting.BOLD);
        Object object = vanillascreenrestyle$data_dh == null ? text : Text.literal(vanillascreenrestyle$data_dh.hint() + "\n\n").append(text);
        float f = Math.min(360.0F, (float)var0.width - 24.0F);
        float f1 = Math.max(1.0F, f - 36.0F);
        float f2 = 1.4F;
        List list = textrenderer.wrapLines(mutabletext, Math.max(1, (int)(f1 / f2)));
        List<OrderedText> list1 = textrenderer.wrapLines((StringVisitable)object, (int)f1);
        float f3 = 36.0F + (float)list.size() * 18.0F + 9.0F + (float)list1.size() * 14.0F + 16.0F + 20.0F;
        Render2D.beginGuiOverlay();
        backdrop(var0);
        if (!(f3 > (float)var0.height - 16.0F) && !(f < 68.0F)) {
            MainMenuScreen.Box mainmenuscreen$box = new MainMenuScreen.Box(((float)var0.width - f) / 2.0F, ((float)var0.height - f3) / 2.0F, f, f3);
            priv_zpe(mainmenuscreen$box, 0.62F, 1.0F);
            Render2D.endGuiOverlay();
            var1.createNewRootLayer();
            float f4 = mainmenuscreen$box.x() + mainmenuscreen$box.w() / 2.0F;
            float f5 = mainmenuscreen$box.y() + 18.0F;
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(f4, f5);
            matrix3x2fstack.scale(f2, f2);

            for (int i = 0; i < list.size(); i++) {
                OrderedText orderedtext = (OrderedText)list.get(i);
                var1.drawText(textrenderer, orderedtext, -textrenderer.getWidth(orderedtext) / 2, Math.round((float)i * 18.0F / f2), -1, true);
            }

            matrix3x2fstack.popMatrix();
            f5 += (float)list.size() * 18.0F + 9.0F;

            for (OrderedText orderedtext2 : list1) {
                OrderedText orderedtext1 = var1x -> orderedtext2.accept(
                        (var1xxx, var2x, var3x) -> var1x.accept(var1xxx, var2x.isObfuscated() ? var2x.withObfuscated(false) : var2x, var3x)
                    );
                var1.drawText(
                    textrenderer, orderedtext1, Math.round(f4 - (float)textrenderer.getWidth(orderedtext1) / 2.0F), Math.round(f5), -1906962, true
                );
                f5 += 14.0F;
            }

            priv_gpe(mainmenuscreen$box, priv_epe(var0));
            priv_ipe(var0, var1, var2, var3, var4);
            return true;
        } else {
            Render2D.endGuiOverlay();
            return false;
        }
    }

    private static float priv_dpe(Screen var0, float var1) {
        long i = Util.getMeasuringTimeMs();
        if (var0 != screen) {
            screen = var0;
            floatValue = 0.0F;
        } else {
            float f = MathHelper.clamp((float)(i - longValue2) / 1000.0F, 0.0F, 0.1F);
            floatValue = MainMenuScreen.approach(floatValue, var1, f, 5.0F);
        }

        longValue2 = i;
        return floatValue;
    }

    public static void glassCard(MainMenuScreen.Box var0, float var1) {
        priv_zpe(var0, var1, 1.0F);
    }

    private static void priv_zpe(MainMenuScreen.Box var0, float var1, float var2) {
        Render2D.glass(var0.x(), var0.y(), var0.w(), var0.h(), 16.0F, 32.0F, var2, 26.0F, 0.06F, 0.07F, 0.11F, var1 * var2);
        GlassBlurRenderer.flush();
        Draw.glassOutline(var0.x(), var0.y(), var0.w(), var0.h(), 1.0F, 16.0F, 0.5F * var2, 0.0F);
    }

    private static MainMenuScreen.Box priv_spe(MainMenuScreen.Box var0) {
        long i = Util.getMeasuringTimeMs();
        if (i - longValue > 250L) {
            SPRING_2.snap((double)var0.x());
            SPRING_3.snap((double)var0.y());
            SPRING_4.snap((double)var0.w());
            SPRING_5.snap((double)var0.h());
            SPRING.snap(0.0);
        }

        longValue = i;
        float f = 0.93F + 0.06999999F * SPRING.setOwner(1.0).getFloat();
        float f1 = SPRING_4.setOwner((double)var0.w()).getFloat();
        float f2 = SPRING_5.setOwner((double)var0.h()).getFloat();
        float f3 = SPRING_2.setOwner((double)var0.x()).getFloat() + f1 * (1.0F - f) / 2.0F;
        float f4 = SPRING_3.setOwner((double)var0.y()).getFloat() + f2 * (1.0F - f) / 2.0F;
        return new MainMenuScreen.Box(f3, f4, f1 * f, f2 * f);
    }

    private static List<PressableWidget> priv_epe(Screen var0) {
        ArrayList arraylist = new ArrayList();

        for (Element element : var0.children()) {
            if (element instanceof PressableWidget pressablewidget) {
                arraylist.add(pressablewidget);
            }
        }

        return arraylist;
    }

    private static float priv_xpe() {
        return MathHelper.clamp(SPRING.getFloat(), 0.0F, 1.0F);
    }

    private static void priv_ipe(Screen var0, DrawContext var1, int var2, int var3, float var4) {
        for (PressableWidget pressablewidget : priv_epe(var0)) {
            pressablewidget.render(var1, var2, var3, var4);
        }
    }

    private static List<String> priv_upe(Font var0, String var1, float var2, float var3) {
        ArrayList arraylist = new ArrayList();

        for (String s : var1.split("\n")) {
            StringBuilder stringbuilder = new StringBuilder();

            for (String s1 : s.split(" ")) {
                String s4;
                if (stringbuilder.isEmpty()) {
                    s4 = s1;
                } else {
                    String s3 = String.valueOf(stringbuilder);
                    s4 = s3 + " " + s1;
                }

                if (!stringbuilder.isEmpty() && var0.getWidth(s4, var2) > var3) {
                    arraylist.add(stringbuilder.toString());
                    stringbuilder = new StringBuilder(s1);
                } else {
                    stringbuilder = new StringBuilder(s4);
                }
            }

            arraylist.add(stringbuilder.toString());
        }

        return arraylist;
    }

    private static VanillaScreenRestyle.Data_dh priv_vpe(Text var0) {
        String s = var0.getContent() instanceof TranslatableTextContent translatabletextcontent ? translatabletextcontent.getKey() : "";
        String s2 = var0.getString();
        String s3 = (s + " " + s2).toLowerCase(Locale.ROOT);

        for (VanillaScreenRestyle.Data_dh vanillascreenrestyle$data_dh : SERVER_NOT_FOUND) {
            for (String s1 : vanillascreenrestyle$data_dh.keys()) {
                if (s3.contains(s1)) {
                    return vanillascreenrestyle$data_dh;
                }
            }
        }

        return null;
    }

    private static void priv_gpe(MainMenuScreen.Box var0, List<PressableWidget> var1) {
        if (!var1.isEmpty()) {
            float f = var0.w() - 36.0F;
            int i = (int)Math.min(150.0F, (f - (float)(var1.size() - 1) * 6.0F) / (float)var1.size());
            float f1 = (float)(var1.size() * i) + (float)(var1.size() - 1) * 6.0F;
            float f2 = var0.x() + (var0.w() - f1) / 2.0F;
            int j = Math.round(var0.y() + var0.h() - 18.0F - 20.0F);

            for (PressableWidget pressablewidget : var1) {
                pressablewidget.setWidth(i);
                pressablewidget.setPosition(Math.round(f2), j);
                f2 += (float)i + 6.0F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cw(MainMenuScreen.Box card, List<String> title, List<String> message) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dh(String title, String hint, String... keys) {
    }
}
